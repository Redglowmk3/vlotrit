package nl.ritbon.app

import android.Manifest
import android.app.PendingIntent
import android.app.DatePickerDialog
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.OrientationEventListener
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.text.Html
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.pointer.pointerInput
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.io.File
import java.io.FileOutputStream
import java.io.StringReader
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser

const val PREFS = "ritbon_prefs"
const val KEY_LAST_ODO = "last_odo"
const val KEY_START_ODO = "start_odo"
const val KEY_END_ODO = "end_odo"
const val KEY_TRACKED_KM = "tracked_km"
const val KEY_LAST_LAT = "last_lat"
const val KEY_LAST_LON = "last_lon"
const val KEY_ROUTE = "route_points"
const val KEY_GPS_ERROR = "gps_error"
const val KEY_RUNNING = "running"
const val KEY_TRACKING_ENABLED = "trip_tracking_enabled"
const val KEY_ACTIVE_TRACKING_NOTIFICATION = "active_tracking_notification"
const val KEY_CONSUMPTION = "consumption"
const val KEY_PRICE = "price"
const val KEY_NAME = "trip_name"
const val KEY_STARTED_AT = "started_at"
const val KEY_STOPPED_AT = "stopped_at"
const val KEY_HISTORY = "trip_history"
const val KEY_HISTORY_MIGRATED = "trip_history_migrated"
const val KEY_CHARGE_HISTORY = "charge_history"
const val KEY_PRICE_UPDATED_AT = "price_updated_at"
const val KEY_ELECTRIC_CONSUMPTION = "electric_consumption"
const val KEY_ELECTRIC_PRICE = "electric_price"
const val KEY_TRIP_ELECTRIC = "trip_electric"
const val KEY_FUEL_DEPRECIATION = "fuel_depreciation"
const val KEY_ELECTRIC_DEPRECIATION = "electric_depreciation"
const val KEY_DEPRECIATION_RATE = "depreciation_rate"
const val KEY_WORKDAY_ACTIVE = "business_workday_active"
const val KEY_BUSINESS_TRIP_ACTIVE = "business_trip_active"
const val KEY_BUSINESS_LABEL = "business_label"
const val KEY_BUSINESS_TRIP_COUNT = "business_trip_count"
const val KEY_BUSINESS_STARTED_AT = "business_started_at"
const val KEY_BUSINESS_LAST_MOVING_AT = "business_last_moving_at"
const val ACTION_START_WORKDAY = "nl.ritbon.app.START_WORKDAY"
const val ACTION_STOP_WORKDAY = "nl.ritbon.app.STOP_WORKDAY"
const val ACTION_REFRESH_TRACKING_NOTIFICATION = "nl.ritbon.app.REFRESH_TRACKING_NOTIFICATION"
const val TRACKING_NOTIFICATION_CHANNEL = "vlotrit_tracking_visible"
const val QUIET_TRACKING_NOTIFICATION_CHANNEL = "vlotrit_tracking_quiet"
const val TRACKING_NOTIFICATION_ID = 21
private const val KEY_VEHICLES = "vehicle_profiles"
private const val KEY_SELECTED_VEHICLE = "selected_vehicle"
private const val KEY_ACTIVE_VEHICLE_ID = "active_vehicle_id"
private const val KEY_ACTIVE_VEHICLE_NAME = "active_vehicle_name"
private const val KEY_ACTIVE_VEHICLE_PLATE = "active_vehicle_plate"
private const val KEY_ACTIVE_FUEL_TYPE = "active_fuel_type"
private const val KEY_ACTIVE_CONSUMPTION = "active_consumption"
private const val KEY_ACTIVE_PRICE = "active_price"
private const val KEY_ACTIVE_DEPRECIATION = "active_depreciation"
private const val KEY_ACTIVE_DEPRECIATION_RATE = "active_depreciation_rate"
private const val KEY_MAINTENANCE_REMINDERS = "maintenance_reminders"
private const val KEY_FUEL_HISTORY = "fuel_history"
private const val KEY_CONSUMPTION_FORMAT = "consumption_format"

private var Forest by mutableStateOf(Color(0xFF176DB3))
private var Ink by mutableStateOf(Color(0xFF14283F))
private var Muted by mutableStateOf(Color(0xFF68798D))
private var Paper by mutableStateOf(Color(0xFFF3F7FC))
private var BlueTint by mutableStateOf(Color(0xFFE7F1FB))
private var CardSurface by mutableStateOf(Color.White)
private const val PRIVACY_POLICY_URL = "https://github.com/redglowmk3/vlotrit/blob/main/PRIVACY.md"

private fun isElectricFuelType(type: String) = type.equals("EV", true) || type.equals("Elektrisch", true)
private fun fuelTypeLabel(type: String) = if (isElectricFuelType(type)) "EV" else type

internal data class VehicleProfile(
    val id: String,
    val name: String,
    val fuelType: String,
    val consumption: Float,
    val price: Float,
    val depreciationPerKm: Float,
    val depreciationEnabled: Boolean,
    val licensePlate: String = "",
    val lastOdometer: Float = 0f
) {
    val electric get() = isElectricFuelType(fuelType)
    val energyUnit get() = if (electric) "kWh" else "L"
}

private data class TripRecord(
    val id: Long, val name: String, val startKm: Float, val endKm: Float, val distanceKm: Float,
    val consumption: Float, val price: Float, val priceUpdatedAt: Long, val startedAt: Long, val stoppedAt: Long, val route: String,
    val electric: Boolean = false, val startLocation: String = "", val endLocation: String = "",
    val depreciationEnabled: Boolean = false, val depreciationPerKm: Float = 0.15f,
    val vehicleId: String = "", val vehicleName: String = "", val fuelType: String = "", val actualEnergy: Float? = null,
    val category: String = "Privé", val passengers: List<String> = emptyList(),
    val vehiclePlate: String = "", val privateDetourKm: Float? = null
) {
    val estimatedEnergyAmount get() = distanceKm * consumption / 100f
    val energyAmount get() = actualEnergy ?: estimatedEnergyAmount
    val energyUnit get() = if (electric) "kWh" else "L"
    val consumptionUnit get() = if (electric) "kWh/100 km" else "L/100 km"
    val priceUnit get() = if (electric) "€/kWh" else "€/L"
    val energyCost get() = energyAmount * price
    val depreciationCost get() = if (depreciationEnabled) distanceKm * depreciationPerKm else 0f
    val cost get() = energyCost + depreciationCost
}

private data class ChargeSession(
    val id: Long,
    val vehicleId: String,
    val vehicleName: String,
    val kwh: Float,
    val pricePerKwh: Float,
    val location: String,
    val timestamp: Long
) {
    val cost get() = kwh * pricePerKwh
}

private data class FuelSession(val id: Long, val vehicleId: String, val vehicleName: String, val litres: Float,
    val pricePerLitre: Float, val fuelType: String, val location: String, val timestamp: Long) {
    val cost get() = litres * pricePerLitre
}

private fun readFuelSessions(prefs: android.content.SharedPreferences): List<FuelSession> = try {
    val a = JSONArray(prefs.getString(KEY_FUEL_HISTORY, "[]"))
    (0 until a.length()).map { i -> a.getJSONObject(i).let { o -> FuelSession(o.optLong("id"), o.optString("vehicleId"), o.optString("vehicleName"), o.optDouble("litres").toFloat(), o.optDouble("price").toFloat(), o.optString("fuelType"), o.optString("location"), o.optLong("timestamp")) } }.sortedByDescending { it.timestamp }
} catch (_: Exception) { emptyList() }

private fun writeFuelSessions(prefs: android.content.SharedPreferences, rows: List<FuelSession>) {
    val a = JSONArray(); rows.forEach { a.put(JSONObject().put("id",it.id).put("vehicleId",it.vehicleId).put("vehicleName",it.vehicleName).put("litres",it.litres).put("price",it.pricePerLitre).put("fuelType",it.fuelType).put("location",it.location).put("timestamp",it.timestamp)) }
    prefs.edit().putString(KEY_FUEL_HISTORY, a.toString()).apply()
}

private fun consumptionUnit(electric: Boolean, format: String): String = if (electric) "kWh/100 km" else if (format == "ratio") "km/L (1 op …)" else "L/100 km"
private fun consumptionFromInput(value: String, electric: Boolean, format: String): Float? = value.replace(',', '.').toFloatOrNull()?.let { if (!electric && format == "ratio" && it > 0f) 100f / it else it }
private fun consumptionToInput(value: Float, electric: Boolean, format: String): String = (if (!electric && format == "ratio" && value > 0f) 100f / value else value).formatInput()

private fun persistVehicleOdometer(prefs: android.content.SharedPreferences, vehicleId: String, odometer: Float) {
    if (vehicleId.isBlank()) return
    prefs.edit().putFloat("last_odo_$vehicleId", odometer).apply()
    try {
        val a = JSONArray(prefs.getString(KEY_VEHICLES, "[]"))
        for (i in 0 until a.length()) { val o = a.getJSONObject(i); if (o.optString("id") == vehicleId) o.put("lastOdometer", odometer) }
        prefs.edit().putString(KEY_VEHICLES, a.toString()).apply()
    } catch (_: Exception) { }
}

private data class InsightBucket(val label: String, val km: Float, val cost: Float, val trips: Int)

private data class NearbyStation(
    val name: String,
    val kind: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val details: String,
    val priceE10: Float? = null,
    val priceE5: Float? = null,
    val priceDiesel: Float? = null,
    val priceCheckedAt: Long = 0L,
    val priceSource: String = "",
    val website: String = "",
    val phone: String = "",
    val openingHours: String = "",
    val city: String = ""
)

private fun readChargeSessions(prefs: android.content.SharedPreferences): List<ChargeSession> = try {
    val array = JSONArray(prefs.getString(KEY_CHARGE_HISTORY, "[]"))
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        ChargeSession(o.optLong("id"), o.optString("vehicleId"), o.optString("vehicleName"),
            o.optDouble("kwh").toFloat(), o.optDouble("pricePerKwh").toFloat(), o.optString("location"), o.optLong("timestamp"))
    }.sortedByDescending { it.timestamp }
} catch (_: Exception) { emptyList() }

private fun writeChargeSessions(prefs: android.content.SharedPreferences, sessions: List<ChargeSession>) {
    val array = JSONArray()
    sessions.forEach { s -> array.put(JSONObject().put("id", s.id).put("vehicleId", s.vehicleId).put("vehicleName", s.vehicleName)
        .put("kwh", s.kwh).put("pricePerKwh", s.pricePerKwh).put("location", s.location).put("timestamp", s.timestamp)) }
    prefs.edit().putString(KEY_CHARGE_HISTORY, array.toString()).apply()
}

private fun buildInsightBuckets(trips: List<TripRecord>, range: String, today: LocalDate = LocalDate.now()): List<InsightBucket> {
    val zone = ZoneId.systemDefault()
    return when (range) {
        "Week" -> (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val dayTrips = trips.filter { Instant.ofEpochMilli(it.stoppedAt).atZone(zone).toLocalDate() == date }
            InsightBucket(date.format(DateTimeFormatter.ofPattern("EE", Locale("nl", "NL"))), dayTrips.sumOf { it.distanceKm.toDouble() }.toFloat(),
                dayTrips.sumOf { it.cost.toDouble() }.toFloat(), dayTrips.size)
        }
        "Jaar" -> (4 downTo 0).map { offset ->
            val year = today.year - offset
            val yearTrips = trips.filter { Instant.ofEpochMilli(it.stoppedAt).atZone(zone).year == year }
            InsightBucket(year.toString(), yearTrips.sumOf { it.distanceKm.toDouble() }.toFloat(), yearTrips.sumOf { it.cost.toDouble() }.toFloat(), yearTrips.size)
        }
        else -> (5 downTo 0).map { offset ->
            val month = YearMonth.from(today).minusMonths(offset.toLong())
            val monthTrips = trips.filter { YearMonth.from(Instant.ofEpochMilli(it.stoppedAt).atZone(zone).toLocalDate()) == month }
            val label = month.format(DateTimeFormatter.ofPattern("MMM", Locale("nl", "NL"))).replaceFirstChar { it.titlecase(Locale("nl", "NL")) }
            InsightBucket(label, monthTrips.sumOf { it.distanceKm.toDouble() }.toFloat(), monthTrips.sumOf { it.cost.toDouble() }.toFloat(), monthTrips.size)
        }
    }
}

private fun readHistory(prefs: android.content.SharedPreferences): List<TripRecord> = try {
    val array = JSONArray(prefs.getString(KEY_HISTORY, "[]"))
    val trips = (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        TripRecord(o.optLong("id"), o.optString("name"), o.optDouble("startKm").toFloat(), o.optDouble("endKm").toFloat(),
            o.optDouble("distanceKm").toFloat(), o.optDouble("consumption", 11.0).toFloat(), o.optDouble("price", 2.092).toFloat(),
            o.optLong("priceUpdatedAt"), o.optLong("startedAt"), o.optLong("stoppedAt"), o.optString("route"), o.optBoolean("electric", false),
            o.optString("startLocation"), o.optString("endLocation"), o.optBoolean("depreciationEnabled", false), o.optDouble("depreciationPerKm", 0.15).toFloat(),
            o.optString("vehicleId"), o.optString("vehicleName"), fuelTypeLabel(o.optString("fuelType", if (o.optBoolean("electric", false)) "EV" else "E10")),
            if (o.isNull("actualEnergy")) null else o.optDouble("actualEnergy").toFloat(),
            o.optString("category", "Privé"), (o.optJSONArray("passengers") ?: JSONArray()).let { names -> (0 until names.length()).map { names.optString(it) }.filter { it.isNotBlank() } },
            o.optString("vehiclePlate"), if (o.isNull("privateDetourKm")) null else o.optDouble("privateDetourKm").toFloat())
    }
    if (trips.isNotEmpty()) {
        prefs.edit().putBoolean(KEY_HISTORY_MIGRATED, true).apply()
        trips
    } else if (!prefs.getBoolean(KEY_HISTORY_MIGRATED, false) && prefs.getLong(KEY_STOPPED_AT, 0L) > 0L) {
        val end = prefs.getFloat(KEY_END_ODO, 0f)
        val start = prefs.getFloat(KEY_START_ODO, end)
        val legacyTrip = TripRecord(prefs.getLong(KEY_STOPPED_AT, 0L), prefs.getString(KEY_NAME, "").orEmpty(), start, end,
            prefs.getFloat(KEY_TRACKED_KM, (end - start).coerceAtLeast(0f)), prefs.getFloat(KEY_CONSUMPTION, 11f),
            prefs.getFloat(KEY_PRICE, 2.092f), prefs.getLong(KEY_PRICE_UPDATED_AT, 0L), prefs.getLong(KEY_STARTED_AT, 0L), prefs.getLong(KEY_STOPPED_AT, 0L),
            prefs.getString(KEY_ROUTE, "").orEmpty(), prefs.getBoolean(KEY_TRIP_ELECTRIC, false))
        writeHistory(prefs, listOf(legacyTrip))
        prefs.edit().putBoolean(KEY_HISTORY_MIGRATED, true).apply()
        listOf(legacyTrip)
    } else {
        prefs.edit().putBoolean(KEY_HISTORY_MIGRATED, true).apply()
        emptyList()
    }
} catch (_: Exception) { emptyList() }

private fun writeHistory(prefs: android.content.SharedPreferences, trips: List<TripRecord>) {
    val array = JSONArray()
    trips.forEach { t -> array.put(JSONObject().put("id", t.id).put("name", t.name).put("startKm", t.startKm).put("endKm", t.endKm)
        .put("distanceKm", t.distanceKm).put("consumption", t.consumption).put("price", t.price)
        .put("priceUpdatedAt", t.priceUpdatedAt).put("startedAt", t.startedAt).put("stoppedAt", t.stoppedAt).put("route", t.route).put("electric", t.electric)
        .put("startLocation", t.startLocation).put("endLocation", t.endLocation)
        .put("depreciationEnabled", t.depreciationEnabled).put("depreciationPerKm", t.depreciationPerKm)
        .put("vehicleId", t.vehicleId).put("vehicleName", t.vehicleName).put("fuelType", t.fuelType)
        .put("actualEnergy", t.actualEnergy ?: JSONObject.NULL).put("category", t.category).put("passengers", JSONArray(t.passengers))
        .put("vehiclePlate", t.vehiclePlate).put("privateDetourKm", t.privateDetourKm ?: JSONObject.NULL)) }
    prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
}

internal fun saveAutomaticBusinessTrip(prefs: android.content.SharedPreferences, context: Context? = null): Boolean {
    if (!prefs.getBoolean(KEY_BUSINESS_TRIP_ACTIVE, false)) return false
    val km = prefs.getFloat(KEY_TRACKED_KM, 0f).coerceAtLeast(0f)
    if (km < 0.03f) {
        prefs.edit().putBoolean(KEY_BUSINESS_TRIP_ACTIVE, false).putBoolean(KEY_RUNNING, false).apply()
        return false
    }
    val stoppedAt = System.currentTimeMillis()
    val nextCount = prefs.getInt(KEY_BUSINESS_TRIP_COUNT, 0) + 1
    val workLabel = prefs.getString(KEY_BUSINESS_LABEL, "").orEmpty().trim()
    val name = "${workLabel.ifBlank { "Zakelijke rit" }} · rit $nextCount"
    val startKm = prefs.getFloat(KEY_START_ODO, prefs.getFloat(KEY_LAST_ODO, 0f))
    val endKm = startKm + km
    val route = prefs.getString(KEY_ROUTE, "").orEmpty()
    val endpoints = routeEndpoints(route)
    val electric = prefs.getBoolean(KEY_TRIP_ELECTRIC, false)
    val fuelType = fuelTypeLabel(prefs.getString(KEY_ACTIVE_FUEL_TYPE, if (electric) "EV" else "E10").orEmpty())
    val record = TripRecord(
        stoppedAt, name, startKm, endKm, km,
        prefs.getFloat(KEY_ACTIVE_CONSUMPTION, if (electric) 18f else 11f),
        prefs.getFloat(KEY_ACTIVE_PRICE, if (electric) 0.30f else 2.092f),
        if (fuelType == "E10") prefs.getLong(KEY_PRICE_UPDATED_AT, 0L) else 0L,
        prefs.getLong(KEY_STARTED_AT, stoppedAt), stoppedAt, route, electric,
        endpoints.first?.let(::coordinateLabel).orEmpty(), endpoints.second?.let(::coordinateLabel).orEmpty(),
        prefs.getBoolean(KEY_ACTIVE_DEPRECIATION, false), prefs.getFloat(KEY_ACTIVE_DEPRECIATION_RATE, 0.15f),
        prefs.getString(KEY_ACTIVE_VEHICLE_ID, "").orEmpty(), prefs.getString(KEY_ACTIVE_VEHICLE_NAME, "").orEmpty(), fuelType,
        category = "Zakelijk", vehiclePlate = prefs.getString(KEY_ACTIVE_VEHICLE_PLATE, "").orEmpty(), privateDetourKm = null
    )
    context?.let { cancelLongTripReminder(it, prefs) }
    writeHistory(prefs, listOf(record) + readHistory(prefs))
    persistVehicleOdometer(prefs, record.vehicleId, endKm)
    if (context != null && (endpoints.first != null || endpoints.second != null)) Thread {
        val startAddress = endpoints.first?.let { runCatching { reverseGeocode(context, it) }.getOrNull() }.orEmpty()
        val endAddress = endpoints.second?.let { runCatching { reverseGeocode(context, it) }.getOrNull() }.orEmpty()
        if (startAddress.isNotBlank() || endAddress.isNotBlank()) {
            val updatedTrips = readHistory(prefs).map { trip -> if (trip.id == record.id) trip.copy(
                startLocation = startAddress.ifBlank { trip.startLocation }, endLocation = endAddress.ifBlank { trip.endLocation }) else trip }
            writeHistory(prefs, updatedTrips)
        }
    }.start()
    prefs.edit().putBoolean(KEY_BUSINESS_TRIP_ACTIVE, false).putBoolean(KEY_RUNNING, false)
        .putFloat(KEY_END_ODO, endKm).putFloat(KEY_LAST_ODO, endKm).putLong(KEY_STOPPED_AT, stoppedAt)
        .putInt(KEY_BUSINESS_TRIP_COUNT, nextCount).apply()
    context?.let { GitHubSoundEffects.play(it, "trip_stop", prefs.getBoolean("setting_sound_effects", true)) }
    return true
}

internal fun startBusinessWorkday(context: Context, prefs: android.content.SharedPreferences, vehicle: VehicleProfile, label: String, startOdometer: Float? = null) {
    val initialOdometer = startOdometer ?: prefs.getFloat("last_odo_${vehicle.id}", vehicle.lastOdometer)
    prefs.edit().putBoolean(KEY_WORKDAY_ACTIVE, true).putBoolean(KEY_BUSINESS_TRIP_ACTIVE, false).putBoolean(KEY_RUNNING, false)
        .putString(KEY_BUSINESS_LABEL, label.trim()).putInt(KEY_BUSINESS_TRIP_COUNT, 0).putLong(KEY_BUSINESS_STARTED_AT, System.currentTimeMillis())
        .putFloat(KEY_LAST_ODO, initialOdometer).putFloat(KEY_START_ODO, initialOdometer)
        .putString(KEY_ACTIVE_VEHICLE_ID, vehicle.id).putString(KEY_ACTIVE_VEHICLE_NAME, vehicle.name).putString(KEY_ACTIVE_FUEL_TYPE, vehicle.fuelType)
        .putString(KEY_ACTIVE_VEHICLE_PLATE, vehicle.licensePlate)
        .putBoolean(KEY_TRIP_ELECTRIC, vehicle.electric).putFloat(KEY_ACTIVE_CONSUMPTION, vehicle.consumption).putFloat(KEY_ACTIVE_PRICE, vehicle.price)
        .putBoolean(KEY_ACTIVE_DEPRECIATION, vehicle.depreciationEnabled).putFloat(KEY_ACTIVE_DEPRECIATION_RATE, vehicle.depreciationPerKm)
        .putLong(KEY_STOPPED_AT, 0L).putFloat(KEY_LAST_LAT, Float.NaN).putFloat(KEY_LAST_LON, Float.NaN).apply()
    ContextCompat.startForegroundService(context, Intent(context, RouteTrackingService::class.java).setAction(ACTION_START_WORKDAY))
    GitHubSoundEffects.play(context, "workday_start", prefs.getBoolean("setting_sound_effects", true))
}

internal fun stopBusinessWorkday(context: Context, prefs: android.content.SharedPreferences) {
    prefs.edit().putBoolean(KEY_WORKDAY_ACTIVE, false).apply()
    context.stopService(Intent(context, RouteTrackingService::class.java))
    saveAutomaticBusinessTrip(prefs, context)
    prefs.edit().putBoolean(KEY_BUSINESS_TRIP_ACTIVE, false).apply()
    context.getSystemService(NotificationManager::class.java).cancel(TRACKING_NOTIFICATION_ID)
    GitHubSoundEffects.play(context, "workday_stop", prefs.getBoolean("setting_sound_effects", true))
}

private fun readVehicleProfiles(prefs: android.content.SharedPreferences): List<VehicleProfile> = try {
    val saved = prefs.getString(KEY_VEHICLES, null)
    if (saved != null) {
        val array = JSONArray(saved)
        (0 until array.length()).map { i -> array.getJSONObject(i).let { o ->
            VehicleProfile(o.optString("id"), o.optString("name"), fuelTypeLabel(o.optString("fuelType", "E10")),
                o.optDouble("consumption", 11.0).toFloat(), o.optDouble("price", 2.092).toFloat(),
                o.optDouble("depreciationPerKm", 0.15).toFloat(), o.optBoolean("depreciationEnabled", false), o.optString("licensePlate"),
                prefs.getFloat("last_odo_${o.optString("id")}", o.optDouble("lastOdometer").toFloat()))
        } }.ifEmpty { defaultVehicleProfiles(prefs) }
    } else defaultVehicleProfiles(prefs)
} catch (_: Exception) { defaultVehicleProfiles(prefs) }

private fun defaultVehicleProfiles(prefs: android.content.SharedPreferences) = listOf(
    VehicleProfile("default-fuel", "Mijn auto", "E10", prefs.getFloat(KEY_CONSUMPTION, 11f), prefs.getFloat(KEY_PRICE, 2.092f),
        prefs.getFloat(KEY_DEPRECIATION_RATE, 0.15f), prefs.getBoolean(KEY_FUEL_DEPRECIATION, false)),
    VehicleProfile("default-electric", "Mijn elektrische auto", "EV", prefs.getFloat(KEY_ELECTRIC_CONSUMPTION, 18f),
        prefs.getFloat(KEY_ELECTRIC_PRICE, 0.30f), prefs.getFloat(KEY_DEPRECIATION_RATE, 0.15f), prefs.getBoolean(KEY_ELECTRIC_DEPRECIATION, false))
)

private fun writeVehicleProfiles(prefs: android.content.SharedPreferences, profiles: List<VehicleProfile>) {
    val array = JSONArray()
    profiles.forEach { p -> array.put(JSONObject().put("id", p.id).put("name", p.name).put("fuelType", p.fuelType)
        .put("consumption", p.consumption).put("price", p.price).put("depreciationPerKm", p.depreciationPerKm)
        .put("depreciationEnabled", p.depreciationEnabled).put("licensePlate", p.licensePlate).put("lastOdometer", p.lastOdometer)) }
    prefs.edit().putString(KEY_VEHICLES, array.toString()).apply()
}

private data class RdwVehicleData(val makeModel: String, val apkDate: String, val consumption: Float?, val electric: Boolean, val details: List<Pair<String, String>> = emptyList())

private fun lookupRdwVehicle(licensePlate: String): RdwVehicleData {
    val plate = licensePlate.uppercase(Locale.ROOT).filter { it.isLetterOrDigit() }
    require(plate.length in 5..8) { "Controleer het kenteken en probeer opnieuw." }
    fun fetch(dataset: String): JSONObject? {
        val url = URL("https://opendata.rdw.nl/resource/$dataset.json?kenteken=${URLEncoder.encode(plate, "UTF-8")}&\$limit=1")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000; readTimeout = 12000; requestMethod = "GET"
            setRequestProperty("User-Agent", "VLOTRIT/1.23 (RDW voertuiggegevens)")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val result = connection.inputStream.bufferedReader().use { it.readText() }
            JSONArray(result).optJSONObject(0)
        } finally { connection.disconnect() }
    }
    val general = fetch("m9d7-ebf2")
    val inspection = fetch("m4ep-j23h")
    val fuel = fetch("8ys7-d773")
    val energy = (fuel?.optString("brandstof_omschrijving").orEmpty()).contains("elektr", true)
    fun number(vararg keys: String): Float? = keys.firstNotNullOfOrNull { key ->
        fuel?.optString(key)?.replace(',', '.')?.toFloatOrNull()?.takeIf { it > 0f }
    }
    val consumption = if (energy) {
        number("elektrisch_verbruik_enkel_elektrisch_wltp")?.times(0.1f)
    } else {
        number("brandstof_verbruik_gecombineerd_wltp", "brandstofverbruik_gecombineerd")
    }
    val rawDate = inspection?.optString("vervaldatum_apk_dt")?.takeIf { it.isNotBlank() && it != "null" }
        ?: inspection?.optString("vervaldatum_apk")?.takeIf { it.isNotBlank() && it != "null" }.orEmpty()
    val digits = rawDate.take(10).filter(Char::isDigit)
    fun displayRdwDate(value: String): String {
        val raw = value.trim().take(10)
        val iso = Regex("^(\\d{4})-(\\d{2})-(\\d{2})").find(raw)
        if (iso != null) return "${iso.groupValues[3]}-${iso.groupValues[2]}-${iso.groupValues[1]}"
        val compact = raw.filter(Char::isDigit)
        if (compact.length >= 8) return "${compact.substring(6, 8)}-${compact.substring(4, 6)}-${compact.substring(0, 4)}"
        return value
    }
    val apk = if (digits.length >= 8) "${digits.substring(6, 8)}-${digits.substring(4, 6)}-${digits.take(4)}" else ""
    val title = listOf(general?.optString("merk").orEmpty(), general?.optString("handelsbenaming").orEmpty())
        .filter { it.isNotBlank() && it != "null" }.distinct().joinToString(" ")
    if (general == null && inspection == null && fuel == null) error("Geen voertuig gevonden bij de RDW. Controleer het kenteken.")
    val details = buildList {
        listOf("merk" to "Merk", "handelsbenaming" to "Model", "voertuigsoort" to "Voertuigsoort", "inrichting" to "Carrosserie", "aantal_zitplaatsen" to "Zitplaatsen", "massa_ledig_voertuig" to "Massa leeg (kg)", "datum_eerste_toelating" to "Eerste toelating", "wam_verzekerd" to "WAM verzekerd").forEach { (key, label) -> general?.optString(key)?.takeIf { it.isNotBlank() && it != "null" }?.let { add(label to if (key.startsWith("datum_")) displayRdwDate(it) else it) } }
        listOf("brandstof_omschrijving" to "Brandstof", "brandstof_verbruik_gecombineerd" to "Brandstofverbruik RDW", "elektrisch_verbruik_enkel_elektrisch_wltp" to "Elektrisch verbruik WLTP", "co2 uitstoot gecombineerd" to "CO₂-uitstoot").forEach { (key, label) -> fuel?.optString(key)?.takeIf { it.isNotBlank() && it != "null" }?.let { add(label to it) } }
        rawDate.takeIf { it.isNotBlank() }?.let { add("APK vervaldatum" to displayRdwDate(it)) }
    }.distinctBy { it.first }
    return RdwVehicleData(title, apk, consumption, energy, details)
}

class MainActivity : ComponentActivity() {
    private var bluetoothMonitor: BluetoothVehicleMonitor? = null
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { RitbonApp() } }
    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        bluetoothMonitor?.stop()
        val backgroundAllowed = Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (prefs.getBoolean("setting_bluetooth_auto_start", false) && backgroundAllowed) {
            runCatching { ContextCompat.startForegroundService(this, Intent(this, BluetoothAutoService::class.java)) }
            bluetoothMonitor = null
        } else bluetoothMonitor = BluetoothVehicleMonitor(this).also { it.start() }
    }
    override fun onPause() {
        bluetoothMonitor?.stop()
        bluetoothMonitor = null
        super.onPause()
    }
}

