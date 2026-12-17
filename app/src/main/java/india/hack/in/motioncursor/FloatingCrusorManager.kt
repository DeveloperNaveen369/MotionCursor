package india.hack.`in`.motioncursor



import android.accessibilityservice.AccessibilityService

import android.content.Context

import android.graphics.Canvas

import android.graphics.Color

import android.graphics.Paint

import android.graphics.Path

import android.graphics.PixelFormat

import android.graphics.RectF

import android.graphics.Typeface

import android.graphics.drawable.GradientDrawable

import android.os.Build

import android.util.DisplayMetrics

import android.view.Gravity

import android.view.View

import android.view.WindowManager

import androidx.compose.ui.platform.LocalContext

import kotlin.math.cos

import kotlin.math.sin



class FloatingCrusorManager(

    private val service: AccessibilityService

) {

    init {

        UserSavedSettings.init(context =service.applicationContext)

    }



    private val windowManager =

        service.getSystemService(AccessibilityService.WINDOW_SERVICE) as WindowManager



    private var cursorView: View? = null

    private var radialMenuView: RadialMenuView? = null





    private val orange = Color.rgb(239, 108, 0)





    private var layoutParams = WindowManager.LayoutParams(

        dp(UserSavedSettings.getCursorSize("cursor_size")),

        dp(UserSavedSettings.getCursorSize("cursor_size")),

        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,

        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or

                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,

        PixelFormat.TRANSLUCENT

    ).apply {

        gravity = Gravity.TOP or Gravity.START

        x = 0

        y = 0

    }



// ---------- CURSOR ----------



    fun show() {

        if (cursorView != null) return



        val cursor = View(service).apply {

            background = GradientDrawable().apply {

                shape = GradientDrawable.OVAL

                setColor(orange)

                setStroke(dp(3), Color.WHITE)

            }

            elevation = dp(5).toFloat()

        }



        cursorView = cursor

        windowManager.addView(cursor, layoutParams)

    }



    fun updatePosition(x1: Int, y1: Int) {

        val view = cursorView ?: return

        layoutParams = WindowManager.LayoutParams(

            dp(UserSavedSettings.getCursorSize("cursor_size")),

            dp(UserSavedSettings.getCursorSize("cursor_size")),

            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,

            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or

                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,

            PixelFormat.TRANSLUCENT

        ).apply {

            gravity = Gravity.TOP or Gravity.START

            x = 0

            y = 0

        }



        val cursorWidth = if (view.width > 0) view.width else layoutParams.width

        val cursorHeight = if (view.height > 0) view.height else layoutParams.height



        val (screenWidth, screenHeight) = getScreenDimensions()

        val maxX = (screenWidth - cursorWidth).coerceAtLeast(0)

        val maxY = (screenHeight - cursorHeight).coerceAtLeast(0)



        layoutParams.x = x1.coerceIn(0, maxX)

        layoutParams.y = y1.coerceIn(0, maxY)



        windowManager.updateViewLayout(view, layoutParams)

    }



    fun hide() {

        cursorView?.let {

            windowManager.removeView(it)

        }

        cursorView = null

    }



    fun getCursorX(): Int = layoutParams.x



    fun getCursorY(): Int = layoutParams.y



    fun getCursorCenterOnScreen(): android.graphics.Point? {

        val view = cursorView ?: return null



        val location = IntArray(2)

        view.getLocationOnScreen(location)



        return android.graphics.Point(

            location[0] + view.width / 2,

            location[1] + view.height / 2

        )

    }



// ---------- RADIAL MENU ----------



    fun showRadialMenu(centerX: Int, centerY: Int) {

        if (radialMenuView != null) return



        val menuSize = dp(245)

        val (screenWidth, screenHeight) = getScreenDimensions()



        val maxX = (screenWidth - menuSize).coerceAtLeast(0)

        val maxY = (screenHeight - menuSize).coerceAtLeast(0)



        val clampedX = (centerX - menuSize / 2).coerceIn(0, maxX)

        val clampedY = (centerY - menuSize / 2).coerceIn(0, maxY)



        val menu = RadialMenuView()



        val params = WindowManager.LayoutParams(

            menuSize,

            menuSize,

            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,

            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or

                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,

            PixelFormat.TRANSLUCENT

        ).apply {

            gravity = Gravity.TOP or Gravity.START

            x = clampedX

            y = clampedY

        }



        radialMenuView = menu

        windowManager.addView(menu, params)



        highlightRadialOption(0)

    }



    private fun getScreenDimensions(): Pair<Int, Int> {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

            val bounds = windowManager.currentWindowMetrics.bounds

            bounds.width() to bounds.height()

        } else {

            val metrics = DisplayMetrics()

            @Suppress("DEPRECATION")

            windowManager.defaultDisplay.getMetrics(metrics)

            metrics.widthPixels to metrics.heightPixels

        }

    }



    fun highlightRadialOption(index: Int) {

        radialMenuView?.setSelectedOption(index)

    }



    fun hideRadialMenu() {

        radialMenuView?.let {

            windowManager.removeView(it)

        }

        radialMenuView = null

    }



