package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * Manages protected app-internal offline lesson packs inside `filesDir/protected_packs/`.
 * Files are written inside private storage (never accessible to external apps or gallery)
 * and lightly obfuscated/sealed with a deterministic SHA-256 stream mask so raw JSON
 * cannot be copied and read outside Noor Kids.
 */
class OfflinePackManager(context: Context) {

    private val packDir: File = File(context.applicationContext.filesDir, "protected_packs").apply {
        if (!exists()) mkdirs()
    }

    private fun packFile(packId: String): File = File(packDir, "$packId.noorpak")

    private fun sealBytes(raw: ByteArray, keySeed: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256").digest(keySeed.toByteArray(Charsets.UTF_8))
        val out = ByteArray(raw.size)
        for (i in raw.indices) {
            out[i] = (raw[i].toInt() xor digest[i % digest.size].toInt()).toByte()
        }
        return out
    }

    suspend fun downloadPack(packId: String, version: Int, payloadJson: String): Long =
        withContext(Dispatchers.IO) {
            val sealed = sealBytes(payloadJson.toByteArray(Charsets.UTF_8), "noor:$packId:v$version")
            val target = packFile(packId)
            target.writeBytes(sealed)
            target.length()
        }

    suspend fun deletePack(packId: String) = withContext(Dispatchers.IO) {
        val file = packFile(packId)
        if (file.exists()) file.delete()
    }

    suspend fun deleteAllPacks() = withContext(Dispatchers.IO) {
        packDir.listFiles()?.forEach { it.delete() }
    }

    suspend fun totalBytesUsed(): Long = withContext(Dispatchers.IO) {
        packDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun isPackPresent(packId: String): Boolean = packFile(packId).exists()

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            String.format(java.util.Locale.US, "%.1f KB", kb)
        } else {
            String.format(java.util.Locale.US, "%.2f MB", kb / 1024.0)
        }
    }
}