@Composable
private fun RitbonApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var profiles by remember { mutableStateOf(readVehicleProfiles(prefs)) }
    var selectedVehicleId by remember { mutableStateOf(prefs.getString(KEY_SELECTED_VEHICLE, null)
        ?: profiles.firstOrNull { it.electric == prefs.getBoolean(KEY_TRIP_ELECTRIC, false) }?.id ?: profiles.first().id) }
    val selectedVehicle = profiles.firstOrNull { it.id == selectedVehicleId } ?: profiles.first()
    var startOdo by remember { mutableStateOf((if (prefs.getBoolean(KEY_RUNNING, false)) prefs.getFloat(KEY_START_ODO, 0f) else prefs.getFloat("last_odo_${selectedVehicle.id}", selectedVehicle.lastOdometer)).formatInput()) }
    var distance by remember { mutableStateOf(prefs.getFloat(KEY_TRACKED_KM, 0f).formatInput()) }
    var consumption by remember { mutableStateOf(prefs.getFloat(KEY_CONSUMPTION, 11f).formatInput()) }
    var price by remember { mutableStateOf(prefs.getFloat(KEY_PRICE, 2.092f).formatPrice()) }
    var electricConsumption by remember { mutableStateOf(prefs.getFloat(KEY_ELECTRIC_CONSUMPTION, 18f).formatInput()) }
    var electricPrice by remember { mutableStateOf(prefs.getFloat(KEY_ELECTRIC_PRICE, 0.30f).formatPrice()) }
    var tripName by remember { mutableStateOf(prefs.getString(KEY_NAME, "").orEmpty()) }
    var running by remember { mutableStateOf(prefs.getBoolean(KEY_RUNNING, false)) }
    var showTripStartDialog by remember { mutableStateOf(false) }
    var tripNotificationChoice by remember { mutableStateOf(prefs.getBoolean("setting_tracking_notification", true)) }
    var pendingTripTracking by remember { mutableStateOf(true) }
    var workdayActive by remember { mutableStateOf(prefs.getBoolean(KEY_WORKDAY_ACTIVE, false)) }
    var showWorkdayLocationDisclosure by remember { mutableStateOf(false) }
    var businessTripActive by remember { mutableStateOf(prefs.getBoolean(KEY_BUSINESS_TRIP_ACTIVE, false)) }
    var businessLabel by remember { mutableStateOf(prefs.getString(KEY_BUSINESS_LABEL, "").orEmpty()) }
    var businessStartOdo by remember { mutableStateOf((prefs.getFloat("last_odo_${selectedVehicle.id}", selectedVehicle.lastOdometer)).formatInput()) }
    var pendingBusinessStart by remember { mutableStateOf(false) }
    var endOdo by remember { mutableStateOf(prefs.getFloat(KEY_END_ODO, 0f)) }
    var route by remember { mutableStateOf(prefs.getString(KEY_ROUTE, "").orEmpty()) }
    var history by remember { mutableStateOf(readHistory(prefs)) }
    var selectedHistoryId by remember { mutableStateOf<Long?>(null) }
    var selectedTab by remember { mutableIntStateOf(if (prefs.getBoolean(KEY_WORKDAY_ACTIVE, false)) 4 else if (prefs.getBoolean(KEY_RUNNING, false)) { if (prefs.getBoolean(KEY_TRIP_ELECTRIC, false)) 1 else 0 } else if (selectedVehicle.electric) 1 else 0) }
    var consumptionFormat by remember { mutableStateOf(prefs.getString(KEY_CONSUMPTION_FORMAT, "per100") ?: "per100") }
    var themeMode by remember { mutableStateOf(prefs.getString("setting_theme", "system") ?: "system") }
    var appLanguage by remember { mutableStateOf(prefs.getString("setting_language", "en") ?: "en") }
    var arrivalFanfare by remember { mutableStateOf(prefs.getBoolean("setting_arrival_fanfare", false)) }
    var communityAnnouncements by remember { mutableStateOf(prefs.getBoolean("setting_community_announcements", true)) }
    var soundEffects by remember { mutableStateOf(prefs.getBoolean("setting_sound_effects", true)) }
    var shakeToSelect by remember { mutableStateOf(prefs.getBoolean("setting_shake_trip", true)) }
    var timeGreetings by remember { mutableStateOf(prefs.getBoolean("setting_time_greetings", true)) }
    var trackingNotification by remember { mutableStateOf(prefs.getBoolean("setting_tracking_notification", true)) }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val darkMode = themeMode in setOf("dark", "midnight", "slate", "neon") || (themeMode == "system" && systemDark)
    var fuelDepreciation by remember { mutableStateOf(prefs.getBoolean(KEY_FUEL_DEPRECIATION, false)) }
    var electricDepreciation by remember { mutableStateOf(prefs.getBoolean(KEY_ELECTRIC_DEPRECIATION, false)) }
    var depreciationRate by remember { mutableStateOf(prefs.getFloat(KEY_DEPRECIATION_RATE, 0.15f).formatPrice()) }
    var gpsError by remember { mutableStateOf(prefs.getString(KEY_GPS_ERROR, "").orEmpty()) }
    var priceInfo by remember { mutableStateOf("E10 prijs ophalen…") }
    var info by remember { mutableStateOf("") }
    var logoConfettiBurst by remember { mutableIntStateOf(0) }
    var showLogoConfetti by remember { mutableStateOf(false) }
    var showFreeFuelDialog by remember { mutableStateOf(false) }
    var showGoodNightDialog by remember { mutableStateOf(false) }
    var showUpsideDownDialog by remember { mutableStateOf(false) }
    var upsideDownShown by remember { mutableStateOf(false) }
    var selectedShakeTrip by remember { mutableStateOf<TripRecord?>(null) }
    var noShakeTrips by remember { mutableStateOf(false) }
    val latestHistory by rememberUpdatedState(history)
    val openingGreeting = remember(timeGreetings) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        if (!timeGreetings) "" else when {
            hour in listOf(23, 0, 1, 2, 3, 4) -> "Nog laat onderweg? Houd je ogen op de weg."
            hour in 5..6 -> "Vroeg uit de veren! De koffie staat hopelijk al klaar."
            else -> ""
        }
    }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    LaunchedEffect(logoConfettiBurst) {
        if (logoConfettiBurst > 0) {
            showLogoConfetti = true
            GitHubSoundEffects.play(context, "easter_egg", soundEffects)
            delay(1800)
            showLogoConfetti = false
        }
    }

    DisposableEffect(context, selectedTab, running, workdayActive) {
        if (selectedTab != 0 || running || workdayActive || !shakeToSelect) {
            onDispose { }
        } else {
            val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var lastShakeAt = 0L
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
                    val magnitude = kotlin.math.sqrt(x * x + y * y + z * z)
                    val now = System.currentTimeMillis()
                    if (magnitude > 20f && now - lastShakeAt > 1600L) {
                        lastShakeAt = now
                        val trip = latestHistory.randomOrNull()
                        if (trip == null) noShakeTrips = true else selectedShakeTrip = trip
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { manager.unregisterListener(listener) }
        }
    }

    DisposableEffect(context, selectedTab) {
        if (selectedTab != 0) onDispose { }
        else {
            val listener = object : OrientationEventListener(context, SensorManager.SENSOR_DELAY_NORMAL) {
                override fun onOrientationChanged(orientation: Int) {
                    if (!upsideDownShown && orientation in 165..195) {
                        upsideDownShown = true
                        showUpsideDownDialog = true
                    }
                }
            }
            if (listener.canDetectOrientation()) listener.enable()
            onDispose { listener.disable() }
        }
    }

    fun selectVehicle(profile: VehicleProfile, navigateToTripTab: Boolean = true) {
        selectedVehicleId = profile.id
        prefs.edit().putString(KEY_SELECTED_VEHICLE, profile.id).apply()
        startOdo = profile.lastOdometer.formatInput()
        businessStartOdo = profile.lastOdometer.formatInput()
        consumption = profile.consumption.formatInput(); price = profile.price.formatPrice()
        electricConsumption = profile.consumption.formatInput(); electricPrice = profile.price.formatPrice()
        depreciationRate = profile.depreciationPerKm.formatPrice()
        if (profile.electric) {
            electricDepreciation = profile.depreciationEnabled
            prefs.edit().putFloat(KEY_ELECTRIC_CONSUMPTION, profile.consumption).putFloat(KEY_ELECTRIC_PRICE, profile.price)
                .putBoolean(KEY_ELECTRIC_DEPRECIATION, profile.depreciationEnabled).apply()
            if (navigateToTripTab) selectedTab = 1
        } else {
            fuelDepreciation = profile.depreciationEnabled
            prefs.edit().putFloat(KEY_CONSUMPTION, profile.consumption).putFloat(KEY_PRICE, profile.price)
                .putBoolean(KEY_FUEL_DEPRECIATION, profile.depreciationEnabled).apply()
            if (navigateToTripTab) selectedTab = 0
        }
        prefs.edit().putFloat(KEY_DEPRECIATION_RATE, profile.depreciationPerKm).apply()
    }
    fun updateSelectedVehicle(profile: VehicleProfile) {
        profiles = profiles.map { if (it.id == profile.id) profile else it }
        writeVehicleProfiles(prefs, profiles)
    }
    fun saveVehicleProfile(profile: VehicleProfile) {
        // Save user-entered settings as authoritative; do not overwrite them with an automatic RDW lookup.
        prefs.edit().putFloat("last_odo_${profile.id}", profile.lastOdometer).apply()
        profiles = profiles.filterNot { it.id == profile.id } + profile
        val savedProfile = profiles.first { it.id == profile.id }
        writeVehicleProfiles(prefs, profiles)
        GitHubSoundEffects.play(context, "vehicle_saved", soundEffects)
        if (profile.lastOdometer != selectedVehicle.lastOdometer) GitHubSoundEffects.play(context, "odometer_updated", soundEffects)
        selectVehicle(savedProfile, navigateToTripTab = selectedTab !in 7..15)
    }
    fun deleteVehicleProfile(profile: VehicleProfile) {
        if (profiles.size <= 1) return
        profiles = profiles.filterNot { it.id == profile.id }
        writeVehicleProfiles(prefs, profiles)
        if (selectedVehicleId == profile.id) {
            val replacement = profiles.first()
            selectVehicle(replacement, navigateToTripTab = selectedTab !in 7..15)
        }
    }

    LaunchedEffect(Unit) {
        if (prefs.getString(KEY_VEHICLES, null) == null) writeVehicleProfiles(prefs, profiles)
        prefs.edit().putString(KEY_SELECTED_VEHICLE, selectedVehicleId).apply()
        scheduleUpdateNotificationChecks(context)
        val announcementRequest = androidx.work.PeriodicWorkRequestBuilder<CommunityAnnouncementWorker>(15, java.util.concurrent.TimeUnit.MINUTES)
            .setConstraints(androidx.work.Constraints.Builder().setRequiredNetworkType(androidx.work.NetworkType.CONNECTED).build())
            .build()
        androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork("vlotrit_community_announcement_poll", androidx.work.ExistingPeriodicWorkPolicy.UPDATE, announcementRequest)
        val announcementCheck = androidx.work.OneTimeWorkRequestBuilder<CommunityAnnouncementWorker>()
            .setConstraints(androidx.work.Constraints.Builder().setRequiredNetworkType(androidx.work.NetworkType.CONNECTED).build()).build()
        androidx.work.WorkManager.getInstance(context).enqueueUniqueWork("vlotrit_community_announcement_check_now", androidx.work.ExistingWorkPolicy.REPLACE, announcementCheck)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (pendingBusinessStart) {
            pendingBusinessStart = false
            if (ok) {
                startBusinessWorkday(context, prefs, selectedVehicle, businessLabel, businessStartOdo.replace(',', '.').toFloatOrNull())
                workdayActive = true
                businessTripActive = false
                info = "Werkdag gestart. Ritdetectie loopt zolang de VLOTRIT-melding zichtbaar is."
            } else info = "Zakelijk registreren heeft locatietoegang nodig."
        } else {
            val isElectric = selectedTab == 1
            val trackingRequested = pendingTripTracking
            val actualTracking = trackingRequested && ok
            startTrip(context, prefs, startOdo, if (isElectric) electricConsumption else consumption,
                if (isElectric) electricPrice else price, tripName, isElectric, selectedVehicle, trackingEnabled = actualTracking, notificationEnabled = tripNotificationChoice)
            running = true
            if (!trackingRequested) info = "Rit gestart zonder GPS. Je kunt de afstand zelf invullen."
            else if (!ok) info = "Geen locatietoegang: vul de gereden afstand handmatig in."
            else if (tripNotificationChoice && Build.VERSION.SDK_INT >= 33 && grants[Manifest.permission.POST_NOTIFICATIONS] == false && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) info = "Rit gestart. Sta VLOTRIT-meldingen toe in Android-instellingen om de ritmelding bovenin te zien."
            else if (grants[Manifest.permission.ACCESS_FINE_LOCATION] != true) info = "Voor een nauwkeurige route: kies bij Locatietoegang voor Precieze locatie."
            pendingTripTracking = true
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            running = prefs.getBoolean(KEY_RUNNING, false)
            workdayActive = prefs.getBoolean(KEY_WORKDAY_ACTIVE, false)
            businessTripActive = prefs.getBoolean(KEY_BUSINESS_TRIP_ACTIVE, false)
            businessLabel = prefs.getString(KEY_BUSINESS_LABEL, businessLabel).orEmpty()
            distance = prefs.getFloat(KEY_TRACKED_KM, 0f).formatInput()
            endOdo = prefs.getFloat(KEY_END_ODO, 0f)
            route = prefs.getString(KEY_ROUTE, "").orEmpty()
            history = readHistory(prefs)
            gpsError = prefs.getString(KEY_GPS_ERROR, "").orEmpty()
            val refreshedProfiles = readVehicleProfiles(prefs)
            if (refreshedProfiles != profiles) profiles = refreshedProfiles
            val preferenceVehicleId = prefs.getString(KEY_SELECTED_VEHICLE, selectedVehicleId).orEmpty()
            val preferenceVehicle = refreshedProfiles.firstOrNull { it.id == preferenceVehicleId }
            if (preferenceVehicle != null && preferenceVehicleId != selectedVehicleId) {
                selectedVehicleId = preferenceVehicleId
                consumption = preferenceVehicle.consumption.formatInput(); price = preferenceVehicle.price.formatPrice()
                electricConsumption = preferenceVehicle.consumption.formatInput(); electricPrice = preferenceVehicle.price.formatPrice()
                startOdo = prefs.getFloat("last_odo_${preferenceVehicle.id}", preferenceVehicle.lastOdometer).formatInput()
                selectedTab = if (preferenceVehicle.electric) 1 else 0
            }
            delay(1000)
        }
    }
    LaunchedEffect(Unit) {
        try {
            val updatedAt = prefs.getLong(KEY_PRICE_UPDATED_AT, 0L)
            if (System.currentTimeMillis() - updatedAt < 24 * 60 * 60 * 1000L) {
                priceInfo = "ANWB · prijs opgehaald ${Date(updatedAt).dateTime()}"
                return@LaunchedEffect
            }
            val result = withContext(Dispatchers.IO) { fetchE10Price() }
            val fetchedAt = System.currentTimeMillis()
            if (!prefs.getBoolean(KEY_RUNNING, false)) {
                prefs.edit().putLong(KEY_PRICE_UPDATED_AT, fetchedAt).apply()
                if (selectedVehicle.fuelType == "E10") {
                    price = result.first.formatPrice()
                    prefs.edit().putFloat(KEY_PRICE, result.first).apply()
                    updateSelectedVehicle(selectedVehicle.copy(price = result.first))
                }
                priceInfo = "ANWB · prijs opgehaald ${Date(fetchedAt).dateTime()}"
            } else {
                priceInfo = "Rit gebruikt de ANWB-prijs die bij de start was opgeslagen."
            }
        } catch (_: Exception) { priceInfo = "Prijs ophalen lukte niet · je kunt hem aanpassen" }
    }

    fun beginSelectedTrip(trackGps: Boolean) {
        val electricTab = selectedTab == 1
        val consumptionValue = if (electricTab) electricConsumption else consumption
        val priceValue = if (electricTab) electricPrice else price
        if (trackGps && tripNotificationChoice) {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val notificationAllowed = !tripNotificationChoice || Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if ((fine || coarse) && notificationAllowed) {
                startTrip(context, prefs, startOdo, consumptionValue, priceValue, tripName, electricTab, selectedVehicle, trackingEnabled = true, notificationEnabled = tripNotificationChoice)
                running = true
            } else {
                val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                pendingTripTracking = true
                if (tripNotificationChoice && Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                permissionLauncher.launch(permissions.toTypedArray())
            }
        } else {
            val notificationAllowed = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (tripNotificationChoice && !notificationAllowed) {
                pendingTripTracking = false
                permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            } else {
                startTrip(context, prefs, startOdo, consumptionValue, priceValue, tripName, electricTab, selectedVehicle, trackingEnabled = false, notificationEnabled = tripNotificationChoice)
                running = true
                info = "Rit gestart zonder GPS${if (tripNotificationChoice) ". Je kunt de afstand zelf invullen." else " of melding. Je kunt de afstand zelf invullen."}"
            }
        }
    }

    val onTripAction: () -> Unit = {
        val electricTab = selectedTab == 1
        if (!running) {
            GitHubSoundEffects.play(context, "button_click", soundEffects)
            tripNotificationChoice = prefs.getBoolean("setting_tracking_notification", true)
            showTripStartDialog = true
        } else {
            val km = (distance.toFloatOrNull() ?: 0f).coerceAtLeast(0f)
            val start = prefs.getFloat(KEY_START_ODO, startOdo.toFloatOrNull() ?: prefs.getFloat(KEY_LAST_ODO, 0f))
            val activeVehicleId = prefs.getString(KEY_ACTIVE_VEHICLE_ID, selectedVehicle.id).orEmpty().ifBlank { selectedVehicle.id }
            val tripIsElectric = prefs.getBoolean(KEY_TRIP_ELECTRIC, false)
            val tripFuelType = fuelTypeLabel(prefs.getString(KEY_ACTIVE_FUEL_TYPE, if (tripIsElectric) "EV" else "E10").orEmpty())
            val tripConsumption = prefs.getFloat(KEY_ACTIVE_CONSUMPTION, prefs.getFloat(if (tripIsElectric) KEY_ELECTRIC_CONSUMPTION else KEY_CONSUMPTION, if (tripIsElectric) 18f else 11f))
            val tripPrice = prefs.getFloat(KEY_ACTIVE_PRICE, prefs.getFloat(if (tripIsElectric) KEY_ELECTRIC_PRICE else KEY_PRICE, if (tripIsElectric) 0.30f else 2.092f))
            endOdo = start + km
            val stoppedAt = System.currentTimeMillis()
            if (prefs.getBoolean("bluetooth_auto_trip", false)) {
                val activeBluetoothAddress = prefs.getString("bluetooth_auto_trip_address", "").orEmpty()
                if (activeBluetoothAddress.isNotBlank()) prefs.edit().putString("bluetooth_manual_suppressed_address", activeBluetoothAddress).apply()
            }
            val savedRoute = prefs.getString(KEY_ROUTE, "").orEmpty()
            val endpoints = routeEndpoints(savedRoute)
            val record = TripRecord(stoppedAt, tripName, start, endOdo, km, tripConsumption,
                tripPrice, if (tripFuelType == "E10") prefs.getLong(KEY_PRICE_UPDATED_AT, 0L) else 0L, prefs.getLong(KEY_STARTED_AT, stoppedAt), stoppedAt,
                savedRoute, tripIsElectric, endpoints.first?.let(::coordinateLabel).orEmpty(), endpoints.second?.let(::coordinateLabel).orEmpty(),
                prefs.getBoolean(KEY_ACTIVE_DEPRECIATION, prefs.getBoolean(if (tripIsElectric) KEY_ELECTRIC_DEPRECIATION else KEY_FUEL_DEPRECIATION, false)),
                prefs.getFloat(KEY_ACTIVE_DEPRECIATION_RATE, prefs.getFloat(KEY_DEPRECIATION_RATE, 0.15f)),
                prefs.getString(KEY_ACTIVE_VEHICLE_ID, "").orEmpty(), prefs.getString(KEY_ACTIVE_VEHICLE_NAME, "").orEmpty(), tripFuelType,
                category = "Privé", vehiclePlate = prefs.getString(KEY_ACTIVE_VEHICLE_PLATE, "").orEmpty())
            history = listOf(record) + readHistory(prefs)
            writeHistory(prefs, history)
            if (endpoints.first != null || endpoints.second != null) coroutineScope.launch {
                val startAddress = endpoints.first?.let { withContext(Dispatchers.IO) { reverseGeocode(context, it) } }.orEmpty()
                val endAddress = endpoints.second?.let { withContext(Dispatchers.IO) { reverseGeocode(context, it) } }.orEmpty()
                val enriched = history.map { trip -> if (trip.id == stoppedAt) trip.copy(
                    startLocation = startAddress.ifBlank { trip.startLocation }, endLocation = endAddress.ifBlank { trip.endLocation }) else trip }
                history = enriched; writeHistory(prefs, enriched)
            }
            prefs.edit().putBoolean("bluetooth_auto_trip", false).putBoolean(KEY_RUNNING, false).putBoolean(KEY_TRACKING_ENABLED, false).putFloat(KEY_TRACKED_KM, km).putFloat(KEY_END_ODO, endOdo)
                .putFloat(KEY_LAST_ODO, endOdo).putFloat(if (tripIsElectric) KEY_ELECTRIC_CONSUMPTION else KEY_CONSUMPTION, tripConsumption)
                .putFloat(if (tripIsElectric) KEY_ELECTRIC_PRICE else KEY_PRICE, tripPrice).putString(KEY_NAME, tripName)
                .putLong(KEY_STOPPED_AT, stoppedAt).apply()
            persistVehicleOdometer(prefs, activeVehicleId, endOdo)
            profiles = readVehicleProfiles(prefs)
            context.stopService(Intent(context, RouteTrackingService::class.java))
            cancelLongTripReminder(context, prefs)
            context.getSystemService(NotificationManager::class.java).cancel(TRACKING_NOTIFICATION_ID)
            running = false
            GitHubSoundEffects.play(context, "trip_stop", soundEffects)
            GitHubSoundEffects.play(context, "destination_reached", soundEffects)
            if (arrivalFanfare) GitHubSoundEffects.play(context, "fanfare")
            startOdo = endOdo.formatInput(); info = "Eindstand ${endOdo.formatNl()} km opgeslagen als je volgende beginstand."
            val localStop = java.util.Calendar.getInstance().apply { timeInMillis = stoppedAt }
            if ((localStop.get(java.util.Calendar.HOUR_OF_DAY) == 23 && localStop.get(java.util.Calendar.MINUTE) >= 30) || localStop.get(java.util.Calendar.HOUR_OF_DAY) in 0..4) showGoodNightDialog = true
        }
    }

    SideEffect {
        vlotritLanguage = appLanguage
        val accent = when (themeMode) {
            "forest" -> Color(0xFF00A86B); "sunset" -> Color(0xFFFF5722); "lavender" -> Color(0xFF8E24AA)
            "sand" -> Color(0xFFFFA000); "mint" -> Color(0xFF00BFA5); "rose" -> Color(0xFFE91E63)
            "slate" -> Color(0xFF90A4AE); "midnight" -> Color(0xFF2979FF); "ocean" -> Color(0xFF0277BD)
            "coral" -> Color(0xFFFF5252); "violet" -> Color(0xFF6200EA); "emerald" -> Color(0xFF00C853)
            "amber" -> Color(0xFFFFAB00); "berry" -> Color(0xFFD500F9); "cyan" -> Color(0xFF00B8D4)
            "neon" -> Color(0xFFB2FF59)
            else -> if (darkMode) Color(0xFF75BEFF) else Color(0xFF176DB3)
        }
        Forest = accent
        Ink = if (darkMode) Color(0xFFE7EDF6) else Color(0xFF14283F)
        Muted = if (darkMode) Color(0xFFA8B5C5) else Color(0xFF68798D)
        Paper = when (themeMode) { "sunset" -> Color(0xFFFFE8DC); "lavender" -> Color(0xFFF0DFFF); "sand" -> Color(0xFFFFF0C2); "mint" -> Color(0xFFD2FFF5); "rose" -> Color(0xFFFFD9E5); "forest" -> Color(0xFFD9F7E7); "coral" -> Color(0xFFFFDEDB); "violet" -> Color(0xFFE8D9FF); "emerald" -> Color(0xFFC8F7D7); "amber" -> Color(0xFFFFEDB3); "berry" -> Color(0xFFFFD7F5); "cyan" -> Color(0xFFC9F7FF); "slate" -> Color(0xFF141C27); "midnight" -> Color(0xFF071426); "neon" -> Color(0xFF10170A); else -> if (darkMode) Color(0xFF0E1722) else Color(0xFFF3F7FC) }
        BlueTint = if (darkMode) Color(0xFF1B3045) else accent.copy(alpha = .11f)
        CardSurface = if (darkMode) Color(0xFF172536) else Color.White
    }
    MaterialTheme(colorScheme = if (darkMode) darkColorScheme(primary = Forest, secondary = Color(0xFF55B6D9), background = Paper, surface = CardSurface, onSurface = Ink)
        else lightColorScheme(primary = Forest, secondary = Color(0xFF39A9D6), background = Paper, surface = CardSurface, onSurface = Ink)) {
      ModalNavigationDrawer(drawerState = drawerState, drawerContent = {
          ModalDrawerSheet {
              Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                  Text("VLOTRIT", modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                  HorizontalDivider()
                  listOf(0 to "Brandstof", 1 to "EV", 2 to "Ritten", 3 to "Planner", 4 to "Zakelijk", 5 to "Inzicht", 13 to "Tankbeurten", 6 to "Laadbeurten", 7 to "Stations", 8 to "Onderhoud", 9 to "Voertuigen", 10 to "Instellingen", 11 to "Hulp", 12 to "Contact", 14 to "Kentekencheck", 16 to "Medailles", 15 to "Info").forEachIndexed { position, (index, label) ->
                      when (index) {
                          0 -> Text("TRIPS & PLANNING", Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                          13 -> Text("VEHICLE & COSTS", Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                          10 -> Text("APP", Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                          15 -> { HorizontalDivider(Modifier.padding(vertical = 8.dp)); Text("ABOUT VLOTRIT", Modifier.padding(start = 20.dp, top = 4.dp, bottom = 4.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                      }
                      NavigationDrawerItem(label = { Text(label) }, selected = selectedTab == index, onClick = {
                          GitHubSoundEffects.play(context, "button_click", soundEffects)
                          when (index) {
                              0 -> if (running || workdayActive) { if (!prefs.getBoolean(KEY_TRIP_ELECTRIC, false)) selectedTab = 0 } else profiles.firstOrNull { !it.electric }?.let { selectVehicle(it) }
                              1 -> if (running || workdayActive) { if (prefs.getBoolean(KEY_TRIP_ELECTRIC, false)) selectedTab = 1 } else profiles.firstOrNull { it.electric }?.let { selectVehicle(it) }
                              else -> selectedTab = index
                          }
                          coroutineScope.launch { drawerState.close() }
                      }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                  }
              }
          }
      }) {
        Column(Modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(Modifier.fillMaxWidth().height(56.dp)) {
                Canvas(Modifier.align(Alignment.CenterStart).size(38.dp).clickable { coroutineScope.launch { drawerState.open() } }) {
                    val stroke = 2.dp.toPx(); val left = size.width * .18f; val right = size.width * .82f
                    listOf(.28f, .5f, .72f).forEach { y -> drawLine(Forest, androidx.compose.ui.geometry.Offset(left, size.height * y), androidx.compose.ui.geometry.Offset(right, size.height * y), strokeWidth = stroke, cap = StrokeCap.Round) }
                }
                Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Image(painter = painterResource(R.drawable.vlotrit_logo), contentDescription = "VLOTRIT-logo", modifier = Modifier.size(39.dp), contentScale = ContentScale.Crop)
                        if (showLogoConfetti) {
                            Text("€", Modifier.align(Alignment.TopStart).offset((-5).dp, (-7).dp), color = Forest, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("⛽", Modifier.align(Alignment.TopEnd).offset(4.dp, (-8).dp), fontSize = 13.sp)
                            Text("€", Modifier.align(Alignment.BottomEnd).offset(3.dp, 5.dp), color = Forest, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("⛽", Modifier.align(Alignment.BottomStart).offset((-5).dp, 4.dp), fontSize = 12.sp)
                        }
                    }
                    Text("VLOTRIT", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Ink, letterSpacing = 1.1.sp)
                }
                val isActive = workdayActive || running
                Surface(Modifier.align(Alignment.CenterEnd), color = if (isActive) BlueTint else Color.White, shape = RoundedCornerShape(50), shadowElevation = 1.dp) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Canvas(Modifier.size(7.dp)) { drawCircle(if (isActive) Forest else Color(0xFF9AA9B7)) }
                        Text(if (workdayActive) "Werkdag" else if (running) "Rit loopt" else "Startklaar", color = if (isActive) Forest else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (selectedTab !in 7..16) VehicleProfilesCard(profiles, selectedVehicle.id, enabled = !running && !workdayActive,
                onSelect = { selectVehicle(it) }, onPlateEasterEgg = { logoConfettiBurst++ }, onHornEasterEgg = { GitHubSoundEffects.play(context, "horn", soundEffects) })
            HeroBanner(selectedTab, running, gpsError, workdayActive, onTripAction)
            if (selectedTab in 0..1 && !running && !workdayActive) Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Snel naar", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    listOf(listOf(2 to "Ritten", 3 to "Planner", 4 to "Zakelijk", 5 to "Inzicht"), listOf(6 to "Laadbeurten", 13 to "Tankbeurten", 8 to "Onderhoud", 9 to "Voertuigen")).forEach { group ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) { group.forEach { (tab, label) -> OutlinedButton(onClick = { GitHubSoundEffects.play(context, "button_click", soundEffects); selectedTab = tab }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 5.dp)) { Text(label, fontSize = 10.sp, maxLines = 1) } }
                        }
                    }
                }
            }
            if (selectedTab == 0 && openingGreeting.isNotBlank()) {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BlueTint)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (openingGreeting.startsWith("Nog laat")) "🦉" else "☕", fontSize = 22.sp)
                        Text(openingGreeting, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (showTripStartDialog) AlertDialog(
                onDismissRequest = { showTripStartDialog = false },
                title = { Text("Rit starten") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (tripNotificationChoice) "VLOTRIT verzamelt locatiegegevens voor je GPS-route en afstand en om ritten tijdens een door jou gestarte werkdag automatisch te herkennen, ook wanneer de app gesloten of niet in gebruik is. Locatie wordt gebruikt zolang de rit of werkdag actief is. Je kunt tracking stoppen door de rit of werkdag te stoppen. Zonder GPS kun je de afstand zelf invullen."
                            else "De melding staat uit. Om geen melding te tonen wordt GPS-tracking voor deze rit ook uitgezet; vul de afstand na afloop zelf in.")
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("Melding tijdens deze rit", color = Ink, fontWeight = FontWeight.SemiBold)
                                Text("Toont ritnaam, voertuig en gereden kilometers. Nodig voor GPS-tracking op de achtergrond.", color = Muted, fontSize = 12.sp)
                            }
                            Switch(checked = tripNotificationChoice, onCheckedChange = { tripNotificationChoice = it })
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showTripStartDialog = false; beginSelectedTrip(trackGps = tripNotificationChoice) }) { Text(if (tripNotificationChoice) "Start met GPS" else "Start zonder melding") } },
                dismissButton = { TextButton(onClick = {
                    if (tripNotificationChoice) { showTripStartDialog = false; beginSelectedTrip(trackGps = false) }
                    else showTripStartDialog = false
                }) { Text(if (tripNotificationChoice) "Start zonder GPS" else "Annuleren") } }
            )
            if (showWorkdayLocationDisclosure) AlertDialog(
                onDismissRequest = { showWorkdayLocationDisclosure = false },
                title = { Text("Locatie tijdens je werkdag") },
                text = { Text("VLOTRIT verzamelt locatiegegevens om je zakelijke ritten automatisch te herkennen en de gereden route en afstand vast te leggen, ook wanneer de app gesloten of niet in gebruik is. Dit gebeurt alleen zolang je zelf de werkdag hebt gestart. Stop de werkdag om locatietracking te beëindigen.") },
                confirmButton = { TextButton(onClick = {
                    showWorkdayLocationDisclosure = false
                    if (running) {
                        info = "Stop eerst je handmatige rit voordat je de zakelijke werkdag start."
                    } else {
                        val locationPermissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        if (Build.VERSION.SDK_INT >= 33) locationPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
                        val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasLocation) {
                            startBusinessWorkday(context, prefs, selectedVehicle, businessLabel, businessStartOdo.replace(',', '.').toFloatOrNull())
                            workdayActive = true
                            businessTripActive = false
                            info = "Werkdag gestart. Ritdetectie loopt zolang de VLOTRIT-melding zichtbaar is."
                        } else {
                            pendingBusinessStart = true
                            permissionLauncher.launch(locationPermissions.toTypedArray())
                        }
                    }
                }) { Text("Doorgaan") } },
                dismissButton = { TextButton(onClick = { showWorkdayLocationDisclosure = false }) { Text("Annuleren") } }
            )
            if (showFreeFuelDialog) AlertDialog(
                onDismissRequest = { showFreeFuelDialog = false },
                title = { Text("Gratis tankbeurt!") },
                text = { Text("Gefeliciteerd, je hebt een pomphouder gevonden die nog in 1995 leeft!") },
                confirmButton = { TextButton(onClick = { showFreeFuelDialog = false }) { Text("Haha") } }
            )
            if (showGoodNightDialog) AlertDialog(
                onDismissRequest = { showGoodNightDialog = false },
                title = { Text("Welterusten") },
                text = { Text("Rit veilig opgeslagen. Welterusten voor straks!") },
                confirmButton = { TextButton(onClick = { showGoodNightDialog = false }) { Text("Dank je") } }
            )
            if (showUpsideDownDialog) AlertDialog(
                onDismissRequest = { showUpsideDownDialog = false },
                title = { Text("VLOTRIT") },
                text = { Text("Alles goed daar? De auto staat hopelijk nog wel op vier wielen.") },
                confirmButton = { TextButton(onClick = { showUpsideDownDialog = false }) { Text("Ja hoor") } }
            )
            selectedShakeTrip?.let { picked -> AlertDialog(
                onDismissRequest = { selectedShakeTrip = null },
                title = { Text("Deze rit kiest vandaag voor jou.") },
                text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(picked.name.ifBlank { picked.vehicleName.ifBlank { "Je rit" } })
                    Text("${picked.distanceKm.formatNl()} km · ${picked.cost.euro()}", color = Muted)
                    if (picked.route.isNotBlank()) RouteMap(picked.route, Modifier.fillMaxWidth().height(150.dp))
                } },
                confirmButton = { TextButton(onClick = { selectedHistoryId = picked.id; selectedTab = 2; selectedShakeTrip = null }) { Text("Bekijk rit") } },
                dismissButton = { TextButton(onClick = { selectedShakeTrip = null }) { Text("Sluiten") } }
            ) }
            if (noShakeTrips) AlertDialog(
                onDismissRequest = { noShakeTrips = false }, title = { Text("Deze rit kiest vandaag voor jou.") },
                text = { Text("Sla eerst een rit op, dan kan VLOTRIT er willekeurig een uitlichten.") },
                confirmButton = { TextButton(onClick = { noShakeTrips = false }) { Text("Begrepen") } }
            )
            if (selectedTab == 2) {
                TripHistory(context, prefs, history, selectedHistoryId, selectedVehicle, profiles,
                    onSelect = { selectedHistoryId = it }, onTripsChanged = { history = it },
                    onApplyAverage = { average ->
                        val updated = selectedVehicle.copy(consumption = average)
                        updateSelectedVehicle(updated)
                        if (updated.electric) electricConsumption = average.formatInput() else consumption = average.formatInput()
                        prefs.edit().putFloat(if (updated.electric) KEY_ELECTRIC_CONSUMPTION else KEY_CONSUMPTION, average).apply()
                        info = "Gemiddeld verbruik bijgewerkt naar ${average.formatNl()} ${if (updated.electric) "kWh/100 km" else "L/100 km"}."
                    })
            } else if (selectedTab == 3) {
                RoutePlanner(context, prefs, selectedVehicle)
            } else if (selectedTab == 4) {
                BusinessWorkdayCard(workdayActive, businessTripActive, prefs.getInt(KEY_BUSINESS_TRIP_COUNT, 0),
                    prefs.getFloat(KEY_TRACKED_KM, 0f), selectedVehicle, businessLabel, businessStartOdo, info,
                    onLabelChange = { businessLabel = it; prefs.edit().putString(KEY_BUSINESS_LABEL, it).apply() },
                    onStartOdometerChange = { businessStartOdo = it },
                    onPriceChange = { value -> value.replace(',', '.').toFloatOrNull()?.takeIf { it >= 0f }?.let { updateSelectedVehicle(selectedVehicle.copy(price = it)); price = it.formatPrice(); prefs.edit().putFloat(if (selectedVehicle.electric) KEY_ELECTRIC_PRICE else KEY_PRICE, it).apply() } },
                    onStart = { showWorkdayLocationDisclosure = true },
                    onStop = {
                        stopBusinessWorkday(context, prefs)
                        GitHubSoundEffects.play(context, "workday_saved", soundEffects)
                        workdayActive = false
                        businessTripActive = false
                        running = false
                        history = readHistory(prefs)
                        info = "Werkdag afgerond. ${prefs.getInt(KEY_BUSINESS_TRIP_COUNT, 0)} zakelijke ritten staan in Ritten."
                    })
            } else if (selectedTab == 5) {
                InsightsTab(context, history, profiles)
            } else if (selectedTab == 6) {
                ChargeSessionsTab(prefs, selectedVehicle)
            } else if (selectedTab == 7) {
                StationsTab(context, prefs)
            } else if (selectedTab == 8) {
                MaintenanceTab(prefs, prefs.getFloat("last_odo_${selectedVehicle.id}", selectedVehicle.lastOdometer), profiles, selectedVehicle.id,
                    onVehicleSelect = { profile ->
                        selectedVehicleId = profile.id
                        startOdo = profile.lastOdometer.formatInput(); businessStartOdo = profile.lastOdometer.formatInput()
                        prefs.edit().putString(KEY_SELECTED_VEHICLE, profile.id).apply()
                        if (profile.electric) { electricConsumption = profile.consumption.formatInput(); electricPrice = profile.price.formatPrice() }
                        else { consumption = profile.consumption.formatInput(); price = profile.price.formatPrice() }
                    },
                    onProfileUpdated = { profile ->
                        profiles = profiles.map { if (it.id == profile.id) profile else it }
                        writeVehicleProfiles(prefs, profiles)
                        if (selectedVehicleId == profile.id) {
                            if (profile.electric) {
                                electricConsumption = profile.consumption.formatInput(); electricPrice = profile.price.formatPrice()
                                prefs.edit().putFloat(KEY_ELECTRIC_CONSUMPTION, profile.consumption).putFloat(KEY_ELECTRIC_PRICE, profile.price).apply()
                            } else {
                                consumption = profile.consumption.formatInput(); price = profile.price.formatPrice()
                                prefs.edit().putFloat(KEY_CONSUMPTION, profile.consumption).putFloat(KEY_PRICE, profile.price).apply()
                            }
                        }
                    })
            } else if (selectedTab == 9) {
                VehicleManagerTab(profiles, selectedVehicle.id, enabled = !running && !workdayActive,
                    onSelect = { selectVehicle(it, navigateToTripTab = false) },
                    onSave = ::saveVehicleProfile,
                    onDelete = ::deleteVehicleProfile)
            } else if (selectedTab == 10) {
                SettingsTab(themeMode, soundEffects, shakeToSelect, timeGreetings, trackingNotification, consumptionFormat, appLanguage, arrivalFanfare, communityAnnouncements, profiles, selectedVehicle.id,
                    onThemeChange = { themeMode = it; prefs.edit().putString("setting_theme", it).apply() },
                    onLanguageChange = { appLanguage = it; vlotritLanguage = it; prefs.edit().putString("setting_language", it).apply() },
                    onFanfareChange = { arrivalFanfare = it; prefs.edit().putBoolean("setting_arrival_fanfare", it).apply() },
                    onCommunityAnnouncementsChange = { communityAnnouncements = it; prefs.edit().putBoolean("setting_community_announcements", it).apply() },
                    onConsumptionFormatChange = { format ->
                        consumptionFormat = format; prefs.edit().putString(KEY_CONSUMPTION_FORMAT, format).apply()
                    },
                    onSoundChange = { soundEffects = it; prefs.edit().putBoolean("setting_sound_effects", it).apply() },
                    onShakeChange = { shakeToSelect = it; prefs.edit().putBoolean("setting_shake_trip", it).apply() },
                    onGreetingsChange = { timeGreetings = it; prefs.edit().putBoolean("setting_time_greetings", it).apply() },
                    onTrackingNotificationChange = {
                        trackingNotification = it
                        prefs.edit().putBoolean("setting_tracking_notification", it).apply()
                    })
            } else if (selectedTab == 11) {
                HelpTab()
            } else if (selectedTab == 12) {
                ContactTab(context)
            } else if (selectedTab == 13) {
                FuelSessionsTab(context, prefs, selectedVehicle)
            } else if (selectedTab == 14) {
                RdwLookupTab()
            } else if (selectedTab == 15) {
                AppInfoTab(context)
            } else if (selectedTab == 16) {
                MedalsTab(history, prefs)
            } else {
            val electricTab = selectedTab == 1
            val activeElectric = prefs.getBoolean(KEY_TRIP_ELECTRIC, false)
            val displayedConsumption = consumptionToInput((if (electricTab) electricConsumption else consumption).replace(',', '.').toFloatOrNull() ?: selectedVehicle.consumption, electricTab, consumptionFormat)
            val displayedPrice = if (electricTab) electricPrice else price
            if (workdayActive) {
                Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Zakelijke werkdag actief", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                        Text(if (businessTripActive) "VLOTRIT registreert nu automatisch een zakelijke rit." else "VLOTRIT wacht tot je gaat rijden en bewaart daarna automatisch elke rit.", color = Muted, fontSize = 13.sp)
                        Button(onClick = { selectedTab = 4 }) { Text("Bekijk werkdag") }
                    }
                }
            } else if (running && activeElectric != electricTab) {
                Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (activeElectric) "Je EV-rit loopt" else "Je brandstofrit loopt", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                        Text("Stop deze rit op het tabblad ${if (activeElectric) "EV" else "Brandstof"}.", color = Muted, fontSize = 13.sp)
                        Button(onClick = { selectedTab = if (activeElectric) 1 else 0 }) { Text("Ga naar actieve rit") }
                    }
                }
            } else {
            Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Text(if (electricTab) "EV-rit" else "Brandstofrit", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField("Beginstand", startOdo, { startOdo = it }, "km", Modifier.weight(1f), enabled = !running)
                        NumericField("Eindstand", if (running) "—" else if (endOdo > 0f) endOdo.formatInput() else "—", {}, "km", Modifier.weight(1f), enabled = false)
                    }
                    NumericField("Gereden afstand · GPS of handmatig", distance, {
                        distance = it
                        if (running) {
                            prefs.edit().putFloat(KEY_TRACKED_KM, it.toFloatOrNull() ?: 0f).apply()
                            if (!prefs.getBoolean(KEY_TRACKING_ENABLED, false)) publishActiveTripNotification(context, prefs)
                        }
                    }, "km", Modifier.fillMaxWidth(), enabled = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField(if (electricTab) "Gemiddeld stroomverbruik" else "Gemiddeld verbruik", displayedConsumption,
                            { value ->
                                consumptionFromInput(value, electricTab, consumptionFormat)?.takeIf { it > 0f }?.let { number ->
                                    if (electricTab) electricConsumption = number.formatInput() else consumption = number.formatInput()
                                    updateSelectedVehicle(selectedVehicle.copy(consumption = number))
                                    prefs.edit().putFloat(if (electricTab) KEY_ELECTRIC_CONSUMPTION else KEY_CONSUMPTION, number).apply()
                                }
                            },
                            consumptionUnit(electricTab, consumptionFormat), Modifier.weight(1f), enabled = !running)
                        NumericField(if (electricTab) "Stroomprijs" else "${fuelTypeLabel(selectedVehicle.fuelType)} prijs", displayedPrice,
                            { value ->
                                if (electricTab) electricPrice = value else price = value
                                value.replace(',', '.').toFloatOrNull()?.takeIf { it >= 0f }?.let { number ->
                                    updateSelectedVehicle(selectedVehicle.copy(price = number))
                                    prefs.edit().putFloat(if (electricTab) KEY_ELECTRIC_PRICE else KEY_PRICE, number).apply()
                                    if (!electricTab && selectedVehicle.fuelType == "E10" && number == 0f) showFreeFuelDialog = true
                                }
                            },
                            if (electricTab) "€/kWh" else "€/L", Modifier.weight(1f), enabled = !running)
                    }
                    Text(if (electricTab) "Vul de prijs per kWh van je laadpas of laadpunt in." else if (selectedVehicle.fuelType == "E10") priceInfo else "Pas de ${fuelTypeLabel(selectedVehicle.fuelType)}-prijs aan op je huidige pompprijs.", color = Muted, fontSize = 11.sp)
                    val useDepreciation = selectedVehicle.depreciationEnabled
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = useDepreciation, onCheckedChange = { checked ->
                            if (electricTab) { electricDepreciation = checked; prefs.edit().putBoolean(KEY_ELECTRIC_DEPRECIATION, checked).apply() }
                            else { fuelDepreciation = checked; prefs.edit().putBoolean(KEY_FUEL_DEPRECIATION, checked).apply() }
                            updateSelectedVehicle(selectedVehicle.copy(depreciationEnabled = checked))
                        })
                        Text("Afschrijving meenemen in de bon", color = Ink, fontSize = 13.sp)
                    }
                    if (useDepreciation) NumericField("Afschrijving", depreciationRate, {
                        depreciationRate = it
                        it.replace(',', '.').toFloatOrNull()?.takeIf { n -> n >= 0f }?.let { value ->
                            prefs.edit().putFloat(KEY_DEPRECIATION_RATE, value).apply()
                            updateSelectedVehicle(selectedVehicle.copy(depreciationPerKm = value))
                        }
                    }, "€/km", Modifier.fillMaxWidth(), enabled = !running)
                    OutlinedTextField(value = tripName, onValueChange = { tripName = it }, enabled = !running, label = { Text("Naam / omschrijving (optioneel)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true)
                    if (running) Text("GPS meet ${distance.toFloatOrNull()?.formatNl() ?: "0"} km${if (gpsError.isNotBlank()) " · $gpsError" else ""}.", color = Muted, fontSize = 12.sp)
                    if (info.isNotBlank()) Text(info, color = Forest, fontSize = 12.sp)
                    if (!running && endOdo > 0f) TextButton(onClick = {
                        prefs.edit().putBoolean(KEY_RUNNING, false).putFloat(KEY_TRACKED_KM, 0f).putFloat(KEY_START_ODO, endOdo).putFloat(KEY_END_ODO, 0f).putString(KEY_ROUTE, "").putLong(KEY_STOPPED_AT, 0L).apply()
                        startOdo = endOdo.formatInput(); distance = "0"; route = ""; info = "Nieuwe rit klaar. Beginstand overgenomen."
                    }) { Text("Nieuwe rit", color = Forest) }
                }
            }
            if (!running && prefs.getLong(KEY_STOPPED_AT, 0L) > 0L) {
                val savedReceipt = history.firstOrNull { it.id == prefs.getLong(KEY_STOPPED_AT, 0L) }
                if (savedReceipt == null || savedReceipt.electric == electricTab) ReceiptCard(context, prefs, savedReceipt?.route ?: route, endOdo, distance.toFloatOrNull() ?: 0f,
                    savedReceipt?.consumption ?: consumption.toFloatOrNull() ?: 11f,
                    savedReceipt?.price ?: price.toFloatOrNull() ?: 2.092f,
                    savedReceipt?.priceUpdatedAt ?: prefs.getLong(KEY_PRICE_UPDATED_AT, 0L), savedReceipt?.name ?: tripName, electricTab,
                    savedReceipt?.startLocation.orEmpty(), savedReceipt?.endLocation.orEmpty(), savedReceipt?.depreciationEnabled ?: false, savedReceipt?.depreciationPerKm ?: 0.15f,
                    savedReceipt?.vehicleId ?: selectedVehicle.id, savedReceipt?.vehicleName ?: selectedVehicle.name, savedReceipt?.fuelType ?: selectedVehicle.fuelType, savedReceipt?.actualEnergy)
            }
            Text("De laatste kilometerstand wordt op dit toestel bewaard. GPS-afstand is een schatting op basis van locatiepunten.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 3.dp))
            }
            }
        }
      }
    }
}

