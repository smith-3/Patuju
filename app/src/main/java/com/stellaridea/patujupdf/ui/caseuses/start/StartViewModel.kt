package com.stellaridea.patujupdf.ui.caseuses.start

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.stellaridea.patujupdf.navigation.GraphRoot
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class StartViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth

    fun checkUserStatus(navController: NavController) = viewModelScope.launch{
        val currentUser = auth.currentUser
        if (currentUser == null) {
            navController.navigate(GraphRoot.LOGIN)
        } else {
            navController.navigate(GraphRoot.LOGIN)
        }
    }
}
