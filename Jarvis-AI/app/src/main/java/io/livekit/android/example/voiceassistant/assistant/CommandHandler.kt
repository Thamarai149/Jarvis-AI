package io.livekit.android.example.voiceassistant.assistant

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CommandResult(
    val handled: Boolean,
    val reply: String = ""
)

data class DeviceStatus(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val networkLabel: String,
    val volumePercent: Int,
    val isTorchOn: Boolean,
    val timeText: String,
    val dateText: String
)

object CommandHandler {
    private const val TAG = "CommandHandler"
    private var torchEnabled = false

    private val FAMILY_CONTACTS = mapOf(
        "father" to ("Father" to "9655864563"),
        "dad" to ("Father" to "9655864563"),
        "daddy" to ("Father" to "9655864563"),
        "appa" to ("Father" to "9655864563"),
        "mother" to ("Mother" to "6374411748"),
        "mom" to ("Mother" to "6374411748"),
        "mummy" to ("Mother" to "6374411748"),
        "amma" to ("Mother" to "6374411748"),
        "sister" to ("Sister" to "8072774392"),
        "sis" to ("Sister" to "8072774392"),
        "akka" to ("Sister" to "8072774392"),
        "thangachi" to ("Sister" to "8072774392")
    )

    private val APP_ALIASES = mapOf(
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "youtube" to listOf("com.google.android.youtube"),
        "instagram" to listOf("com.instagram.android"),
        "chrome" to listOf("com.android.chrome"),
        "telegram" to listOf("org.telegram.messenger"),
        "gmail" to listOf("com.google.android.gm"),
        "spotify" to listOf("com.spotify.music"),
        "maps" to listOf("com.google.android.apps.maps"),
        "google maps" to listOf("com.google.android.apps.maps"),
        "play store" to listOf("com.android.vending"),
        "calendar" to listOf("com.google.android.calendar"),
        "calculator" to listOf("com.google.android.calculator", "com.android.calculator2"),
        "clock" to listOf("com.google.android.deskclock", "com.android.deskclock"),
        "files" to listOf("com.google.android.apps.nbu.files", "com.android.documentsui"),
        "contacts" to listOf("com.google.android.contacts", "com.android.contacts"),
        "phone" to listOf("com.google.android.dialer", "com.android.dialer"),
        "dialer" to listOf("com.google.android.dialer", "com.android.dialer"),
        "messages" to listOf("com.google.android.apps.messaging", "com.android.mms"),
        "sms" to listOf("com.google.android.apps.messaging", "com.android.mms")
    )

    /** Backward-compatible entry point returning true if handled locally. */
    fun handleCommand(ctx: Context, text: String): Boolean {
        val result = executeCommand(ctx, text)
        if (result.handled && result.reply.isNotBlank()) {
            Log.d(TAG, "SPEAK: ${result.reply}")
        }
        return result.handled
    }

