package com.neverlose.android.components.widget

import androidx.annotation.RawRes
import com.neverlose.android.R

/**
 * Resolves QxRay's 35 Material Expressive SVG shapes plus legacy QxBox shape keys
 * so existing user preferences migrate cleanly without crashing.
 */
object QxShapeResolver {

    @RawRes
    fun resolve(shapeKey: String?): Int = when (shapeKey) {
        "nl_shape_arch" -> R.raw.nl_shape_arch
        "nl_shape_arrow" -> R.raw.nl_shape_arrow
        "nl_shape_boom" -> R.raw.nl_shape_boom
        "nl_shape_bun" -> R.raw.nl_shape_bun
        "nl_shape_burst" -> R.raw.nl_shape_burst
        "nl_shape_circle" -> R.raw.nl_shape_circle
        "nl_shape_clover_4", "nl_shape_clover" -> R.raw.nl_shape_clover_4
        "nl_shape_clover_8" -> R.raw.nl_shape_clover_8
        "nl_shape_cookie_4" -> R.raw.nl_shape_cookie_4
        "nl_shape_cookie_6" -> R.raw.nl_shape_cookie_6
        "nl_shape_cookie_7" -> R.raw.nl_shape_cookie_7
        "nl_shape_cookie_9", "nl_shape_cookie" -> R.raw.nl_shape_cookie_9
        "nl_shape_cookie_12" -> R.raw.nl_shape_cookie_12
        "nl_shape_diamond" -> R.raw.nl_shape_diamond
        "nl_shape_fan" -> R.raw.nl_shape_fan
        "nl_shape_flower" -> R.raw.nl_shape_flower
        "nl_shape_gem" -> R.raw.nl_shape_gem
        "nl_shape_ghostish" -> R.raw.nl_shape_ghostish
        "nl_shape_heart" -> R.raw.nl_shape_heart
        "nl_shape_hexagon" -> R.raw.nl_shape_hexagon
        "nl_shape_oval" -> R.raw.nl_shape_oval
        "nl_shape_pentagon" -> R.raw.nl_shape_pentagon
        "nl_shape_pill" -> R.raw.nl_shape_pill
        "nl_shape_pixel_circle" -> R.raw.nl_shape_pixel_circle
        "nl_shape_pixel_triangle" -> R.raw.nl_shape_pixel_triangle
        "nl_shape_puffy" -> R.raw.nl_shape_puffy
        "nl_shape_puffy_diamond" -> R.raw.nl_shape_puffy_diamond
        "nl_shape_semicircle" -> R.raw.nl_shape_semicircle
        "nl_shape_slanted_square" -> R.raw.nl_shape_slanted_square
        "nl_shape_soft_boom" -> R.raw.nl_shape_soft_boom
        "nl_shape_soft_burst" -> R.raw.nl_shape_soft_burst
        "nl_shape_square", "nl_shape_rounded_square", "nl_shape_squircle" -> R.raw.nl_shape_square
        "nl_shape_sunny" -> R.raw.nl_shape_sunny
        "nl_shape_triangle" -> R.raw.nl_shape_triangle
        "nl_shape_very_sunny" -> R.raw.nl_shape_very_sunny
        "nl_shape_octagon" -> R.raw.nl_shape_octagon
        else -> R.raw.nl_shape_cookie_9
    }
}
