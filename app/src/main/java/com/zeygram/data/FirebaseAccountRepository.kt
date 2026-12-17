package com.zeygram.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Thin Firebase Auth + Firestore boundary.
 * Call only after the owner has installed app/google-services.json locally.
 */
class FirebaseAccountRepository(context: Context) {
    private val app = FirebaseApp.initializeApp(context.applicationContext)
        ?: throw IllegalStateException(
            "Firebase belum dikonfigurasi. Tambahkan app/google-services.json dari Firebase Console."
        )
    private val auth = FirebaseAuth.getInstance(app)
    private val db = FirebaseFirestore.getInstance(app)

    val currentUser get() = auth.currentUser

    suspend fun register(email: String, password: String, displayName: String): String {
        require(displayName.isNotBlank() && displayName.length <= 40) { "Nama harus 1–40 karakter." }
        require(password.length >= 8) { "Password minimal 8 karakter." }
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Akun tidak berhasil dibuat.")
        try {
            db.collection("users").document(user.uid).set(
                mapOf(
                    "uid" to user.uid,
                    "displayName" to displayName.trim(),
                    "photoUrl" to null,
                    "bio" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (error: Exception) {
            // Do not silently leave an account with a missing profile.
            auth.signOut()
            throw error
        }
        return user.uid
    }

    suspend fun signIn(email: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        return result.user?.uid ?: error("Login gagal.")
    }

    fun signOut() = auth.signOut()
}
