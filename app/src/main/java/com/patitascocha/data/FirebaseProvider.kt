package com.patitascocha.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database
import com.google.firebase.storage.FirebaseStorage

/**
 * Configuración Firebase del proyecto patitascocha-a05d7
 * (google-services.json + bucket Storage del usuario).
 */
object FirebaseProvider {
    private const val STORAGE_BUCKET = "gs://patitascocha-a05d7.firebasestorage.app"

    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val database: DatabaseReference = Firebase.database.reference

    val storage: FirebaseStorage = FirebaseStorage.getInstance(STORAGE_BUCKET)
}
