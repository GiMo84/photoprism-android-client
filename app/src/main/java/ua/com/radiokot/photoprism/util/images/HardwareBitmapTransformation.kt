package ua.com.radiokot.photoprism.util.images

import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresApi
import com.squareup.picasso.Transformation

/**
 * Moves the bitmap to the graphics memory, keeping its color space and gain map.
 *
 * If the bitmap can't be moved, it is left as is.
 */
@RequiresApi(Build.VERSION_CODES.O)
object HardwareBitmapTransformation : Transformation {
    override fun transform(source: Bitmap): Bitmap {
        val hardwareBitmap: Bitmap = source.copy(Bitmap.Config.HARDWARE, false)
            ?: return source

        source.recycle()

        return hardwareBitmap
    }

    override fun key(): String =
        "Hardware"
}
