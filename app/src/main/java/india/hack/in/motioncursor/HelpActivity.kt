package india.hack.`in`.motioncursor

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import india.hack.`in`.motioncursor.ui.theme.MotionCursorTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val HelpOrange = Color(239, 108, 0) // #EF6C00
private val HelpBlack = Color(0xFF111111)
private val HelpWhite = Color(0xFFFFFFFF)
private val HelpSurface = Color(0xFFFAF6F0)
private val HelpWedgeDark = Color(35, 36, 39)

private data class RadialHelpItem(
    val index: Int,
    val title: String,
    val shortDesc: String,
    val fullDesc: String
)

private val radialHelpItems = listOf(
    RadialHelpItem(
        index = 0,
        title = "Reset",
        shortDesc = "Recenter cursor",
        fullDesc = "Recalculates your current phone holding position and snaps the cursor back to the center of the screen."
    ),
    RadialHelpItem(
        index = 1,
        title = "Swipe Up",
        shortDesc = "Swipe from cursor",
        fullDesc = "Performs a quick swipe upward starting right from the current cursor position."
    ),
    RadialHelpItem(
        index = 2,
        title = "Swipe Down",
        shortDesc = "Swipe from cursor",
        fullDesc = "Performs a quick swipe downward starting right from the current cursor position."
    ),
    RadialHelpItem(
        index = 3,
        title = "Hide",
        shortDesc = "Pause & normal Vol-",
        fullDesc = "Hides the cursor and returns the Volume Down button to normal volume control. Long press Volume Down to show the cursor again."
    ),
    RadialHelpItem(
        index = 4,
        title = "Notify",
        shortDesc = "Notification shade",
        fullDesc = "Pulls down and opens the Android notification panel."
    ),
    RadialHelpItem(
        index = 5,
        title = "Home",
        shortDesc = "Go to home screen",
        fullDesc = "Takes you straight back to the Android home screen."
    ),
    RadialHelpItem(
        index = 6,
        title = "Recents",
        shortDesc = "Recent apps",
        fullDesc = "Opens the Android recent apps / overview window."
    ),
    RadialHelpItem(
        index = 7,
        title = "Back",
        shortDesc = "System back button",
        fullDesc = "Works just like the Android back button to return to the previous screen."
    ),
    RadialHelpItem(
        index = 8,
        title = "Scroll",
        shortDesc = "Tilt scroll mode",
        fullDesc = "Enables hands-free scroll mode: tilt phone backward to scroll bottom-to-top, tilt forward (upward) to scroll top-to-bottom."
    )
)

class HelpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotionCursorTheme {
                HelpScreen(onBackClick = { finish() })
            }
        }
    }
}