@Composable
private fun HeroBanner(selectedTab: Int, running: Boolean, gpsError: String, workdayActive: Boolean, onTripAction: () -> Unit) {
    if (selectedTab in 0..1 && !workdayActive) {
        TripActionBanner(running, gpsError, onTripAction)
        return
    }
    val section = when (selectedTab) {
        1 -> "EV RIJDEN"
        2 -> "JOUW RITTEN"
        3 -> "ROUTE PLANNER"
        4 -> "ZAKELIJK RIJDEN"
        5 -> "RITSTATISTIEKEN"
        6 -> "EV LADEN"
        7 -> "TANKEN & LADEN"
        8 -> "ONDERHOUD & HERINNERINGEN"
        9 -> "JOUW VOERTUIGEN"
        10 -> "OVER VLOTRIT"
        else -> "BRANDSTOF & KILOMETERS"
    }
    val title = when (selectedTab) {
        1 -> "Grip op elke\nlaadrit."
        2 -> "Al je ritten.\nHelder bewaard."
        3 -> "Plan je route.\nKen de kosten."
        4 -> "Werkdag gestart.\nRitten geregeld."
        5 -> "Je kilometers.\nJe kosten."
        6 -> "Elke laadbeurt\noverzichtelijk."
        7 -> "Vind een plek\nin de buurt."
        8 -> "Onderhoud op\ntijd geregeld."
        9 -> "Al je auto's.\nOp één plek."
        10 -> "Alle ritinfo.\nOp één plek."
        else -> "Elke rit.\nHelder geregeld."
    }
    val subtitle = when (selectedTab) {
        1 -> "Bekijk je stroomverbruik en kosten per rit."
        2 -> "Zoek terug, bekijk bonnen en houd totalen bij."
        3 -> "Bereken afstand en kosten voor je vertrekt."
        4 -> "Je ritten worden automatisch bijgehouden."
        5 -> "Bekijk je ontwikkeling per week, maand of jaar."
        6 -> "Bewaar kWh, laadprijs en locatie per sessie."
        7 -> "Bekijk nabije tankstations en laadpunten op de kaart."
        8 -> "Bewaar APK-, onderhouds- en bandenwisseldata."
        9 -> "Beheer je voertuigprofielen en kentekens."
        10 -> "Bekijk appversie en informatie over de app."
        else -> "Afstand, verbruik en kosten overzichtelijk bij elkaar."
    }
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(Color(0xFF258DD1), Color(0xFF155B9B), Color(0xFF124577))), RoundedCornerShape(26.dp))
            .padding(horizontal = 22.dp, vertical = 21.dp)
    ) {
        Canvas(Modifier.align(Alignment.TopEnd).size(width = 128.dp, height = 110.dp)) {
            val routeLine = Path().apply {
                moveTo(size.width * 0.05f, size.height * 0.82f)
                cubicTo(size.width * 0.32f, size.height * 0.20f, size.width * 0.48f, size.height * 0.96f, size.width * 0.91f, size.height * 0.23f)
            }
            drawPath(routeLine, Color.White.copy(alpha = 0.32f), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Color.White.copy(alpha = 0.86f), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.05f, size.height * 0.82f))
            drawCircle(Color.White.copy(alpha = 0.86f), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.91f, size.height * 0.23f))
        }
        Column(Modifier.fillMaxWidth(0.83f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(section, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
            Text(title, color = Color.White, fontSize = 29.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun TripActionBanner(running: Boolean, gpsError: String, onTripAction: () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(Color(0xFF1688D2), Color(0xFF07569A), Color(0xFF123B70))), RoundedCornerShape(27.dp))
            .padding(horizontal = 22.dp, vertical = 22.dp)
    ) {
        Canvas(Modifier.align(Alignment.CenterEnd).size(width = 175.dp, height = 155.dp)) {
            val mesh = Path().apply {
                moveTo(size.width * .05f, size.height * .91f)
                cubicTo(size.width * .25f, size.height * .75f, size.width * .36f, size.height * .45f, size.width * .55f, size.height * .57f)
                cubicTo(size.width * .72f, size.height * .68f, size.width * .78f, size.height * .22f, size.width * .99f, size.height * .12f)
            }
            drawPath(mesh, Color.White.copy(alpha = .52f), style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
            for (row in 0..5) for (column in 0..7) {
                val x = size.width * (column / 7f)
                val y = size.height * (.48f + row * .085f)
                drawCircle(Color.White.copy(alpha = .12f), radius = 1.2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
            }
            drawCircle(Color.White, radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * .05f, size.height * .91f))
            drawCircle(Color.White, radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * .99f, size.height * .12f))
        }
        Column(Modifier.fillMaxWidth(.88f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(if (running) "RIT LOOPT" else "KLAAR VOOR EEN NIEUWE RIT?", color = Color.White.copy(alpha = .82f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(if (running) "Je route wordt\nbijgehouden." else "Ritregistratie\nstaat klaar.", color = Color.White, fontSize = 27.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                when {
                    running && gpsError.isNotBlank() -> gpsError
                    running -> "Live GPS en ritregistratie actief."
                    else -> "GPS start zodra je een rit begint."
                },
                color = Color.White.copy(alpha = .9f), fontSize = 13.sp, lineHeight = 18.sp
            )
            Button(
                onClick = onTripAction,
                modifier = Modifier.fillMaxWidth(.85f).height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CardSurface, contentColor = Color(0xFF148449)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(if (running) "Stop rit & maak bon" else "Start rit", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Surface(color = Color(0xFFE4F8EA), shape = RoundedCornerShape(50)) {
                        Text(if (running) "● LIVE" else "GPS", modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = Color(0xFF138447), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericField(label: String, value: String, onValue: (String) -> Unit, suffix: String, modifier: Modifier, enabled: Boolean) {
    OutlinedTextField(value = value, onValueChange = onValue, enabled = enabled, label = { Text(label, fontSize = 12.sp) }, trailingIcon = { Text(suffix, color = Muted, fontSize = 10.sp) }, modifier = modifier,
        shape = RoundedCornerShape(16.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}

@Composable
private fun VehicleManagerTab(
    profiles: List<VehicleProfile>, selectedId: String, enabled: Boolean,
    onSelect: (VehicleProfile) -> Unit, onSave: (VehicleProfile) -> Unit, onDelete: (VehicleProfile) -> Unit
) {
    val consumptionFormat = LocalContext.current.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_CONSUMPTION_FORMAT, "per100") ?: "per100"
    var editor by remember { mutableStateOf<VehicleProfile?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<VehicleProfile?>(null) }
    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Voertuigen beheren", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${profiles.size} voertuigprofiel${if (profiles.size == 1) "" else "len"}", color = Muted, fontSize = 12.sp)
                }
                Button(onClick = { creating = true; editor = null }, enabled = enabled) { Text("+ Toevoegen") }
            }
            Text("Kies een voertuig of bewerk de naam, het kenteken, brandstof, verbruik en afschrijving.", color = Muted, fontSize = 12.sp)
            profiles.forEach { profile ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (profile.id == selectedId) BlueTint else Paper)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(profile.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (profile.id == selectedId) Text("Actief", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Text("${profile.licensePlate.ifBlank { "Geen kenteken" }} · ${fuelTypeLabel(profile.fuelType)}", color = Muted, fontSize = 12.sp)
                        Text("Laatste kilometerstand: ${profile.lastOdometer.formatNl()} km", color = Muted, fontSize = 11.sp)
                        Text("${profile.consumption.formatNl()} ${if (profile.electric) "kWh/100 km" else "L/100 km"} · ${profile.depreciationPerKm.euro()}/km afschrijving", color = Muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            OutlinedButton(onClick = { onSelect(profile) }, enabled = enabled && profile.id != selectedId) { Text("Kiezen") }
                            OutlinedButton(onClick = { editor = profile; creating = false }, enabled = enabled) { Text("Bewerken") }
                            TextButton(onClick = { deleteTarget = profile }, enabled = enabled && profiles.size > 1) { Text("Verwijderen", color = Color(0xFF9C422D)) }
                        }
                    }
                }
            }
        }
    }
    if (creating || editor != null) VehicleProfileEditorDialog(editor, onDismiss = { creating = false; editor = null }, consumptionFormat = consumptionFormat, onSave = {
        onSave(it); creating = false; editor = null
    })
    deleteTarget?.let { target ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text("Voertuig verwijderen?") },
            text = { Text("${target.name} wordt verwijderd. Bestaande ritten blijven bewaard.") },
            confirmButton = { TextButton(onClick = { onDelete(target); deleteTarget = null }) { Text("Verwijderen", color = Color(0xFF9C422D)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Annuleren") } })
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun VehicleProfilesCard(
    profiles: List<VehicleProfile>, selectedId: String, enabled: Boolean, onSelect: (VehicleProfile) -> Unit,
    onPlateEasterEgg: () -> Unit, onHornEasterEgg: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var headlightFlash by remember { mutableStateOf(false) }
    var headlightTaps by remember { mutableIntStateOf(0) }
    var lastHeadlightTap by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    val systemViewConfiguration = LocalViewConfiguration.current
    val plateLongPressConfiguration = remember(systemViewConfiguration) {
        object : ViewConfiguration by systemViewConfiguration {
            override val longPressTimeoutMillis: Long = 3000L
        }
    }
    val active = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()
    Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(2.dp)) {
        Box {
            Row(Modifier.fillMaxWidth().clickable(enabled = enabled) { menuOpen = true }.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.width(104.dp).height(60.dp)) {
                    VehicleSilhouette(Modifier.fillMaxSize(), headlightFlash)
                    Box(Modifier.fillMaxSize().pointerInput(headlightFlash) {
                        detectTapGestures { tap ->
                            val atHeadlight = tap.x > size.width * .70f && tap.y in (size.height * .34f)..(size.height * .82f)
                            if (atHeadlight) {
                                val now = System.currentTimeMillis()
                                headlightTaps = if (now - lastHeadlightTap < 1400L) headlightTaps + 1 else 1
                                lastHeadlightTap = now
                                if (headlightTaps >= 3) {
                                    headlightTaps = 0
                                    headlightFlash = true
                                    onHornEasterEgg()
                                    scope.launch { delay(450); headlightFlash = false }
                                }
                            }
                        }
                    })
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(active.name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 20.sp)
                    Text("${active.consumption.formatNl()} ${if (active.electric) "kWh/100 km" else "L/100 km"}", color = Muted, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompositionLocalProvider(LocalViewConfiguration provides plateLongPressConfiguration) {
                            Surface(color = BlueTint, shape = RoundedCornerShape(7.dp), modifier = Modifier.combinedClickable(
                                onClick = { menuOpen = true }, onLongClick = onPlateEasterEgg
                            )) {
                                Text(active.licensePlate.ifBlank { "Kenteken toevoegen" }, modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(color = if (active.electric) Color(0xFFE5F4FB) else Color(0xFFE2F7E8), shape = RoundedCornerShape(7.dp)) {
                            Text(fuelTypeLabel(active.fuelType), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = if (active.electric) Color(0xFF1674A7) else Color(0xFF168044), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Text("⌄", color = Muted, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                profiles.forEach { profile -> DropdownMenuItem(
                    text = { Column { Text(profile.name, fontWeight = FontWeight.SemiBold); Text("${profile.licensePlate.ifBlank { fuelTypeLabel(profile.fuelType) }} · ${profile.consumption.formatNl()} ${if (profile.electric) "kWh/100 km" else "L/100 km"}", color = Muted, fontSize = 11.sp) } },
                    onClick = { menuOpen = false; onSelect(profile) }, enabled = enabled
                ) }
            }
        }
    }
}

@Composable
private fun VehicleSilhouette(modifier: Modifier = Modifier, headlightFlash: Boolean = false) {
    Canvas(modifier) {
        val car = Path().apply {
            moveTo(size.width * .06f, size.height * .69f)
            cubicTo(size.width * .08f, size.height * .56f, size.width * .17f, size.height * .50f, size.width * .32f, size.height * .45f)
            lineTo(size.width * .42f, size.height * .22f)
            cubicTo(size.width * .45f, size.height * .16f, size.width * .52f, size.height * .15f, size.width * .60f, size.height * .18f)
            lineTo(size.width * .74f, size.height * .24f)
            cubicTo(size.width * .79f, size.height * .27f, size.width * .82f, size.height * .35f, size.width * .85f, size.height * .42f)
            lineTo(size.width * .95f, size.height * .51f)
            cubicTo(size.width * .99f, size.height * .56f, size.width, size.height * .65f, size.width * .97f, size.height * .74f)
            lineTo(size.width * .94f, size.height * .81f)
            lineTo(size.width * .08f, size.height * .81f)
            close()
        }
        drawPath(car, Ink)
        val windows = Path().apply {
            moveTo(size.width * .38f, size.height * .42f)
            lineTo(size.width * .46f, size.height * .25f)
            cubicTo(size.width * .49f, size.height * .21f, size.width * .55f, size.height * .22f, size.width * .60f, size.height * .24f)
            lineTo(size.width * .70f, size.height * .29f)
            lineTo(size.width * .76f, size.height * .43f)
            close()
        }
        drawPath(windows, BlueTint)
        drawCircle(if (headlightFlash) Color(0xFFFFF176) else Color(0xFFB8DFFF), size.height * if (headlightFlash) .12f else .08f, androidx.compose.ui.geometry.Offset(size.width * .94f, size.height * .60f))
        listOf(.28f, .76f).forEach { x ->
            drawCircle(Ink, size.height * .19f, androidx.compose.ui.geometry.Offset(size.width * x, size.height * .76f))
            drawCircle(Color(0xFFEAF0F7), size.height * .09f, androidx.compose.ui.geometry.Offset(size.width * x, size.height * .76f))
            drawCircle(Color(0xFF8494A5), size.height * .035f, androidx.compose.ui.geometry.Offset(size.width * x, size.height * .76f))
        }
    }
}

@Composable
private fun VehicleProfileEditorDialog(initial: VehicleProfile?, onDismiss: () -> Unit, consumptionFormat: String = "per100", onSave: (VehicleProfile) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var fuelType by remember(initial?.id) { mutableStateOf(fuelTypeLabel(initial?.fuelType ?: "E10")) }
    var consumption by remember(initial?.id, consumptionFormat) { mutableStateOf(consumptionToInput(initial?.consumption ?: 11f, initial?.electric ?: false, consumptionFormat)) }
    var price by remember(initial?.id) { mutableStateOf((initial?.price ?: 2.092f).formatPrice()) }
    var depreciation by remember(initial?.id) { mutableStateOf((initial?.depreciationPerKm ?: 0.15f).formatPrice()) }
    var licensePlate by remember(initial?.id) { mutableStateOf(initial?.licensePlate.orEmpty()) }
    var odometer by remember(initial?.id) { mutableStateOf((initial?.lastOdometer ?: 0f).formatInput()) }
    var rdwStatus by remember { mutableStateOf("") }
    var rdwLoading by remember { mutableStateOf(false) }
    var includeDepreciation by remember(initial?.id) { mutableStateOf(initial?.depreciationEnabled ?: false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Voertuig toevoegen" else "Voertuig bewerken") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Naam voertuig") }, singleLine = true)
                OutlinedTextField(licensePlate, { licensePlate = it.uppercase(Locale.ROOT) }, label = { Text("Kenteken (NL)") }, supportingText = { Text("Bij opslaan vult VLOTRIT bekende RDW-verbruiksgegevens automatisch in.") }, singleLine = true)
                Text("Brandstofsoort", color = Muted, fontSize = 12.sp)
                listOf("E10", "E5/98", "Diesel", "Diesel premium", "LPG", "CNG", "HVO100", "E85", "EV").chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { row.forEach { type -> FilterChip(selected = fuelType == type, onClick = { fuelType = type }, label = { Text(type, fontSize = 11.sp) }) } }
                }
                NumericField("Gemiddeld verbruik", consumption, { consumption = it }, consumptionUnit(fuelType == "EV", consumptionFormat), Modifier.fillMaxWidth(), true)
                if (!fuelType.equals("EV", true)) Text("Invoer als ${if (consumptionFormat == "ratio") "1 op … km/L" else "liter per 100 km"} (aanpassen via Instellingen).", color = Muted, fontSize = 11.sp)
                NumericField("Laatst bekende kilometerstand", odometer, { odometer = it }, "km", Modifier.fillMaxWidth(), true)
                if (initial != null) {
                    OutlinedButton(onClick = {
                        if (licensePlate.isBlank()) rdwStatus = "Vul eerst het kenteken in."
                        else {
                            rdwLoading = true; rdwStatus = "RDW-gegevens ophalen…"
                            scope.launch {
                                try {
                                    val data = withContext(Dispatchers.IO) { lookupRdwVehicle(licensePlate) }
                                    if (data.makeModel.isNotBlank()) name = data.makeModel
                                    fuelType = if (data.electric) "EV" else fuelType
                                    if (data.consumption != null) consumption = consumptionToInput(data.consumption, data.electric, consumptionFormat)
                                    rdwStatus = "Voertuiggegevens uit RDW overgenomen. Controleer verbruik en type."
                                } catch (e: Exception) { rdwStatus = e.message ?: "RDW-gegevens konden niet worden opgehaald." }
                                finally { rdwLoading = false }
                            }
                        }
                    }, enabled = !rdwLoading, modifier = Modifier.fillMaxWidth()) { Text(if (rdwLoading) "RDW ophalen…" else "Reset naar RDW-gegevens") }
                    if (rdwStatus.isNotBlank()) Text(rdwStatus, color = Muted, fontSize = 11.sp)
                }
                NumericField("Prijs", price, { price = it }, if (fuelType == "EV") "€/kWh" else "€/L", Modifier.fillMaxWidth(), true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(includeDepreciation, { includeDepreciation = it })
                    Text("Afschrijving rekenen", color = Ink, fontSize = 13.sp)
                }
                NumericField("Afschrijving per km", depreciation, { depreciation = it }, "€/km", Modifier.fillMaxWidth(), includeDepreciation)
            }
        },
        confirmButton = { TextButton(onClick = {
            val parsed = consumptionFromInput(consumption, fuelType == "EV", consumptionFormat)
            val parsedPrice = price.replace(',', '.').toFloatOrNull()
            if (name.isNotBlank() && parsed != null && parsed > 0 && parsedPrice != null && parsedPrice >= 0) onSave(VehicleProfile(
                initial?.id ?: "vehicle-${System.currentTimeMillis()}", name.trim(), fuelType, parsed, parsedPrice,
                depreciation.replace(',', '.').toFloatOrNull() ?: 0.15f, includeDepreciation, licensePlate.trim().uppercase(Locale.ROOT), odometer.replace(',', '.').toFloatOrNull() ?: 0f
            ))
        }) { Text("Opslaan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuleren") } }
    )
}

@Composable
private fun BusinessWorkdayCard(
    active: Boolean, tripActive: Boolean, completedTrips: Int, currentKm: Float, vehicle: VehicleProfile,
    label: String, startOdometer: String, statusText: String, onLabelChange: (String) -> Unit,
    onStartOdometerChange: (String) -> Unit, onPriceChange: (String) -> Unit, onStart: () -> Unit, onStop: () -> Unit
) {
    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Zakelijke werkdag", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (statusText.isNotBlank()) Text(statusText, color = Forest, fontSize = 12.sp)
            if (active) {
                Text("Werkdag loopt · ${vehicle.name} · $completedTrips ritten afgerond", color = Forest, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (tripActive) Text("Rit wordt automatisch geregistreerd: ${currentKm.formatNl()} km tot nu toe.", color = Muted, fontSize = 13.sp)
                else Text("VLOTRIT wacht op autorijden. Een rit wordt na ongeveer 5 minuten stilstaan afgerond en als bon bewaard.", color = Muted, fontSize = 13.sp)
                Text("Laat de VLOTRIT-melding actief voor GPS-registratie op de achtergrond.", color = Muted, fontSize = 11.sp)
                Button(onClick = onStop, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Stop werkdag en bewaar laatste rit") }
            } else {
                Text("VLOTRIT start en stopt tijdens je werkdag automatisch een rit. Elke afgeronde rit krijgt een eigen bon in Ritten.", color = Muted, fontSize = 13.sp)
                OutlinedTextField(label, onLabelChange, modifier = Modifier.fillMaxWidth(), label = { Text("Klant, project of omschrijving (optioneel)") }, singleLine = true, shape = RoundedCornerShape(13.dp))
                Text("Voertuig: ${vehicle.name} · ${vehicle.fuelType} · ${vehicle.consumption.formatNl()} ${if (vehicle.electric) "kWh/100 km" else "L/100 km"}", color = Muted, fontSize = 12.sp)
                NumericField("Kilometerstand bij start werkdag", startOdometer, onStartOdometerChange, "km", Modifier.fillMaxWidth(), true)
                NumericField(if (vehicle.electric) "Stroomprijs zakelijke rit" else "Brandstofprijs zakelijke rit", vehicle.price.formatPrice(), onPriceChange, if (vehicle.electric) "€/kWh" else "€/L", Modifier.fillMaxWidth(), true)
                Text("GPS en een doorlopende VLOTRIT-melding zijn nodig om ritten automatisch te herkennen.", color = Muted, fontSize = 11.sp)
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Start werkdag", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

fun ensureTrackingNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= 26) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(TRACKING_NOTIFICATION_CHANNEL, "Ritmelding", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Ritstatus en kilometerstand tijdens het rijden."
        })
        manager.createNotificationChannel(NotificationChannel(QUIET_TRACKING_NOTIFICATION_CHANNEL, "Ritmelding (stil)", NotificationManager.IMPORTANCE_MIN).apply {
            description = "Minimale melding voor een actieve rit."
        })
    }
}

fun buildActiveTripNotification(context: Context, prefs: android.content.SharedPreferences): Notification {
    val workday = prefs.getBoolean(KEY_WORKDAY_ACTIVE, false)
    val running = prefs.getBoolean(KEY_RUNNING, false)
    val notificationOn = if (running) prefs.getBoolean(KEY_ACTIVE_TRACKING_NOTIFICATION, prefs.getBoolean("setting_tracking_notification", true))
        else prefs.getBoolean("setting_tracking_notification", true)
    val km = prefs.getFloat(KEY_TRACKED_KM, 0f)
    val tripName = prefs.getString(KEY_NAME, "").orEmpty().ifBlank { "Rit" }
    val vehicle = prefs.getString(KEY_ACTIVE_VEHICLE_NAME, "").orEmpty()
    val contentIntent = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val tracking = prefs.getBoolean(KEY_TRACKING_ENABLED, true)
    val detail = when {
        workday -> "Werkdag actief · ritten worden bijgehouden"
        tracking -> "GPS-route · ${km.formatNl()} km gereden${vehicle.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
        else -> "Handmatige rit · ${km.formatNl()} km${vehicle.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
    }
    return NotificationCompat.Builder(context, if (notificationOn) TRACKING_NOTIFICATION_CHANNEL else QUIET_TRACKING_NOTIFICATION_CHANNEL)
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setContentTitle(if (workday) "VLOTRIT · zakelijke werkdag" else "VLOTRIT · $tripName")
        .setContentText(detail)
        .setContentIntent(contentIntent)
        .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
        .setOnlyAlertOnce(true)
        .setOngoing(true)
        .setAutoCancel(false)
        .build()
}

private fun publishActiveTripNotification(context: Context, prefs: android.content.SharedPreferences) {
    if (prefs.getBoolean(KEY_ACTIVE_TRACKING_NOTIFICATION, prefs.getBoolean("setting_tracking_notification", true))) {
        ensureTrackingNotificationChannels(context)
        runCatching { context.getSystemService(NotificationManager::class.java).notify(TRACKING_NOTIFICATION_ID, buildActiveTripNotification(context, prefs)) }
    }
}

private fun startTrip(context: Context, prefs: android.content.SharedPreferences, startText: String, consumption: String, price: String, name: String, electric: Boolean, vehicle: VehicleProfile, trackingEnabled: Boolean = true, notificationEnabled: Boolean = prefs.getBoolean("setting_tracking_notification", true)) {
    val start = startText.toFloatOrNull() ?: prefs.getFloat(KEY_LAST_ODO, 0f)
    val tripConsumption = consumption.replace(',', '.').toFloatOrNull() ?: vehicle.consumption
    val tripPrice = price.replace(',', '.').toFloatOrNull() ?: vehicle.price
    persistVehicleOdometer(prefs, vehicle.id, start)
    prefs.edit().putString(KEY_SELECTED_VEHICLE, vehicle.id).putFloat(KEY_LAST_ODO, start)
        .putBoolean(KEY_RUNNING, true).putFloat(KEY_START_ODO, start).putFloat(KEY_TRACKED_KM, 0f)
        .putFloat(KEY_LAST_LAT, Float.NaN).putFloat(KEY_LAST_LON, Float.NaN).putString(KEY_ROUTE, "").remove(KEY_GPS_ERROR)
        .putBoolean(KEY_TRIP_ELECTRIC, electric)
        .putFloat(if (electric) KEY_ELECTRIC_CONSUMPTION else KEY_CONSUMPTION, tripConsumption)
        .putFloat(if (electric) KEY_ELECTRIC_PRICE else KEY_PRICE, tripPrice)
        .putBoolean(KEY_TRACKING_ENABLED, trackingEnabled)
        .putBoolean(KEY_ACTIVE_TRACKING_NOTIFICATION, notificationEnabled)
        .putString(KEY_ACTIVE_VEHICLE_ID, vehicle.id).putString(KEY_ACTIVE_VEHICLE_NAME, vehicle.name).putString(KEY_ACTIVE_FUEL_TYPE, vehicle.fuelType)
        .putString(KEY_ACTIVE_VEHICLE_PLATE, vehicle.licensePlate)
        .putFloat(KEY_ACTIVE_CONSUMPTION, tripConsumption).putFloat(KEY_ACTIVE_PRICE, tripPrice)
        .putBoolean(KEY_ACTIVE_DEPRECIATION, vehicle.depreciationEnabled).putFloat(KEY_ACTIVE_DEPRECIATION_RATE, vehicle.depreciationPerKm)
        .putString(KEY_NAME, name).putLong(KEY_STARTED_AT, System.currentTimeMillis()).putLong(KEY_STOPPED_AT, 0L).apply()
    scheduleLongTripReminder(context, prefs, prefs.getLong(KEY_STARTED_AT, System.currentTimeMillis()))
    if (trackingEnabled) {
        val intent = Intent(context, RouteTrackingService::class.java)
        ContextCompat.startForegroundService(context, intent)
    } else {
        context.stopService(Intent(context, RouteTrackingService::class.java))
        if (notificationEnabled) publishActiveTripNotification(context, prefs)
        else context.getSystemService(NotificationManager::class.java).cancel(TRACKING_NOTIFICATION_ID)
    }
    GitHubSoundEffects.play(context, "trip_start", prefs.getBoolean("setting_sound_effects", true))
}

@Composable
private fun ReceiptCard(context: Context, prefs: android.content.SharedPreferences, route: String, endOdo: Float, km: Float, consumption: Float, price: Float, priceUpdatedAt: Long, tripName: String, electric: Boolean, startLocation: String, endLocation: String, depreciationEnabled: Boolean, depreciationPerKm: Float, vehicleId: String, vehicleName: String, fuelType: String, actualEnergy: Float?) {
    val visibleFuelType = fuelTypeLabel(fuelType)
    val estimatedEnergy = km * consumption / 100f
    val energy = actualEnergy ?: estimatedEnergy
    val energyUnit = if (electric) "kWh" else "L"
    val consumptionUnit = if (electric) "kWh/100 km" else "L/100 km"
    val priceLabel = if (electric) "Stroomprijs" else "$visibleFuelType prijs"
    val depreciationCost = if (depreciationEnabled) km * depreciationPerKm else 0f
    val total = energy * price + depreciationCost
    val start = prefs.getFloat(KEY_START_ODO, endOdo - km)
    val started = prefs.getLong(KEY_STARTED_AT, System.currentTimeMillis())
    val stopped = prefs.getLong(KEY_STOPPED_AT, System.currentTimeMillis())
    val receiptLines = mutableListOf(
        "VLOTRIT Bon${if (tripName.isNotBlank()) " · $tripName" else ""}",
        "Voertuig: $vehicleName ($visibleFuelType)",
        "${km.formatNl()} km gereden",
        "Gemiddeld verbruik: ${estimatedEnergy.formatNl()} $energyUnit (${consumption.formatNl()} $consumptionUnit)",
        "$priceLabel: ${price.euro()} per $energyUnit"
    )
    actualEnergy?.let { receiptLines.add("Gemeten verbruik: ${it.formatNl()} $energyUnit totaal (${(it * 100f / km.coerceAtLeast(0.01f)).formatNl()} $consumptionUnit)") }
    receiptLines.add("${if (electric) "Stroomkosten" else "Brandstofkosten"}: ${(energy * price).euro()}")
    if (!electric && fuelType != "E5/98") receiptLines.add("ANWB-prijs opgehaald: ${priceUpdatedAt.dateTimeOrUnknown()}")
    receiptLines.add("Kilometerstand: ${start.formatNl()} → ${endOdo.formatNl()} km")
    if (startLocation.isNotBlank()) receiptLines.add("Vertrek: $startLocation")
    if (endLocation.isNotBlank()) receiptLines.add("Aankomst: $endLocation")
    if (depreciationEnabled) receiptLines.add("Afschrijving (${depreciationPerKm.euro()}/km): ${depreciationCost.euro()}")
    receiptLines.add("------------------------------")
    receiptLines.add("TOTALE KOSTEN: ${total.euro()}")
    val receipt = receiptLines.joinToString("\n")
    val receiptTrip = TripRecord(stopped, tripName, start, endOdo, km, consumption, price, priceUpdatedAt, started, stopped,
        route, electric, startLocation, endLocation, depreciationEnabled, depreciationPerKm, vehicleId, vehicleName, fuelType, actualEnergy)
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF14395F)), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("VLOTRIT Bon · $vehicleName ($visibleFuelType)", color = Color(0xFFB6CBBF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            HorizontalDivider(color = Color.White.copy(alpha = .2f))
            ReceiptLine("Afstand", "${km.formatNl()} km")
            actualEnergy?.let { ReceiptLine("Gemeten verbruik", "${it.formatNl()} $energyUnit totaal") }
            ReceiptLine("Gemiddeld verbruik", "${energy.formatNl()} $energyUnit · ${consumption.formatNl()} $consumptionUnit")
            ReceiptLine(if (electric) "Stroomkosten" else "Brandstofkosten", (energy * price).euro())
            if (depreciationEnabled) ReceiptLine("Afschrijving (${depreciationPerKm.euro()}/km)", depreciationCost.euro())
            ReceiptLine(priceLabel, "${price.euro()} / $energyUnit")
            if (!electric && fuelType != "E5/98") ReceiptLine("ANWB-prijs opgehaald", priceUpdatedAt.dateTimeOrUnknown())
            ReceiptLine("Beginstand → eindstand", "${start.formatNl()} → ${endOdo.formatNl()} km")
            ReceiptLine("Tijd", "${Date(started).clock()} – ${Date(stopped).clock()}")
            if (route.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text("GEREDEN ROUTE", color = Color(0xFFB6CBBF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                RouteMap(route, Modifier.fillMaxWidth().height(175.dp))
                Text("Routekaart opgebouwd uit de GPS-track in het GPX-bestand.", color = Color(0xFFB6CBBF), fontSize = 10.sp)
            } else Text("Geen GPS-route opgeslagen. De afstand is handmatig ingevoerd of GPS was niet beschikbaar.", color = Color(0xFFB6CBBF), fontSize = 11.sp)
            if (startLocation.isNotBlank()) ReceiptLine("Vertrek", startLocation)
            if (endLocation.isNotBlank()) ReceiptLine("Aankomst", endLocation)
            HorizontalDivider(color = Color.White.copy(alpha = .55f), thickness = 1.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TOTALE KOSTEN", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(total.euro(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                OutlinedButton(onClick = { shareTripPdf(context, receiptTrip) }, modifier = Modifier.weight(1f)) { Text("PDF") }
                OutlinedButton(onClick = { shareTripImage(context, receiptTrip) }, modifier = Modifier.weight(1f)) { Text("Afbeelding") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    shareTrip(context, receiptTrip, receipt)
                }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = CardSurface, contentColor = Forest)) { Text("↗ Delen", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable private fun ReceiptLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = Color(0xFFDCE8DF), fontSize = 12.sp); Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) } }
@Composable private fun HistoryDetailLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = Muted, fontSize = 12.sp); Text(value, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) } }

@Composable
private fun InsightsTab(context: Context, trips: List<TripRecord>, profiles: List<VehicleProfile>) {
    var range by remember { mutableStateOf("Maand") }
    var metric by remember { mutableStateOf("Kosten") }
    val allVehicleIds = profiles.map { it.id }.toSet()
    var selectedVehicles by remember(allVehicleIds) { mutableStateOf(allVehicleIds) }
    val allSelected = selectedVehicles.containsAll(allVehicleIds)
    val filtered = if (allSelected) trips else trips.filter { it.vehicleId in selectedVehicles }
    val buckets = remember(filtered, range) { buildInsightBuckets(filtered, range) }
    val totalKm = filtered.sumOf { it.distanceKm.toDouble() }.toFloat()
    val totalCost = filtered.sumOf { it.cost.toDouble() }.toFloat()
    val averageKm = if (filtered.isEmpty()) 0f else totalKm / filtered.size

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Totaaloverzicht · ${if (allSelected) "alle voertuigen" else "${selectedVehicles.size} voertuigen"}", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    FilterChip(selected = allSelected, onClick = { selectedVehicles = allVehicleIds }, label = { Text("Alle") })
                    profiles.forEach { p -> FilterChip(selected = p.id in selectedVehicles, onClick = { selectedVehicles = if (p.id in selectedVehicles) selectedVehicles - p.id else selectedVehicles + p.id }, label = { Text(p.name) }) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    InsightMetric("GEREDEN", "${totalKm.formatNl()} km", Modifier.weight(1f))
                    InsightMetric("TOTALE KOSTEN", totalCost.euro(), Modifier.weight(1f))
                    InsightMetric("RITTEN", "${filtered.size}", Modifier.weight(0.8f))
                }
                Text("Gemiddeld ${averageKm.formatNl()} km per rit", color = Muted, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Week", "Maand", "Jaar").forEach { option ->
                FilterChip(selected = range == option, onClick = { range = option }, label = { Text(option) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Kosten", "Kilometers").forEach { option ->
                FilterChip(selected = metric == option, onClick = { metric = option }, label = { Text(option) })
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (metric == "Kosten") "Kosten per ${range.lowercase(Locale("nl", "NL"))}" else "Kilometers per ${range.lowercase(Locale("nl", "NL"))}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                val values = buckets.map { if (metric == "Kosten") it.cost else it.km }
                val maxValue = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
                Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                    val rows = 4
                    for (i in 0..rows) {
                        val y = size.height * i / rows
                        drawLine(Color(0xFFEAF0F6), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    }
                    val spacing = size.width * 0.025f
                    val barWidth = ((size.width - spacing * (buckets.size + 1)) / buckets.size).coerceAtLeast(2f)
                    buckets.forEachIndexed { index, bucket ->
                        val value = if (metric == "Kosten") bucket.cost else bucket.km
                        val height = (value / maxValue * (size.height - 9.dp.toPx())).coerceAtLeast(if (value > 0) 5.dp.toPx() else 0f)
                        val x = spacing + index * (barWidth + spacing)
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFF58B7E2), Forest)),
                            topLeft = androidx.compose.ui.geometry.Offset(x, size.height - height),
                            size = androidx.compose.ui.geometry.Size(barWidth, height),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    buckets.forEach { bucket ->
                        Text(bucket.label, Modifier.weight(1f), color = Muted, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
                    }
                }
                val periodTotal = values.sum()
                Text(if (metric == "Kosten") "Totaal in deze periode: ${periodTotal.euro()}" else "Totaal in deze periode: ${periodTotal.formatNl()} km", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                if (range == "Maand") OutlinedButton(onClick = { GitHubSoundEffects.play(context, "button_click", context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("setting_sound_effects", true)); shareInsightChart(context, buckets, metric, if (metric == "Kosten") "€" else "km") }, modifier = Modifier.fillMaxWidth()) { Text("Download maandgrafiek (PNG)") }
                Text("De grafiek gebruikt je opgeslagen ritten en houdt rekening met brandstof-, stroom- en afschrijvingskosten.", color = Muted, fontSize = 11.sp)
            }
        }
        if (filtered.isEmpty()) Text("Je grafiek wordt gevuld zodra je ritten opslaat.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun InsightMetric(label: String, value: String, modifier: Modifier) {
    Column(modifier.background(BlueTint, RoundedCornerShape(15.dp)).padding(horizontal = 11.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp, maxLines = 1)
        Text(value, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun ChargeSessionsTab(prefs: android.content.SharedPreferences, vehicle: VehicleProfile) {
    val context = LocalContext.current
    var sessions by remember { mutableStateOf(readChargeSessions(prefs)) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedSessionIds by remember { mutableStateOf(setOf<Long>()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var kwh by remember { mutableStateOf("") }
    var price by remember(vehicle.id) { mutableStateOf((if (vehicle.electric) vehicle.price else 0.30f).formatPrice()) }
    var location by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val totalKwh = sessions.filter { it.vehicleId == vehicle.id }.sumOf { it.kwh.toDouble() }.toFloat()
    val totalCost = sessions.filter { it.vehicleId == vehicle.id }.sumOf { it.cost.toDouble() }.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Nieuwe laadbeurt", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Profiel: ${vehicle.name}${if (vehicle.electric) "" else " · kies bovenaan een elektrisch voertuig"}", color = if (vehicle.electric) Muted else Color(0xFF9A5B16), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumericField("Geladen energie", kwh, { kwh = it }, "kWh", Modifier.weight(1f), enabled = true)
                    NumericField("Prijs per kWh", price, { price = it }, "€/kWh", Modifier.weight(1f), enabled = true)
                }
                OutlinedTextField(location, { location = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Laadlocatie (optioneel)") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                val amount = kwh.replace(',', '.').toFloatOrNull() ?: 0f
                val unitPrice = price.replace(',', '.').toFloatOrNull() ?: 0f
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Totaal", color = Muted, fontSize = 13.sp)
                    Text((amount * unitPrice).euro(), color = Forest, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
                Button(onClick = {
                    val energy = kwh.replace(',', '.').toFloatOrNull()
                    val rate = price.replace(',', '.').toFloatOrNull()
                    if (!vehicle.electric) message = "Selecteer eerst een elektrisch voertuig bij Voertuigprofiel."
                    else if (energy == null || energy <= 0f || rate == null || rate < 0f) message = "Vul geldige kWh en een prijs per kWh in."
                    else {
                        val session = ChargeSession(System.currentTimeMillis(), vehicle.id, vehicle.name, energy, rate, location.trim(), System.currentTimeMillis())
                        sessions = listOf(session) + sessions
                        writeChargeSessions(prefs, sessions)
                        GitHubSoundEffects.play(context, "charge_saved", prefs.getBoolean("setting_sound_effects", true))
                        kwh = ""; location = ""
                        message = "Laadbeurt opgeslagen."
                    }
                }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(15.dp), enabled = vehicle.electric) { Text("Laadbeurt opslaan", fontWeight = FontWeight.Bold) }
                if (message.isNotBlank()) Text(message, color = Forest, fontSize = 12.sp)
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Laadgeschiedenis · ${vehicle.name}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { selectionMode = !selectionMode; selectedSessionIds = emptySet() }) {
                        Text(if (selectionMode) "Annuleren" else "Selecteer", color = Forest)
                    }
                }
                val visible = sessions.filter { it.vehicleId == vehicle.id }
                if (visible.isNotEmpty()) OutlinedButton(onClick = {
                    val csv = buildString { appendLine("Datum;Voertuig;kWh;Prijs per kWh;Kosten;Locatie"); visible.forEach { s -> appendLine("${Date(s.timestamp).dateTime()};${s.vehicleName};${s.kwh};${s.pricePerKwh};${s.cost};${s.location}") } }
                    shareTextFile(context, "VLOTRIT-laadbeurten.csv", "text/csv", csv, "VLOTRIT laadbeurten")
                }, modifier = Modifier.fillMaxWidth()) { Text("Download / deel laadgeschiedenis (CSV)") }
                Text("${totalKwh.formatNl()} kWh geladen  ·  ${totalCost.euro()} totaal", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (selectionMode) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${selectedSessionIds.size} geselecteerd", color = Muted, fontSize = 12.sp)
                    Button(onClick = { confirmDelete = true }, enabled = selectedSessionIds.isNotEmpty()) { Text("Verwijder selectie") }
                }
                if (visible.isEmpty()) Text("Je opgeslagen laadbeurten verschijnen hier.", color = Muted, fontSize = 12.sp)
                visible.forEach { session ->
                    HorizontalDivider(color = Color(0xFFEAF0F6))
                    Row(Modifier.fillMaxWidth().clickable(enabled = selectionMode) {
                        selectedSessionIds = if (session.id in selectedSessionIds) selectedSessionIds - session.id else selectedSessionIds + session.id
                    }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        if (selectionMode) Checkbox(checked = session.id in selectedSessionIds, onCheckedChange = { checked ->
                            selectedSessionIds = if (checked) selectedSessionIds + session.id else selectedSessionIds - session.id
                        })
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${session.kwh.formatNl()} kWh  ·  ${session.cost.euro()}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${Date(session.timestamp).dateTime()}${if (session.location.isNotBlank()) "  ·  ${session.location}" else ""}", color = Muted, fontSize = 10.sp)
                            Text("${session.pricePerKwh.euro()} per kWh", color = Muted, fontSize = 11.sp)
                        }
                        TextButton(onClick = {
                            sessions = sessions.filterNot { it.id == session.id }
                            selectedSessionIds = selectedSessionIds - session.id
                            writeChargeSessions(prefs, sessions)
                        }) { Text("Verwijder", color = Color(0xFFB14F45), fontSize = 11.sp) }
                    }
                }
            }
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Laadbeurten verwijderen?") },
        text = { Text("${selectedSessionIds.size} geselecteerde laadbeurt(en) worden definitief verwijderd.") },
        confirmButton = { TextButton(onClick = {
            sessions = sessions.filterNot { it.id in selectedSessionIds }
            writeChargeSessions(prefs, sessions)
            selectedSessionIds = emptySet(); selectionMode = false; confirmDelete = false
        }) { Text("Verwijderen", color = Color(0xFFB14F45)) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Annuleren") } }
    )
}

@Composable
private fun FuelSessionsTab(context: Context, prefs: android.content.SharedPreferences, vehicle: VehicleProfile) {
    var rows by remember { mutableStateOf(readFuelSessions(prefs)) }
    var litres by remember { mutableStateOf("") }; var price by remember(vehicle.id) { mutableStateOf(vehicle.price.formatPrice()) }
    var place by remember { mutableStateOf("") }; var selected by remember { mutableStateOf(setOf<Long>()) }
    var selecting by remember { mutableStateOf(false) }; var confirm by remember { mutableStateOf(false) }; var message by remember { mutableStateOf("") }
    val visible = rows.filter { it.vehicleId == vehicle.id }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nieuwe tankbeurt", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Voertuig: ${vehicle.name} · ${vehicle.fuelType}", color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField("Getankt", litres, { litres = it }, "liter", Modifier.weight(1f), true)
                    NumericField("Prijs", price, { price = it }, "€/L", Modifier.weight(1f), true)
                }
                OutlinedTextField(place, { place = it }, Modifier.fillMaxWidth(), label = { Text("Tankstation (optioneel)") }, singleLine = true)
                val amount = (litres.replace(',', '.').toFloatOrNull() ?: 0f) * (price.replace(',', '.').toFloatOrNull() ?: 0f)
                Text("Totaal: ${amount.euro()}", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Button(onClick = {
                    val l = litres.replace(',', '.').toFloatOrNull(); val p = price.replace(',', '.').toFloatOrNull()
                    if (vehicle.electric) message = "Kies een brandstofvoertuig om een tankbeurt vast te leggen."
                    else if (l == null || l <= 0 || p == null || p < 0) message = "Vul liters en een geldige literprijs in."
                    else { rows = listOf(FuelSession(System.currentTimeMillis(), vehicle.id, vehicle.name, l, p, vehicle.fuelType, place.trim(), System.currentTimeMillis())) + rows; writeFuelSessions(prefs, rows); GitHubSoundEffects.play(context, "fuel_saved", prefs.getBoolean("setting_sound_effects", true)); litres = ""; place = ""; message = "Tankbeurt opgeslagen." }
                }, enabled = !vehicle.electric, modifier = Modifier.fillMaxWidth()) { Text("Tankbeurt opslaan") }
                if (message.isNotBlank()) Text(message, color = Forest, fontSize = 12.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Tankgeschiedenis · ${vehicle.name}", color = Ink, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { selecting = !selecting; selected = emptySet() }) { Text(if (selecting) "Annuleren" else "Selecteer") }
                }
                Text("${visible.sumOf { it.litres.toDouble() }.toFloat().formatNl()} L · ${visible.sumOf { it.cost.toDouble() }.toFloat().euro()}", color = Forest, fontWeight = FontWeight.SemiBold)
                if (visible.isNotEmpty()) OutlinedButton(onClick = {
                    val csv = buildString { appendLine("Datum;Voertuig;Brandstof;Liter;Prijs per liter;Kosten;Locatie"); visible.forEach { s -> appendLine("${Date(s.timestamp).dateTime()};${s.vehicleName};${s.fuelType};${s.litres};${s.pricePerLitre};${s.cost};${s.location}") } }
                    shareTextFile(context, "VLOTRIT-tankbeurten.csv", "text/csv", csv, "VLOTRIT tankbeurten")
                }, Modifier.fillMaxWidth()) { Text("Download / deel tankgeschiedenis (CSV)") }
                if (selecting) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("${selected.size} geselecteerd"); Button(onClick = { confirm = true }, enabled = selected.isNotEmpty()) { Text("Verwijder") } }
                visible.forEach { s -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (selecting) Checkbox(s.id in selected, { selected = if (it) selected + s.id else selected - s.id })
                    Column(Modifier.weight(1f)) { Text("${s.litres.formatNl()} L · ${s.cost.euro()} · ${s.fuelType}", color = Ink, fontWeight = FontWeight.SemiBold); Text("${Date(s.timestamp).dateTime()}${if (s.location.isBlank()) "" else " · ${s.location}"}", color = Muted, fontSize = 11.sp) }
                    if (!selecting) TextButton(onClick = { rows = rows.filterNot { it.id == s.id }; writeFuelSessions(prefs, rows) }) { Text("Verwijder") }
                }; HorizontalDivider() }
                if (visible.isEmpty()) Text("Tankbeurten die je opslaat verschijnen hier.", color = Muted)
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Tankbeurten verwijderen?") }, text = { Text("${selected.size} geselecteerde tankbeurt(en) verwijderen?") }, confirmButton = { TextButton(onClick = { rows = rows.filterNot { it.id in selected }; writeFuelSessions(prefs, rows); selected = emptySet(); selecting = false; confirm = false }) { Text("Verwijderen") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Annuleren") } })
}

@Composable
private fun RdwLookupTab() {
    var plate by remember { mutableStateOf("") }; var loading by remember { mutableStateOf(false) }; var error by remember { mutableStateOf("") }; var result by remember { mutableStateOf<RdwVehicleData?>(null) }
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("RDW-kentekencheck", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Zoek openbare voertuiggegevens op bij de RDW.", color = Muted, fontSize = 13.sp)
                OutlinedTextField(plate, { plate = it.uppercase(Locale.ROOT); error = "" }, Modifier.fillMaxWidth(), label = { Text("Nederlands kenteken") }, singleLine = true)
                Button(onClick = { loading = true; error = ""; scope.launch { try { result = withContext(Dispatchers.IO) { lookupRdwVehicle(plate) } } catch (e: Exception) { error = e.message ?: "RDW niet bereikbaar" } finally { loading = false } } }, enabled = !loading && plate.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (loading) "RDW raadplegen…" else "Zoek kenteken") }
                if (error.isNotBlank()) Text(error, color = Color(0xFF9C422D))
                result?.let { data ->
                    HorizontalDivider()
                    Text(data.makeModel.ifBlank { "Voertuig ${plate.uppercase(Locale.ROOT)}" }, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    HistoryDetailLine("Kenteken", plate.uppercase(Locale.ROOT))
                    HistoryDetailLine("Brandstof", if (data.electric) "EV" else "Brandstofvoertuig")
                    if (data.apkDate.isNotBlank()) HistoryDetailLine("APK vervaldatum", data.apkDate)
                    data.consumption?.let { HistoryDetailLine("RDW-testverbruik", "${it.formatNl()} ${if (data.electric) "kWh/100 km" else "L/100 km"}") }
                    data.details.forEach { (label, value) -> HistoryDetailLine(label, value) }
                    Text("Bron: openbare RDW Open Data. Gegevens en verbruikswaarden kunnen ontbreken of verouderd zijn.", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun MaintenanceTab(
    prefs: android.content.SharedPreferences, currentOdometer: Float, profiles: List<VehicleProfile>, selectedId: String,
    onVehicleSelect: (VehicleProfile) -> Unit, onProfileUpdated: (VehicleProfile) -> Unit
) {
    val context = LocalContext.current
    val vehicle = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()
    val reminders = remember { mutableStateListOf<JSONObject>().apply {
        try { val array = JSONArray(prefs.getString(KEY_MAINTENANCE_REMINDERS, "[]")); for (i in 0 until array.length()) add(array.getJSONObject(i)) } catch (_: Exception) { }
    } }
    var kind by remember { mutableStateOf("APK") }
    var dueDate by remember { mutableStateOf("") }
    var dueOdo by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var lookupStatus by remember { mutableStateOf("") }
    fun persist() = prefs.edit().putString(KEY_MAINTENANCE_REMINDERS, JSONArray(reminders).toString()).apply()

    LaunchedEffect(reminders.size) { reminders.forEach { scheduleMaintenanceAlerts(context, it) } }

    LaunchedEffect(vehicle.id, vehicle.licensePlate) {
        if (vehicle.licensePlate.isNotBlank()) {
            lookupStatus = "RDW-gegevens voor ${vehicle.licensePlate} ophalen…"
            try {
                val rdw = withContext(Dispatchers.IO) { lookupRdwVehicle(vehicle.licensePlate) }
                if (rdw.apkDate.isNotBlank()) {
                    val updatedReminder = JSONObject().put("id", "apk-${vehicle.id}").put("kind", "APK")
                        .put("date", rdw.apkDate).put("odometer", 0).put("note", "Automatisch opgehaald bij de RDW")
                        .put("vehicleId", vehicle.id).put("vehicleName", vehicle.name).put("licensePlate", vehicle.licensePlate)
                    val existing = reminders.indexOfFirst { it.optString("kind") == "APK" && it.optString("vehicleId") == vehicle.id }
                    if (existing >= 0) reminders[existing] = updatedReminder else reminders.add(updatedReminder)
                    persist()
                    scheduleMaintenanceAlerts(context, updatedReminder)
                }
                lookupStatus = when {
                    rdw.apkDate.isNotBlank() && rdw.consumption != null -> "RDW: APK ${rdw.apkDate} · testverbruik ${rdw.consumption.formatNl()} ${if (rdw.electric) "kWh/100 km" else "L/100 km"}."
                    rdw.apkDate.isNotBlank() -> "RDW: APK verloopt op ${rdw.apkDate}. Geen testverbruik voor dit kenteken gevonden."
                    else -> "Geen actuele APK-vervaldatum beschikbaar bij de RDW. Controleer het kenteken of voeg de datum handmatig toe."
                }
            } catch (e: Exception) { lookupStatus = e.message ?: "RDW-gegevens niet bereikbaar. Je kunt de APK-datum handmatig invullen." }
        } else lookupStatus = "Vul bij dit voertuig eerst het kenteken in om de APK via RDW op te zoeken."
    }
    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Voertuig herinneringen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Plan APK, onderhoud en bandenwissels op datum of kilometerstand.", color = Muted, fontSize = 13.sp)
            var vehicleMenuOpen by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { vehicleMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Voertuig: ${vehicle.name} · ${vehicle.licensePlate.ifBlank { "geen kenteken" }} ▾")
                }
                DropdownMenu(expanded = vehicleMenuOpen, onDismissRequest = { vehicleMenuOpen = false }) {
                    profiles.forEach { profile -> DropdownMenuItem(
                        text = { Text("${profile.name} · ${profile.licensePlate.ifBlank { fuelTypeLabel(profile.fuelType) }}") },
                        onClick = { vehicleMenuOpen = false; onVehicleSelect(profile) })
                    }
                }
            }
            Text(lookupStatus, color = if (lookupStatus.startsWith("Geen") || lookupStatus.startsWith("Vul")) Muted else Forest, fontSize = 11.sp)
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(kind, {}, readOnly = true, label = { Text("Type herinnering") }, modifier = Modifier.fillMaxWidth().menuAnchor())
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("APK", "Onderhoud", "Beurt", "Beunen", "Bandenwissel", "Reparatie", "Tuning").forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { kind = item; expanded = false }) }
                }
            }
            OutlinedButton(onClick = {
                val cal = java.util.Calendar.getInstance()
                DatePickerDialog(context, { _, year, month, day -> dueDate = "%04d-%02d-%02d".format(year, month + 1, day) }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show()
            }, modifier = Modifier.fillMaxWidth()) { Text(if (dueDate.isBlank()) "Kies datum" else "Datum: $dueDate") }
            NumericField("Bij kilometerstand (optioneel)", dueOdo, { dueOdo = it }, "km", Modifier.fillMaxWidth(), true)
            OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notitie (optioneel)") }, singleLine = true)
            Button(onClick = {
                val odo = dueOdo.replace(',', '.').toFloatOrNull() ?: 0f
                if (dueDate.isNotBlank() || odo > 0f) {
                    val reminder = JSONObject().put("id", System.currentTimeMillis()).put("kind", kind).put("date", dueDate).put("odometer", odo).put("note", note.trim())
                        .put("vehicleId", vehicle.id).put("vehicleName", vehicle.name).put("licensePlate", vehicle.licensePlate)
                    reminders.add(reminder); scheduleMaintenanceAlerts(context, reminder)
                    GitHubSoundEffects.play(context, "reminder_saved", prefs.getBoolean("setting_sound_effects", true))
                    persist(); dueDate = ""; dueOdo = ""; note = ""
                }
            }, enabled = dueDate.isNotBlank() || (dueOdo.replace(',', '.').toFloatOrNull() ?: 0f) > 0f, modifier = Modifier.fillMaxWidth()) { Text("Herinnering opslaan") }
            HorizontalDivider()
            Text("Opgeslagen herinneringen", color = Ink, fontWeight = FontWeight.Bold)
            if (reminders.isEmpty()) Text("Nog geen herinneringen. Stel bijvoorbeeld de volgende APK-datum in.", color = Muted, fontSize = 12.sp)
            reminders.sortedBy { it.optString("date", "9999") }.forEach { reminder ->
                val date = reminder.optString("date", "")
                val odo = reminder.optDouble("odometer", 0.0).toFloat()
                val overdueDate = date.isNotBlank() && date < LocalDate.now().toString()
                val overdueOdo = odo > 0f && currentOdometer >= odo
                Card(colors = CardDefaults.cardColors(containerColor = if (overdueDate || overdueOdo) Color(0xFFFFF0E9) else BlueTint), shape = RoundedCornerShape(15.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(reminder.optString("kind"), fontWeight = FontWeight.Bold, color = Ink)
                            Text("${reminder.optString("vehicleName", "Voertuig")} · ${reminder.optString("licensePlate")}", color = Muted, fontSize = 11.sp)
                            Text(listOfNotNull(date.takeIf { it.isNotBlank() }, (if (odo > 0f) "${odo.formatNl()} km" else null)).joinToString(" · "), color = Muted, fontSize = 12.sp)
                            if (reminder.optString("note").isNotBlank()) Text(reminder.optString("note"), color = Muted, fontSize = 12.sp)
                            if (overdueDate || overdueOdo) Text("Aandacht nodig", color = Color(0xFFAA4328), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        TextButton(onClick = { reminders.remove(reminder); persist() }) { Text("Verwijder") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    themeMode: String,
    soundEffects: Boolean,
    shakeToSelect: Boolean,
    timeGreetings: Boolean,
    trackingNotification: Boolean,
    consumptionFormat: String,
    appLanguage: String,
    arrivalFanfare: Boolean,
    communityAnnouncements: Boolean,
    profiles: List<VehicleProfile>,
    selectedVehicleId: String,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onFanfareChange: (Boolean) -> Unit,
    onCommunityAnnouncementsChange: (Boolean) -> Unit,
    onConsumptionFormatChange: (String) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onShakeChange: (Boolean) -> Unit,
    onGreetingsChange: (Boolean) -> Unit,
    onTrackingNotificationChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var bluetoothDevices by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var bluetoothStatus by remember { mutableStateOf("") }
    var bluetoothMappings by remember { mutableStateOf(readBluetoothVehicleMappings(prefs)) }
    var bluetoothAutoVehicle by remember { mutableStateOf(prefs.getBoolean("setting_bluetooth_auto_vehicle", false)) }
    var bluetoothAutoStart by remember { mutableStateOf(prefs.getBoolean("setting_bluetooth_auto_start", false)) }
    var updateNotifications by remember { mutableStateOf(prefs.getBoolean("setting_update_notifications", false)) }
    var showThemes by remember { mutableStateOf(prefs.getBoolean("setting_themes_expanded", false)) }
    val announcementPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onCommunityAnnouncementsChange(granted)
    }
    val bluetoothPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) loadBondedBluetoothDevices(context) { bluetoothDevices = it; bluetoothStatus = if (it.isEmpty()) "Geen gekoppelde apparaten gevonden." else "Kies het Bluetooth-apparaat van je auto." }
        else bluetoothStatus = "Bluetooth-toegang is nodig om een gekoppeld autoapparaat te kiezen."
    }
    val backgroundLocationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            bluetoothAutoStart = true
            prefs.edit().putBoolean("setting_bluetooth_auto_start", true).apply()
            runCatching { ContextCompat.startForegroundService(context, Intent(context, BluetoothAutoService::class.java)) }
            bluetoothStatus = "Automatische ritdetectie blijft actief op de achtergrond. De VLOTRIT-melding blijft zichtbaar."
        } else {
            bluetoothAutoStart = false
            prefs.edit().putBoolean("setting_bluetooth_auto_start", false).apply()
            bluetoothStatus = "Sta locatietoegang altijd toe om ritten op de achtergrond automatisch te volgen."
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().clickable {
                    showThemes = !showThemes
                    prefs.edit().putBoolean("setting_themes_expanded", showThemes).apply()
                }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Weergave", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(if (showThemes) "Kies een kleurstijl voor VLOTRIT." else "Huidig thema: ${themeMode.replaceFirstChar { it.uppercase() }}" , color = Muted, fontSize = 13.sp)
                    }
                    Text(if (showThemes) "▲" else "▼", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                if (showThemes) {
                    val themes = listOf("system" to "Auto", "light" to "Licht", "dark" to "Donker", "ocean" to "Oceaan", "forest" to "Bos", "sunset" to "Zonsondergang", "lavender" to "Lavendel", "sand" to "Zand", "mint" to "Mint", "rose" to "Roze", "slate" to "Leisteen", "midnight" to "Middernacht", "coral" to "Koraal", "violet" to "Violet", "emerald" to "Smaragd", "amber" to "Amber", "berry" to "Bessen", "cyan" to "Cyaan", "neon" to "Neon")
                    themes.chunked(3).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) { row.forEach { (value, label) -> FilterChip(selected = themeMode == value, onClick = { onThemeChange(value) }, label = { Text(label, fontSize = 11.sp) }, modifier = Modifier.weight(1f)) }; repeat(3 - row.size) { Spacer(Modifier.weight(1f)) } } }
                    TextButton(onClick = { onThemeChange("system") }, modifier = Modifier.align(Alignment.End)) { Text("Thema resetten") }
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Language", color = Ink, fontWeight = FontWeight.Bold)
                Text("Choose the language used throughout VLOTRIT.", color = Muted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("en" to "English", "nl" to "Nederlands", "de" to "Deutsch", "fr" to "Français").forEach { (code, label) ->
                        FilterChip(selected = appLanguage == code, onClick = { onLanguageChange(code) }, label = { Text(label, fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bluetooth en voertuig", color = Ink, fontWeight = FontWeight.Bold)
                Text("Koppel een opgeslagen auto aan het Bluetooth-apparaat van die auto.", color = Muted, fontSize = 12.sp)
                OutlinedButton(onClick = {
                    if (Build.VERSION.SDK_INT >= 31 && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
                        bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    else loadBondedBluetoothDevices(context) { bluetoothDevices = it; bluetoothStatus = if (it.isEmpty()) "Geen gekoppelde apparaten gevonden." else "Gekoppelde apparaten bijgewerkt." }
                }, modifier = Modifier.fillMaxWidth()) { Text("Gekoppelde autoapparaten zoeken") }
                bluetoothDevices.forEach { (address, deviceName) ->
                    var vehicleMenu by remember(address) { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(deviceName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { vehicleMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(profiles.firstOrNull { it.id == bluetoothMappings[address] }?.name ?: "Kies voertuig voor dit apparaat")
                            }
                            DropdownMenu(expanded = vehicleMenu, onDismissRequest = { vehicleMenu = false }) {
                                profiles.forEach { profile -> DropdownMenuItem(text = { Text(profile.name) }, onClick = {
                                    bluetoothMappings = bluetoothMappings.toMutableMap().also { it[address] = profile.id }
                                    bluetoothStatus = "Koppeling nog niet opgeslagen. Tik op Koppelingen opslaan."
                                    vehicleMenu = false
                                }) }
                                if (bluetoothMappings.containsKey(address)) DropdownMenuItem(text = { Text("Ontkoppelen") }, onClick = {
                                    bluetoothMappings = bluetoothMappings.toMutableMap().also { it.remove(address) }
                                    bluetoothStatus = "Ontkoppeling nog niet opgeslagen. Tik op Koppelingen opslaan."
                                    vehicleMenu = false
                                })
                            }
                        }
                    }
                }
                val bluetoothHasUnsavedChanges = bluetoothMappings != readBluetoothVehicleMappings(prefs)
                Button(onClick = {
                    writeBluetoothVehicleMappings(prefs, bluetoothMappings)
                    bluetoothStatus = "Bluetooth-koppelingen opgeslagen."
                }, enabled = bluetoothHasUnsavedChanges, modifier = Modifier.fillMaxWidth()) {
                    Text(if (bluetoothHasUnsavedChanges) "Koppelingen opslaan" else "Koppelingen opgeslagen")
                }
                SettingToggle("Wissel automatisch van voertuig", "Wanneer de gekoppelde auto verbindt, wordt dit voertuig geselecteerd.", bluetoothAutoVehicle, {
                    bluetoothAutoVehicle = it; prefs.edit().putBoolean("setting_bluetooth_auto_vehicle", it).apply()
                })
                SettingToggle("Rit starten bij verbinden", "Controleert tijdens gebruik op de autoverbinding, start een rit bij verbinden en stopt na 2 minuten zonder verbinding. Na handmatig stoppen start hij pas weer na verbreken en opnieuw verbinden.", bluetoothAutoStart, {
                    if (!it) {
                        bluetoothAutoStart = false
                        prefs.edit().putBoolean("setting_bluetooth_auto_start", false).apply()
                        context.stopService(Intent(context, BluetoothAutoService::class.java))
                        bluetoothStatus = "Automatische Bluetooth-ritdetectie staat uit."
                    } else if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        val hasForegroundLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasForegroundLocation) backgroundLocationPermission.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        else bluetoothStatus = "Sta eerst locatietoegang toe bij het starten van een rit en schakel deze optie daarna in."
                    } else {
                        bluetoothAutoStart = true
                        prefs.edit().putBoolean("setting_bluetooth_auto_start", true).apply()
                        runCatching { ContextCompat.startForegroundService(context, Intent(context, BluetoothAutoService::class.java)) }
                        bluetoothStatus = "Automatische ritdetectie blijft actief op de achtergrond. De VLOTRIT-melding blijft zichtbaar."
                    }
                })
                SettingToggle("Meldingen bij nieuwe updates", "Stuur één melding als er een nieuwe VLOTRIT-release op GitHub staat.", updateNotifications, {
                    updateNotifications = it; prefs.edit().putBoolean("setting_update_notifications", it).apply()
                })
                if (bluetoothStatus.isNotBlank()) Text(bluetoothStatus, color = Muted, fontSize = 12.sp)
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Verbruiksnotatie", color = Ink, fontWeight = FontWeight.Bold)
                Text("Kies hoe brandstofverbruik wordt ingevoerd.", color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(consumptionFormat == "per100", { onConsumptionFormatChange("per100") }, label = { Text("Liter per 100 km") })
                    FilterChip(consumptionFormat == "ratio", { onConsumptionFormatChange("ratio") }, label = { Text("1 op …") })
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                Text("Voorkeuren", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                SettingToggle("Geluidseffecten", "Schakel de kleine geluidjes van VLOTRIT in of uit.", soundEffects, onSoundChange)
                Text("Pas geluiden aan via GitHub: vervang MP3-bestanden volgens sounds/README.md. VLOTRIT controleert het bestand bij gebruik en bewaart het voor offline afspelen.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                HorizontalDivider()
                SettingToggle("Schudden voor willekeur", "Schud op het startscherm om een opgeslagen rit te kiezen.", shakeToSelect, onShakeChange)
                HorizontalDivider()
                SettingToggle("Tijdgebonden begroetingen", "Toon de vroege-vogel- en nachtritmelding.", timeGreetings, onGreetingsChange)
                HorizontalDivider()
                SettingToggle("Arrival fanfare", "Play a short fanfare when you end a trip.", arrivalFanfare, onFanfareChange)
                HorizontalDivider()
                SettingToggle("Community announcements", "Show each published VLOTRIT message once on this device. Android notification permission is required.", communityAnnouncements, { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                        announcementPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else {
                        onCommunityAnnouncementsChange(enabled)
                    }
                })
                HorizontalDivider()
                SettingToggle("Standaard ritmelding", "Standaard voor nieuwe ritten. Je kunt de melding per rit nog aanpassen vóór je start.", trackingNotification, onTrackingNotificationChange)
            }
        }
        Text("Je instellingen worden automatisch op dit apparaat opgeslagen.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

@Composable
private fun SettingToggle(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HelpTab() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Welkom bij VLOTRIT", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("VLOTRIT helpt je ritten, voertuigkosten en routes bij te houden. Hieronder vind je per onderdeel een korte uitleg.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        HelpSection("Ritten registreren", "Kies bovenaan het juiste voertuig. Open Brandstof of EV, controleer het gemiddelde verbruik en de actuele prijs en tik op Start rit. Je kunt vóór de start GPS-tracking en de ritmelding aan- of uitzetten. Bij GPS-tracking vraagt Android om locatie- en meldingsrechten. Stop de rit om de afstand en kosten op te slaan en de bon te bekijken of te delen.")
        HelpSection("Ritten en bonnen", "In Ritten vind je je opgeslagen ritten. Zoek op omschrijving, filter op type of datum en bekijk totalen. Selecteer één of meer ritten om ze te verwijderen. Vul voor de rittenregistratie adressen, werkelijke tellerstanden, kenteken en zakelijke gegevens aan en exporteer een CSV met beschikbare GPX-routes. Controleer de export zelf voordat je die gebruikt voor je administratie.")
        HelpSection("Planner", "Vul een vertrekpunt en bestemming in of kies een opgeslagen favoriet bij Beginlocatie of Eindlocatie. Een opgeslagen routefavoriet kan ook in één keer worden gekozen. Je kunt tussenstops toevoegen of retour plannen en de routeafstand en kosten bekijken. Brandstof of EV, verbruik, energieprijs en afschrijving zijn aanpasbaar.")
        HelpSection("Zakelijke werkdag", "Start een werkdag om ritten automatisch te laten registreren wanneer VLOTRIT beweging detecteert. Laat de ritmelding actief zodat Android de locatievolging op de achtergrond kan uitvoeren. Stop de werkdag om de automatische registratie te beëindigen; de ritten staan daarna in Ritten.")
        HelpSection("Voertuigen, kilometerstand en Bluetooth", "Beheer voertuigen, kentekens, brandstofsoort, gemiddeld verbruik, prijzen, afschrijving en de kilometerstand in Voertuigen. Met Reset naar RDW-gegevens kun je bekende voertuiggegevens opnieuw ophalen; controleer de gegevens en pas je eigen verbruik of prijs daarna zo nodig aan. Koppel in Instellingen meerdere Bluetooth-apparaten aan voertuigen en sla de koppelingen op. Als automatisch starten aanstaat, controleert VLOTRIT tijdens gebruik de verbinding, start bij verbinden en stopt na twee minuten zonder verbinding. Na handmatig stoppen start de rit pas weer nadat Bluetooth is verbroken en opnieuw verbonden. Android kan automatisch starten op de achtergrond beperken.")
        HelpSection("Inzicht, laden en stations", "Inzicht vat je ritten en gemiddelde verbruik samen. Laadbeurten bewaart je laadgeschiedenis. Stations toont tankstations en laadpunten in de buurt; beschikbaarheid en prijsinformatie kunnen per locatie verschillen.")
        HelpSection("Instellingen en taal", "Pas thema, taal, geluiden en meldingen aan. Een taalkeuze wordt direct toegepast en blijft bewaard voor de volgende keer dat je VLOTRIT opent. Communitymededelingen worden opgehaald uit het VLOTRIT announcement.json-bestand op GitHub; meldingen zijn afhankelijk van internetverbinding en Android-meldingsrechten.")
        HelpSection("Contact", "Mail vragen en feedback naar Redglowmk3@gmail.com of open de VLOTRIT Discord-community via het Contact- of Info-tabblad.")
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = BlueTint)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Er valt meer te ontdekken", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("VLOTRIT heeft ook een paar verborgen verrassingen. Kijk goed rond en probeer eens iets uit…", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun HelpSection(title: String, description: String) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun ContactTab(context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("Vraag of feedback?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Mail je vraag of feedback naar ons.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                OutlinedButton(onClick = {
                    val subject = Uri.encode("Vraag of feedback over VLOTRIT")
                    val body = Uri.encode("Hallo,\n\nMijn vraag of feedback over VLOTRIT:\n\n")
                    val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:Redglowmk3@gmail.com?subject=$subject&body=$body"))
                    runCatching { context.startActivity(mailIntent) }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Redglowmk3@gmail.com")
                }
            }
        }
        OutlinedButton(onClick = { openExternal(context, "https://discord.gg/Qaua4AfNtC") }, modifier = Modifier.fillMaxWidth()) { Text("Discord community · discord.gg/Qaua4AfNtC") }
    }
}

@Composable
private fun AppInfoTab(context: Context) {
    var infoMessage by remember { mutableStateOf(cachedInfoMessage(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            try {
                val latest = withContext(Dispatchers.IO) { fetchInfoMessage(context) }
                storeInfoMessage(context, latest)
                infoMessage = latest
            } catch (_: Exception) {
                // Keep showing the last cached message while offline.
            }
            delay(45_000L)
        }
    }
    val packageInfo = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
    }
    val versionName = packageInfo?.versionName ?: "Onbekend"
    @Suppress("DEPRECATION")
    val versionCode = packageInfo?.let {
        (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) it.longVersionCode else it.versionCode.toLong()).toString()
    } ?: "Onbekend"

    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        infoMessage?.let { message ->
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = BlueTint),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Bericht voor VLOTRIT-gebruikers", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(message.text, color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
        OutlinedButton(onClick = { openExternal(context, "https://discord.gg/Qaua4AfNtC") }, modifier = Modifier.fillMaxWidth()) { Text("VLOTRIT Discord-server") }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Image(painter = painterResource(R.drawable.vlotrit_logo), contentDescription = "VLOTRIT-logo",
                    modifier = Modifier.size(62.dp), contentScale = ContentScale.Crop)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("VLOTRIT", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text("Ritten, kosten en routes overzichtelijk bij elkaar.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Appgegevens", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                HistoryDetailLine("Versie", versionName)
                HistoryDetailLine("Buildnummer", versionCode)
                HistoryDetailLine("App-id", context.packageName)
                TextButton(onClick = { openExternal(context, PRIVACY_POLICY_URL) }) {
                    Text("Privacybeleid", color = Forest, fontWeight = FontWeight.Bold)
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Kaart en prijzen", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Kaart via OpenFreeMap met OpenStreetMap-gegevens. Pompprijzen zijn indicatief en kunnen afwijken van de prijs aan de pomp.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    TextButton(onClick = { openExternal(context, "https://openfreemap.org/") }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 0.dp)) { Text("OpenFreeMap", color = Forest) }
                    TextButton(onClick = { openExternal(context, "https://www.openstreetmap.org/copyright") }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 0.dp)) { Text("OpenStreetMap", color = Forest) }
                    TextButton(onClick = { openExternal(context, "https://hoeveelbenzine.nl/methodologie") }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 0.dp)) { Text("Prijsbron: Hoeveelbenzine.nl", color = Forest) }
                }
            }
        }
    }
}

@Composable
private fun MedalsTab(trips: List<TripRecord>, prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    val totalKm = trips.sumOf { it.distanceKm.toDouble() }.toFloat()
    val business = trips.count { it.category == "Zakelijk" }
    val evTrips = trips.count { it.electric }
    val medals = listOf(
        Triple("🚗", "Eerste rit", trips.isNotEmpty()),
        Triple("🛣️", "10 ritten", trips.size >= 10),
        Triple("🏁", "100 ritten", trips.size >= 100),
        Triple("📍", "100 km gereden", totalKm >= 100),
        Triple("🌍", "1.000 km gereden", totalKm >= 1000),
        Triple("🌟", "10.000 km gereden", totalKm >= 10000),
        Triple("💼", "Zakelijk op weg", business >= 10),
        Triple("⚡", "Stil en elektrisch", evTrips >= 1),
        Triple("🧭", "Routeplanner ontdekt", prefs.getString("planner_favorites", "[]")?.let { runCatching { JSONArray(it).length() > 0 }.getOrDefault(false) } == true)
    )
    val earnedMedalIds = medals.filter { it.third }.map { it.second }.toSet()
    LaunchedEffect(earnedMedalIds) {
        val previous = prefs.getStringSet("earned_medals_seen", emptySet()).orEmpty()
        if (previous.isNotEmpty() && earnedMedalIds.any { it !in previous }) {
            GitHubSoundEffects.play(context, "medal_unlocked", prefs.getBoolean("setting_sound_effects", true))
        }
        prefs.edit().putStringSet("earned_medals_seen", earnedMedalIds).apply()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = BlueTint)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("VLOTRIT medailles", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("${medals.count { it.third }} van ${medals.size} medailles verdiend · ${trips.size} ritten · ${totalKm.formatNl()} km", color = Muted, fontSize = 13.sp)
            }
        }
        medals.forEach { (icon, name, earned) ->
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (earned) CardSurface else Paper), elevation = CardDefaults.cardElevation(if (earned) 2.dp else 0.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(icon, fontSize = 30.sp)
                    Column(Modifier.weight(1f)) { Text(name, color = Ink, fontWeight = FontWeight.Bold); Text(if (earned) "Verdiend" else "Nog te verdienen", color = Muted, fontSize = 12.sp) }
                    if (earned) Text("✓", color = Forest, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StationsTab(context: Context, prefs: android.content.SharedPreferences) {
    var filter by remember { mutableStateOf("Alles") }
    var stations by remember { mutableStateOf(emptyList<NearbyStation>()) }
    // Always show a useful map, even before permission/location lookup succeeds.
    val netherlandsCenter = 52.1326 to 5.2913
    var center by remember { mutableStateOf<Pair<Double, Double>?>(netherlandsCenter) }
    var hasGpsCenter by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var permissionRefresh by remember { mutableIntStateOf(0) }
    var sortBy by remember { mutableStateOf("Afstand") }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var expandedStation by remember { mutableStateOf<String?>(null) }
    var e10Price by remember { mutableFloatStateOf(prefs.getFloat(KEY_PRICE, 2.092f)) }
    var e10Updated by remember { mutableLongStateOf(prefs.getLong(KEY_PRICE_UPDATED_AT, 0L)) }
    val scope = rememberCoroutineScope()
    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) permissionRefresh++
        else status = "Locatietoegang is nodig om stations in de buurt te vinden."
    }

    LaunchedEffect(permissionRefresh) {
        if (!hasLocation) {
                status = "Geef locatietoegang om stations in jouw buurt te zoeken."
        } else {
            loading = true; status = "Stations zoeken in de buurt…"
            try {
                val location = withContext(Dispatchers.IO) { currentLocation(context) }
                    ?: error("Geen actuele locatie gevonden. Zet locatie aan en probeer opnieuw.")
                center = location.latitude to location.longitude
                hasGpsCenter = true
                val nearby = withContext(Dispatchers.IO) { findNearbyStations(location.latitude, location.longitude) }
                val city = nearby.firstOrNull { it.city.isNotBlank() }?.city
                    ?: runCatching { withContext(Dispatchers.IO) { reverseGeocodeCity(location.latitude, location.longitude) } }.getOrNull().orEmpty()
                val broaderPrices = if (city.isNotBlank()) runCatching {
                    withContext(Dispatchers.IO) { fetchCommunityStationPrices(city, nearby) }
                }.getOrDefault(emptyMap()) else emptyMap()
                stations = nearby.map { station ->
                    val wider = broaderPrices[stationAddressKey(station.address)]
                    station.copy(priceE10 = wider?.e10, priceE5 = wider?.e5,
                        priceDiesel = wider?.diesel, priceCheckedAt = wider?.checkedAt ?: 0L,
                        priceSource = if (wider != null) "ANWB / DirectLease via HoeveelBenzine" else "")
                }
                status = if (stations.isEmpty()) "Geen stations binnen 5 km gevonden. Probeer de zoekstraal opnieuw." else "${stations.size} locaties gevonden binnen 5 km."
            } catch (e: Exception) { status = e.message ?: "Stations konden niet worden geladen." }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) {
        try {
            val result = withContext(Dispatchers.IO) { fetchE10Price().first }
            e10Price = result
            e10Updated = System.currentTimeMillis()
            prefs.edit().putFloat(KEY_PRICE, result).putLong(KEY_PRICE_UPDATED_AT, e10Updated).apply()
        } catch (_: Exception) { }
    }

    val visibleStations = remember(stations, filter) {
        when (filter) {
            "Tankstations" -> stations.filter { it.kind == "Tankstation" }
            "Laadpunten" -> stations.filter { it.kind == "Laadpunt" }
            else -> stations
        }
    }
    val sortedStations = remember(visibleStations, sortBy) {
        when (sortBy) {
            "Prijs laag-hoog" -> visibleStations.sortedWith(compareBy<NearbyStation> { it.priceE10 == null }.thenBy { it.priceE10 ?: Float.MAX_VALUE }.thenBy { it.distanceKm })
            "Prijs hoog-laag" -> visibleStations.sortedWith(compareBy<NearbyStation> { it.priceE10 == null }.thenByDescending { it.priceE10 ?: 0f }.thenBy { it.distanceKm })
            "Naam" -> visibleStations.sortedBy { it.name.lowercase(Locale.ROOT) }
            else -> visibleStations.sortedBy { it.distanceKm }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ANWB-gemiddelde E10", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${e10Price.euro()} per liter", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (e10Updated > 0L) Date(e10Updated).dateTime() else "Datum onbekend", color = Muted, fontSize = 10.sp)
                }
                Text("Pompprijzen zijn indicatief en komen uit ANWB/DirectLease; de prijsfeed wordt ongeveer drie keer per dag bijgewerkt. Niet ieder station heeft een prijs.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                TextButton(onClick = { openExternal(context, "https://hoeveelbenzine.nl/goedkoop-tanken") }) { Text("Bekijk prijsbron ↗", color = Forest, fontWeight = FontWeight.Bold) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Alles", "Tankstations", "Laadpunten").forEach { option ->
                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option, fontSize = 11.sp) })
            }
        }
        if (center != null) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StationMap(sortedStations, center!!, hasGpsCenter, Modifier.fillMaxWidth().height(245.dp))
                    Text("© OpenStreetMap contributors · tik op een markering voor details", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Text(status, color = if (status.startsWith("Geen") || status.startsWith("Locatie")) Color(0xFF9A5B16) else Muted, fontSize = 11.sp)
        Button(onClick = {
            GitHubSoundEffects.play(context, "button_click", prefs.getBoolean("setting_sound_effects", true))
            if (hasLocation) permissionRefresh++ else {
                val requested = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                locationLauncher.launch(requested.toTypedArray())
            }
        }, enabled = !loading, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Text(if (loading) "Ophalen..." else if (hasLocation) "Ververs stations en prijzen" else "Locatietoegang geven")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${sortedStations.size} locaties", color = Muted, fontSize = 12.sp)
            Box {
                OutlinedButton(onClick = { sortMenuOpen = true }) { Text("Sorteer: ${sortBy}") }
                DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                    listOf("Afstand", "Prijs laag-hoog", "Prijs hoog-laag", "Naam").forEach { choice ->
                        DropdownMenuItem(text = { Text(choice) }, onClick = { sortBy = choice; sortMenuOpen = false })
                    }
                }
            }
        }
        sortedStations.forEach { station ->
            val key = "${station.latitude},${station.longitude}"
            val expanded = expandedStation == key
            Card(Modifier.fillMaxWidth().clickable {
                expandedStation = if (expanded) null else key
                if (!expanded) GitHubSoundEffects.play(context, if (station.kind == "Tankstation") "station_selected" else "charger_selected", prefs.getBoolean("setting_sound_effects", true))
            },
                shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).background(if (station.kind == "Tankstation") Color(0xFFFFF2E7) else BlueTint, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                            Text(if (station.kind == "Tankstation") "T" else "⚡", color = if (station.kind == "Tankstation") Color(0xFFB76A2B) else Forest, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(station.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(station.address.ifBlank { station.kind }, color = Muted, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (station.priceE10 != null && station.kind == "Tankstation") station.priceE10.euro() else "—",
                                color = if (station.priceE10 != null) Forest else Muted, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            if (station.kind == "Tankstation") Text("E10 / liter", color = Muted, fontSize = 9.sp)
                            Text("${String.format(Locale("nl", "NL"), "%.1f", station.distanceKm)} km", color = Color(0xFF2563A6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (expanded) {
                        HorizontalDivider(color = Color(0xFFE5EBE5))
                        val fuelPrices = listOfNotNull(
                            station.priceE10?.let { "E10 ${it.euro()}/L" },
                            station.priceE5?.let { "E5/98 ${it.euro()}/L" },
                            station.priceDiesel?.let { "Diesel ${it.euro()}/L" }
                        ).joinToString(" · ")
                        Text(if (station.kind == "Tankstation") fuelPrices.ifBlank { "Geen prijs voor dit station in de prijsfeed." }
                            else station.details.ifBlank { "Laadpuntgegevens niet beschikbaar." }, color = Ink, fontSize = 12.sp)
                        if (fuelPrices.isNotBlank()) Text("Indicatieve prijzen · ANWB/DirectLease · gegevens opgehaald ${Date(station.priceCheckedAt).dateTime()}", color = Muted, fontSize = 10.sp)
                        Text("${station.name} · ${station.address.ifBlank { "Adres onbekend" }}", color = Muted, fontSize = 11.sp)
                        if (station.details.isNotBlank()) Text(station.details, color = Muted, fontSize = 11.sp)
                        if (station.openingHours.isNotBlank()) Text("Openingstijden: ${station.openingHours}", color = Muted, fontSize = 11.sp)
                        if (station.phone.isNotBlank()) Text("Telefoon: ${station.phone}", color = Muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { openStationNavigation(context, station) }) { Text("Navigeer", color = Forest) }
                            if (station.website.isNotBlank()) TextButton(onClick = { openExternal(context, station.website) }) { Text("Website", color = Forest) }
                            TextButton(onClick = { openAnwbStations(context) }) { Text("ANWB-prijs", color = Forest) }
                        }
                    }
                }
            }
        }
        if (!loading && stations.isEmpty()) Text("Geen locaties gevonden. Controleer locatietoegang en probeer opnieuw.", color = Muted, fontSize = 11.sp)

    }
}

private fun currentLocation(context: Context): Location? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return try {
        manager.getProviders(true).mapNotNull { provider -> manager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
    } catch (_: SecurityException) { null }
}

private fun findNearbyStations(latitude: Double, longitude: Double): List<NearbyStation> {
    val clauses = "node(around:5000,$latitude,$longitude)[amenity=fuel];way(around:5000,$latitude,$longitude)[amenity=fuel];" +
        "node(around:5000,$latitude,$longitude)[amenity=charging_station];way(around:5000,$latitude,$longitude)[amenity=charging_station];"
    val query = "[out:json][timeout:15];($clauses);out center tags;"
    val endpoints = listOf(
        "https://ovp.dresel.systems/api/interpreter",
        "https://overpass.private.coffee/api/interpreter",
        "https://overpass-api.de/api/interpreter"
    )
    var lastError = "geen antwoord"
    for (endpoint in endpoints) {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; doOutput = true; connectTimeout = 10000; readTimeout = 18000
            setRequestProperty("User-Agent", "VLOTRIT/1.19 (Android; https://github.com/Redglowmk3/vlotrit)")
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
        }
        try {
            connection.outputStream.use { it.write(("data=" + java.net.URLEncoder.encode(query, "UTF-8")).toByteArray(Charsets.UTF_8)) }
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) error("HTTP $responseCode")
            val elements = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).optJSONArray("elements") ?: JSONArray()
            return (0 until elements.length()).mapNotNull { i ->
                val item = elements.optJSONObject(i) ?: return@mapNotNull null
                val tags = item.optJSONObject("tags") ?: JSONObject()
                val kind = if (tags.optString("amenity") == "fuel") "Tankstation" else if (tags.optString("amenity") == "charging_station") "Laadpunt" else return@mapNotNull null
                val center = item.optJSONObject("center")
                val lat = if (item.has("lat")) item.optDouble("lat") else center?.optDouble("lat") ?: Double.NaN
                val lon = if (item.has("lon")) item.optDouble("lon") else center?.optDouble("lon") ?: Double.NaN
                if (lat.isNaN() || lon.isNaN()) return@mapNotNull null
                val displayName = tags.optString("name").ifBlank { tags.optString("brand").ifBlank { tags.optString("operator").ifBlank { kind } } }
                val address = listOf(tags.optString("addr:street"), tags.optString("addr:housenumber"), tags.optString("addr:city"))
                    .filter { it.isNotBlank() }.joinToString(" ")
                val details = if (kind == "Laadpunt") listOf(tags.optString("socket:type2").takeIf { it.isNotBlank() }?.let { "Type 2 $it" },
                    tags.optString("socket:ccs").takeIf { it.isNotBlank() }?.let { "CCS $it" }, tags.optString("capacity").takeIf { it.isNotBlank() })
                    .filterNotNull().joinToString(" · ") else tags.optString("fuel:e10").takeIf { it.isNotBlank() }?.let { "E10: $it" }.orEmpty()
                val distance = FloatArray(1)
                Location.distanceBetween(latitude, longitude, lat, lon, distance)
                NearbyStation(displayName, kind, address, lat, lon, distance[0] / 1000.0, details,
                    website = tags.optString("website"), phone = tags.optString("phone"), openingHours = tags.optString("opening_hours"), city = tags.optString("addr:city"))
            }.distinctBy { "${it.latitude},${it.longitude}" }.sortedBy { it.distanceKm }.take(40)
        } catch (e: Exception) {
            lastError = e.message ?: "onbekende fout"
        } finally { connection.disconnect() }
    }
    error("Stations zoeken is tijdelijk niet beschikbaar. Laatste fout: $lastError")
}

private fun openAnwbStations(context: Context) {
    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.anwb.nl/auto/brandstof/goedkoopste-tankstation"))) }
    catch (_: Exception) { }
}

private data class AnwbStationPrice(val address: String, val price: Float)
private data class CommunityFuelPrice(val e10: Float? = null, val e5: Float? = null, val diesel: Float? = null, val checkedAt: Long = 0L)

private fun normalizeStationAddress(value: String): String = value.lowercase(Locale.ROOT)
    .replace(Regex("[^a-z0-9]+"), " ").trim().replace(Regex("\\s+"), " ")

private fun stationAddressKey(value: String): String {
    val clean = normalizeStationAddress(value)
    val parts = clean.split(' ').filter { it.isNotBlank() }
    if (parts.size < 2) return clean
    val houseIndex = parts.indexOfFirst { it.any(Char::isDigit) }
    return if (houseIndex > 0) parts.take(houseIndex + 1).joinToString(" ") else parts.take(2).joinToString(" ")
}

private fun reverseGeocodeCity(latitude: Double, longitude: Double): String {
    val url = URL("https://nominatim.openstreetmap.org/reverse?format=jsonv2&zoom=10&addressdetails=1&lat=$latitude&lon=$longitude")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 9000; readTimeout = 10000
        setRequestProperty("User-Agent", "VLOTRIT Android personal vehicle-cost app")
    }
    return try {
        val address = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).optJSONObject("address") ?: return ""
        listOf("city", "town", "village", "municipality", "hamlet").firstNotNullOfOrNull { key -> address.optString(key).takeIf { it.isNotBlank() } }.orEmpty()
    } finally { connection.disconnect() }
}

private fun fetchCommunityStationPrices(city: String, stations: List<NearbyStation>): Map<String, CommunityFuelPrice> {
    val slug = normalizeStationAddress(city).replace(' ', '-')
    val url = URL("https://hoeveelbenzine.nl/goedkoop-tanken/$slug")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000; readTimeout = 15000
        setRequestProperty("User-Agent", "VLOTRIT Android personal vehicle-cost app")
    }
    return try {
        val html = connection.inputStream.bufferedReader().use { it.readText() }
        val plain = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString().replace('\u00a0', ' ')
        val result = mutableMapOf<String, CommunityFuelPrice>()
        val pattern = Regex("(?i)(Euro\\s*95\\s*(?:\\(E10\\))?|Super\\s*Plus\\s*98|Euro\\s*98|Diesel(?:\\s*\\(B7\\))?)[^€\\n]{0,70}€\\s*([0-9]+[,.][0-9]{2,3})")
        pattern.findAll(plain).forEach { match ->
            val price = match.groupValues[2].replace(',', '.').toFloatOrNull() ?: return@forEach
            val before = plain.substring((match.range.first - 650).coerceAtLeast(0), match.range.first)
            val normalizedBefore = normalizeStationAddress(before)
            val owner = stations.mapNotNull { station ->
                val key = stationAddressKey(station.address)
                val position = if (key.length >= 5) normalizedBefore.lastIndexOf(key) else -1
                if (position < 0) null else Triple(station, key, position)
            }.maxByOrNull { it.third }?.first ?: return@forEach
            val key = stationAddressKey(owner.address)
            val prior = result[key] ?: CommunityFuelPrice()
            val product = match.groupValues[1].lowercase(Locale.ROOT)
            result[key] = when {
                product.contains("diesel") -> prior.copy(diesel = price, checkedAt = System.currentTimeMillis())
                product.contains("98") -> prior.copy(e5 = price, checkedAt = System.currentTimeMillis())
                else -> prior.copy(e10 = price, checkedAt = System.currentTimeMillis())
            }
        }
        result
    } finally { connection.disconnect() }
}

private fun fetchAnwbStationPrices(): List<AnwbStationPrice> {
    val connection = (URL("https://www.anwb.nl/auto/brandstof/goedkoopste-tankstation").openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000; readTimeout = 15000
        setRequestProperty("User-Agent", "VLOTRIT Android app (https://github.com/Redglowmk3/vlotrit)")
    }
    return try {
        val html = connection.inputStream.bufferedReader().use { it.readText() }
        val plain = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString()
            .replace('\u00a0', ' ').replace(Regex("[ \\t]+"), " ")
        val blocks = Regex("(?is)(?:Zuid-Holland|Noord-Holland|Noord-Brabant|Gelderland|Utrecht|Overijssel|Limburg|Friesland|Groningen|Drenthe|Flevoland|Zeeland) top 3(.*?)(?=(?:Zuid-Holland|Noord-Holland|Noord-Brabant|Gelderland|Utrecht|Overijssel|Limburg|Friesland|Groningen|Drenthe|Flevoland|Zeeland) top 3|Brandstofprijzen)")
        blocks.findAll(plain).flatMap { block ->
            val rowRegex = Regex("(?is)(?:^|\\n)\\s*[1-3]\\s+(.{3,180}?)\\s+Bekijk op de kaart.*?Brandstofprijs\\s*\\(€\\s*/\\s*liter\\)\\s*([0-9]+,[0-9]{2,3})")
            rowRegex.findAll(block.groupValues[1]).mapNotNull { row ->
                val address = row.groupValues[1].trim().replace(Regex("\\s+"), " ")
                val price = row.groupValues[2].replace(',', '.').toFloatOrNull()
                if (address.isBlank() || price == null) null else AnwbStationPrice(address, price)
            }
        }.toList()
    } finally { connection.disconnect() }
}

private fun openStationNavigation(context: Context, station: NearbyStation) {
    val label = Uri.encode(station.name + " " + station.address)
    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$label&mode=d"))) }
    catch (_: Exception) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${station.latitude},${station.longitude}?q=$label"))) }
        catch (_: Exception) { }
    }
}

private fun openExternal(context: Context, value: String) {
    val url = if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
}

@Composable
private fun StationMap(stations: List<NearbyStation>, center: Pair<Double, Double>, hasGpsCenter: Boolean, modifier: Modifier = Modifier) {
    val markers = remember(stations) {
        JSONArray().apply { stations.forEach { station -> put(JSONObject().put("lat", station.latitude).put("lon", station.longitude)
            .put("name", station.name).put("kind", station.kind).put("address", station.address).put("details", station.details)
            .put("priceE10", station.priceE10 ?: JSONObject.NULL)) } }.toString()
    }
    val script = remember(markers, center, hasGpsCenter) {
        """window.initVlotritMap=function(){try{
            const stations=$markers,me=[${center.first},${center.second}];
            const map=new maplibregl.Map({container:'map',style:'https://tiles.openfreemap.org/styles/liberty',center:[me[1],me[0]],zoom:10,attributionControl:true});
            map.addControl(new maplibregl.NavigationControl({showCompass:false}),'top-right');
            map.on('error',()=>document.getElementById('map-error').style.display='block');
            const points=[[me[1],me[0]]];
            new maplibregl.Marker({color:'#14395f'}).setLngLat([me[1],me[0]]).setPopup(new maplibregl.Popup().setText('Jouw locatie')).addTo(map);
            stations.forEach(s=>{const point=[s.lon,s.lat];points.push(point);const popup=document.createElement('div');popup.textContent=[s.name,s.kind,s.address,s.priceE10?'E10 EUR '+Number(s.priceE10).toFixed(3)+'/L':'',s.details].filter(Boolean).join(' | ');new maplibregl.Marker({color:s.kind==='Tankstation'?'#ef8a3c':'#1883bd'}).setLngLat(point).setPopup(new maplibregl.Popup({offset:24}).setDOMContent(popup)).addTo(map)});
            map.on('load',()=>{document.getElementById('map-error').style.display='none';if(!${hasGpsCenter}&&stations.length===0)map.setZoom(7);else if(points.length>1){const bounds=points.reduce((b,p)=>b.extend(p),new maplibregl.LngLatBounds(points[0],points[0]));map.fitBounds(bounds,{padding:35,maxZoom:15})}});
            setTimeout(()=>map.resize(),350);setTimeout(()=>{if(!map.isStyleLoaded())document.getElementById('map-error').style.display='block'},15000);
        }catch(e){document.getElementById('map-error').style.display='block'}};"""
    }
    MapWebView(script, modifier)
}

private fun loadMapHtml(context: Context, script: String): String =
    """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"><link rel="stylesheet" href="https://unpkg.com/maplibre-gl@5/dist/maplibre-gl.css"><style>html,body,#map{width:100%;height:100%;margin:0;padding:0;background:#eef3f7}body{overflow:hidden}.maplibregl-ctrl-attrib{font:10px sans-serif}#map-error{display:none;position:absolute;z-index:5;left:12px;right:12px;bottom:12px;background:#fff;padding:10px 12px;border-radius:10px;color:#773d2b;font:13px sans-serif;box-shadow:0 2px 8px #0003}</style></head><body><div id="map"></div><div id="map-error">Kaart niet geladen. Controleer je internetverbinding en probeer opnieuw.</div><script>$script</script><script>(function(){const urls=['https://unpkg.com/maplibre-gl@5/dist/maplibre-gl.js','https://cdn.jsdelivr.net/npm/maplibre-gl@5/dist/maplibre-gl.js'];let i=0;function next(){if(i>=urls.length){document.getElementById('map-error').style.display='block';return}const s=document.createElement('script');s.src=urls[i++];s.onload=()=>{if(window.maplibregl)window.initVlotritMap();else next()};s.onerror=next;document.head.appendChild(s)}next()})();</script></body></html>"""

@Composable
private fun MapWebView(script: String, modifier: Modifier, onMapReady: () -> Unit = {}, onMapFailed: () -> Unit = {}) {
    val context = LocalContext.current
    val html = remember(context, script) { loadMapHtml(context, script) }
    val latestOnMapReady by rememberUpdatedState(onMapReady)
    val latestOnMapFailed by rememberUpdatedState(onMapFailed)
    AndroidView(modifier = modifier, factory = { ctx ->
        WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            val webViewAgent = android.webkit.WebSettings.getDefaultUserAgent(ctx)
            settings.userAgentString = "$webViewAgent VLOTRIT/1.27 (+https://github.com/Redglowmk3/vlotrit)"
            addJavascriptInterface(object {
                @JavascriptInterface fun ready() { latestOnMapReady() }
                @JavascriptInterface fun failed() { latestOnMapFailed() }
            }, "VlotritBridge")
            webViewClient = WebViewClient()
            setBackgroundColor(android.graphics.Color.rgb(238, 243, 247))
        }
    }, update = { web ->
        if (web.tag != script) {
            web.tag = script
            web.loadDataWithBaseURL("https://tiles.openfreemap.org/", html, "text/html", "UTF-8", null)
        }
    })
}

private data class PlannedRoute(val km: Double, val origin: String, val destination: String, val geometry: String, val roundTrip: Boolean = false, val stops: List<String> = emptyList())
private data class PlannerFavorite(val id: Long, val name: String, val origin: String, val destination: String, val via: List<String>, val roundTrip: Boolean)

private fun readPlannerFavorites(prefs: android.content.SharedPreferences): List<PlannerFavorite> = try {
    val a = JSONArray(prefs.getString("planner_favorites", "[]"))
    (0 until a.length()).map { i -> a.getJSONObject(i).let { o -> PlannerFavorite(o.optLong("id"), o.optString("name"), o.optString("origin"), o.optString("destination"), (o.optJSONArray("via") ?: JSONArray()).let { v -> (0 until v.length()).map { v.optString(it) } }, o.optBoolean("roundTrip")) } }
} catch (_: Exception) { emptyList() }

private fun writePlannerFavorites(prefs: android.content.SharedPreferences, rows: List<PlannerFavorite>) {
    val a = JSONArray(); rows.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("origin", it.origin).put("destination", it.destination).put("via", JSONArray(it.via)).put("roundTrip", it.roundTrip)) }
    val addresses = rows.flatMap { listOf(it.origin, it.destination) + it.via }
        .map(String::trim).filter(String::isNotBlank).distinctBy { it.lowercase(Locale.ROOT) }
    prefs.edit().putString("planner_favorites", a.toString())
        .putString("planner_saved_addresses", JSONArray(addresses).toString()).apply()
}

