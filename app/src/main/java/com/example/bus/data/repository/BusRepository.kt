package com.example.bus.data.repository

import com.example.bus.data.model.Bus
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BusRepository {
    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun getBuses(): Flow<List<Bus>> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            // Provide mock data if Firebase isn't initialized
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        
        val subscription = fs.collection("buses")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val buses = snapshot?.toObjects(Bus::class.java) ?: emptyList()
                trySend(buses)
            }
        awaitClose { subscription.remove() }
    }

    fun getBusById(busId: String): Flow<Bus?> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val subscription = fs.collection("buses").document(busId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val bus = snapshot?.toObject(Bus::class.java)
                trySend(bus)
            }
        awaitClose { subscription.remove() }
    }
}
