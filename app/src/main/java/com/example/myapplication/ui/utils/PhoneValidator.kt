package com.example.myapplication.ui.utils

object PhoneValidator {
    fun isValidMalawiPhone(phone: String): Boolean {
        val cleaned = phone.trim().replace(" ", "").replace("-", "")
        val localRegex = Regex("^0[89][0-9]{8}$")
        val intlRegex = Regex("^\\+?265[89][0-9]{8}$")
        return localRegex.matches(cleaned) || intlRegex.matches(cleaned)
    }
}