private fun readPlannerSavedAddresses(prefs: android.content.SharedPreferences): List<String> {
    val explicit = runCatching {
        val saved = JSONArray(prefs.getString("planner_saved_addresses", "[]"))
        (0 until saved.length()).map { saved.optString(it).trim() }
    }.getOrDefault(emptyList())
    val fromRoutes = readPlannerFavorites(prefs).flatMap { listOf(it.origin, it.destination) + it.via }
    return (explicit + fromRoutes).map(String::trim).filter(String::isNotBlank).distinctBy { it.lowercase(Locale.ROOT) }
}

@Composable
private fun RoutePlanner(context: Context, prefs: android.content.SharedPreferences, vehicle: VehicleProfile) {
    LaunchedEffect(Unit) { GitHubSoundEffects.play(context, "planner_opened", prefs.getBoolean("setting_sound_effects", true)) }
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var viaPoints by remember { mutableStateOf(listOf<String>()) }
    var roundTrip by remember { mutableStateOf(false) }
    var electric by remember(vehicle.id) { mutableStateOf(vehicle.electric) }
    val consumptionFormat = prefs.getString(KEY_CONSUMPTION_FORMAT, "per100") ?: "per100"
    var fuelConsumption by remember(vehicle.id, consumptionFormat) { mutableStateOf(consumptionToInput(if (!vehicle.electric) vehicle.consumption else prefs.getFloat(KEY_CONSUMPTION, 11f), false, consumptionFormat)) }
    var fuelPrice by remember(vehicle.id) { mutableStateOf((if (!vehicle.electric) vehicle.price else prefs.getFloat(KEY_PRICE, 2.092f)).formatPrice()) }
    var electricConsumption by remember(vehicle.id) { mutableStateOf((if (vehicle.electric) vehicle.consumption else prefs.getFloat(KEY_ELECTRIC_CONSUMPTION, 18f)).formatInput()) }
    var electricPrice by remember(vehicle.id) { mutableStateOf((if (vehicle.electric) vehicle.price else prefs.getFloat(KEY_ELECTRIC_PRICE, 0.30f)).formatPrice()) }
    var includeDepreciation by remember(vehicle.id) { mutableStateOf(vehicle.depreciationEnabled) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<PlannedRoute?>(null) }
    var favorites by remember { mutableStateOf(readPlannerFavorites(prefs)) }
    var savedAddresses by remember { mutableStateOf(readPlannerSavedAddresses(prefs)) }
    var favoriteName by remember { mutableStateOf("") }
    var favoriteStatus by remember { mutableStateOf("") }
    var routeFavoriteMenu by remember { mutableStateOf(false) }
    var showOriginFavorites by remember { mutableStateOf(false) }
    var showDestinationFavorites by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val currentLocationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            scope.launch {
                try {
                    val place = withContext(Dispatchers.IO) { getCurrentAddress(context) }
                    origin = place; result = null; favoriteStatus = "Startlocatie ingesteld op je huidige locatie."
                } catch (e: Exception) { favoriteStatus = e.message ?: "Je huidige locatie kon niet worden bepaald." }
            }
        } else favoriteStatus = "Locatietoegang is nodig om je huidige locatie te gebruiken."
    }
    val consumption = if (electric) (electricConsumption.toFloatOrNull() ?: 18f) else (consumptionFromInput(fuelConsumption, false, consumptionFormat) ?: 11f)
    val price = (if (electric) electricPrice else fuelPrice).toFloatOrNull() ?: if (electric) 0.30f else 2.092f
    val perKm = consumption * price / 100f

    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Route plannen", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (favorites.isNotEmpty()) {
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { routeFavoriteMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("Kies opgeslagen routefavoriet", maxLines = 1) }
                    DropdownMenu(expanded = routeFavoriteMenu, onDismissRequest = { routeFavoriteMenu = false }) {
                        favorites.forEach { fav -> DropdownMenuItem(text = { Column { Text(fav.name); Text("${fav.origin} → ${fav.destination}", color = Muted, fontSize = 11.sp) } }, onClick = {
                            origin = fav.origin; destination = fav.destination; viaPoints = fav.via; roundTrip = fav.roundTrip; result = null; routeFavoriteMenu = false
                            GitHubSoundEffects.play(context, "route_favorite_selected", prefs.getBoolean("setting_sound_effects", true))
                        }) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(origin, { origin = it; result = null }, modifier = Modifier.weight(1f), label = { Text("Beginlocatie") }, singleLine = true, shape = RoundedCornerShape(13.dp))
                IconButton(onClick = { GitHubSoundEffects.play(context, "button_click", prefs.getBoolean("setting_sound_effects", true)); favorites = readPlannerFavorites(prefs); savedAddresses = readPlannerSavedAddresses(prefs); showOriginFavorites = true }) {
                    Text("▼", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasLocation) scope.launch { try { origin = withContext(Dispatchers.IO) { getCurrentAddress(context) }; result = null; favoriteStatus = "Startlocatie ingesteld op je huidige locatie." } catch (e: Exception) { favoriteStatus = e.message ?: "Locatie niet beschikbaar." } }
                    else currentLocationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }, modifier = Modifier.weight(1f)) { Text("Mijn locatie") }
                OutlinedButton(onClick = {
                    if (origin.isBlank() || destination.isBlank()) favoriteStatus = "Vul eerst een begin- en eindlocatie in."
                    else { val f = PlannerFavorite(System.currentTimeMillis(), favoriteName.ifBlank { "$origin → $destination" }, origin.trim(), destination.trim(), viaPoints.filter { it.isNotBlank() }, roundTrip); favorites = listOf(f) + favorites; writePlannerFavorites(prefs, favorites); savedAddresses = readPlannerSavedAddresses(prefs); GitHubSoundEffects.play(context, "favorite_saved", prefs.getBoolean("setting_sound_effects", true)); favoriteStatus = "Route opgeslagen bij favorieten."; favoriteName = "" }
                }, modifier = Modifier.weight(1f)) { Text("Bewaar favoriet") }
            }
            OutlinedTextField(favoriteName, { favoriteName = it }, Modifier.fillMaxWidth(), label = { Text("Naam favoriet (optioneel)") }, singleLine = true)
            if (favoriteStatus.isNotBlank()) Text(favoriteStatus, color = Forest, fontSize = 12.sp)
            if (favorites.isNotEmpty()) {
                Text("Favorieten", color = Ink, fontWeight = FontWeight.SemiBold)
                favorites.forEach { fav -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { origin = fav.origin; destination = fav.destination; viaPoints = fav.via; roundTrip = fav.roundTrip; result = null }, modifier = Modifier.weight(1f)) { Text(fav.name, maxLines = 1) }
                    TextButton(onClick = { favorites = favorites.filterNot { it.id == fav.id }; writePlannerFavorites(prefs, favorites) }) { Text("Verwijder") }
                } }
            }
            viaPoints.forEachIndexed { index, point ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(point, { value -> viaPoints = viaPoints.toMutableList().also { it[index] = value }; result = null },
                        modifier = Modifier.weight(1f), label = { Text("Tussenstop ${index + 1}") }, singleLine = true, shape = RoundedCornerShape(13.dp))
                    TextButton(onClick = { viaPoints = viaPoints.filterIndexed { i, _ -> i != index }; result = null }) { Text("Weg") }
                }
            }
            TextButton(onClick = { viaPoints = viaPoints + ""; result = null }, enabled = viaPoints.size < 6) { Text("+ Tussenstop toevoegen", color = Forest) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(destination, { destination = it; result = null }, modifier = Modifier.weight(1f), label = { Text("Eindlocatie") }, singleLine = true, shape = RoundedCornerShape(13.dp))
                IconButton(onClick = { GitHubSoundEffects.play(context, "button_click", prefs.getBoolean("setting_sound_effects", true)); favorites = readPlannerFavorites(prefs); savedAddresses = readPlannerSavedAddresses(prefs); showDestinationFavorites = true }) {
                    Text("▼", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = roundTrip, onCheckedChange = { roundTrip = it; result = null })
                Text("Retour (terug naar beginlocatie)", color = Ink, fontSize = 13.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = !electric, onClick = { electric = false; result = null }, label = { Text(if (vehicle.electric) "E10" else vehicle.fuelType) })
                FilterChip(selected = electric, onClick = { electric = true; result = null }, label = { Text("EV") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericField(if (electric) "Stroomverbruik" else "Benzineverbruik", if (electric) electricConsumption else fuelConsumption,
                    { if (electric) electricConsumption = it else fuelConsumption = it; result = null },
                    consumptionUnit(electric, consumptionFormat), Modifier.weight(1f), enabled = true)
                NumericField("Prijs", if (electric) electricPrice else fuelPrice,
                    { if (electric) electricPrice = it else fuelPrice = it; result = null },
                    if (electric) "€/kWh" else "€/L", Modifier.weight(1f), enabled = true)
            }
            Text("Deze plannerwaarden zijn apart van je ritinstellingen.", color = Muted, fontSize = 11.sp)
            Text("Rekent met ${consumption.formatNl()} ${if (electric) "kWh/100 km" else "L/100 km"} en ${price.euro()} per ${if (electric) "kWh" else "L"}.", color = Muted, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includeDepreciation, onCheckedChange = { includeDepreciation = it })
                Text("Afschrijving meenemen (${vehicle.depreciationPerKm.euro()}/km)", color = Ink, fontSize = 13.sp)
            }
            Button(onClick = {
                GitHubSoundEffects.play(context, "button_click", prefs.getBoolean("setting_sound_effects", true))
                loading = true; error = ""; result = null
                scope.launch {
                    try { result = withContext(Dispatchers.IO) { fetchPlannedRoute(origin, viaPoints.filter { it.isNotBlank() }, destination, roundTrip) }; GitHubSoundEffects.play(context, "route_ready", prefs.getBoolean("setting_sound_effects", true)) }
                    catch (e: Exception) { error = e.message ?: "Route kon niet worden berekend." }
                    finally { loading = false }
                }
            }, enabled = !loading && origin.isNotBlank() && destination.isNotBlank(), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                Text(if (loading) "Route ophalen…" else "Bereken kilometers en kosten")
            }
            if (error.isNotBlank()) Text(error, color = Color(0xFF9C422D), fontSize = 12.sp)
            result?.let { planned ->
                val energy = planned.km * perKm
                val depreciation = if (includeDepreciation) planned.km * vehicle.depreciationPerKm else 0.0
                HorizontalDivider(color = Color(0xFFE5EBE5))
                Text("${String.format(Locale("nl", "NL"), "%.1f", planned.km)} km", color = Forest, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text("${planned.origin}  →  ${planned.destination}${if (planned.roundTrip) "  →  terug" else ""}", color = Muted, fontSize = 12.sp)
                if (planned.stops.isNotEmpty()) Text("Tussenstops: ${planned.stops.joinToString(" · ")}", color = Muted, fontSize = 11.sp)
                HistoryDetailLine(if (electric) "Geschatte stroomkosten" else "Geschatte brandstofkosten", energy.toFloat().euro())
                if (includeDepreciation) HistoryDetailLine("Afschrijving", depreciation.toFloat().euro())
                HistoryDetailLine("Totaal", (energy + depreciation).toFloat().euro())
                Text("Voorgestelde route", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                RouteMap(planned.geometry, Modifier.fillMaxWidth().height(190.dp))
                Text("Routekaart opgebouwd uit de GPS-track in het GPX-bestand.", color = Muted, fontSize = 10.sp)
                OutlinedButton(onClick = { sharePdf(context, "VLOTRIT-routeplan.pdf", "VLOTRIT routeplan", listOf("${planned.origin} → ${planned.destination}", "Afstand: ${String.format(Locale("nl", "NL"), "%.1f", planned.km)} km", "Voertuig: ${vehicle.name} (${if (electric) "EV" else vehicle.fuelType})", "Gemiddeld verbruik: ${consumption.formatNl()} ${if (electric) "kWh/100 km" else "L/100 km"}", "Energieprijs: ${price.euro()} per ${if (electric) "kWh" else "L"}", "Energiekosten: ${energy.toFloat().euro()}", if (includeDepreciation) "Afschrijving: ${depreciation.toFloat().euro()}" else "Afschrijving: uit", "Totale kosten: ${(energy + depreciation).toFloat().euro()}", if (planned.stops.isNotEmpty()) "Tussenstops: ${planned.stops.joinToString(", ")}" else "")) }, modifier = Modifier.fillMaxWidth()) { Text("Deel of print routeplan") }
                Text("Indicatie voor eigen gebruik. Verkeersdrukte en gekozen route kunnen de afstand en kosten veranderen.", color = Muted, fontSize = 11.sp)
            }
        }
    }
    if (showOriginFavorites || showDestinationFavorites) {
        val selectingOrigin = showOriginFavorites
        AlertDialog(
            onDismissRequest = { showOriginFavorites = false; showDestinationFavorites = false },
            title = { Text(if (selectingOrigin) "Kies favoriete vertrekplek" else "Kies favoriete aankomstplek") },
            text = {
                if (savedAddresses.isEmpty()) {
                    Text("Je hebt nog geen adressen opgeslagen. Sla eerst een route op als favoriet.", color = Muted)
                } else {
                    Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                        savedAddresses.forEach { address ->
                            TextButton(
                                onClick = {
                                    if (selectingOrigin) origin = address else destination = address
                                    result = null
                                    showOriginFavorites = false
                                    showDestinationFavorites = false
                                    GitHubSoundEffects.play(context, "route_favorite_selected", prefs.getBoolean("setting_sound_effects", true))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(address, modifier = Modifier.fillMaxWidth(), color = Ink)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOriginFavorites = false; showDestinationFavorites = false }) { Text("Sluiten") }
            }
        )
    }
}

private fun fetchPlannedRoute(origin: String, via: List<String>, destination: String, roundTrip: Boolean): PlannedRoute {
    val searches = listOf(origin) + via + destination
    val locations = mutableListOf<Triple<Double, Double, String>>()
    searches.forEachIndexed { index, query ->
        if (index > 0) Thread.sleep(1100)
        val previous = locations.lastOrNull()?.let { it.second to it.first }
        locations += geocodePlace(query, previous)
    }
    if (roundTrip) locations += locations.first()
    val coordinates = locations.joinToString(";") { "${it.first},${it.second}" }
    val url = URL("https://router.project-osrm.org/route/v1/driving/$coordinates?overview=full&geometries=geojson")
    val response = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000; readTimeout = 12000; setRequestProperty("User-Agent", "Vlotrit Android personal route planner")
    }
    return try {
        val json = JSONObject(response.inputStream.bufferedReader().use { it.readText() })
        val route = json.optJSONArray("routes")?.optJSONObject(0) ?: error("Geen autoroute gevonden tussen deze locaties.")
        val coords = route.optJSONObject("geometry")?.optJSONArray("coordinates") ?: error("Routekaart kon niet worden geladen.")
        val geometry = (0 until coords.length()).mapNotNull { i ->
            val pair = coords.optJSONArray(i) ?: return@mapNotNull null
            val lon = pair.optDouble(0, Double.NaN); val lat = pair.optDouble(1, Double.NaN)
            if (lat.isNaN() || lon.isNaN()) null else "$lat,$lon"
        }.joinToString(";")
        val destinationIndex = if (roundTrip) locations.lastIndex - 1 else locations.lastIndex
        PlannedRoute(route.getDouble("distance") / 1000.0, locations.first().third,
            locations[destinationIndex].third, geometry, roundTrip, locations.subList(1, destinationIndex).map { it.third })
    } finally { response.disconnect() }
}

private fun geocodePlace(query: String, near: Pair<Double, Double>? = null): Triple<Double, Double, String> {
    val explicitCountry = Regex("(?i)(Nederland|Netherlands|Duitsland|Germany|Belgi[eë]|Belgium|Frankrijk|France|Luxemburg|Luxembourg|\\bDE\\b|\\bBE\\b|\\bFR\\b|\\bLU\\b)").containsMatchIn(query)
    val localQuery = if (explicitCountry) query else "$query, Nederland"
    val encoded = java.net.URLEncoder.encode(localQuery, "UTF-8")
    val countryFilter = if (explicitCountry && !Regex("(?i)(Nederland|Netherlands)").containsMatchIn(query)) "" else "&countrycodes=nl"
    val url = URL("https://nominatim.openstreetmap.org/search?format=jsonv2&limit=20&addressdetails=1&accept-language=nl$countryFilter&q=$encoded")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000; readTimeout = 12000
        setRequestProperty("User-Agent", "VLOTRIT Android/1.27 (https://github.com/Redglowmk3/vlotrit)")
        setRequestProperty("Accept", "application/json")
    }
    return try {
        val results = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
        val candidates = (0 until results.length()).mapNotNull { index ->
            val candidate = results.optJSONObject(index) ?: return@mapNotNull null
            val lon = candidate.optDouble("lon", Double.NaN); val lat = candidate.optDouble("lat", Double.NaN)
            if (!lon.isFinite() || !lat.isFinite()) null else Triple(lon, lat, candidate.optString("display_name", query))
        }
        val chosen = if (near == null) candidates.firstOrNull() else candidates.minByOrNull { candidate ->
            val result = FloatArray(1)
            Location.distanceBetween(near.first, near.second, candidate.second, candidate.first, result)
            result[0]
        }
        chosen ?: error("Geen Nederlandse plaats gevonden voor $query. Voeg eventueel een provincie of land toe.")
    } finally { connection.disconnect() }
}

@Composable
private fun TripHistory(context: Context, prefs: android.content.SharedPreferences, trips: List<TripRecord>, selectedId: Long?, activeProfile: VehicleProfile,
    profiles: List<VehicleProfile>, onSelect: (Long?) -> Unit, onTripsChanged: (List<TripRecord>) -> Unit, onApplyAverage: (Float) -> Unit) {
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var registrationCheck by remember { mutableStateOf<List<String>?>(null) }
    var registrationTrips by remember { mutableStateOf<List<TripRecord>>(emptyList()) }
    var typeFilter by remember { mutableStateOf("Alle") }
    var categoryFilter by remember { mutableStateOf("Alle") }
    var vehicleFilter by remember { mutableStateOf("Alle voertuigen") }
    var vehicleMenu by remember { mutableStateOf(false) }
    var monthFilter by remember { mutableStateOf("") }
    var yearFilter by remember { mutableStateOf(SimpleDateFormat("yyyy", Locale.US).format(Date())) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredTrips = trips.filter { trip ->
        val typeOk = typeFilter == "Alle" || (typeFilter == "EV") == trip.electric
        val date = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(trip.stoppedAt))
        val monthOk = monthFilter.isBlank() || date == monthFilter.trim()
        val yearOk = yearFilter.isBlank() || date.startsWith(yearFilter.trim())
        val textOk = searchQuery.isBlank() || trip.name.contains(searchQuery.trim(), true) || trip.vehicleName.contains(searchQuery.trim(), true)
        typeOk && monthOk && yearOk && textOk && (categoryFilter == "Alle" || trip.category == categoryFilter) &&
            (vehicleFilter == "Alle voertuigen" || trip.vehicleId == profiles.firstOrNull { it.name == vehicleFilter }?.id)
    }
    val totalKm = filteredTrips.sumOf { it.distanceKm.toDouble() }.toFloat()
    val totalCost = filteredTrips.sumOf { it.cost.toDouble() }.toFloat()
    val measuredTrips = trips.filter { it.vehicleId == activeProfile.id && fuelTypeLabel(it.fuelType) == fuelTypeLabel(activeProfile.fuelType) && it.actualEnergy != null && it.distanceKm > 0f }
    val measuredAverage = measuredTrips.takeIf { it.size >= 3 }?.let { group ->
        group.sumOf { it.actualEnergy!!.toDouble() } * 100.0 / group.sumOf { it.distanceKm.toDouble() }
    }?.toFloat()
    Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Ritgeschiedenis", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("${trips.size} ritten opgeslagen", color = Muted, fontSize = 12.sp)
                }
                TextButton(onClick = { selectionMode = !selectionMode; selectedIds = emptySet() }) {
                    Text(if (selectionMode) "Annuleren" else "Selecteer", color = Forest)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Alle", "Brandstof", "EV").forEach { option ->
                    FilterChip(selected = typeFilter == option, onClick = { typeFilter = option }, label = { Text(option) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Alle", "Privé", "Zakelijk").forEach { option ->
                    FilterChip(selected = categoryFilter == option, onClick = { categoryFilter = option }, label = { Text(option) })
                }
            }
            Box {
                OutlinedButton(onClick = { vehicleMenu = true }) { Text("Voertuig: $vehicleFilter") }
                DropdownMenu(expanded = vehicleMenu, onDismissRequest = { vehicleMenu = false }) {
                    (listOf("Alle voertuigen") + profiles.map { it.name }).distinct().forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { vehicleFilter = name; vehicleMenu = false }) }
                }
            }
            OutlinedTextField(searchQuery, { searchQuery = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Zoek op label of notitie") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(monthFilter, { monthFilter = it }, modifier = Modifier.weight(1f), label = { Text("Maand (YYYY-MM)") }, singleLine = true)
                OutlinedTextField(yearFilter, { yearFilter = it }, modifier = Modifier.weight(0.7f), label = { Text("Jaar") }, singleLine = true)
            }
            Text("${filteredTrips.size} ritten · ${totalKm.formatNl()} km · totaal ${totalCost.euro()}", color = Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            if (filteredTrips.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedButton(onClick = { shareCsvOverview(context, filteredTrips) }, modifier = Modifier.weight(1f)) { Text("Deel CSV") }
                OutlinedButton(onClick = { shareTripsPdf(context, filteredTrips, "VLOTRIT overzicht") }, modifier = Modifier.weight(1f)) { Text("Deel PDF") }
            }
            if (filteredTrips.isNotEmpty()) OutlinedButton(onClick = {
                registrationTrips = filteredTrips
                registrationCheck = checkRegistrationCompleteness(filteredTrips, profiles)
            }, modifier = Modifier.fillMaxWidth()) { Text("Exporteer rittenregistratie (.zip)") }
            if (filteredTrips.isNotEmpty()) OutlinedButton(onClick = {
                val incomplete = filteredTrips.filter { trip ->
                    val profile = profiles.firstOrNull { it.id == trip.vehicleId }
                    trip.startLocation.isBlank() || trip.endLocation.isBlank() ||
                        trip.vehicleName.isBlank() && profile?.name.isNullOrBlank() ||
                        trip.category == "Zakelijk" && (trip.name.isBlank() || trip.privateDetourKm == null)
                }
                selectedIds = incomplete.map { it.id }.toSet()
                selectionMode = true
                registrationTrips = incomplete
                registrationCheck = checkRegistrationCompleteness(filteredTrips, profiles)
            }, modifier = Modifier.fillMaxWidth()) { Text("Einde-van-de-maand-paniekknop · controleer ontbrekende gegevens") }
            measuredAverage?.let { average ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BlueTint), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Gemeten gemiddelde over ${measuredTrips.size} ritten: ${average.formatNl()} ${if (activeProfile.electric) "kWh/100 km" else "L/100 km"}.", color = Ink, fontSize = 12.sp)
                        Text("Dit gebruikt alleen ritten waarvoor je het werkelijk verbruik hebt ingevuld.", color = Muted, fontSize = 11.sp)
                        TextButton(onClick = { onApplyAverage(average) }) { Text("Gebruik als standaard voor ${activeProfile.name}", color = Forest) }
                    }
                }
            } ?: Text("Vul bij ritten het werkelijk verbruikte aantal liters of kWh in. Na 3 gemeten ritten kan VLOTRIT je gemiddelde voorstellen.", color = Muted, fontSize = 11.sp)
            if (selectionMode) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${selectedIds.size} geselecteerd", color = Muted, fontSize = 12.sp)
                    Button(onClick = { confirmDelete = true }, enabled = selectedIds.isNotEmpty()) { Text("Verwijder selectie") }
                }
            }
            if (trips.isEmpty()) Text("Je afgeronde ritten verschijnen hier.", color = Muted, fontSize = 13.sp)
            else if (filteredTrips.isEmpty()) Text("Geen ritten gevonden voor deze filters.", color = Muted, fontSize = 13.sp)
            filteredTrips.forEach { trip ->
                Column {
                    Row(Modifier.fillMaxWidth().clickable { onSelect(if (selectedId == trip.id) null else trip.id) }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${trip.category} · ${fuelTypeLabel(trip.fuelType.ifBlank { if (trip.electric) "EV" else "E10" })} · ${trip.name.ifBlank { trip.vehicleName.ifBlank { "Rit" } }}", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${Date(trip.stoppedAt).clock()}  ·  ${trip.distanceKm.formatNl()} km", color = Muted, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(trip.cost.euro(), color = Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${trip.energyAmount.formatNl()} ${trip.energyUnit}", color = Muted, fontSize = 11.sp)
                        }
                        if (selectionMode) Checkbox(checked = trip.id in selectedIds, onCheckedChange = { checked ->
                            selectedIds = if (checked) selectedIds + trip.id else selectedIds - trip.id
                        })
                    }
                    if (selectedId == trip.id) {
                        if (trip.vehicleName.isNotBlank()) HistoryDetailLine("Voertuig", "${trip.vehicleName} · ${trip.fuelType}")
                        var newCategory by remember(trip.id, trip.category) { mutableStateOf(trip.category) }
                        var passengers by remember(trip.id, trip.passengers) { mutableStateOf(trip.passengers.joinToString(", ")) }
                        val tripVehicle = profiles.firstOrNull { it.id == trip.vehicleId }
                        var editRegistrationDetails by remember(trip.id) { mutableStateOf(false) }
                        var registrationPurpose by remember(trip.id, trip.name) { mutableStateOf(trip.name) }
                        var registrationVehicle by remember(trip.id, trip.vehicleName) { mutableStateOf(trip.vehicleName.ifBlank { tripVehicle?.name.orEmpty() }) }
                        var registrationPlate by remember(trip.id, trip.vehiclePlate) { mutableStateOf(trip.vehiclePlate.ifBlank { tripVehicle?.licensePlate.orEmpty() }) }
                        var registrationStartAddress by remember(trip.id, trip.startLocation) { mutableStateOf(trip.startLocation) }
                        var registrationEndAddress by remember(trip.id, trip.endLocation) { mutableStateOf(trip.endLocation) }
                        var registrationStartOdo by remember(trip.id, trip.startKm) { mutableStateOf(trip.startKm.formatInput()) }
                        var registrationEndOdo by remember(trip.id, trip.endKm) { mutableStateOf(trip.endKm.formatInput()) }
                        var registrationDetour by remember(trip.id, trip.privateDetourKm) { mutableStateOf(trip.privateDetourKm?.formatInput().orEmpty()) }
                        var registrationEditError by remember(trip.id) { mutableStateOf("") }
                        HorizontalDivider(color = Color(0xFFE5EBE5))
                        Column(Modifier.padding(top = 10.dp, bottom = 7.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                listOf("Privé", "Zakelijk").forEach { category -> FilterChip(selected = newCategory == category, onClick = { newCategory = category }, label = { Text(category) }) }
                                TextButton(onClick = {
                                    val updated = trips.map { if (it.id == trip.id) it.copy(category = newCategory) else it }
                                    writeHistory(prefs, updated); onTripsChanged(updated)
                                }) { Text("Bewaar categorie") }
                            }
                            TextButton(onClick = { editRegistrationDetails = !editRegistrationDetails }) {
                                Text(if (editRegistrationDetails) "Sluit registratiegegevens" else "Ritgegevens voor registratie aanvullen", color = Forest)
                            }
                            if (editRegistrationDetails) {
                                Text("Controleer de werkelijke kilometerstanden en adressen. Vul bij zakelijke ritten ook de afspraak en privé-omrijkilometers in (0 als die er niet waren).", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                                OutlinedTextField(registrationPurpose, { registrationPurpose = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Ritdoel / zakelijke afspraak") }, singleLine = true)
                                OutlinedTextField(registrationVehicle, { registrationVehicle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Merk en type voertuig") }, singleLine = true)
                                OutlinedTextField(registrationPlate, { registrationPlate = it.uppercase(Locale.ROOT) }, modifier = Modifier.fillMaxWidth(), label = { Text("Kenteken") }, singleLine = true)
                                OutlinedTextField(registrationStartAddress, { registrationStartAddress = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Vertrekadres") }, singleLine = true)
                                OutlinedTextField(registrationEndAddress, { registrationEndAddress = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Aankomstadres") }, singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NumericField("Beginstand", registrationStartOdo, { registrationStartOdo = it }, "km", Modifier.weight(1f), true)
                                    NumericField("Eindstand", registrationEndOdo, { registrationEndOdo = it }, "km", Modifier.weight(1f), true)
                                }
                                if (newCategory == "Zakelijk") NumericField("Privé-omrijkilometers", registrationDetour, { registrationDetour = it }, "km · 0 indien geen", Modifier.fillMaxWidth(), true)
                                if (registrationEditError.isNotBlank()) Text(registrationEditError, color = Color(0xFF9C422D), fontSize = 11.sp)
                                Button(onClick = {
                                    val startOdo = registrationStartOdo.replace(',', '.').toFloatOrNull()
                                    val endOdo = registrationEndOdo.replace(',', '.').toFloatOrNull()
                                    val detourText = registrationDetour.replace(',', '.').trim()
                                    val detour = if (newCategory == "Zakelijk") detourText.toFloatOrNull() else null
                                    when {
                                        startOdo == null || endOdo == null || startOdo < 0f || endOdo < startOdo -> registrationEditError = "Controleer de begin- en eindstand."
                                        registrationPlate.isBlank() -> registrationEditError = "Vul het kenteken in via Voertuigen of hier."
                                        newCategory == "Zakelijk" && (registrationPurpose.isBlank() || detour == null || detour < 0f) -> registrationEditError = "Vul het zakelijke doel en privé-omrijkilometers in (0 indien geen)."
                                        else -> {
                                            val correctedDistance = endOdo - startOdo
                                            val updated = trips.map { item -> if (item.id == trip.id) item.copy(
                                                name = registrationPurpose.trim(), vehicleName = registrationVehicle.trim(), vehiclePlate = registrationPlate.trim(),
                                                startLocation = registrationStartAddress.trim(), endLocation = registrationEndAddress.trim(),
                                                startKm = startOdo, endKm = endOdo, distanceKm = correctedDistance,
                                                category = newCategory, privateDetourKm = detour
                                            ) else item }
                                            writeHistory(prefs, updated)
                                            onTripsChanged(updated)
                                            registrationEditError = ""
                                            editRegistrationDetails = false
                                        }
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Bewaar registratiegegevens") }
                            }
                            OutlinedTextField(passengers, { passengers = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Samenrit · passagiers, gescheiden met komma") }, supportingText = { Text("Kosten worden gelijk verdeeld, inclusief jouw aandeel als bestuurder.") })
                            Button(onClick = {
                                val names = passengers.split(",", ";", "\n").map { it.trim() }.filter { it.isNotBlank() }.distinct()
                                val updated = trips.map { if (it.id == trip.id) it.copy(passengers = names) else it }
                                writeHistory(prefs, updated); onTripsChanged(updated)
                            }, enabled = passengers.isNotBlank()) { Text("Bewaar samenrit") }
                            if (trip.passengers.isNotEmpty()) {
                                val share = trip.cost / (trip.passengers.size + 1)
                                HistoryDetailLine("Jouw aandeel (${trip.passengers.size + 1} personen)", share.euro())
                                trip.passengers.forEach { HistoryDetailLine("$it betaalt", share.euro()) }
                            }
                            HistoryDetailLine("Beginstand → eindstand", "${trip.startKm.formatNl()} → ${trip.endKm.formatNl()} km")
                            if (trip.startLocation.isNotBlank()) HistoryDetailLine("Vertrek", trip.startLocation)
                            if (trip.endLocation.isNotBlank()) HistoryDetailLine("Aankomst", trip.endLocation)
                            if (trip.depreciationEnabled) HistoryDetailLine("Afschrijving (${trip.depreciationPerKm.euro()}/km)", trip.depreciationCost.euro())
                            HistoryDetailLine(if (trip.electric) "Gemiddeld stroomverbruik" else "Gemiddeld verbruik", "${trip.consumption.formatNl()} ${trip.consumptionUnit}")
                            HistoryDetailLine(if (trip.electric) "Stroomprijs" else "${fuelTypeLabel(trip.fuelType.ifBlank { "E10" })} prijs", "${trip.price.euro()} ${trip.priceUnit}")
                            if (!trip.electric && trip.fuelType != "E5/98") HistoryDetailLine("ANWB-prijs opgehaald", trip.priceUpdatedAt.dateTimeOrUnknown())
                            ActualEnergyEditor(trip) { measured ->
                                val updated = trips.map { if (it.id == trip.id) it.copy(actualEnergy = measured) else it }
                                writeHistory(prefs, updated)
                                onTripsChanged(updated)
                            }
                            if (trip.route.isNotBlank()) {
                                RouteMap(trip.route, Modifier.fillMaxWidth().height(170.dp))
                                Text("Routekaart opgebouwd uit de GPS-track in het GPX-bestand.", color = Muted, fontSize = 10.sp)
                            } else Text("Geen GPS-route bij deze rit opgeslagen.", color = Muted, fontSize = 11.sp)
                            OutlinedButton(onClick = { shareTrip(context, trip) }, modifier = Modifier.fillMaxWidth()) { Text("Deel bon + GPS-routebestand") }
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                OutlinedButton(onClick = { shareTripPdf(context, trip) }, modifier = Modifier.weight(1f)) { Text("Bon als PDF") }
                                OutlinedButton(onClick = { shareTripImage(context, trip) }, modifier = Modifier.weight(1f)) { Text("Bon als afbeelding") }
                            }
                            TextButton(onClick = { selectedIds = setOf(trip.id); confirmDelete = true }) { Text("Verwijder deze rit", color = Color(0xFF9C422D)) }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE5EBE5))
                }
            }
        }
    }
    if (confirmDelete) {
        val removing = if (selectedIds.isNotEmpty()) selectedIds else setOfNotNull(selectedId)
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (removing.size == 1) "Rit verwijderen?" else "Ritten verwijderen?") },
            text = { Text(if (removing.size == 1) "Deze rit wordt uit je geschiedenis verwijderd." else "${removing.size} ritten worden uit je geschiedenis verwijderd.") },
            confirmButton = { TextButton(onClick = {
                val remaining = trips.filterNot { it.id in removing }
                writeHistory(prefs, remaining)
                onTripsChanged(remaining)
                if (prefs.getLong(KEY_STOPPED_AT, 0L) in removing) {
                    prefs.edit().putLong(KEY_STOPPED_AT, 0L).putString(KEY_ROUTE, "").apply()
                }
                if (selectedId in removing) onSelect(null)
                selectedIds = emptySet(); selectionMode = false; confirmDelete = false
            }) { Text("Verwijderen", color = Color(0xFF9C422D)) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Annuleren") } }
        )
    }
    registrationCheck?.let { issues ->
        AlertDialog(
            onDismissRequest = { registrationCheck = null },
            title = { Text(if (issues.isEmpty()) "Rittenregistratie gecontroleerd" else "Registratie heeft aandachtspunten") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (issues.isEmpty()) Text("De ingevulde velden lijken compleet voor de controles van VLOTRIT.", color = Ink, fontSize = 13.sp)
                    else {
                        Text("Vul ontbrekende gegevens aan via ‘Ritgegevens voor registratie aanvullen’. Je kunt ook doorgaan, maar behandel de export dan niet als sluitend.", color = Ink, fontSize = 13.sp)
                        issues.take(20).forEach { Text("• $it", color = Muted, fontSize = 12.sp, lineHeight = 17.sp) }
                        if (issues.size > 20) Text("En nog ${issues.size - 20} aandachtspunten.", color = Muted, fontSize = 12.sp)
                    }
                    Text("VLOTRIT is geen keurmerk-rittenregistratiesysteem. Controleer de gegevens en de actuele eisen zelf voordat je de export aan je administratie of de Belastingdienst toevoegt.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                }
            },
            confirmButton = { TextButton(onClick = {
                shareTaxRegistration(context, registrationTrips, profiles)
                registrationCheck = null
            }) { Text("Deel ZIP-export") } },
            dismissButton = { TextButton(onClick = { registrationCheck = null }) { Text(if (issues.isEmpty()) "Annuleren" else "Terug en aanvullen") } }
        )
    }
}

@Composable
private fun ActualEnergyEditor(trip: TripRecord, onSave: (Float?) -> Unit) {
    var amount by remember(trip.id, trip.actualEnergy) { mutableStateOf(trip.actualEnergy?.formatInput().orEmpty()) }
    Text("Werkelijk verbruikt over deze rit", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    NumericField("Hoeveelheid totaal", amount, { amount = it }, trip.energyUnit, Modifier.fillMaxWidth(), true)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(onClick = {
            amount.replace(',', '.').toFloatOrNull()?.takeIf { it >= 0f }?.let { onSave(it) }
        }, enabled = amount.replace(',', '.').toFloatOrNull()?.let { it >= 0f } == true) { Text("Bewaar meting") }
        if (trip.actualEnergy != null) TextButton(onClick = { amount = ""; onSave(null) }) { Text("Wis meting") }
    }
    trip.actualEnergy?.let {
        Text("Gemeten: ${(it * 100f / trip.distanceKm.coerceAtLeast(0.01f)).formatNl()} ${trip.consumptionUnit}", color = Forest, fontSize = 11.sp)
    }
}

private fun shareTrip(context: Context, trip: TripRecord, body: String? = null) {
    GitHubSoundEffects.play(context, "receipt_shared", context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("setting_sound_effects", true))
    val receiptLines = mutableListOf(
        "VLOTRIT Bon${if (trip.name.isNotBlank()) " · ${trip.name}" else ""}",
        "Categorie: ${trip.category}",
        if (trip.vehicleName.isNotBlank()) "Voertuig: ${trip.vehicleName} (${fuelTypeLabel(trip.fuelType.ifBlank { if (trip.electric) "EV" else "E10" })})" else "Voertuig: ${fuelTypeLabel(trip.fuelType.ifBlank { if (trip.electric) "EV" else "E10" })}",
        "${trip.distanceKm.formatNl()} km gereden",
        "Gemiddeld verbruik: ${trip.estimatedEnergyAmount.formatNl()} ${trip.energyUnit} (${trip.consumption.formatNl()} ${trip.consumptionUnit})",
        "${if (trip.electric) "Stroomkosten" else "Brandstofkosten"}: ${trip.energyCost.euro()}",
        "${if (trip.electric) "Stroomprijs" else "${fuelTypeLabel(trip.fuelType.ifBlank { "E10" })} prijs"}: ${trip.price.euro()} per ${trip.energyUnit}"
    )
    trip.actualEnergy?.let { actual -> receiptLines.add("Gemeten verbruik: ${actual.formatNl()} ${trip.energyUnit} totaal (${(actual * 100f / trip.distanceKm.coerceAtLeast(0.01f)).formatNl()} ${trip.consumptionUnit})") }
    if (!trip.electric && trip.fuelType != "E5/98") receiptLines.add("ANWB-prijs opgehaald: ${trip.priceUpdatedAt.dateTimeOrUnknown()}")
    receiptLines.add("Kilometerstand: ${trip.startKm.formatNl()} → ${trip.endKm.formatNl()} km")
    receiptLines.add("${Date(trip.startedAt).clock()} – ${Date(trip.stoppedAt).clock()}")
    if (trip.startLocation.isNotBlank()) receiptLines.add("Vertrek: ${trip.startLocation}")
    if (trip.endLocation.isNotBlank()) receiptLines.add("Aankomst: ${trip.endLocation}")
    if (trip.depreciationEnabled) receiptLines.add("Afschrijving (${trip.depreciationPerKm.euro()}/km): ${trip.depreciationCost.euro()}")
    if (trip.passengers.isNotEmpty()) {
        val share = trip.cost / (trip.passengers.size + 1)
        receiptLines.add("Samenrit: ${trip.passengers.joinToString(", ")}")
        receiptLines.add("Kosten per persoon incl. bestuurder (${trip.passengers.size + 1}): ${share.euro()}")
    }
    receiptLines.add("------------------------------")
    receiptLines.add("TOTALE KOSTEN: ${trip.cost.euro()}")
    val receipt = body ?: receiptLines.joinToString("\n")
    val subject = "Factuur - ${trip.name.ifBlank { trip.vehicleName.ifBlank { "Rit" } }}"
    if (trip.route.isBlank()) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, receipt)
        context.startActivity(Intent.createChooser(send, "Deel je ritbon")); return
    }
    try {
        val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(shareDir, "Vlotrit-route-${trip.id}.gpx")
        file.writeText(routeToGpx(trip.route, "VLOTRIT ${trip.name}"))
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).setType("application/gpx+xml").putExtra(Intent.EXTRA_SUBJECT, subject)
            .putExtra(Intent.EXTRA_TEXT, "$receipt\n\nDe exacte GPS-route staat in het bijgevoegde GPX-bestand.")
            .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "Deel je bon en route"))
    } catch (_: Exception) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, "$receipt\nGPS-punten: ${trip.route.split(';').size}")
        context.startActivity(Intent.createChooser(send, "Deel je ritbon"))
    }
}

private fun shareCsvOverview(context: Context, trips: List<TripRecord>) {
    fun cell(value: String) = "\"${value.replace("\"", "\"\"")}\""
    val lines = mutableListOf("Datum;Label;Categorie;Voertuig;Type;Km;Gemeten hoeveelheid;Verbruik per 100 km;Prijs;Afschrijving;Totaal")
    trips.forEach { t ->
        val measuredRate = t.actualEnergy?.let { it * 100f / t.distanceKm.coerceAtLeast(0.01f) }?.formatNl().orEmpty()
        lines.add(listOf(Date(t.stoppedAt).dateTime(), t.name, t.category, t.vehicleName, fuelTypeLabel(t.fuelType.ifBlank { if (t.electric) "EV" else "E10" }),
            t.distanceKm.formatNl(), t.actualEnergy?.formatNl().orEmpty(), measuredRate, t.price.euro(), t.depreciationCost.euro(), t.cost.euro()).joinToString(";") { cell(it) })
    }
    shareTextFile(context, "Vlotrit-ritten.csv", "text/csv", lines.joinToString("\n"), "VLOTRIT rittenoverzicht")
}