    /** Executes a local mobile command and returns both handled state and spoken/UI reply. */
    fun executeCommand(ctx: Context, rawText: String): CommandResult {
        val text = rawText.trim().lowercase(Locale.getDefault())
        if (text.isEmpty()) return CommandResult(false)

        try {
            // --- Flashlight ---
            when {
                text.contains("flashlight on") || text.contains("torch on") || text.contains("turn on flashlight") || text.contains("turn on torch") -> {
                    val ok = setTorch(ctx, true)
                    return CommandResult(true, if (ok) "Flashlight turned on." else "Could not turn on flashlight on this device.")
                }
                text.contains("flashlight off") || text.contains("torch off") || text.contains("turn off flashlight") || text.contains("turn off torch") -> {
                    val ok = setTorch(ctx, false)
                    return CommandResult(true, if (ok) "Flashlight turned off." else "Could not turn off flashlight on this device.")
                }
                text == "toggle flashlight" || text == "flashlight" || text == "torch" -> {
                    val target = !torchEnabled
                    val ok = setTorch(ctx, target)
                    val stateWord = if (target) "on" else "off"
                    return CommandResult(true, if (ok) "Flashlight turned $stateWord." else "Flashlight is not available.")
                }
            }

            // --- Volume & Media ---
            when {
                text.contains("volume up") || text.contains("increase volume") || text.contains("louder") -> {
                    adjustVolume(ctx, AudioManager.ADJUST_RAISE)
                    return CommandResult(true, "Volume increased to ${getVolumePercent(ctx)} percent.")
                }
                text.contains("volume down") || text.contains("decrease volume") || text.contains("quieter") -> {
                    adjustVolume(ctx, AudioManager.ADJUST_LOWER)
                    return CommandResult(true, "Volume decreased to ${getVolumePercent(ctx)} percent.")
                }
                text.contains("max volume") || text.contains("full volume") -> {
                    setVolumePercent(ctx, 100)
                    return CommandResult(true, "Volume set to 100 percent.")
                }
                text.contains("unmute") -> {
                    adjustVolume(ctx, AudioManager.ADJUST_UNMUTE)
                    return CommandResult(true, "Audio unmuted.")
                }
                text.contains("mute") || text.contains("silent") -> {
                    adjustVolume(ctx, AudioManager.ADJUST_MUTE)
                    return CommandResult(true, "Audio muted.")
                }
                text.contains("play music") || text.contains("resume music") || text.contains("pause music") || text == "play" || text == "pause" -> {
                    sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    return CommandResult(true, "Toggled media playback.")
                }
                text.contains("next song") || text.contains("next track") || text.contains("skip song") -> {
                    sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_NEXT)
                    return CommandResult(true, "Skipped to the next track.")
                }
                text.contains("previous song") || text.contains("previous track") -> {
                    sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                    return CommandResult(true, "Went back to the previous track.")
                }
            }

            // --- Device Status / Info ---
            when {
                text.contains("device status") || text.contains("system status") || text == "status" -> {
                    val s = getDeviceStatus(ctx)
                    val charging = if (s.isCharging) "charging" else "not charging"
                    return CommandResult(
                        true,
                        "Battery is ${s.batteryPercent} percent and $charging. Network is ${s.networkLabel}. Volume is ${s.volumePercent} percent. Time is ${s.timeText}."
                    )
                }
                text.contains("battery") -> {
                    val s = getDeviceStatus(ctx)
                    val charging = if (s.isCharging) "and charging" else ""
                    return CommandResult(true, "Battery is at ${s.batteryPercent} percent $charging.".trim())
                }
                text.contains("network") || text.contains("internet status") || text.contains("wifi status") -> {
                    return CommandResult(true, "Network connection: ${getNetworkLabel(ctx)}.")
                }
                text.contains("time") && (text.contains("what") || text.contains("current") || text.contains("now") || text == "time") -> {
                    val now = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                    return CommandResult(true, "The time is $now.")
                }
                text.contains("date") && (text.contains("what") || text.contains("current") || text.contains("today") || text == "date") -> {
                    val today = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
                    return CommandResult(true, "Today is $today.")
                }
                text.contains("vibrate") || text.contains("ping phone") || text.contains("find my phone") -> {
                    vibrateDevice(ctx, 400L)
                    return CommandResult(true, "Vibrating device.")
                }
            }

            // --- Phone Call / Dial ---
            if (text.startsWith("call ") || text.startsWith("dial ")) {
                val target = text.removePrefix("call ").removePrefix("dial ").trim()
                val contact = resolveFamilyContact(target)
                if (contact != null) {
                    return makeCall(ctx, contact.second, contact.first)
                }
                val digits = target.filter { it.isDigit() || it == '+' }
                if (digits.length >= 3) {
                    return makeCall(ctx, digits)
                }
                openIntent(ctx, Intent(Intent.ACTION_DIAL))
                return CommandResult(true, "Opening dialer for $target.")
            }

            // --- SMS ---
            if (text.startsWith("sms ") || text.startsWith("text ") || text.startsWith("send message to ")) {
                val cleaned = text
                    .removePrefix("send message to ")
                    .removePrefix("sms ")
                    .removePrefix("text ")
                    .trim()
                val parts = cleaned.split(" saying ", limit = 2)
                val recipient = parts[0].trim()
                val contact = resolveFamilyContact(recipient)
                val number = contact?.second ?: recipient.filter { it.isDigit() || it == '+' }
                val label = contact?.first ?: number
                val body = if (parts.size > 1) parts[1].trim() else ""
                val smsUri = Uri.parse("smsto:$number")
                val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                    if (body.isNotEmpty()) putExtra("sms_body", body)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(intent)
                return CommandResult(true, if (number.isNotEmpty()) "Opening message to $label." else "Opening Messages.")
            }

            // --- WhatsApp Direct Message ---
            if (text.startsWith("whatsapp ") || text.startsWith("send whatsapp to ") || text.startsWith("message on whatsapp ")) {
                val cleaned = text
                    .removePrefix("send whatsapp to ")
                    .removePrefix("message on whatsapp ")
                    .removePrefix("whatsapp ")
                    .trim()
                val parts = cleaned.split(" saying ", limit = 2)
                val recipient = parts[0].trim()
                val body = if (parts.size > 1) parts[1].trim() else ""
                val contact = resolveFamilyContact(recipient)
                val rawNumber = contact?.second ?: recipient.filter { it.isDigit() }
                val label = contact?.first ?: rawNumber
                if (rawNumber.length >= 10) {
                    val waNumber = if (rawNumber.length == 10) "91$rawNumber" else rawNumber
                    val url = if (body.isNotEmpty()) {
                        "https://wa.me/$waNumber?text=${Uri.encode(body)}"
                    } else {
                        "https://wa.me/$waNumber"
                    }
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        setPackage("com.whatsapp")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    return try {
                        ctx.startActivity(intent)
                        CommandResult(true, "Opening WhatsApp chat with $label.")
                    } catch (_: Exception) {
                        openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        CommandResult(true, "Opening WhatsApp link for $label.")
                    }
                } else {
                    openAppByName(ctx, "whatsapp")
                    return CommandResult(true, "Opening WhatsApp.")
                }
            }

            // --- Ringer Mode (Normal / Vibrate / Silent) ---
            when {
                text.contains("vibrate mode") || text == "ringer vibrate" -> {
                    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    am.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                    return CommandResult(true, "Switched to vibrate mode.")
                }
                text.contains("silent mode") || text == "ringer silent" -> {
                    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    return try {
                        am.ringerMode = AudioManager.RINGER_MODE_SILENT
                        CommandResult(true, "Switched to silent mode.")
                    } catch (_: SecurityException) {
                        openIntent(ctx, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                        CommandResult(true, "Please allow Do Not Disturb access for silent mode.")
                    }
                }
                text.contains("ring mode") || text.contains("normal mode") || text == "ringer normal" -> {
                    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    am.ringerMode = AudioManager.RINGER_MODE_NORMAL
                    return CommandResult(true, "Switched to normal ring mode.")
                }
            }

            // --- Clipboard ---
            if (text.startsWith("copy ") || text.startsWith("clipboard ")) {
                val content = rawText.trim()
                    .replaceFirst(Regex("^(copy|clipboard)\\s+", RegexOption.IGNORE_CASE), "")
                    .trim()
                if (content.isNotEmpty()) {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Jarvis AI", content))
                    return CommandResult(true, "Copied to clipboard.")
                }
            }

            // --- Email Shortcut ---
            if (text.startsWith("send email to ") || text.startsWith("email ")) {
                val cleaned = rawText.trim()
                    .replaceFirst(Regex("^(send email to|email)\\s+", RegexOption.IGNORE_CASE), "")
                    .trim()
                val emailParts = cleaned.split(Regex("\\s+subject\\s+", RegexOption.IGNORE_CASE), limit = 2)
                val recipient = emailParts[0].trim()
                val subject = if (emailParts.size > 1) emailParts[1].trim() else ""
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(recipient)}")).apply {
                    if (subject.isNotEmpty()) putExtra(Intent.EXTRA_SUBJECT, subject)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(intent)
                return CommandResult(true, "Opening email composer for $recipient.")
            }

            // --- Calendar Event ---
            if (text.startsWith("add event ") || text.startsWith("create event ") || text.startsWith("schedule ")) {
                val title = rawText.trim()
                    .replaceFirst(Regex("^(add event|create event|schedule)\\s+", RegexOption.IGNORE_CASE), "")
                    .trim()
                val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI).apply {
                    putExtra(CalendarContract.Events.TITLE, title)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(intent)
                return CommandResult(true, "Opening Calendar to add $title.")
            }

            // --- Weather ---
            if (text == "weather" || text.startsWith("weather in ")) {
                val query = if (text.startsWith("weather in ")) {
                    "weather in ${text.removePrefix("weather in ").trim()}"
                } else {
                    "weather"
                }
                openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")))
                return CommandResult(true, "Opening weather forecast.")
            }

            // --- Open Website ---
            if (text.startsWith("open website ") || text.startsWith("visit ")) {
                val rawUrl = text.removePrefix("open website ").removePrefix("visit ").trim()
                val url = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
                openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                return CommandResult(true, "Opening $rawUrl.")
            }

            // --- Alarm & Timer ---
            if (text.contains("show alarms") || text.contains("list alarms")) {
                openIntent(ctx, Intent(AlarmClock.ACTION_SHOW_ALARMS))
                return CommandResult(true, "Showing your alarms.")
            }
            if (text.contains("show timers") || text.contains("list timers")) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    openIntent(ctx, Intent(AlarmClock.ACTION_SHOW_TIMERS))
                    return CommandResult(true, "Showing your timers.")
                }
            }
            if (text.contains("set alarm") || text.contains("wake me up")) {
                return setAlarmFromText(ctx, text)
            }
            if (text.contains("set timer") || text.contains("timer for")) {
                return setTimerFromText(ctx, text)
            }

            // --- Web / YouTube / Maps Search ---
            if (text.startsWith("search youtube for ") || text.startsWith("play on youtube ")) {
                val query = text.removePrefix("search youtube for ").removePrefix("play on youtube ").trim()
                val intent = Intent(Intent.ACTION_SEARCH).apply {
                    setPackage("com.google.android.youtube")
                    putExtra("query", query)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                return try {
                    ctx.startActivity(intent)
                    CommandResult(true, "Searching YouTube for $query.")
                } catch (_: Exception) {
                    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ctx.startActivity(web)
                    CommandResult(true, "Opening YouTube search for $query.")
                }
            }
            if (text.startsWith("search google for ") || text.startsWith("search for ") || text.startsWith("google ")) {
                val query = text
                    .removePrefix("search google for ")
                    .removePrefix("search for ")
                    .removePrefix("google ")
                    .trim()
                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(web)
                return CommandResult(true, "Searching Google for $query.")
            }
            if (text.startsWith("navigate to ") || text.startsWith("directions to ")) {
                val place = text.removePrefix("navigate to ").removePrefix("directions to ").trim()
                val uri = Uri.parse("geo:0,0?q=${Uri.encode(place)}")
                openIntent(ctx, Intent(Intent.ACTION_VIEW, uri))
                return CommandResult(true, "Opening navigation to $place.")
            }

            // --- Device Settings Shortcuts ---
            when {
                text.contains("wifi settings") || text.contains("open wifi") || text.contains("wi-fi settings") -> {
                    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Settings.Panel.ACTION_WIFI
                    } else {
                        Settings.ACTION_WIFI_SETTINGS
                    }
                    openIntent(ctx, Intent(action))
                    return CommandResult(true, "Opening Wi-Fi settings.")
                }
                text.contains("bluetooth settings") || text.contains("open bluetooth") -> {
                    openIntent(ctx, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    return CommandResult(true, "Opening Bluetooth settings.")
                }
                text.contains("display settings") || text.contains("brightness settings") || text.contains("brightness") -> {
                    openIntent(ctx, Intent(Settings.ACTION_DISPLAY_SETTINGS))
                    return CommandResult(true, "Opening Display settings.")
                }
                text.contains("sound settings") -> {
                    openIntent(ctx, Intent(Settings.ACTION_SOUND_SETTINGS))
                    return CommandResult(true, "Opening Sound settings.")
                }
                text.contains("battery settings") -> {
                    openIntent(ctx, Intent(Intent.ACTION_POWER_USAGE_SUMMARY))
                    return CommandResult(true, "Opening Battery settings.")
                }
                text.contains("airplane mode") -> {
                    openIntent(ctx, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
                    return CommandResult(true, "Opening Airplane Mode settings.")
                }
                text.contains("open settings") || text == "settings" -> {
                    openIntent(ctx, Intent(Settings.ACTION_SETTINGS))
                    return CommandResult(true, "Opening device settings.")
                }
            }

            // --- Camera (Photo / Selfie / Video) ---
            if (text.contains("record video") || text.contains("open video camera")) {
                openIntent(ctx, Intent(MediaStore.ACTION_VIDEO_CAPTURE))
                return CommandResult(true, "Opening video camera.")
            }
            if (text.contains("take selfie") || text.contains("open selfie")) {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    putExtra("android.intent.extras.CAMERA_FACING", 1)
                    putExtra("android.intent.extra.USE_FRONT_CAMERA", true)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(intent)
                return CommandResult(true, "Opening selfie camera.")
            }
            if (text.contains("open camera") || text.contains("take photo") || text.contains("take a photo")) {
                openIntent(ctx, Intent(MediaStore.ACTION_IMAGE_CAPTURE))
                return CommandResult(true, "Opening camera.")
            }

            // --- Dynamic App Launcher ---
            if (text.startsWith("open ") || text.startsWith("launch ") || text.startsWith("start ")) {
                val appQuery = text
                    .removePrefix("open ")
                    .removePrefix("launch ")
                    .removePrefix("start ")
                    .trim()
                if (appQuery == "maps") {
                    openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")))
                    return CommandResult(true, "Opening Maps.")
                }
                val openedName = openAppByName(ctx, appQuery)
                return if (openedName != null) {
                    CommandResult(true, "Opening $openedName.")
                } else if (appQuery == "chrome") {
                    openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
                    CommandResult(true, "Opening browser.")
                } else {
                    CommandResult(true, "I could not find an app named $appQuery on this device.")
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Command failed: $rawText", e)
            return CommandResult(true, "Sorry, I couldn't complete that action.")
        }

        return CommandResult(false)
    }

    fun getDeviceStatus(ctx: Context): DeviceStatus {
        val batteryIntent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batteryPct = if (level >= 0 && scale > 0) {
            (level * 100) / scale
        } else {
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val now = Date()
        return DeviceStatus(
            batteryPercent = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            networkLabel = getNetworkLabel(ctx),
            volumePercent = getVolumePercent(ctx),
            isTorchOn = torchEnabled,
            timeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now),
            dateText = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
        )
    }

    fun getTorchState(): Boolean = torchEnabled

    fun setTorch(ctx: Context, on: Boolean): Boolean {
        return try {
            val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            for (id in cm.cameraIdList) {
                val characteristics = cm.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (!hasFlash) continue
                try {
                    cm.setTorchMode(id, on)
                    torchEnabled = on
                    return true
                } catch (e: CameraAccessException) {
                    Log.w(TAG, "Torch access error for camera $id", e)
                }
            }
            false
        } catch (e: Exception) {
            Log.w(TAG, "Torch failed", e)
            false
        }
    }

    fun openIntent(ctx: Context, intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
    }

    private fun resolveFamilyContact(rawTarget: String): Pair<String, String>? {
        val cleaned = rawTarget
            .trim()
            .lowercase(Locale.getDefault())
            .removePrefix("my ")
            .trim()
        FAMILY_CONTACTS[cleaned]?.let { return it }
        val words = cleaned.split(Regex("""[\s,.'-]+""")).filter { it.isNotEmpty() }.toSet()
        return FAMILY_CONTACTS.entries.firstOrNull { (alias, _) ->
            alias in words
        }?.value
    }

    private fun makeCall(ctx: Context, number: String, displayName: String = number): CommandResult {
        val hasPermission = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
        val action = if (hasPermission) Intent.ACTION_CALL else Intent.ACTION_DIAL
        val intent = Intent(action, Uri.parse("tel:$number")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
        return CommandResult(
            true,
            if (hasPermission) "Calling $displayName." else "Opening dialer for $displayName."
        )
    }

    private fun setAlarmFromText(ctx: Context, text: String): CommandResult {
        val regex = Regex("""(\d{1,2})(?::(\d{2}))?\s*(am|pm)?""")
        val match = regex.find(text)
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (match != null) {
                var hour = match.groupValues[1].toIntOrNull() ?: 7
                val minute = match.groupValues[2].toIntOrNull() ?: 0
                val meridiem = match.groupValues[3]
                if (meridiem == "pm" && hour in 1..11) hour += 12
                if (meridiem == "am" && hour == 12) hour = 0
                putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
                putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
                putExtra(AlarmClock.EXTRA_MESSAGE, "Jarvis Alarm")
            }
        }
        ctx.startActivity(intent)
        return CommandResult(true, "Setting your alarm.")
    }

    private fun setTimerFromText(ctx: Context, text: String): CommandResult {
        val numMatch = Regex("""(\d+)\s*(second|seconds|sec|minute|minutes|min|hour|hours|hr)""").find(text)
        val seconds = if (numMatch != null) {
            val value = numMatch.groupValues[1].toIntOrNull() ?: 1
            when (numMatch.groupValues[2]) {
                "second", "seconds", "sec" -> value
                "hour", "hours", "hr" -> value * 3600
                else -> value * 60
            }
        } else {
            60
        }
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Jarvis Timer")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
        return CommandResult(true, "Timer set for $seconds seconds.")
    }

    private fun getNetworkLabel(ctx: Context): String {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetwork ?: return "Offline"
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
    }

    private fun getVolumePercent(ctx: Context): Int {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return (current * 100) / max
    }

    private fun setVolumePercent(ctx: Context, percent: Int) {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
        am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
    }

    private fun adjustVolume(ctx: Context, direction: Int) {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
    }

    private fun sendMediaKey(ctx: Context, keyCode: Int) {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val eventTime = SystemClock.uptimeMillis()
        am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
        am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
    }

    private fun vibrateDevice(ctx: Context, durationMs: Long) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    private fun openPackage(ctx: Context, pkg: String): Boolean {
        val intent = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return true
    }

    private fun openAppByName(ctx: Context, query: String): String? {
        // 1) Try curated aliases first
        val aliases = APP_ALIASES[query]
        if (aliases != null) {
            for (pkg in aliases) {
                if (openPackage(ctx, pkg)) {
                    return query.replaceFirstChar { it.titlecase(Locale.getDefault()) }
                }
            }
        }

        // 2) Scan launchable installed apps (enabled by <queries> in AndroidManifest.xml)
        val pm = ctx.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(launcherIntent, 0)
        val match = resolveInfos.firstOrNull { info ->
            val label = info.loadLabel(pm).toString().lowercase(Locale.getDefault())
            label == query || label.contains(query)
        } ?: return null

        val pkg = match.activityInfo.packageName
        val label = match.loadLabel(pm).toString()
        return if (openPackage(ctx, pkg)) label else null
    }
}
