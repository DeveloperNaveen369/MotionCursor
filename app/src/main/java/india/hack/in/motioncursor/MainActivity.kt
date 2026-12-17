package india.hack.`in`.motioncursor

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import india.hack.`in`.motioncursor.ui.theme.MotionCursorTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

private const val SPEED_MIN = 0.3f
private const val SPEED_MAX = 0.9f

private val RetroOrange = Color(239, 108, 0) // #EF6C00
private val RetroBlack = Color(0xFF111111)
private val RetroWhite = Color(0xFFFFFFFF)
private val RetroSurface = Color(0xFFFAF6F0)
private val RetroGridBg = Color(0xFFF2ECE4)

class MainActivity : ComponentActivity(), SensorEventListener {

    private val tiltX = mutableFloatStateOf(0f)
    private val tiltY = mutableFloatStateOf(0f)

    private lateinit var sensorManager: SensorManager
    private var rotationVectorSensor: Sensor? = null

    private val rotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var smoothX = 0f
    private var smoothY = 0f

    private var neutralAngleX: Float? = null
    private var neutalAngleY: Float? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        UserSavedSettings.init(context = applicationContext)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        rotationVectorSensor =
            sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        setContent {
            MotionCursorTheme {
                MotionCursorScreen(
                    tiltX = tiltX.floatValue,
                    tiltY = tiltY.floatValue
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        rotationVectorSensor?.let { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        if (event.sensor.type != Sensor.TYPE_GAME_ROTATION_VECTOR &&
            event.sensor.type != Sensor.TYPE_ROTATION_VECTOR
        ) return

        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        SensorManager.getOrientation(rotationMatrix, orientation)

        val angleX = orientation[2]
        val angleY = orientation[1]

        if (neutralAngleX == null || neutalAngleY == null) {
            neutralAngleX = angleX
            neutalAngleY = angleY
            smoothX = 0f
            smoothY = 0f
            tiltX.floatValue = 0f
            tiltY.floatValue = 0f
            return
        }

        val deltaX = wrapAngle(angleX - neutralAngleX!!)
        val deltaY = wrapAngle(angleY - neutalAngleY!!)

        val targetX = normalizeAngle(deltaX)
        val targetY = -normalizeAngle(deltaY)

        val smoothing: Float = UserSavedSettings.getSpeed("smooth")
        smoothX += (targetX - smoothX) * smoothing
        smoothY += (targetY - smoothY) * smoothing

        tiltX.floatValue = smoothX
        tiltY.floatValue = smoothY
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

    private fun normalizeAngle(angle: Float): Float {
        val deadZone = 0.06f
        val maxAngle: Float = UserSavedSettings.getSpeed("speed")
        val magnitude = abs(angle)

        if (magnitude < deadZone) return 0f
        val normalized = (magnitude - deadZone) / (maxAngle - deadZone)
        return angle.sign * normalized.coerceIn(0f, 1f)
    }
}

// Converts between stored speed (lower = faster) and UI slider value (higher = faster)
private fun storedSpeedToUiSpeed(stored: Float): Float =
    (SPEED_MAX + SPEED_MIN - stored.coerceIn(SPEED_MIN, SPEED_MAX)).coerceIn(SPEED_MIN, SPEED_MAX)

private fun uiSpeedToStoredSpeed(uiValue: Float): Float =
    (SPEED_MAX + SPEED_MIN - uiValue.coerceIn(SPEED_MIN, SPEED_MAX)).coerceIn(SPEED_MIN, SPEED_MAX)

@Composable
fun MotionCursorScreen(tiltX: Float = 0f, tiltY: Float = 0f) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    if (!isInPreview) {
        UserSavedSettings.init(context = context.applicationContext)
    }

    val serviceClassName = if (isInPreview) {
        ""
    } else {
        MotionCrusorAccessibilityService::class.java.name
    }

    var isServiceEnabled by remember(isInPreview) {
        mutableStateOf(
            if (isInPreview) false else isAccessibilityServiceEnabled(context, serviceClassName)
        )
    }

    if (!isInPreview) {
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            isServiceEnabled = isAccessibilityServiceEnabled(context, serviceClassName)
        }
    }

    var uiSpeed by remember(isInPreview) {
        mutableFloatStateOf(
            if (isInPreview) 0.6f else storedSpeedToUiSpeed(UserSavedSettings.getSpeed("speed"))
        )
    }
    var progressSmooth by remember(isInPreview) {
        mutableFloatStateOf(
            if (isInPreview) 0.15f else UserSavedSettings.getSmoothValue("smooth")
        )
    }
    var progressCursorSize by remember(isInPreview) {
        mutableIntStateOf(
            if (isInPreview) 32 else UserSavedSettings.getCursorSize("cursor_size")
        )
    }

    val accessibilitySettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (!isInPreview) {
            isServiceEnabled = isAccessibilityServiceEnabled(context, serviceClassName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroSurface)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Retro Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Surface(
                    color = RetroOrange,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, RetroBlack)
                ) {
                    Text(
                        text = "HELP || MORE",
                        color = RetroBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,

                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp).clickable{
                            val intent = Intent(context, HelpActivity::class.java)
                            context.startActivity(intent)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "MOTION CURSOR",
                    color = RetroBlack,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            // Live Tilt Readout Chip
            Surface(
                color = RetroBlack,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, RetroOrange)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "X: ${"%.2f".format(tiltX)}",
                        color = RetroOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Y: ${"%.2f".format(tiltY)}",
                        color = RetroWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Accessibility Service Status Card
        AccessibilityStatusCard(
            isEnabled = isServiceEnabled,
            onOpenSettings = {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                accessibilitySettingsLauncher.launch(intent)
            }
        )

        // Retro Cursor Stage
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, RetroBlack),
            colors = CardDefaults.cardColors(containerColor = RetroOrange),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRACKING FIELD/Preview",
                        color = RetroBlack,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "SIZE ${progressCursorSize}DP",
                        color = RetroOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RetroGridBg)
                        .border(1.5.dp, RetroBlack, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val halfCursor = (progressCursorSize * 0.5f).dp
                    val maxX = (maxWidth * 0.5f - halfCursor).coerceAtLeast(0.dp)
                    val maxY = (maxHeight * 0.5f - halfCursor).coerceAtLeast(0.dp)


                    // Motion Cursor Puck
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(
                                x = maxX * tiltX.coerceIn(-1f, 1f),
                                y = maxY * tiltY.coerceIn(-1f, 1f)
                            )
                            .size(progressCursorSize.dp)
                            .shadow(3.dp, CircleShape)
                            .background(RetroOrange, CircleShape)
                            .border(2.dp, RetroBlack, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(RetroWhite, CircleShape)
                        )
                    }
                }
            }
        }

        // Calibration Controls Card
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, RetroBlack),
            colors = CardDefaults.cardColors(containerColor = RetroWhite),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "CALIBRATION",
                    color = RetroBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                // Speed Slider (Higher value = Higher speed)
                RetroSliderControl(
                    label = "SPEED",
                    valueText = "${"%.2f".format(uiSpeed)}",
                    value = uiSpeed,
                    valueRange = SPEED_MIN..SPEED_MAX,
                    onValueChange = { newValue ->
                        uiSpeed = newValue
                        if (!isInPreview) {
                            UserSavedSettings.saveSpeed("speed", uiSpeedToStoredSpeed(newValue))
                        }
                    }
                )

                // Smoothness Slider
                RetroSliderControl(
                    label = "SMOOTHNESS",
                    valueText = "${"%.2f".format(progressSmooth)}",
                    value = progressSmooth,
                    valueRange = 0.05f..0.4f,
                    onValueChange = { newValue ->
                        progressSmooth = newValue
                        if (!isInPreview) {
                            UserSavedSettings.saveSmooth("smooth", newValue)
                        }
                    }
                )

                // Cursor Size Slider
                RetroSliderControl(
                    label = "CURSOR SIZE",
                    valueText = "${progressCursorSize} dp",
                    value = progressCursorSize.toFloat(),
                    valueRange = 11f..69f,
                    onValueChange = { newValue ->
                        val intVal = newValue.roundToInt()
                        progressCursorSize = intVal
                        if (!isInPreview) {
                            UserSavedSettings.save_cursorSize("cursor_size", intVal)
                        }
                    }
                )
            }
        }
    }
}

