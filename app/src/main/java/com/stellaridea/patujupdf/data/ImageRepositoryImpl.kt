package com.stellaridea.patujupdf.data

import android.net.Uri
import com.stellaridea.patujupdf.modulo.Response
import com.stellaridea.patujupdf.repository.AddImageToStorageResponse
import com.stellaridea.patujupdf.repository.AddImageUrlFirestoreResponse
import com.stellaridea.patujupdf.repository.GetImageFromFireStoreResponse
import com.stellaridea.patujupdf.repository.ImageRepository
import com.stellaridea.patujupdf.utils.Constants.CREATED_AT
import com.stellaridea.patujupdf.utils.Constants.IMAGES
import com.stellaridea.patujupdf.utils.Constants.IMAGE_NAME
import com.stellaridea.patujupdf.utils.Constants.UID
import com.stellaridea.patujupdf.utils.Constants.URL
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    private val storage: FirebaseStorage,
    private val db: FirebaseFirestore
) : ImageRepository{
    override suspend fun addImageToFirebaseStorage(imageUri: Uri): AddImageToStorageResponse {
        return try{
            val downloadUri = storage.reference.child(IMAGES).child(IMAGE_NAME)
                .putFile(imageUri).await()
                .storage.downloadUrl.await()
            Response.Success(downloadUri)
        }catch (e:Exception){
            Response.Failure(e)
        }

    }

    override suspend fun addImageUrlToFirestore(download: Uri): AddImageUrlFirestoreResponse {
        return try{
            db.collection(IMAGES).document(UID).set(mapOf(
                URL to download,
                CREATED_AT to FieldValue.serverTimestamp()
            )).await()
            Response.Success(true)
        }catch (e:Exception){
            Response.Failure(e)
        }
    }

    override suspend fun getImageUrlFromFireStore(): GetImageFromFireStoreResponse {
        return try{
            val imageUrl = db.collection(IMAGES).document(UID).get().await().getString(URL)
            Response.Success(imageUrl)
        }catch (e:Exception){
            Response.Failure(e)
        }
    }
}