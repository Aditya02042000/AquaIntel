package com.example.aquaintel.data.repository

import com.example.aquaintel.data.model.WaterSample
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class WaterQualityRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Fallback in-memory list for demo/guest mode when Firebase auth is not signed in
    private val guestSamples = mutableListOf(
        WaterSample(
            id = "demo-1",
            sourceName = "Municipal Tap Water",
            ph = 7.2,
            turbidity = 1.2,
            tds = 180.0,
            temperature = 22.5,
            dissolvedOxygen = 7.1,
            notes = "Daily municipal supply check - Parameters within WHO limits"
        ),
        WaterSample(
            id = "demo-2",
            sourceName = "Community Well #4",
            ph = 6.4,
            turbidity = 6.5,
            tds = 620.0,
            temperature = 24.0,
            dissolvedOxygen = 4.2,
            notes = "Slight turbidity after recent heavy rain"
        ),
        WaterSample(
            id = "demo-3",
            sourceName = "North River Intake",
            ph = 8.8,
            turbidity = 14.0,
            tds = 1150.0,
            temperature = 26.8,
            dissolvedOxygen = 2.8,
            notes = "High industrial runoff suspected - Requires filtration"
        )
    )

    fun getWaterSamples(): Flow<List<WaterSample>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            trySend(guestSamples.toList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users")
            .document(uid)
            .collection("water_samples")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(guestSamples.toList())
                    return@addSnapshotListener
                }
                val samples = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(WaterSample::class.java)
                }
                trySend(samples)
            }

        awaitClose { listener.remove() }
    }

    fun addSample(sample: WaterSample, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            guestSamples.add(0, sample.copy(userId = "guest"))
            onComplete(true)
            return
        }

        val sampleWithUser = sample.copy(userId = uid)
        db.collection("users")
            .document(uid)
            .collection("water_samples")
            .document(sampleWithUser.id)
            .set(sampleWithUser)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateSample(sample: WaterSample, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            val idx = guestSamples.indexOfFirst { it.id == sample.id }
            if (idx != -1) {
                guestSamples[idx] = sample
            }
            onComplete(true)
            return
        }

        db.collection("users")
            .document(uid)
            .collection("water_samples")
            .document(sample.id)
            .set(sample)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteSample(sampleId: String, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            guestSamples.removeAll { it.id == sampleId }
            onComplete(true)
            return
        }

        db.collection("users")
            .document(uid)
            .collection("water_samples")
            .document(sampleId)
            .delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