private fun checkRegistrationCompleteness(trips: List<TripRecord>, profiles: List<VehicleProfile>): List<String> {
    val issues = mutableListOf<String>()
    val sorted = trips.sortedBy { it.startedAt }
    sorted.forEach { trip ->
        val profile = profiles.firstOrNull { it.id == trip.vehicleId }
        val plate = trip.vehiclePlate.ifBlank { profile?.licensePlate.orEmpty() }
        val vehicle = trip.vehicleName.ifBlank { profile?.name.orEmpty() }
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(trip.startedAt.takeIf { it > 0L } ?: trip.stoppedAt))
        val label = "Rit $date · ${trip.name.ifBlank { "zonder omschrijving" }}"
        if (vehicle.isBlank()) issues.add("$label: merk/type voertuig ontbreekt.")
        if (plate.isBlank()) issues.add("$label: kenteken ontbreekt.")
        if (trip.startLocation.isBlank() || trip.startLocation.startsWith("GPS ")) issues.add("$label: volledig vertrekadres ontbreekt.")
        if (trip.endLocation.isBlank() || trip.endLocation.startsWith("GPS ")) issues.add("$label: volledig aankomstadres ontbreekt.")
        if (trip.category !in setOf("Privé", "Zakelijk")) issues.add("$label: ritsoort moet Privé of Zakelijk zijn.")
        if (trip.category == "Zakelijk" && (trip.name.isBlank() || trip.name.startsWith("Zakelijke rit", true))) issues.add("$label: zakelijke afspraak of het bezoekdoel ontbreekt.")
        if (trip.category == "Zakelijk" && trip.privateDetourKm == null) issues.add("$label: privé-omrijkilometers ontbreken; vul 0 in als er geen omweg was.")
        if (trip.endKm < trip.startKm) issues.add("$label: eindstand ligt vóór de beginstand.")
        if (trip.stoppedAt <= 0L || trip.startedAt <= 0L || trip.stoppedAt < trip.startedAt) issues.add("$label: datum of tijd is ongeldig.")
    }
    sorted.groupBy { it.vehicleId.ifBlank { it.vehiclePlate.ifBlank { it.vehicleName } } }.values.forEach { vehicleTrips ->
        vehicleTrips.zipWithNext().forEach { (previous, next) ->
            val gap = next.startKm - previous.endKm
            if (kotlin.math.abs(gap) > 1.0f) {
                val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(next.startedAt))
                issues.add("Rit $day: kilometerstand sluit ${kotlin.math.abs(gap).formatNl()} km niet aan op de vorige rit; controleer ontbrekende ritten of de tellerstanden.")
            }
        }
    }
    return issues.distinct()
}

