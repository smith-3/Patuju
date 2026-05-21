package com.stellaridea.patujupdf.ui.caseuses.login

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.*
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.net.HttpURLConnection
import java.net.URL

class SingUpViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth
    private val db = FirebaseFirestore.getInstance()
    val imageUrl = MutableLiveData<String>()

    fun updateImageUrl(url: String) {
        imageUrl.value = url
    }


    var userData: UserData? = null

    private fun createUserDocument() {
        val currentUser = auth.currentUser
        val userData = hashMapOf(
            "email" to currentUser?.email,
            "name" to currentUser?.displayName
        )
        db.collection("users").document(currentUser?.uid ?: "").set(userData)
    }

    suspend fun getUserData() = viewModelScope.launch {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            val userSnapshot = db.collection("users").document(currentUser.uid).get().await()

            if (userSnapshot.exists()) {
                // Mapea los datos del documento a un objeto UserData (ajusta esto según tu modelo de datos)
                userData = userSnapshot.toObject(UserData::class.java)
            }
        }
    }

    fun signOut(home: () -> Unit) = viewModelScope.launch {
        try {
            auth.signOut()
            home()
        } catch (ex: Exception) {
            Log.e("PatujuPDF", "Error al cerrar sesión", ex)
        }
    }


    private fun signInWithCredential(credential: AuthCredential, home: () -> Unit): Boolean {
        var res = true
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("PatujuPDF", "Logueado con éxito")
                home()
                createUserDocument()
                res = false
            }
        }.addOnFailureListener {
            res = false
            Log.e("PatujuPDF", "Error al ingresar", it)
        }
        return res
    }

    fun loginAnimation(home: () -> Unit): Boolean {
        var res = true
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword("anonimo123patuju@gmail.com", "anonimo")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            home()
                            createUserDocument()
                        } else {
                            res = false
                        }
                    }
            } catch (ex: Exception) {
                Log.e("PatujuPDF", "Exception: ${ex.localizedMessage}", ex)
                res = false
            }
        }
        return res
    }

    fun loginGoogle(credential: AuthCredential, home: () -> Unit): Boolean {
        var res = true
        viewModelScope.launch {
            try {
                res = signInWithCredential(credential, home)
            } catch (ex: Exception) {
                res = false
                Log.e("PatujuPDF", "Exception: ${ex.localizedMessage}", ex)
            }
        }
        return res
    }

    data class UserData(
        val email: String? = null,
        val name: String? = null
    )
}