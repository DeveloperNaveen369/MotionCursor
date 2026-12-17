package india.hack.`in`.motioncursor

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.crypto.hpke.Sender
import android.gesture.GestureStroke
import android.graphics.Path
import android.graphics.Point
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.Surface
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sqrt

class MotionCrusorAccessibilityService : AccessibilityService() , SensorEventListener{

    private lateinit var cursorManager: FloatingCrusorManager
    private lateinit var sensorManager: SensorManager

    private var rotationVectorSensor: Sensor ?=null
    private val rotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)

    private var neutralAngleX: Float ?=null
    private var neutralAngelY: Float ?=null

    private var smootX = 0f
    private  var smootY = 0f

    private var cursorX = 0f
    private var cursorY = 0f
    private var screenWith = 0
    private var screenHeight = 0

    private val cursorSize = 36

    //circular layout
    private var radialMenuOpen = false
    private var longPressTriggered = false
    private var selectedOptionIndex = 0

    private var menuBaseX = 0f
    private var menuBaseY = 0f
    private var lastAngleX = 0f

    private val longPressHandler = Handler(Looper.getMainLooper())
    private val preferences by lazy {
        getSharedPreferences("motion_cursor",MODE_PRIVATE)
    }

    private val longPressRunnable = Runnable {
        longPressTriggered = true

        if (radialMenuOpen) {

            cursorManager.hideRadialMenu()
            radialMenuOpen = false

            android.util.Log.d("MotionCursor", "Radial menu closed")

        } else if (cursorHidden) {

            // Restore cursor at screen center
            cursorX = (screenWith - cursorSize) / 2f
            cursorY = (screenHeight - cursorSize) / 2f

            smootX = 0f
            smootY = 0f

            cursorManager.show()
            cursorHidden = false

            preferences.edit()
                .putBoolean("cursor_hidden", false)
                .apply()

            updateCursor()

            android.util.Log.d("MotionCursor", "Cursor restored")

        } else {

            val position = cursorManager.getCursorCenterOnScreen()

            if (position != null) {

                menuBaseX = smootX
                menuBaseY = smootY

                cursorManager.showRadialMenu(position.x, position.y)

                radialMenuOpen = true
                selectedOptionIndex = 0

                cursorManager.highlightRadialOption(selectedOptionIndex)
            }
        }
    }
    //for handling selected on click
    private var cursorHidden = false
    private var scrollModeEnabled = false
    private var currentAngleX = 0f
    private var currentAngleY = 0f

    //for scroll
    private var scrollGestureInProgress = false
    private var lastScrollTime = 0L

    private val scrollThreshold = 0.18f
    private val scrollCooldown = 250L

    private val rotMat = FloatArray(9)
    private val remapped = FloatArray(9)
    private var neutralMat: FloatArray? = null
    private var lastDisplayRotation = -1

    // Flip to -1f if a direction feels reversed on your phone
    private val xSign = 1f
    private val ySign = 1f

    override fun onServiceConnected() {
        super.onServiceConnected()
        cursorManager = FloatingCrusorManager(this)
        cursorHidden = preferences.getBoolean("cursor_hidden", false)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)?:
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            screenWith = bounds.width()
            screenHeight = bounds.height()
        } else {
            val display = windowManager.defaultDisplay
            val size = Point()
            display.getRealSize(size)
            screenWith = size.x
            screenHeight = size.y
        }

        cursorX = (screenWith - cursorSize)/2f
        cursorY = (screenHeight  - cursorSize)/2f

        if (!cursorHidden) {
            cursorManager.show()
            updateCursor()
        }

        rotationVectorSensor?.let {
            val registered = sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )

            android.util.Log.d("MotionCursor", "Sensor registered: $registered")
        } ?: run {
            android.util.Log.e("MotionCursor", "Rotation vector sensor not found")
        }

    }

    private fun updateCursor() {
        cursorManager.updatePosition(cursorX.toInt(),cursorY.toInt())
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

    }

    override fun onInterrupt() {

    }

    override fun onDestroy() {
        if (::cursorManager.isInitialized){
            cursorManager.hide()
        }
        super.onDestroy()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event == null || cursorHidden == true) return

        android.util.Log.d("MotionCursor", "Sensor event received")
        if (event.sensor.type != Sensor.TYPE_GAME_ROTATION_VECTOR && event.sensor.type != Sensor.TYPE_ROTATION_VECTOR ) return

        android.util.Log.d(
            "MotionCrusor",
            "Sensor: ${event.sensor.name}, Type: ${event.sensor.type}, Values: ${event.values.joinToString()}"
        )
        UserSavedSettings.init(this)
        // ---- CRASH FIX ----
        // Some devices return 5 values, but getRotationMatrixFromVector only accepts 3 or 4
        val size = event.values.size
        if (size < 3) return
        val vec = event.values.copyOf(if (size >= 4) 4 else 3)

        SensorManager.getRotationMatrixFromVector(rotationMatrix, vec)
        // -------------------
        val r = rotationMatrix

// Pitch (forward/back): full-range version, doesn't fold back at 90°
        val angleY = atan2(-r[7], r[8])

