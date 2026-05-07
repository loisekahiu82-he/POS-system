package com.example.possystem.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.possystem.models.ProductModel
import com.example.possystem.navigation.ROUTE_DASHBOARD
import com.example.possystem.navigation.ROUTE_VIEW_PRODUCT
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream
import java.util.concurrent.TimeUnit

class ProductViewModel:ViewModel() {
    private val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dmm3xmxlj/image/upload"
    private val uploadPreset = "images_folder"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _products = mutableStateListOf<ProductModel>()
    val products: List<ProductModel> = _products

    fun uploadProduct(
        imageUri: Uri?, product_Name: String, Price: String,
        Quantity: String, Description: String,
        dateManufacture: String, barcodeNumber: String,
        context: Context, navController: NavController,
        onComplete: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val ref = FirebaseDatabase.getInstance().getReference("Products").child(barcodeNumber)
                val productData = mapOf(
                    "id" to ref.key,
                    "product_Name" to product_Name,
                    "Price" to Price,
                    "Quantity" to Quantity,
                    "Description" to Description,
                    "dateManufacture" to dateManufacture,
                    "barcodeNumber" to barcodeNumber,
                    "imageUrl" to imageUrl
                )
                ref.setValue(productData).await()
                withContext(Dispatchers.Main) {
                    onComplete(true)
                    Toast.makeText(context, "Product saved Successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_VIEW_PRODUCT)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onComplete(false)
                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }

    private fun uploadToCloudinary(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.use { it.readBytes() } ?: throw Exception("Image read failed")

        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", "image.jpg",
                fileBytes.toRequestBody("image/*".toMediaTypeOrNull())
            )
            .addFormDataPart("upload_preset", uploadPreset)
            .build()

        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Response body is null")
        val jsonResponse = JSONObject(responseBody)
        return jsonResponse.getString("secure_url")
    }

    fun fetchProduct(context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Products")
        ref.get().addOnSuccessListener { snapshot ->
            _products.clear()
            for (child in snapshot.children) {
                val product = child.getValue(ProductModel::class.java)
                product?.let {
                    it.id = child.key
                    _products.add(it)
                }
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to load Products", Toast.LENGTH_LONG).show()
        }
    }

    fun UpdateProduct(
        productId: String, imageUri: Uri?, product_Name: String, Price: String,
        Quantity: String, Description: String,
        dateManufacture: String, barcodeNumber: String,
        context: Context, navController: NavController,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val updatedProduct = mapOf(
                    "id" to productId,
                    "product_Name" to product_Name,
                    "Price" to Price,
                    "Quantity" to Quantity,
                    "Description" to Description,
                    "dateManufacture" to dateManufacture,
                    "barcodeNumber" to barcodeNumber,
                    "imageUrl" to imageUrl
                )
                val ref = FirebaseDatabase.getInstance()
                    .getReference("Products").child(productId)
                ref.setValue(updatedProduct).await()
                fetchProduct(context)
                withContext(Dispatchers.Main) {
                    onComplete(true)
                    Toast.makeText(context, "Product updated Successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_DASHBOARD)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onComplete(false)
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    fun deleteProduct(productId: String, context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Products").child(productId)
        ref.removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _products.removeAll { it.id == productId }
                Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Product not deleted", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
