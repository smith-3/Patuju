package com.stellaridea.patujupdf.repository

import android.net.Uri
import com.stellaridea.patujupdf.modulo.Response


typealias AddImageToStorageResponse = Response<Uri>
typealias AddImageUrlFirestoreResponse = Response<Boolean>
typealias GetImageFromFireStoreResponse = Response<String>

interface ImageRepository {
    suspend fun addImageToFirebaseStorage(imageUri: Uri): AddImageToStorageResponse
    suspend fun addImageUrlToFirestore(download: Uri): AddImageUrlFirestoreResponse
    suspend fun getImageUrlFromFireStore(): GetImageFromFireStoreResponse
}