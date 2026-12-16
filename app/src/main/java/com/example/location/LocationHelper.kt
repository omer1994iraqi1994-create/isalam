package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.domain.model.CityInfo
import com.example.domain.model.SupportedCities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

sealed class LocationDetectResult {
    data class Success(
        val cityName: String,
        val regionName: String,
        val countryName: String,
        val latitude: Double,
        val longitude: Double,
        val timeZoneId: String
    ) : LocationDetectResult()

    data class Error(val messageAr: String) : LocationDetectResult()
}

object LocationHelper {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): LocationDetectResult =
        withContext(Dispatchers.IO) {
            if (!hasCoarseLocationPermission(context)) {
                return@withContext LocationDetectResult.Error("يرجى منح صلاحية الموقع الجغرافي أولاً.")
            }

            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext LocationDetectResult.Error("خدمة الموقع غير متوفرة على هذا الجهاز.")

            val providers = listOf(
                LocationManager.NETWORK_PROVIDER,
                LocationManager.GPS_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var bestLocation: Location? = null
            for (provider in providers) {
                val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                    bestLocation = loc
                }
            }

            if (bestLocation == null) {
                return@withContext LocationDetectResult.Error(
                    "تعذر تحديد الموقع تلقائياً حالياً. تأكد من تفعيل خدمة الموقع (GPS) أو اختر مدينتك يدوياً."
                )
            }

            val lat = bestLocation.latitude
            val lon = bestLocation.longitude
            val matchedCity: CityInfo? = SupportedCities.findNearest(lat, lon)

            if (matchedCity != null) {
                return@withContext LocationDetectResult.Success(
                    cityName = matchedCity.nameAr,
                    regionName = matchedCity.regionAr,
                    countryName = matchedCity.countryAr,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = matchedCity.timeZoneId
                )
            }

            val geocoded = reverseGeocodeArabic(context, lat, lon)
            val tz = TimeZone.getDefault().id
            LocationDetectResult.Success(
                cityName = geocoded?.first ?: "موقعي الحالي",
                regionName = geocoded?.second ?: "",
                countryName = geocoded?.third ?: "",
                latitude = lat,
                longitude = lon,
                timeZoneId = tz
            )
        }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeArabic(
        context: Context,
        lat: Double,
        lon: Double
    ): Triple<String, String, String>? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val geocoder = Geocoder(context, Locale("ar"))
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Synchronous fallback via legacy call if needed inside IO
                geocoder.getFromLocation(lat, lon, 1)
            } else {
                geocoder.getFromLocation(lat, lon, 1)
            }
            val addr = addresses?.firstOrNull() ?: return null
            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: return null
            val region = addr.adminArea ?: ""
            val country = addr.countryName ?: ""
            Triple(city, region, country)
        }.getOrNull()
    }
}
