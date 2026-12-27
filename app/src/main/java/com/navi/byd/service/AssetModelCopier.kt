package com.navi.byd.service

import android.content.Context
import java.io.File
import java.io.FileOutputStream

object AssetModelCopier {
    /**
     * Copia recursivamente assets/<assetDir> para filesDir/<assetDir> na primeira abertura.
     * Retorna o File da pasta de destino pronto para ser lido pelo Vosk Model(...).
     */
    fun copyIfNeeded(context: Context, assetDir: String = "model-pt"): File {
        val targetDir = File(context.filesDir, assetDir)
        val marker = File(targetDir, ".copied_ok")
        if (targetDir.exists() && marker.exists()) {
            return targetDir
        }
        copyAssetDir(context, assetDir, targetDir)
        try {
            marker.writeText("ok")
        } catch (_: Exception) {
        }
        return targetDir
    }

    private fun copyAssetDir(context: Context, assetPath: String, outDir: File) {
        val assets = context.assets
        val items = assets.list(assetPath) ?: return
        if (items.isEmpty()) {
            outDir.parentFile?.mkdirs()
            assets.open(assetPath).use { input ->
                FileOutputStream(outDir).use { output ->
                    input.copyTo(output)
                }
            }
        } else {
            if (!outDir.exists()) outDir.mkdirs()
            for (item in items) {
                val childAsset = if (assetPath.isEmpty()) item else "$assetPath/$item"
                val childOut = File(outDir, item)
                copyAssetDir(context, childAsset, childOut)
            }
        }
    }
}