// ---------- RADIAL MENU DRAWING ----------



    private inner class RadialMenuView : View(service) {



        private var selectedIndex = 0



        private val black = Color.rgb(35, 36, 39)

        private val white = Color.WHITE



        private val labels = listOf(

            "Reset",

            "Swipe Up",

            "Swipe Down",

            "Hide",

            "Notify",

            "Home",

            "Recents",

            "Back",

            "Scroll"

        )



        private val wedgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {

            style = Paint.Style.FILL

        }



        private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {

            style = Paint.Style.STROKE

            strokeWidth = 2.5f

            strokeCap = Paint.Cap.ROUND

            strokeJoin = Paint.Join.ROUND

        }



        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {

            textAlign = Paint.Align.CENTER

            textSize = 9f

            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

        }



        private val outerBounds = RectF()

        private val innerBounds = RectF()

        private val wedgePath = Path()



        private val bellPath = Path().apply {

            moveTo(-9f, 5f)

            lineTo(-7f, 2f)

            lineTo(-7f, -5f)

            quadTo(-7f, -12f, 0f, -12f)

            quadTo(7f, -12f, 7f, -5f)

            lineTo(7f, 2f)

            lineTo(9f, 5f)

            close()

        }



        private val eyePath = Path().apply {

            moveTo(-13f, 0f)

            quadTo(0f, -14f, 13f, 0f)

            quadTo(0f, 14f, -13f, 0f)

        }



        private val homePath = Path().apply {

            moveTo(-13f, -2f)

            lineTo(0f, -13f)

            lineTo(13f, -2f)

            lineTo(10f, 1f)

            lineTo(10f, 12f)

            lineTo(-10f, 12f)

            lineTo(-10f, 1f)

            close()

        }



        private val recentBackRect = RectF(-12f, -12f, 8f, 12f)

        private val recentFrontRect = RectF(-7f, -7f, 13f, 13f)

        private val backBoxRect = RectF(-13f, -13f, 13f, 13f)



        fun setSelectedOption(index: Int) {

            if (index !in labels.indices) return

            selectedIndex = index

            invalidate()

        }



        override fun onDraw(canvas: Canvas) {

            super.onDraw(canvas)



            val scale = width / 300f

            canvas.save()

            canvas.scale(scale, scale)



            val centerX = 150f

            val centerY = 150f



            val outerRadius = 144f

            val innerRadius = 62f

            val contentRadius = (outerRadius + innerRadius) / 2f



            val sliceAngle = 360f / labels.size

            val halfSlice = sliceAngle / 2f

            val gapAngle = 2.4f



            outerBounds.set(

                centerX - outerRadius,

                centerY - outerRadius,

                centerX + outerRadius,

                centerY + outerRadius

            )



            innerBounds.set(

                centerX - innerRadius,

                centerY - innerRadius,

                centerX + innerRadius,

                centerY + innerRadius

            )



            for (i in labels.indices) {

                val sectionCenter = -90f + (i * sliceAngle)

                val startAngle = sectionCenter - halfSlice + (gapAngle / 2f)

                val sweepAngle = sliceAngle - gapAngle



                val selected = i == selectedIndex

                wedgePaint.color = if (selected) white else black



                wedgePath.reset()

                val startRadians = Math.toRadians(startAngle.toDouble())

                val endRadians = Math.toRadians((startAngle + sweepAngle).toDouble())



                wedgePath.moveTo(

                    centerX + cos(startRadians).toFloat() * outerRadius,

                    centerY + sin(startRadians).toFloat() * outerRadius

                )

                wedgePath.arcTo(outerBounds, startAngle, sweepAngle, false)

                wedgePath.lineTo(

                    centerX + cos(endRadians).toFloat() * innerRadius,

                    centerY + sin(endRadians).toFloat() * innerRadius

                )

                wedgePath.arcTo(innerBounds, startAngle + sweepAngle, -sweepAngle, false)

                wedgePath.close()



                canvas.drawPath(wedgePath, wedgePaint)



                val contentRadians = Math.toRadians(sectionCenter.toDouble())

                val itemX = centerX + cos(contentRadians).toFloat() * contentRadius

                val itemY = centerY + sin(contentRadians).toFloat() * contentRadius



                val fgColor = if (selected) black else white



                drawIcon(canvas, i, itemX, itemY - 6f, fgColor)



                textPaint.color = fgColor

                canvas.drawText(labels[i], itemX, itemY + 16f, textPaint)

            }



            canvas.restore()

        }



// ---------- ICONS ----------



        private fun drawIcon(

            canvas: Canvas,

            index: Int,

            x: Float,

            y: Float,

            color: Int

        ) {

            canvas.save()

            canvas.translate(x, y)

            canvas.scale(0.75f, 0.75f)



            iconPaint.color = color



            when (index) {

// Notification (0)

                4 -> {

                    canvas.drawPath(bellPath, iconPaint)

                    canvas.drawLine(-4f, 9f, 4f, 9f, iconPaint)

                }



// Swipe Up (1)

                1 -> {

                    canvas.drawLine(0f, 12f, 0f, -12f, iconPaint)

                    canvas.drawLine(0f, -12f, -8f, -4f, iconPaint)

                    canvas.drawLine(0f, -12f, 8f, -4f, iconPaint)

                }



// Swipe Down (2)

                2 -> {

                    canvas.drawLine(0f, -12f, 0f, 12f, iconPaint)

                    canvas.drawLine(0f, 12f, -8f, 4f, iconPaint)

                    canvas.drawLine(0f, 12f, 8f, 4f, iconPaint)

                }



// Hide (3)

                3 -> {

                    canvas.drawPath(eyePath, iconPaint)

                    canvas.drawCircle(0f, 0f, 4f, iconPaint)

                    canvas.drawLine(-12f, 12f, 12f, -12f, iconPaint)

                }



// Reset (4)

                0 -> {

                    canvas.drawCircle(0f, 0f, 10f, iconPaint)

                    canvas.drawCircle(0f, 0f, 3f, iconPaint)

                    canvas.drawLine(0f, -15f, 0f, -10f, iconPaint)

                    canvas.drawLine(0f, 10f, 0f, 15f, iconPaint)

                    canvas.drawLine(-15f, 0f, -10f, 0f, iconPaint)

                    canvas.drawLine(10f, 0f, 15f, 0f, iconPaint)

                }



// Home (5)

                5 -> {

                    canvas.drawPath(homePath, iconPaint)

                }



// Recent apps (6)

                6 -> {

                    canvas.drawRoundRect(recentBackRect, 3f, 3f, iconPaint)

                    canvas.drawRoundRect(recentFrontRect, 3f, 3f, iconPaint)

                }



// Back (7)

                7 -> {

                    canvas.drawRoundRect(backBoxRect, 5f, 5f, iconPaint)

                    canvas.drawLine(9f, 0f, -8f, 0f, iconPaint)

                    canvas.drawLine(-8f, 0f, 0f, -8f, iconPaint)

                    canvas.drawLine(-8f, 0f, 0f, 8f, iconPaint)

                }



// Scroll (8)

                8 -> {

                    canvas.drawLine(0f, -13f, 0f, 13f, iconPaint)

                    canvas.drawLine(0f, -13f, -7f, -6f, iconPaint)

                    canvas.drawLine(0f, -13f, 7f, -6f, iconPaint)

                    canvas.drawLine(0f, 13f, -7f, 6f, iconPaint)

                    canvas.drawLine(0f, 13f, 7f, 6f, iconPaint)

                }

            }



            canvas.restore()

        }

    }



// ---------- UTILITIES ----------



    private fun dp(value: Int): Int {

        return (value * service.resources.displayMetrics.density).toInt()

    }

}