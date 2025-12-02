package com.mizanidev.testmlkit.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import android.view.View
import com.mizanidev.testmlkit.R


class RadiusOverlayView : View {
    private var bm: Bitmap? = null
    private var cv: Canvas? = null
    private var eraser: Paint? = null

    constructor(context: Context?) : super(context) {
        initFrame()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        initFrame()
    }

    constructor(
        context: Context?, attrs: AttributeSet?,
        defStyleAttr: Int
    ) : super(context, attrs, defStyleAttr) {
        initFrame()
    }

    private fun initFrame() {
        eraser = Paint()
        eraser?.setXfermode(PorterDuffXfermode(PorterDuff.Mode.CLEAR))
        eraser?.isAntiAlias = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w != oldw || h != oldh) {
            bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bm?.let { cv = Canvas(it) }

        }
        super.onSizeChanged(w, h, oldw, oldh)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width
        val h = height

        bm?.eraseColor(Color.TRANSPARENT)
        cv?.drawColor(resources.getColor(R.color.orange))
        cv?.drawOval(200f, 100f, w.toFloat() - 200, h.toFloat() - 800f, eraser!!)
        canvas.drawBitmap(bm!!, 15f, 15f, null)
        super.onDraw(canvas)
    }
}
