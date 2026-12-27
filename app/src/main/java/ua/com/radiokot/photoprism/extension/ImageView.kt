package ua.com.radiokot.photoprism.extension

import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.widget.ImageView

/**
 * Whether the current image has a gain map, which makes it an Ultra HDR one.
 */
val ImageView.hasGainmap: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
            && (drawable as? BitmapDrawable)?.bitmap?.hasGainmap() == true
