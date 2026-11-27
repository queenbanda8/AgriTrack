package com.example.myapplication

import com.example.myapplication.ui.utils.PhoneValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun testValidMalawiPhones() {
        assertTrue(PhoneValidator.isValidMalawiPhone("0991234567")) // Airtel
        assertTrue(PhoneValidator.isValidMalawiPhone("0881234567")) // TNM
        assertTrue(PhoneValidator.isValidMalawiPhone("0981234567"))
        assertTrue(PhoneValidator.isValidMalawiPhone("0891234567"))
    }

    @Test
    fun testInvalidMalawiPhones() {
        assertFalse(PhoneValidator.isValidMalawiPhone("12345"))
        assertFalse(PhoneValidator.isValidMalawiPhone("0771234567"))
        assertFalse(PhoneValidator.isValidMalawiPhone("099123456"))  // 9 digits
        assertFalse(PhoneValidator.isValidMalawiPhone("09912345678")) // 11 digits
        assertFalse(PhoneValidator.isValidMalawiPhone(""))
    }
}