@Composable
fun HelpScreen(onBackClick: () -> Unit = {}) {
    val scrollState = rememberScrollState()
    var selectedMenuIndex by remember { mutableIntStateOf(0) }
    val selectedItem = radialHelpItems[selectedMenuIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpSurface)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = HelpOrange,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, HelpBlack)
                ) {
                    Text(
                        text = "GUIDE // MOTION CURSOR",
                        color = HelpBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "HOW TO USE",
                    color = HelpBlack,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            Surface(
                color = HelpBlack,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, HelpOrange),
                modifier = Modifier.clickable { onBackClick() }
            ) {
                Text(
                    text = "← BACK",
                    color = HelpWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Intro Overview Card
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, HelpBlack),
            colors = CardDefaults.cardColors(containerColor = HelpWhite),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ONE-BUTTON CONTROL",
                    color = HelpOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Control almost everything on your phone without touching the screen. Motion Cursor uses your phone's rotation sensor to move a floating cursor wherever you tilt, paired with the Volume Down button for clicks and quick actions.",
                    color = HelpBlack,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Core Controls Section
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, HelpBlack),
            colors = CardDefaults.cardColors(containerColor = HelpWhite),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CORE CONTROLS",
                    color = HelpBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                CoreControlRow(
                    badge = "TILT",
                    title = "Move the Cursor",
                    description = "Once the Accessibility Service is enabled, tilt your phone in any direction to glide the orange cursor across the screen.",
                    badgeBg = HelpOrange,
                    badgeFg = HelpBlack
                )
                CoreControlRow(
                    badge = "VOL -",
                    title = "Short Press → Click",
                    description = "Press the Volume Down button once to tap/click at the cursor's current location.",
                    badgeBg = HelpBlack,
                    badgeFg = HelpWhite
                )
                CoreControlRow(
                    badge = "HOLD",
                    title = "Long Press → Radial Menu",
                    description = "Hold Volume Down to open or close the circular radial menu. When the cursor is hidden, long press Volume Down to bring it back.",
                    badgeBg = HelpBlack,
                    badgeFg = HelpOrange
                )
            }
        }

        // Interactive Radial Menu Preview Card
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, HelpBlack),
            colors = CardDefaults.cardColors(containerColor = HelpWhite),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RADIAL MENU MAP",
                        color = HelpBlack,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Surface(
                        color = HelpOrange.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, HelpBlack)
                    ) {
                        Text(
                            text = "TAP A SLICE",
                            color = HelpBlack,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                InteractiveRadialMenuPreview(
                    selectedIndex = selectedMenuIndex,
                    onSelect = { selectedMenuIndex = it },
                    modifier = Modifier.size(270.dp)
                )

                // Selected Item Detail Banner
                Surface(
                    color = HelpSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, HelpBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(HelpOrange, RoundedCornerShape(8.dp))
                                .border(1.5.dp, HelpBlack, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            MenuIconCanvas(
                                index = selectedItem.index,
                                color = HelpBlack,
                                iconSize = 24.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedItem.index + 1}. ${selectedItem.title.uppercase()}",
                                color = HelpBlack,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selectedItem.fullDesc,
                                color = HelpBlack.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Scroll Mode Highlight Card
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, HelpBlack),
            colors = CardDefaults.cardColors(containerColor = HelpOrange.copy(alpha = 0.14f)),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(HelpBlack, CircleShape)
                            .border(1.5.dp, HelpOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MenuIconCanvas(index = 8, color = HelpOrange, iconSize = 18.dp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SCROLL MODE TIP",
                        color = HelpBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = HelpWhite,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, HelpBlack),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TILT BACKWARD",
                                color = HelpOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Scroll bottom → top",
                                color = HelpBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Surface(
                        color = HelpWhite,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, HelpBlack),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TILT FORWARD",
                                color = HelpOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Scroll top → bottom",
                                color = HelpBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // All 9 Menu Items Complete List
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, HelpBlack),
            colors = CardDefaults.cardColors(containerColor = HelpWhite),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ALL 9 MENU ACTIONS",
                    color = HelpBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                radialHelpItems.forEach { item ->
                    val isSelected = item.index == selectedMenuIndex
                    Surface(
                        color = if (isSelected) HelpOrange.copy(alpha = 0.14f) else HelpSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.5.dp,
                            color = if (isSelected) HelpOrange else HelpBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMenuIndex = item.index }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (isSelected) HelpOrange else HelpWedgeDark,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(1.5.dp, HelpBlack, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                MenuIconCanvas(
                                    index = item.index,
                                    color = if (isSelected) HelpBlack else HelpWhite,
                                    iconSize = 22.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.index + 1}. ${item.title}",
                                    color = HelpBlack,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = item.fullDesc,
                                    color = HelpBlack.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun CoreControlRow(
    badge: String,
    title: String,
    description: String,
    badgeBg: Color,
    badgeFg: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HelpSurface, RoundedCornerShape(10.dp))
            .border(1.5.dp, HelpBlack, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = badgeBg,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.5.dp, HelpBlack),
            modifier = Modifier.width(62.dp)
        ) {
            Text(
                text = badge,
                color = badgeFg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = HelpBlack,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = HelpBlack.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun InteractiveRadialMenuPreview(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            textAlign = AndroidPaint.Align.CENTER
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { offset ->
                val cx = size.width / 2f
                val cy = size.height / 2f
                val dx = offset.x - cx
                val dy = offset.y - cy
                val dist = hypot(dx, dy)
                val maxR = size.width / 2f
                val innerR = maxR * (62f / 150f)

                if (dist in innerR..maxR) {
                    val sliceAngle = 360.0 / radialHelpItems.size
                    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
                    deg = (deg + 360.0 + sliceAngle / 2.0) % 360.0
                    val tappedIndex = (deg / sliceAngle).toInt().coerceIn(0, radialHelpItems.lastIndex)
                    onSelect(tappedIndex)
                }
            }
        }
    ) {
        val scaleFactor = size.width / 300f
        val cx = 150f
        val cy = 150f
        val outerR = 144f
        val innerR = 62f
        val contentR = (outerR + innerR) / 2f
        val sliceAngle = 360f / radialHelpItems.size
        val halfSlice = sliceAngle / 2f
        val gapAngle = 2.4f

        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
            for (item in radialHelpItems) {
                val sectionCenter = -90f + (item.index * sliceAngle)
                val startAngle = sectionCenter - halfSlice + (gapAngle / 2f)
                val sweepAngle = sliceAngle - gapAngle

                val startRad = startAngle * (PI / 180.0)
                val endRad = (startAngle + sweepAngle) * (PI / 180.0)

                val wedgePath = Path().apply {
                    moveTo(
                        cx + cos(startRad).toFloat() * outerR,
                        cy + sin(startRad).toFloat() * outerR
                    )
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = cx - outerR,
                            top = cy - outerR,
                            right = cx + outerR,
                            bottom = cy + outerR
                        ),
                        startAngleDegrees = startAngle,
                        sweepAngleDegrees = sweepAngle,
                        forceMoveTo = false
                    )
                    lineTo(
                        cx + cos(endRad).toFloat() * innerR,
                        cy + sin(endRad).toFloat() * innerR
                    )
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = cx - innerR,
                            top = cy - innerR,
                            right = cx + innerR,
                            bottom = cy + innerR
                        ),
                        startAngleDegrees = startAngle + sweepAngle,
                        sweepAngleDegrees = -sweepAngle,
                        forceMoveTo = false
                    )
                    close()
                }

                val isSelected = item.index == selectedIndex
                drawPath(
                    path = wedgePath,
                    color = if (isSelected) HelpOrange else HelpWedgeDark
                )

                val contentRad = sectionCenter * (PI / 180.0)
                val itemX = cx + cos(contentRad).toFloat() * contentR
                val itemY = cy + sin(contentRad).toFloat() * contentR
                val fgColor = if (isSelected) HelpBlack else HelpWhite

                translate(left = itemX, top = itemY - 6f) {
                    scale(scaleX = 0.78f, scaleY = 0.78f, pivot = Offset.Zero) {
                        drawFloatingMenuIcon(item.index, fgColor)
                    }
                }

                labelPaint.color = fgColor.toArgb()
                drawContext.canvas.nativeCanvas.drawText(
                    item.title,
                    itemX,
                    itemY + 16f,
                    labelPaint
                )
            }

            // Center cursor puck representation
            drawCircle(
                color = HelpOrange,
                radius = 22f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = HelpBlack,
                radius = 22f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = HelpWhite,
                radius = 5f,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
private fun MenuIconCanvas(
    index: Int,
    color: Color,
    iconSize: Dp
) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val s = size.minDimension / 32f
        translate(left = cx, top = cy) {
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                drawFloatingMenuIcon(index = index, color = color)
            }
        }
    }
}