// Roll (left/right): abs() stops the 180° jump when the screen tilts past vertical
        val horizontal = sqrt(r[6] * r[6] + r[8] * r[8])
        val angleX = if (horizontal > 0.15f) {
            atan2(-r[6], abs(r[8]))
        } else {
            lastAngleX   // phone is almost exactly upright, so roll is undefined: keep the old value
        }
        lastAngleX = angleX

        currentAngleX = angleX
        currentAngleY = angleY
        android.util.Log.d(
            "MotionCrusor",
            "Angles: X=$angleX, Y=$angleY"
        )

        if (neutralAngleX == null || neutralAngelY == null){
            neutralAngleX = angleX
            neutralAngelY = angleY
            return
        }
        val deltaX = wrapAngle(angleX - neutralAngleX!!)
        val deltaY = wrapAngle(angleY - neutralAngelY!!)

        android.util.Log.d(
            "MotionCrusor",
            "Delta: X=$deltaX, Y=$deltaY"
        )

        val targetX = normalizeAngle(deltaX)
        val targetY = -normalizeAngle(deltaY)
//        val smoothing = 0.15f
        val smoothing: Float = UserSavedSettings.getSmoothValue("smooth")
        smootX += (targetX - smootX) * smoothing
        smootY += (targetY - smootY) * smoothing

        // Menu mode: select options instead of moving cursor
        if (radialMenuOpen) {
            updateRadialSelection()
            return
        }
        if (scrollModeEnabled) {

            if (smootY < -scrollThreshold) {
                performScrollGesture(true)
            } else if (smootY > scrollThreshold) {
                performScrollGesture(false)
            }

            return
        }

        // Normal mode: move cursor

        val maxX = (screenWith - cursorSize).toFloat()
        val maxY = (screenHeight - cursorSize).toFloat()

        cursorX = (screenWith / 2f) + (smootX * maxX / 2f)
        cursorY = (screenHeight / 2f) + (smootY * maxY / 2f)

        updateCursor()
    }

    // Element [i][2] of (neutralᵀ × current): the screen normal expressed in the neutral frame
    private fun relZ(n: FloatArray, c: FloatArray, i: Int): Float =
        n[i] * c[2] + n[3 + i] * c[5] + n[6 + i] * c[8]

    @Suppress("DEPRECATION")
    private fun currentDisplayRotation(): Int =
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.rotation

    private fun normalizeAngle(angle: Float): Float {
        val deadZone = 0.06f
//        val maxAngle = 0.75f
        val maxAngle = UserSavedSettings.getSpeed("speed")
        val magnitude = abs(angle)

        if (magnitude < deadZone) return 0f

        val normalized =
            (magnitude - deadZone) / (maxAngle - deadZone)

        return angle.sign * normalized.coerceIn(0f, 1f)
    }
    private fun wrapAngle(angle: Float): Float {
        var result = angle

        while (result > Math.PI.toFloat()) {
            result -= (2 * Math.PI).toFloat()
        }

        while (result < -Math.PI.toFloat()) {
            result += (2 * Math.PI).toFloat()
        }

        return result
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {

        if (event == null) return false

        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {



            when (event.action) {

                KeyEvent.ACTION_DOWN -> {

                    if (event.repeatCount == 0) {
                        longPressTriggered = false

                        longPressHandler.removeCallbacks(longPressRunnable)
                        longPressHandler.postDelayed(
                            longPressRunnable,
                            500L
                        )
                    }
                    if (cursorHidden){
                        val audioManager =
                            getSystemService(AUDIO_SERVICE) as AudioManager

                        audioManager.adjustStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            AudioManager.ADJUST_LOWER,
                            AudioManager.FLAG_SHOW_UI
                        )

                        return true
                    }

                    return true
                }

                KeyEvent.ACTION_UP -> {

                    longPressHandler.removeCallbacks(longPressRunnable)

                    if (!longPressTriggered) {

                        if (scrollModeEnabled) {

                            scrollModeEnabled = false

                            android.util.Log.d(
                                "MotionCursor",
                                "Scroll Mode Disabled"
                            )

                        } else if (radialMenuOpen) {

                            android.util.Log.d(
                                "MotionCursor",
                                "Selected option: $selectedOptionIndex"
                            )

                            executeSelectedOption()

                        } else {

                            performCursorClick()
                        }
                    }

                    return true
                }
            }

            return true
        }

        return super.onKeyEvent(event)
    }

    private fun performCursorClick() {

        val position = cursorManager.getCursorCenterOnScreen()?:return



        val clickX = position.x.toFloat()
        val clickY = position.y.toFloat()

        val path  = Path().apply {
            moveTo(clickX,clickY)
        }
        val stroke  = GestureDescription.StrokeDescription(path,0,50)

        val gesture  = GestureDescription.Builder()
            .addStroke(stroke).build()

        dispatchGesture(gesture,object : AccessibilityService.GestureResultCallback(){

            override fun onCompleted(gestureDescription: GestureDescription?) {
                super.onCompleted(gestureDescription)
                android.util.Log.d(
                    "MotionCrusorClick",
                    "Click completed at X=$clickX, Y=$clickY"
                )
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                super.onCancelled(gestureDescription)
                android.util.Log.e("MotionCrusorClick", "Click cancelled")
            }
        },null)
    }

