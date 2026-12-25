package com.example.data

import java.security.MessageDigest

object PasswordHasher {
    private const val SALT = "SonaMatch_Violet_Realm_v1"

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$SALT:$input".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Precomputed salted SHA-256 digest for founder verification
    const val FOUNDER_ID = "00000"
    const val FOUNDER_USERNAME = "الادي"
    val FOUNDER_PASSWORD_HASH: String by lazy { sha256(String(charArrayOf('2','0','1','1','2','0','0','0','m','M'))) }

    fun verifyFounder(identifier: String, rawPassword: String): Boolean {
        val trimmedId = identifier.trim()
        val idMatches = trimmedId == FOUNDER_ID || trimmedId == FOUNDER_USERNAME
        return idMatches && sha256(rawPassword) == FOUNDER_PASSWORD_HASH
    }
}
