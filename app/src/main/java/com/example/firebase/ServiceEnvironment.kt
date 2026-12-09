package com.example.firebase

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability

enum class MobileServicesEnvironment(
    val titleMn: String,
    val titleEn: String,
    val statusBadgeMn: String,
    val statusBadgeEn: String
) {
    GOOGLE_PLAY_SERVICES(
        titleMn = "Google Play Services",
        titleEn = "Google Play Services",
        statusBadgeMn = "Google Play Services идэвхтэй",
        statusBadgeEn = "Google Play Services active"
    ),
    MICROG(
        titleMn = "microG Services",
        titleEn = "microG Services",
        statusBadgeMn = "microG орчин дэмжигдсэн",
        statusBadgeEn = "microG supported"
    ),
    WEB_OAUTH_FALLBACK(
        titleMn = "GMS-гүй / Вэб OAuth",
        titleEn = "Web OAuth Fallback",
        statusBadgeMn = "Вэб OAuth горим бэлэн",
        statusBadgeEn = "Web OAuth mode ready"
    );

    fun statusBadge(isEnglish: Boolean): String = if (isEnglish) statusBadgeEn else statusBadgeMn
}

fun detectMobileServicesEnvironment(context: Context): MobileServicesEnvironment {
    val pm = context.packageManager

    val gmsInfo = getApplicationInfoCompat(pm, "com.google.android.gms")
    val hasMicrogLabel = gmsInfo
        ?.loadLabel(pm)
        ?.toString()
        ?.contains("microg", ignoreCase = true) == true
    val hasMicrogCompanion = isPackageInstalled(pm, "org.microg.gms.droidguard") ||
        isPackageInstalled(pm, "org.microg.gms") ||
        isPackageInstalled(pm, "com.mgoogle.android.gms")

    if (hasMicrogLabel || hasMicrogCompanion) {
        return MobileServicesEnvironment.MICROG
    }

    val gmsStatus = try {
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
    } catch (_: Throwable) {
        ConnectionResult.SERVICE_MISSING
    }

    return if (gmsStatus == ConnectionResult.SUCCESS && gmsInfo != null) {
        MobileServicesEnvironment.GOOGLE_PLAY_SERVICES
    } else {
        MobileServicesEnvironment.WEB_OAUTH_FALLBACK
    }
}

private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean =
    getApplicationInfoCompat(pm, packageName) != null

@Suppress("DEPRECATION")
private fun getApplicationInfoCompat(pm: PackageManager, packageName: String) = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
    } else {
        pm.getApplicationInfo(packageName, 0)
    }
} catch (_: Exception) {
    null
}
