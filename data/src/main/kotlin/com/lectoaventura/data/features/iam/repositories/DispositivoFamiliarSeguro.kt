package com.lectoaventura.data.features.iam.repositories

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.lectoaventura.domain.features.iam.DispositivoFamiliarStore
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Solo persiste la vinculación familiar. Nunca persiste PIN ni sesiones adultas. */
class DispositivoFamiliarSeguro(context: Context) : DispositivoFamiliarStore {
    private val preferences = context.applicationContext.getSharedPreferences("iam_dispositivo", Context.MODE_PRIVATE)
    private val alias = "lectura_dispositivo_familiar_v1"
    private fun clave(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return (store.getKey(alias, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }
    override fun guardar(token: String) {
        require(Regex("[a-f0-9]{64}").matches(token))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, clave()) }
        val ciphertext = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        check(preferences.edit().putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("valor", Base64.encodeToString(ciphertext, Base64.NO_WRAP)).commit())
    }
    override fun leer(): String? = try {
        val iv = preferences.getString("iv", null)
        val valor = preferences.getString("valor", null)
        if (iv == null || valor == null) null else {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)))
            }
            String(cipher.doFinal(Base64.decode(valor, Base64.NO_WRAP)), Charsets.UTF_8).also { require(Regex("[a-f0-9]{64}").matches(it)) }
        }
    } catch (_: Exception) { runCatching { borrar() }; null }
    override fun borrar() { check(preferences.edit().clear().commit()) }
}

internal class DispositivoFamiliarEnMemoria : DispositivoFamiliarStore {
    private var token: String? = null
    override fun guardar(token: String) { this.token = token }
    override fun leer() = token
    override fun borrar() { token = null }
}