//    private fun getStatusBarHeight():Int{
//        val resourecsId = resources.getIdentifier("status_bar_height","dimen","android")
//
//        return if (resourecsId>0){
//            resources.getDimensionPixelSize(resourecsId)
//        }else{
//            0
//        }
//    }
    private fun updateRadialSelection() {

    // Calculate tilt movement relative to menu opening position
    val dx = smootX - menuBaseX
    val dy = smootY - menuBaseY

    // Ignore very small movements
    val distance = kotlin.math.sqrt(dx * dx + dy * dy)

    if (distance < 0.12f) return

    // Calculate direction in radians
    val angle = atan2(dy, dx)

    // Convert direction into one of 8 options
    val index = (
            (angle + PI / 2 + 2 * PI) / (PI / 4)
            ).roundToInt() % 9

    if (index != selectedOptionIndex) {

        selectedOptionIndex = index

        cursorManager.highlightRadialOption(index)

        android.util.Log.d(
            "MotionCursor",
            "Highlighted option index: $index"
        )
        }
    }


    private fun executeSelectedOption() {

        // Close the menu before executing the selected action
        cursorManager.hideRadialMenu()
        radialMenuOpen = false

        when (selectedOptionIndex) {

            4 -> {
                // Volume Up - Notifications
//
                performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            }

            1 -> {
                // swip up
                performSwipe(true)

            }
            2->{
                //swip down
                performSwipe(false)
            }

            3 -> {
                // Hide Cursor
                cursorManager.hide()
                cursorHidden = true

                preferences.edit()
                    .putBoolean("cursor_hidden", true)
                    .apply()
            }

            0 -> {
                // Recalibrate using the phone's current orientation

                neutralAngleX = currentAngleX
                neutralAngelY = currentAngleY

                smootX = 0f
                smootY = 0f

                menuBaseX = 0f
                menuBaseY = 0f

                cursorX = (screenWith - cursorSize) / 2f
                cursorY = (screenHeight - cursorSize) / 2f

                updateCursor()

                android.util.Log.d(
                    "MotionCursor",
                    "Cursor recalibrated to current phone orientation"
                )
            }

            5 -> {
                // Home
                performGlobalAction(GLOBAL_ACTION_HOME)

            }

            6 -> {
                // Recent Apps
                performGlobalAction(GLOBAL_ACTION_RECENTS)
            }

            7 -> {
                // Back
                performGlobalAction(GLOBAL_ACTION_BACK)
            }

            8 -> {
                scrollModeEnabled = !scrollModeEnabled

                android.util.Log.d(
                    "MotionCursor",
                    "Scroll Mode: $scrollModeEnabled"
                )
            }
        }

        android.util.Log.d(
            "MotionCursor",
            "Executed option: $selectedOptionIndex"
        )
    }

    private fun performScrollGesture(scrollUp: Boolean) {

        if (scrollGestureInProgress) return

        val currentTime = SystemClock.uptimeMillis()
        if (currentTime - lastScrollTime < scrollCooldown) return

        val position = cursorManager.getCursorCenterOnScreen()

        val x = position?.x?.toFloat() ?: screenWith / 2f
        val centerY = position?.y?.toFloat() ?: screenHeight / 2f

        val distance = 100f

        val startY: Float
        val endY: Float

        if (scrollUp) {
            startY = (centerY + distance).coerceAtMost((screenHeight - 10).toFloat())
            endY = (centerY - distance).coerceAtLeast(10f)
        } else {
            startY = (centerY - distance).coerceAtLeast(10f)
            endY = (centerY + distance).coerceAtMost((screenHeight - 10).toFloat())
        }

        val path = Path().apply {
            moveTo(x, startY)
            lineTo(x, endY)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0,
                    180
                )
            )
            .build()

        scrollGestureInProgress = true
        lastScrollTime = currentTime

        val accepted = dispatchGesture(
            gesture,
            object : AccessibilityService.GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    scrollGestureInProgress = false
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    scrollGestureInProgress = false
                }
            },
            null
        )

        if (!accepted) {
            scrollGestureInProgress = false
        }
    }

    private fun performSwipe(up: Boolean) {
        val point = cursorManager.getCursorCenterOnScreen() ?: return

        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - 1).toFloat()
        val maxY = (metrics.heightPixels - 1).toFloat()

        val startX = point.x.toFloat().coerceIn(0f, maxX)
        val startY = point.y.toFloat().coerceIn(0f, maxY)

        val distance = 300 * metrics.density

        val endY = (if (up) startY - distance else startY + distance)
            .coerceIn(0f, maxY)

        // Cursor is at the edge, so there's nothing to swipe
        if (kotlin.math.abs(endY - startY) < 1f) return

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(startX, endY)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 180L))
            .build()

        dispatchGesture(gesture, null, null)
    }

}