/**
 * Matches the exact Canvas icon geometry from FloatingCrusorManager.kt
 */
private fun DrawScope.drawFloatingMenuIcon(index: Int, color: Color) {
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (index) {
        0 -> { // Reset (Crosshair)
            drawCircle(color = color, radius = 10f, center = Offset.Zero, style = stroke)
            drawCircle(color = color, radius = 3f, center = Offset.Zero, style = stroke)
            drawLine(color, Offset(0f, -15f), Offset(0f, -10f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, 10f), Offset(0f, 15f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(-15f, 0f), Offset(-10f, 0f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(10f, 0f), Offset(15f, 0f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        1 -> { // Swipe Up
            drawLine(color, Offset(0f, 12f), Offset(0f, -12f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, -12f), Offset(-8f, -4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, -12f), Offset(8f, -4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        2 -> { // Swipe Down
            drawLine(color, Offset(0f, -12f), Offset(0f, 12f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, 12f), Offset(-8f, 4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, 12f), Offset(8f, 4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        3 -> { // Hide (Crossed Eye)
            val eyePath = Path().apply {
                moveTo(-13f, 0f)
                quadraticTo(0f, -14f, 13f, 0f)
                quadraticTo(0f, 14f, -13f, 0f)
            }
            drawPath(eyePath, color = color, style = stroke)
            drawCircle(color = color, radius = 4f, center = Offset.Zero, style = stroke)
            drawLine(color, Offset(-12f, 12f), Offset(12f, -12f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        4 -> { // Notify (Bell)
            val bellPath = Path().apply {
                moveTo(-9f, 5f)
                lineTo(-7f, 2f)
                lineTo(-7f, -5f)
                quadraticTo(-7f, -12f, 0f, -12f)
                quadraticTo(7f, -12f, 7f, -5f)
                lineTo(7f, 2f)
                lineTo(9f, 5f)
                close()
            }
            drawPath(bellPath, color = color, style = stroke)
            drawLine(color, Offset(-4f, 9f), Offset(4f, 9f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        5 -> { // Home
            val homePath = Path().apply {
                moveTo(-13f, -2f)
                lineTo(0f, -13f)
                lineTo(13f, -2f)
                lineTo(10f, 1f)
                lineTo(10f, 12f)
                lineTo(-10f, 12f)
                lineTo(-10f, 1f)
                close()
            }
            drawPath(homePath, color = color, style = stroke)
        }

        6 -> { // Recents
            drawRoundRect(
                color = color,
                topLeft = Offset(-12f, -12f),
                size = Size(20f, 24f),
                cornerRadius = CornerRadius(3f, 3f),
                style = stroke
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(-7f, -7f),
                size = Size(20f, 20f),
                cornerRadius = CornerRadius(3f, 3f),
                style = stroke
            )
        }

        7 -> { // Back
            drawRoundRect(
                color = color,
                topLeft = Offset(-13f, -13f),
                size = Size(26f, 26f),
                cornerRadius = CornerRadius(5f, 5f),
                style = stroke
            )
            drawLine(color, Offset(9f, 0f), Offset(-8f, 0f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(-8f, 0f), Offset(0f, -8f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(-8f, 0f), Offset(0f, 8f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }

        8 -> { // Scroll (Double vertical arrows)
            drawLine(color, Offset(0f, -13f), Offset(0f, 13f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, -13f), Offset(-7f, -6f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, -13f), Offset(7f, -6f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, 13f), Offset(-7f, 6f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(0f, 13f), Offset(7f, 6f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HelpScreenPreview() {
    MotionCursorTheme {
        HelpScreen()
    }
}