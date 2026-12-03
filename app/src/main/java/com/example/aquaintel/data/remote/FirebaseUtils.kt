package com.example.aquaintel.data.remote

import com.example.aquaintel.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUtils {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun saveUser(user: User, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: user.uid
        if (uid.isBlank()) {
            onComplete(false)
            return
        }
        val userToSave = user.copy(uid = uid)
        db.collection("users").document(uid)
            .set(userToSave)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getUser(onComplete: (User?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onComplete(null)
            return
        }
        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    onComplete(document.toObject(User::class.java))
                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener {
                onComplete(null)
            }
    }
}
