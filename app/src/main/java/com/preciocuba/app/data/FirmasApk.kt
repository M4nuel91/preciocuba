package com.preciocuba.app.data

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import java.io.File

/**
 * Compara la firma de la app instalada con la de la APK descargada. Android no
 * permite actualizar una app firmada con otra llave ("conflicto con un paquete");
 * detectar eso ANTES de abrir el instalador permite explicarle al usuario que
 * hacer en vez de mostrarle el error generico del sistema.
 *
 * Solo se usan APIs estables (GET_SIGNATURES / GET_SIGNING_CERTIFICATES) para
 * que funcione en cualquier versión de Android.
 */
object FirmasApk {

    /**
     * true = misma firma (se puede actualizar).
     * false = firmas distintas (conflicto; hay que desinstalar primero).
     * null = no se pudo determinar (p. ej. app no instalada); se abre el instalador.
     */
    fun mismaFirma(context: Context, apk: File): Boolean? {
        return try {
            val instalada = firmaInstalada(context) ?: return null
            val nueva = firmaApk(context, apk) ?: return null
            instalada.contentEquals(nueva)
        } catch (e: Exception) {
            null
        }
    }

    private fun firmaInstalada(context: Context): Array<Signature>? {
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= 28) {
            pm.getPackageInfo(
                context.packageName, PackageManager.GET_SIGNING_CERTIFICATES
            ).signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(
                context.packageName, PackageManager.GET_SIGNATURES
            ).signatures
        }
    }

    private fun firmaApk(context: Context, apk: File): Array<Signature>? {
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= 28) {
            pm.getPackageArchiveInfo(
                apk.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES
            )?.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(
                apk.absolutePath, PackageManager.GET_SIGNATURES
            )?.signatures
        }
    }
}