@Suppress("MissingPermission")
private fun loadBondedBluetoothDevices(context: Context, onLoaded: (List<Pair<String, String>>) -> Unit) {
    val adapter = runCatching { (context.getSystemService(Context.BLUETOOTH_SERVICE) as android.bluetooth.BluetoothManager).adapter }.getOrNull()
    val paired = runCatching { adapter?.bondedDevices.orEmpty().map { it.address to (it.name ?: it.address) }.sortedBy { it.second.lowercase(Locale.ROOT) } }.getOrDefault(emptyList())
    onLoaded(paired)
}

private fun readBluetoothVehicleMappings(prefs: android.content.SharedPreferences): MutableMap<String, String> {
    val result = linkedMapOf<String, String>()
    runCatching {
        val saved = JSONObject(prefs.getString("setting_bluetooth_vehicle_map", "{}") ?: "{}")
        saved.keys().forEach { key -> result[key] = saved.optString(key) }
    }
    val oldAddress = prefs.getString("setting_bluetooth_device", "").orEmpty()
    val oldVehicle = prefs.getString("setting_bluetooth_vehicle_id", "").orEmpty()
    if (oldAddress.isNotBlank() && oldVehicle.isNotBlank()) result.putIfAbsent(oldAddress, oldVehicle)
    return result
}