fun isAccessibilityServiceEnabled(
    context: Context,
    serviceClassName: String
): Boolean {
    if (serviceClassName.isBlank()) return false

    val platformAm = ContextCompat.getSystemService(
        context,
        android.view.accessibility.AccessibilityManager::class.java
    ) ?: return false

    val targetComponent = ComponentName(context.packageName, serviceClassName)
    val enabledServices: List<AccessibilityServiceInfo> =
        platformAm.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .orEmpty()

    return enabledServices.any { serviceInfo: AccessibilityServiceInfo ->
        val resolvedService = serviceInfo.resolveInfo?.serviceInfo ?: return@any false
        resolvedService.packageName == targetComponent.packageName &&
                resolvedService.name == targetComponent.className
    }
}

@Composable
fun AccessibilityStatusCard(
    isEnabled: Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, RetroBlack),
        colors = CardDefaults.cardColors(
            containerColor =  RetroWhite
        ),
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = if (isEnabled) Color(0xFF16A34A) else RetroOrange,
                            shape = CircleShape
                        )
                        .border(1.5.dp, RetroBlack, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ACCESSIBILITY SERVICE",
                        color = RetroBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (isEnabled) "Service running" else "Service disabled",
                        color = RetroBlack,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (!isEnabled) {
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, RetroBlack),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RetroOrange,
                        contentColor = RetroBlack
                    )
                ) {
                    Text(
                        text = "ENABLE",
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RetroSliderControl(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = RetroBlack,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Surface(
                color = RetroBlack,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = valueText,
                    color = RetroWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = RetroOrange,
                activeTrackColor = RetroBlack,
                inactiveTrackColor = RetroBlack.copy(alpha = 0.20f)
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MotionCursorScreenPreview() {
    MotionCursorTheme {
        MotionCursorScreen(tiltX = 0.25f, tiltY = -0.15f)
    }
}