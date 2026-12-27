package ua.com.radiokot.photoprism.features.viewer.view

import android.content.pm.ActivityInfo
import android.os.Build
import android.view.Window
import androidx.viewpager2.widget.ViewPager2
import ua.com.radiokot.photoprism.extension.recyclerView

/**
 * Keeps the color mode of the viewer [window] suitable for the current page:
 * HDR when it shows an Ultra HDR image, wide color gamut otherwise.
 *
 * HDR is only on when needed, because it affects the display brightness and power consumption.
 * If the display doesn't support the mode, the system falls back to a lesser one.
 */
class ViewerWindowColorModeHandler(
    private val window: Window,
    private val viewPager: ViewPager2,
) {
    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.colorMode = ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) =
                scheduleUpdate()

            override fun onPageScrollStateChanged(state: Int) =
                scheduleUpdate()
        })
    }

    /**
     * Must be called once for each created page view holder.
     */
    fun observe(viewHolder: MediaViewerPageViewHolder<*>) {
        viewHolder.setOnContentChangedListener(::scheduleUpdate)
    }

    // The update is posted because the callbacks may be called during the layout,
    // when the current page view holder can't be found yet.
    private fun scheduleUpdate() {
        viewPager.post(::update)
    }

    private fun update() {
        // Before Android 14, there are no gain maps.
        // Do not switch the mode in the middle of a swipe.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE
            || viewPager.scrollState != ViewPager2.SCROLL_STATE_IDLE
        ) {
            return
        }

        val currentViewHolder = viewPager.recyclerView
            .findViewHolderForAdapterPosition(viewPager.currentItem)
                as? MediaViewerPageViewHolder<*>

        val colorMode =
            if (currentViewHolder?.isShowingHdrImage == true)
                ActivityInfo.COLOR_MODE_HDR
            else
                ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT

        if (window.colorMode != colorMode) {
            window.colorMode = colorMode
        }
    }
}
