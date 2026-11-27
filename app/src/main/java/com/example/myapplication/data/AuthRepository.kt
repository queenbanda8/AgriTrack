package com.example.myapplication.data

import com.example.myapplication.model.FarmerProfile
import com.example.myapplication.ui.utils.PhoneValidator
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val currentUser
        get() = auth.currentUser

    fun isValidMalawiPhone(phone: String): Boolean {
        return PhoneValidator.isValidMalawiPhone(phone)
    }

    suspend fun register(name: String, phone: String, pass: String): Result<Unit> {
        if (name.isBlank() || phone.isBlank() || pass.isBlank()) {
            return Result.failure(Exception("err_blank_fields"))
        }
        if (!isValidMalawiPhone(phone)) {
            return Result.failure(Exception("err_invalid_phone"))
        }
        val email = "$phone@agritrack.app"
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("Auth failed")
            
            val userMap = mapOf(
                "name" to name,
                "phone" to phone,
                "createdAt" to Timestamp.now()
            )
            
            try {
                db.collection("users").document(uid).set(userMap).await()
                Result.success(Unit)
            } catch (e: Exception) {
                result.user?.delete()?.await()
                Result.failure(e)
            }
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("err_phone_registered"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, pass: String): Result<Unit> {
        if (identifier.isBlank() || pass.isBlank()) {
            return Result.failure(Exception("err_login_blank"))
        }
        val email = if (identifier.contains("@")) {
            identifier
        } else {
            if (!isValidMalawiPhone(identifier)) {
                return Result.failure(Exception("err_login_invalid"))
            }
            "$identifier@agritrack.app"
        }

        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("err_login_invalid"))
        }
    }

    suspend fun fetchUserProfile(uid: String): Result<FarmerProfile> {
        return try {
            val doc = db.collection("users").document(uid).get().await()
            val name = doc.getString("name") ?: "Farmer"
            val phone = doc.getString("phone") ?: ""
            val email = doc.getString("email") ?: ""
            val location = doc.getString("location") ?: "Malawi, Zomba"
            Result.success(FarmerProfile(name = name, phone = phone, email = email, location = location))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }
}