private fun writeBluetoothVehicleMappings(prefs: android.content.SharedPreferences, mappings: Map<String, String>) {
    val json = JSONObject().apply { mappings.forEach { (address, vehicleId) -> if (vehicleId.isNotBlank()) put(address, vehicleId) } }
    prefs.edit().putString("setting_bluetooth_vehicle_map", json.toString()).apply()
}

@Suppress("MissingPermission")
private fun connectBluetoothVehicle(context: Context, address: String) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    if (!prefs.getBoolean("setting_bluetooth_auto_vehicle", false) && !prefs.getBoolean("setting_bluetooth_auto_start", false)) return
    if (prefs.getString("bluetooth_manual_suppressed_address", "") == address) return
    val vehicleId = readBluetoothVehicleMappings(prefs)[address] ?: return
    val profile = readVehicleProfiles(prefs).firstOrNull { it.id == vehicleId } ?: return
    if (!prefs.getBoolean(KEY_RUNNING, false) || prefs.getString(KEY_ACTIVE_VEHICLE_ID, "") == profile.id)
        prefs.edit().putString(KEY_SELECTED_VEHICLE, profile.id).putFloat("last_odo_${profile.id}", prefs.getFloat("last_odo_${profile.id}", profile.lastOdometer)).apply()
    if (prefs.getBoolean("setting_bluetooth_auto_start", false) && !prefs.getBoolean(KEY_RUNNING, false) && !prefs.getBoolean(KEY_WORKDAY_ACTIVE, false)) {
        runCatching {
            startTrip(context, prefs, prefs.getFloat("last_odo_${profile.id}", profile.lastOdometer).formatInput(), profile.consumption.formatInput(), profile.price.formatPrice(), "Bluetoothrit · ${profile.name}", profile.electric, profile, trackingEnabled = true, notificationEnabled = true)
            prefs.edit().putBoolean("bluetooth_auto_trip", true).putString("bluetooth_auto_trip_address", address).remove("bluetooth_disconnect_since").apply()
        }.onFailure {
            prefs.edit().putBoolean(KEY_RUNNING, false).putBoolean(KEY_TRACKING_ENABLED, false)
                .putString("bluetooth_start_status", "Android blokkeerde automatisch starten. Open VLOTRIT en tik op Start rit.").apply()
            cancelLongTripReminder(context, prefs)
        }
    }
}

