package com.example.myapplication.data

import com.google.firebase.auth.FirebaseAuth

object UserSession {
    val currentUid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "local_user"

    val currentUidOrNull: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid
}
