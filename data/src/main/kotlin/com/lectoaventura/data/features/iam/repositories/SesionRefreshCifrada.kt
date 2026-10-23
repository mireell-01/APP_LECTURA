package com.lectoaventura.data.features.iam.repositories

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Tokens de renovación cifrados con una clave no exportable de Android Keystore. */
interface AlmacenTokenRefresh {
    fun leer(tipo: String): String?
    fun guardar(tipo: String, cookie: String)
    fun borrar(tipo: String)
}

class SesionRefreshCifrada(context: Context) : AlmacenTokenRefresh {
    private val preferences = context.applicationContext.getSharedPreferences("iam_sesion_cifrada", Context.MODE_PRIVATE)
    private val alias = "lectoaventura_refresh_v1"
    private val tiposPermitidos = setOf("estudiante", "adulto")

    private fun clave(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return (store.getKey(alias, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
            generateKey()
        }
    }

    @Synchronized
    override fun guardar(tipo: String, cookie: String) {
        require(tipo in tiposPermitidos)
        require(Regex("lectura_refresh=[a-f0-9]{64}").matches(cookie))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, clave())
            updateAAD(tipo.toByteArray(Charsets.UTF_8))
        }
        val cifrado = cipher.doFinal(cookie.toByteArray(Charsets.UTF_8))
        check(
            preferences.edit()
                .putString("$tipo.iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .putString("$tipo.valor", Base64.encodeToString(cifrado, Base64.NO_WRAP))
                .commit(),
        )
    }

    @Synchronized
    override fun leer(tipo: String): String? {
        require(tipo in tiposPermitidos)
        val iv = preferences.getString("$tipo.iv", null) ?: return null
        val valor = preferences.getString("$tipo.valor", null) ?: return borrarYDevolverNulo(tipo)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)))
                updateAAD(tipo.toByteArray(Charsets.UTF_8))
            }
            String(cipher.doFinal(Base64.decode(valor, Base64.NO_WRAP)), Charsets.UTF_8)
                .takeIf { Regex("lectura_refresh=[a-f0-9]{64}").matches(it) }
                ?: borrarYDevolverNulo(tipo)
        } catch (_: KeyPermanentlyInvalidatedException) {
            borrarClave()
            preferences.edit().clear().commit()
            null
        } catch (_: Exception) {
            borrarYDevolverNulo(tipo)
        }
    }

    @Synchronized
    override fun borrar(tipo: String) {
        require(tipo in tiposPermitidos)
        check(preferences.edit().remove("$tipo.iv").remove("$tipo.valor").commit())
    }

    private fun borrarYDevolverNulo(tipo: String): String? {
        preferences.edit().remove("$tipo.iv").remove("$tipo.valor").commit()
        return null
    }

    private fun borrarClave() {
        runCatching { KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(alias) }
    }
}