private fun finishBluetoothTrip(context: Context, prefs: android.content.SharedPreferences) {
    if (!prefs.getBoolean(KEY_RUNNING, false) || !prefs.getBoolean("bluetooth_auto_trip", false)) return
    val stoppedAt = System.currentTimeMillis()
    val startKm = prefs.getFloat(KEY_START_ODO, prefs.getFloat(KEY_LAST_ODO, 0f))
    val km = prefs.getFloat(KEY_TRACKED_KM, 0f).coerceAtLeast(0f)
    val endKm = startKm + km
    val electric = prefs.getBoolean(KEY_TRIP_ELECTRIC, false)
    val route = prefs.getString(KEY_ROUTE, "").orEmpty()
    val endpoints = routeEndpoints(route)
    val fuelType = fuelTypeLabel(prefs.getString(KEY_ACTIVE_FUEL_TYPE, if (electric) "EV" else "E10").orEmpty())
    val record = TripRecord(
        stoppedAt, prefs.getString(KEY_NAME, "Bluetoothrit").orEmpty(), startKm, endKm, km,
        prefs.getFloat(KEY_ACTIVE_CONSUMPTION, if (electric) 18f else 11f),
        prefs.getFloat(KEY_ACTIVE_PRICE, if (electric) 0.30f else 2.092f),
        if (fuelType == "E10") prefs.getLong(KEY_PRICE_UPDATED_AT, 0L) else 0L,
        prefs.getLong(KEY_STARTED_AT, stoppedAt), stoppedAt, route, electric,
        endpoints.first?.let(::coordinateLabel).orEmpty(), endpoints.second?.let(::coordinateLabel).orEmpty(),
        prefs.getBoolean(KEY_ACTIVE_DEPRECIATION, false), prefs.getFloat(KEY_ACTIVE_DEPRECIATION_RATE, 0.15f),
        prefs.getString(KEY_ACTIVE_VEHICLE_ID, "").orEmpty(), prefs.getString(KEY_ACTIVE_VEHICLE_NAME, "").orEmpty(), fuelType,
        vehiclePlate = prefs.getString(KEY_ACTIVE_VEHICLE_PLATE, "").orEmpty()
    )
    writeHistory(prefs, listOf(record) + readHistory(prefs))
    persistVehicleOdometer(prefs, record.vehicleId, endKm)
    prefs.edit().putBoolean(KEY_RUNNING, false).putBoolean(KEY_TRACKING_ENABLED, false).putBoolean("bluetooth_auto_trip", false)
        .remove("bluetooth_disconnect_since").putFloat(KEY_END_ODO, endKm).putFloat(KEY_LAST_ODO, endKm).putLong(KEY_STOPPED_AT, stoppedAt).apply()
    context.stopService(Intent(context, RouteTrackingService::class.java))
    cancelLongTripReminder(context, prefs)
    context.getSystemService(NotificationManager::class.java).cancel(TRACKING_NOTIFICATION_ID)
    GitHubSoundEffects.play(context, "trip_stop", prefs.getBoolean("setting_sound_effects", true))
}

internal fun handleBluetoothConnectionSnapshot(context: Context, connectedAddresses: Set<String>) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val mappings = readBluetoothVehicleMappings(prefs)
    val matched = connectedAddresses.intersect(mappings.keys)
    val previous = runCatching {
        val json = JSONArray(prefs.getString("bluetooth_connected_mapped_addresses", "[]") ?: "[]")
        (0 until json.length()).map { json.optString(it) }.toSet()
    }.getOrDefault(emptySet())
    val newConnections = matched - previous
    prefs.edit().putString("bluetooth_connected_mapped_addresses", JSONArray(matched.toList()).toString()).apply()
    val reconnectOrStartup = matched.filter { address ->
        !prefs.getBoolean(KEY_RUNNING, false) && prefs.getString("bluetooth_manual_suppressed_address", "") != address
    }
    (newConnections + reconnectOrStartup).distinct().forEach { connectBluetoothVehicle(context, it) }

    if (prefs.getBoolean("bluetooth_auto_trip", false) && prefs.getBoolean(KEY_RUNNING, false)) {
        val tripAddress = prefs.getString("bluetooth_auto_trip_address", "").orEmpty()
        if (tripAddress.isNotBlank() && tripAddress in connectedAddresses) {
            prefs.edit().remove("bluetooth_disconnect_since").apply()
        } else {
            val now = System.currentTimeMillis()
            val disconnectedAt = prefs.getLong("bluetooth_disconnect_since", 0L).let { if (it == 0L) now else it }
            prefs.edit().putLong("bluetooth_disconnect_since", disconnectedAt).apply()
            if (now - disconnectedAt >= 2 * 60 * 1000L) finishBluetoothTrip(context, prefs)
        }
    } else prefs.edit().remove("bluetooth_disconnect_since").apply()
}

internal class BluetoothVehicleMonitor(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var round = 0
    private var scheduledPoll: Runnable? = null

    fun start() {
        if (running) return
        running = true
        poll()
    }

    fun stop() {
        running = false
        scheduledPoll?.let(handler::removeCallbacks)
        scheduledPoll = null
    }

    @Suppress("MissingPermission")
    private fun poll() {
        if (!running) return
        if (Build.VERSION.SDK_INT >= 31 && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            scheduleNext(); return
        }
        val adapter = runCatching { (context.getSystemService(Context.BLUETOOTH_SERVICE) as android.bluetooth.BluetoothManager).adapter }.getOrNull()
        if (adapter == null) { scheduleNext(); return }
        val thisRound = ++round
        val ids = buildList {
            add(android.bluetooth.BluetoothProfile.A2DP)
            add(android.bluetooth.BluetoothProfile.HEADSET)
            if (Build.VERSION.SDK_INT >= 33) add(android.bluetooth.BluetoothProfile.LE_AUDIO)
        }
        val found = java.util.Collections.synchronizedSet(mutableSetOf<String>())
        ids.forEach { profileId ->
            runCatching {
                adapter.getProfileProxy(context, object : android.bluetooth.BluetoothProfile.ServiceListener {
                    override fun onServiceConnected(profile: Int, proxy: android.bluetooth.BluetoothProfile) {
                        if (!running || round != thisRound) { runCatching { adapter.closeProfileProxy(profile, proxy) }; return }
                        runCatching { proxy.connectedDevices.forEach { found.add(it.address) } }
                        runCatching { adapter.closeProfileProxy(profile, proxy) }
                    }
                    override fun onServiceDisconnected(profile: Int) = Unit
                }, profileId)
            }
        }
        handler.postDelayed({
            if (!running || round != thisRound) return@postDelayed
            handleBluetoothConnectionSnapshot(context, found.toSet())
            scheduleNext()
        }, 2200L)
    }

    private fun scheduleNext() {
        if (!running) return
        scheduledPoll = Runnable { poll() }.also { handler.postDelayed(it, 3000L) }
    }
}

class BluetoothVehicleReceiver : BroadcastReceiver() {
    @Suppress("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action !in setOf(android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED, android.bluetooth.BluetoothDevice.ACTION_ACL_DISCONNECTED)) return
        val connected = runCatching {
            val device = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(android.bluetooth.BluetoothDevice.EXTRA_DEVICE, android.bluetooth.BluetoothDevice::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableExtra(android.bluetooth.BluetoothDevice.EXTRA_DEVICE) as? android.bluetooth.BluetoothDevice
            device?.address
        }.getOrNull()
        if (connected.isNullOrBlank()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (action == android.bluetooth.BluetoothDevice.ACTION_ACL_DISCONNECTED) {
            if (prefs.getString("bluetooth_manual_suppressed_address", "") == connected)
                prefs.edit().remove("bluetooth_manual_suppressed_address").apply()
            if (prefs.getBoolean("bluetooth_auto_trip", false) && prefs.getString("bluetooth_auto_trip_address", "") == connected && prefs.getLong("bluetooth_disconnect_since", 0L) == 0L)
                prefs.edit().putLong("bluetooth_disconnect_since", System.currentTimeMillis()).apply()
        } else {
            if (prefs.getString("bluetooth_manual_suppressed_address", "") == connected)
                prefs.edit().remove("bluetooth_manual_suppressed_address").apply()
            connectBluetoothVehicle(context, connected)
        }
    }
}

private fun shareTaxRegistration(context: Context, trips: List<TripRecord>, profiles: List<VehicleProfile>) {
    val sorted = trips.sortedBy { it.startedAt }
    if (sorted.isEmpty()) return
    fun csvCell(raw: String): String {
        val first = raw.trimStart().firstOrNull()
        val safe = if (first != null && first in charArrayOf('=', '+', '-', '@')) "'$raw" else raw
        return "\"${safe.replace("\"", "\"\"")}\""
    }
    val csv = mutableListOf(
        "Ritnr per dag;Datum;Vertrektijd;Aankomsttijd;Kilometerstand begin (km);Kilometerstand einde (km);Afstand volgens kilometerteller (km);Vertrekadres;Aankomstadres;Ritsoort;Zakelijke afspraak/bezoekdoel;Privé-omrijkilometers;Kenteken;Merk en type;Voertuigprofiel;GPX-routebestand"
    )
    val dailyNumbers = mutableMapOf<String, Int>()
    val routeEntries = mutableListOf<Pair<String, String>>()
    sorted.forEach { trip ->
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(trip.startedAt))
        val dayNumber = (dailyNumbers[date] ?: 0) + 1
        dailyNumbers[date] = dayNumber
        val profile = profiles.firstOrNull { it.id == trip.vehicleId }
        val vehicle = trip.vehicleName.ifBlank { profile?.name.orEmpty() }
        val plate = trip.vehiclePlate.ifBlank { profile?.licensePlate.orEmpty() }
        val routeName = if (trip.route.isNotBlank()) "routes/rit-${date}-${trip.id}.gpx" else ""
        if (routeName.isNotBlank()) routeEntries.add(routeName to routeToGpx(trip.route, "VLOTRIT rit $date · ${trip.name}"))
        val values = listOf(
            dayNumber.toString(), date,
            SimpleDateFormat("HH:mm", Locale.US).format(Date(trip.startedAt)),
            SimpleDateFormat("HH:mm", Locale.US).format(Date(trip.stoppedAt)),
            trip.startKm.formatNl(), trip.endKm.formatNl(), (trip.endKm - trip.startKm).coerceAtLeast(0f).formatNl(),
            trip.startLocation, trip.endLocation, trip.category, trip.name,
            trip.privateDetourKm?.formatNl().orEmpty(), plate, vehicle, vehicle, routeName
        )
        csv.add(values.joinToString(";") { csvCell(it) })
    }
    val startDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(sorted.first().startedAt))
    val endDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(sorted.last().stoppedAt))
    val issues = checkRegistrationCompleteness(sorted, profiles)
    val summary = buildString {
        appendLine("VLOTRIT · rittenregistratie-export")
        appendLine("Periode in deze export: $startDate t/m $endDate")
        appendLine("Aantal ritten: ${sorted.size}")
        appendLine("Totale afstand volgens begin- en eindstand: ${sorted.sumOf { (it.endKm - it.startKm).coerceAtLeast(0f).toDouble() }.toFloat().formatNl()} km")
        appendLine()
        appendLine("Controlepunten")
        if (issues.isEmpty()) appendLine("Geen ontbrekende gegevens gevonden in de automatische basiscontrole van VLOTRIT.")
        else issues.forEach { appendLine("- $it") }
        appendLine()
        appendLine("Controleer deze gegevens zelf. VLOTRIT heeft geen keurmerk voor rittenregistratie en deze export is geen garantie dat de administratie aan alle eisen voldoet.")
        appendLine("De routebestanden in de map routes bevatten de beschikbare GPX-trackpunten. Ontbrekende GPS-tracks staan niet in het ZIP-bestand.")
    }
    val file = File(context.cacheDir, "shared/VLOTRIT-Rittenregistratie-$startDate-$endDate.zip").apply { parentFile?.mkdirs() }
    ZipOutputStream(FileOutputStream(file)).use { zip ->
        fun addEntry(name: String, contents: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(contents.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        addEntry("Rittenregistratie.csv", "\uFEFF${csv.joinToString("\r\n")}")
        addEntry("LEESMIJ.txt", summary)
        routeEntries.forEach { (name, gpx) -> addEntry(name, gpx) }
    }
    shareUri(context, file, "application/zip", "VLOTRIT rittenregistratie $startDate–$endDate")
}

private fun shareTripsPdf(context: Context, trips: List<TripRecord>, heading: String) {
    val lines = mutableListOf("$heading · ${trips.size} ritten", "Kilometers: ${trips.sumOf { it.distanceKm.toDouble() }.toFloat().formatNl()} km",
        "Totale kosten: ${trips.sumOf { it.cost.toDouble() }.toFloat().euro()}", "")
    trips.forEach { t -> lines.add("${Date(t.stoppedAt).dateTime()} · ${t.vehicleName.ifBlank { t.fuelType }} · ${t.name.ifBlank { "Rit" }} · ${t.distanceKm.formatNl()} km · ${t.cost.euro()}") }
    sharePdf(context, "Vlotrit-ritten.pdf", heading, lines)
}

private fun shareTripPdf(context: Context, trip: TripRecord) {
    val lines = tripReceiptText(trip).lines()
    sharePdf(context, "Vlotrit-bon-${trip.id}.pdf", "VLOTRIT Bon", lines)
}

private fun shareTripImage(context: Context, trip: TripRecord) {
    val lines = tripReceiptText(trip).lines()
    val rows = lines.flatMap { it.chunked(42).ifEmpty { listOf("") } }
    val bitmap = android.graphics.Bitmap.createBitmap(720, maxOf(520, 100 + rows.size * 38), android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.rgb(24, 55, 45))
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; textSize = 24f }
    var y = 58f
    rows.forEachIndexed { index, line ->
        if (index == 0) paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        canvas.drawText(line, 36f, y, paint)
        y += if (index == 0) 48f else 36f
        if (index == 0) { paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL); paint.textSize = 21f }
    }
    val file = File(context.cacheDir, "shared/Vlotrit-bon-${trip.id}.png").apply { parentFile?.mkdirs() }
    file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    shareUri(context, file, "image/png", "VLOTRIT Bon")
}

private fun tripReceiptText(trip: TripRecord): String = buildList {
    add("VLOTRIT Bon${if (trip.name.isNotBlank()) " · ${trip.name}" else ""}")
    add("Categorie: ${trip.category}")
    if (trip.vehicleName.isNotBlank()) add("Voertuig: ${trip.vehicleName} (${fuelTypeLabel(trip.fuelType)})")
    add("${trip.distanceKm.formatNl()} km gereden")
    add("Gemiddeld verbruik: ${trip.estimatedEnergyAmount.formatNl()} ${trip.energyUnit} (${trip.consumption.formatNl()} ${trip.consumptionUnit})")
    trip.actualEnergy?.let { add("Gemeten verbruik: ${it.formatNl()} ${trip.energyUnit} totaal (${(it * 100f / trip.distanceKm.coerceAtLeast(0.01f)).formatNl()} ${trip.consumptionUnit})") }
    add("${if (trip.electric) "Stroomkosten" else "Brandstofkosten"}: ${trip.energyCost.euro()}")
    add("${if (trip.electric) "Stroomprijs" else "${fuelTypeLabel(trip.fuelType.ifBlank { "E10" })} prijs"}: ${trip.price.euro()} per ${trip.energyUnit}")
    if (!trip.electric && trip.fuelType != "E5/98") add("ANWB-prijs opgehaald: ${trip.priceUpdatedAt.dateTimeOrUnknown()}")
    add("Kilometerstand: ${trip.startKm.formatNl()} → ${trip.endKm.formatNl()} km")
    add("${Date(trip.startedAt).dateTime()} – ${Date(trip.stoppedAt).dateTime()}")
    if (trip.startLocation.isNotBlank()) add("Vertrek: ${trip.startLocation}")
    if (trip.endLocation.isNotBlank()) add("Aankomst: ${trip.endLocation}")
    if (trip.depreciationEnabled) add("Afschrijving (${trip.depreciationPerKm.euro()}/km): ${trip.depreciationCost.euro()}")
    if (trip.passengers.isNotEmpty()) {
        val share = trip.cost / (trip.passengers.size + 1)
        add("Samenrit: ${trip.passengers.joinToString(", ")}")
        add("Kosten per persoon incl. bestuurder (${trip.passengers.size + 1}): ${share.euro()}")
    }
    add("------------------------------")
    add("TOTALE KOSTEN: ${trip.cost.euro()}")
}.joinToString("\n")

private fun sharePdf(context: Context, filename: String, title: String, lines: List<String>) {
    val document = android.graphics.pdf.PdfDocument()
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(23, 43, 37); textSize = 12f
    }
    var pageNumber = 0
    var page: android.graphics.pdf.PdfDocument.Page? = null
    var canvas: android.graphics.Canvas? = null
    var y = 48f
    fun newPage() {
        page?.let { document.finishPage(it) }
        pageNumber++
        page = document.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
        canvas = page!!.canvas
        canvas!!.drawColor(android.graphics.Color.WHITE)
        y = 48f
    }
    newPage()
    lines.flatMap { it.chunked(82).ifEmpty { listOf("") } }.forEachIndexed { index, line ->
        if (y > 790f) newPage()
        if (index == 0) { paint.textSize = 18f; paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD) }
        else { paint.textSize = 12f; paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL) }
        canvas!!.drawText(line, 40f, y, paint)
        y += if (index == 0) 34f else 21f
    }
    page?.let { document.finishPage(it) }
    val file = File(context.cacheDir, "shared/$filename").apply { parentFile?.mkdirs() }
    file.outputStream().use(document::writeTo)
    document.close()
    shareUri(context, file, "application/pdf", title)
}

private fun shareTextFile(context: Context, filename: String, mime: String, contents: String, subject: String) {
    GitHubSoundEffects.play(context, "export_ready", context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("setting_sound_effects", true))
    val file = File(context.cacheDir, "shared/$filename").apply { parentFile?.mkdirs() }
    file.writeText(contents)
    shareUri(context, file, mime, subject)
}

private fun shareInsightChart(context: Context, buckets: List<InsightBucket>, metric: String, unit: String) {
    try {
        val width = 1200; val height = 720
        val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap); canvas.drawColor(android.graphics.Color.WHITE)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        paint.color = android.graphics.Color.rgb(20, 40, 63); paint.textSize = 42f; paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        canvas.drawText("VLOTRIT · Maandoverzicht $metric", 55f, 70f, paint)
        val vals = buckets.map { if (metric == "Kosten") it.cost else it.km }; val max = (vals.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val baseline = 590f; val left = 70f; val usable = 1060f; val gap = 18f; val barW = (usable - gap * buckets.size) / buckets.size.coerceAtLeast(1)
        paint.color = android.graphics.Color.rgb(230, 238, 247); paint.strokeWidth = 2f
        for (i in 0..4) { val y = 140f + i * 90f; canvas.drawLine(left, y, width - 65f, y, paint) }
        buckets.forEachIndexed { i, b ->
            val v = vals[i]; val barH = v / max * 400f; val x = left + gap + i * (barW + gap)
            paint.color = android.graphics.Color.rgb(23, 109, 179); canvas.drawRoundRect(x, baseline - barH, x + barW, baseline, 14f, 14f, paint)
            paint.color = android.graphics.Color.rgb(80, 97, 117); paint.textSize = 25f; paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText(b.label, x, 635f, paint)
            val label = if (metric == "Kosten") String.format(Locale("nl", "NL"), "€ %.0f", v) else String.format(Locale("nl", "NL"), "%.0f km", v)
            canvas.drawText(label, x, (baseline - barH - 12f).coerceAtLeast(125f), paint)
        }
        paint.color = android.graphics.Color.GRAY; paint.textSize = 20f
        canvas.drawText("Eenheid: $unit · Gebaseerd op opgeslagen ritten", 55f, 690f, paint)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }; val file = File(dir, "VLOTRIT-maandgrafiek.png")
        FileOutputStream(file).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
        GitHubSoundEffects.play(context, "report_ready", context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("setting_sound_effects", true))
        shareUri(context, file, "image/png", "VLOTRIT maandgrafiek")
    } catch (_: Exception) { Toast.makeText(context, "Grafiek kon niet worden opgeslagen.", Toast.LENGTH_SHORT).show() }
}

private fun shareUri(context: Context, file: File, mime: String, subject: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, "Deel via"))
}

@Composable
private fun RouteMap(route: String, modifier: Modifier = Modifier) {
    val gpx = remember(route) { routeToGpx(route) }
    val points = remember(gpx) { parseGpxTrack(gpx) }
    Box(modifier.clip(RoundedCornerShape(12.dp))) {
        GpxTrackMap(points, Modifier.fillMaxSize())
        Surface(Modifier.align(Alignment.TopStart).padding(8.dp), color = Color.White.copy(alpha = .92f), shape = RoundedCornerShape(20.dp)) {
            Text("GPX-route · ${points.size} punten", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFF176B4B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Surface(color = Color.White.copy(alpha = .94f), shape = RoundedCornerShape(20.dp)) { Text("START", Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = Color(0xFF176B4B), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            Surface(color = Color.White.copy(alpha = .94f), shape = RoundedCornerShape(20.dp)) { Text("EINDE", Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = Color(0xFFD66F48), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun GpxTrackMap(points: List<Pair<Double, Double>>, modifier: Modifier = Modifier) {
    Canvas(modifier.background(Color(0xFFEAF2F8))) {
        drawRect(Color(0xFFEAF2F8))
        val w = size.width
        val h = size.height
        val gridColor = Color(0xFFDCE7F0)
        for (i in 1..5) {
            val x = w * i / 6f
            val y = h * i / 6f
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, h), 1.dp.toPx())
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(w, y), 1.dp.toPx())
        }
        if (points.isEmpty()) return@Canvas
        val minLat = points.minOf { it.first }; val maxLat = points.maxOf { it.first }
        val minLon = points.minOf { it.second }; val maxLon = points.maxOf { it.second }
        val middleLat = ((minLat + maxLat) / 2.0) * Math.PI / 180.0
        val lonFactor = kotlin.math.cos(middleLat).coerceAtLeast(.1)
        val spanX = ((maxLon - minLon) * lonFactor).coerceAtLeast(.00005)
        val spanY = (maxLat - minLat).coerceAtLeast(.00005)
        val pad = 28.dp.toPx()
        val scale = minOf((w - 2 * pad) / spanX.toFloat(), (h - 2 * pad) / spanY.toFloat())
        val routeWidth = (spanX * scale).toFloat()
        val routeHeight = (spanY * scale).toFloat()
        val left = (w - routeWidth) / 2f
        val top = (h - routeHeight) / 2f
        val coords = points.map { (lat, lon) ->
            androidx.compose.ui.geometry.Offset(left + ((lon - minLon) * lonFactor).toFloat() * scale, top + ((maxLat - lat).toFloat()) * scale)
        }
        if (coords.size > 1) {
            val path = Path().apply { moveTo(coords.first().x, coords.first().y); coords.drop(1).forEach { lineTo(it.x, it.y) } }
            drawPath(path, Color.White, style = Stroke(11.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            drawPath(path, Color(0xFF176DB3), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
        drawCircle(Color.White, 10.dp.toPx(), coords.first())
        drawCircle(Color(0xFF23A36D), 7.dp.toPx(), coords.first())
        if (coords.size > 1) {
            drawCircle(Color.White, 10.dp.toPx(), coords.last())
            drawCircle(Color(0xFFE4774D), 7.dp.toPx(), coords.last())
        }
    }
}

private fun routeToGpx(route: String, name: String = "VLOTRIT route"): String {
    val safeName = name.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    val trackPoints = route.split(';').mapNotNull { raw ->
        val pair = raw.split(',')
        if (pair.size != 2) null else {
            val lat = pair[0].trim().toDoubleOrNull()?.takeIf { it in -90.0..90.0 }
            val lon = pair[1].trim().toDoubleOrNull()?.takeIf { it in -180.0..180.0 }
            if (lat == null || lon == null) null else "<trkpt lat=\"$lat\" lon=\"$lon\"/>"
        }
    }.joinToString("")
    return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><gpx version=\"1.1\" creator=\"VLOTRIT\" xmlns=\"http://www.topografix.com/GPX/1/1\"><trk><name>$safeName</name><trkseg>$trackPoints</trkseg></trk></gpx>"
}

private fun parseGpxTrack(gpx: String): List<Pair<Double, Double>> = try {
    val parser = android.util.Xml.newPullParser()
    parser.setInput(StringReader(gpx))
    val points = mutableListOf<Pair<Double, Double>>()
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG && (parser.name == "trkpt" || parser.name == "rtept")) {
            val lat = parser.getAttributeValue(null, "lat")?.toDoubleOrNull()
            val lon = parser.getAttributeValue(null, "lon")?.toDoubleOrNull()
            if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) points.add(lat to lon)
        }
        event = parser.next()
    }
    points
} catch (_: Exception) { emptyList() }

private fun routeEndpoints(route: String): Pair<Pair<Double, Double>?, Pair<Double, Double>?> {
    val points = route.split(';').mapNotNull { point ->
        val values = point.split(',')
        if (values.size != 2) null else {
            val lat = values[0].toDoubleOrNull()
            val lon = values[1].toDoubleOrNull()
            if (lat == null || lon == null) null else lat to lon
        }
    }
    return points.firstOrNull() to points.lastOrNull()
}

private fun coordinateLabel(point: Pair<Double, Double>): String =
    String.format(Locale.US, "GPS %.5f, %.5f", point.first, point.second)

@Suppress("DEPRECATION", "MissingPermission")
private fun getCurrentAddress(context: Context): String {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val location = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).mapNotNull { provider ->
        runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time } ?: error("Geen recente locatie beschikbaar. Zet locatie aan en probeer opnieuw.")
    return reverseGeocode(context, location.latitude to location.longitude).ifBlank { "${location.latitude}, ${location.longitude}" }
}

internal fun reverseGeocode(context: Context, point: Pair<Double, Double>): String = try {
    Geocoder(context, Locale.getDefault()).getFromLocation(point.first, point.second, 1)
        ?.firstOrNull()?.getAddressLine(0).orEmpty()
} catch (_: Exception) { "" }

private fun fetchE10Price(): Pair<Float, String> {
    val connection = (URL("https://www.anwb.nl/auto/brandstof/benzineprijs").openConnection() as HttpURLConnection).apply { connectTimeout = 8000; readTimeout = 8000; setRequestProperty("User-Agent", "Vlotrit Android app"); requestMethod = "GET" }
    return try {
        val html = connection.inputStream.bufferedReader().use { it.readText() }
        val row = Regex("(?is)Euro\\s*95\\s*\\(E10\\)(.{0,300})").find(html)?.groupValues?.get(1) ?: error("E10 prijs niet gevonden")
        val amount = Regex("([0-9],[0-9]{2,3})").find(row)?.groupValues?.get(1)?.replace(',', '.')?.toFloat() ?: error("E10 prijs niet gevonden")
        amount to "ANWB"
    } finally { connection.disconnect() }
}

private fun Float.formatInput() = if (this == 0f) "0" else String.format(Locale.US, "%.1f", this).trimEnd('0').trimEnd('.')
private fun Float.formatPrice() = String.format(Locale.US, "%.3f", this)
private fun Float.formatNl() = String.format(Locale("nl", "NL"), "%.1f", this)
private fun Float.euro() = NumberFormat.getCurrencyInstance(Locale("nl", "NL")).format(this)
private fun Date.clock() = SimpleDateFormat("dd-MM HH:mm", Locale("nl", "NL")).format(this)
private fun Date.dateTime() = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("nl", "NL")).format(this)
private fun Long.dateTimeOrUnknown() = if (this > 0L) Date(this).dateTime() else "Niet beschikbaar"




