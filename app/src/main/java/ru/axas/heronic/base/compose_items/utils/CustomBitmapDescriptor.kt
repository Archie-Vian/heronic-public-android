package ru.axas.heronic.base.compose_items.utils

import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory

fun bitmapDescriptorFromVector(
    context: Context,
    vectorResId: Int,
    scale: Double = 1.0
): BitmapDescriptor? {

    // retrieve the actual drawable
    val drawable = ContextCompat.getDrawable(context, vectorResId) ?: return null
    drawable.setBounds(
        0,
        0,
        (drawable.intrinsicWidth * scale).toInt(),
        (drawable.intrinsicHeight * scale).toInt()
    )
    val bm = Bitmap.createBitmap(
        (drawable.intrinsicWidth * scale).toInt(),
        (drawable.intrinsicHeight * scale).toInt(),
        Bitmap.Config.ARGB_8888
    )

    // draw it onto the bitmap
    val canvas = android.graphics.Canvas(bm)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bm)
}