package com.example.possystem.models

data class ProductModel(
    var id:String?=null,
    var product_Name:String?=null,
    var Price:String?=null,
    var Quantity:String?=null,
    var Description:String?=null,
    var dateManufacture:String?=null,
    var barcodeNumber:String?=null,
    var imageUrl:String?=null
)
