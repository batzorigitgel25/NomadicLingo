package com.example.firebase

import android.content.Context
import android.content.pm.PackageInfo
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
        statusBadgeMn = "microG Services дэмжигдсэн",
        statusBadgeEn = "microG Services active"
    ),
    WEB_OAUTH_FALLBACK(
        titleMn = "GMS-гүй / Вэб OAuth",
        titleEn = "Web OAuth Fallback",
        statusBadgeMn = "Шууд / Вэб горим бэлэн",
        statusBadgeEn = "Direct / Web mode ready"
    );

    fun statusBadge(isEnglish: Boolean): String = if (isEnglish) statusBadgeEn else statusBadgeMn
}

fun detectMobileServicesEnvironment(context: Context): MobileServicesEnvironment {
    return try {
        val pm = context.packageManager

        val gmsInfo = getApplicationInfoCompat(pm, "com.google.android.gms")
        val gmsPkgInfo = getPackageInfoCompat(pm, "com.google.android.gms")
        val hasMicrogLabel = gmsInfo
            ?.loadLabel(pm)
            ?.toString()
            ?.contains("microg", ignoreCase = true) == true
        val hasMicrogVersion = gmsPkgInfo?.versionName
            ?.contains("microg", ignoreCase = true) == true
        val hasMicrogCompanion = isPackageInstalled(pm, "org.microg.gms.droidguard") ||
            isPackageInstalled(pm, "org.microg.gms") ||
            isPackageInstalled(pm, "com.mgoogle.android.gms") ||
            isPackageInstalled(pm, "app.revanced.android.gms")

        if (hasMicrogLabel || hasMicrogVersion || hasMicrogCompanion) {
            return MobileServicesEnvironment.MICROG
        }

        val gmsStatus = try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        } catch (_: Throwable) {
            ConnectionResult.SERVICE_MISSING
        }

        if ((gmsStatus == ConnectionResult.SUCCESS || gmsStatus == ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED) &&
            gmsInfo != null
        ) {
            MobileServicesEnvironment.GOOGLE_PLAY_SERVICES
        } else {
            MobileServicesEnvironment.WEB_OAUTH_FALLBACK
        }
    } catch (_: Throwable) {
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
} catch (_: Throwable) {
    null
}

@Suppress("DEPRECATION")
private fun getPackageInfoCompat(pm: PackageManager, packageName: String): PackageInfo? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        pm.getPackageInfo(packageName, 0)
    }
} catch (_: Throwable) {
    null
}
