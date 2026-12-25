package com.neverlose.android.components.shapeimageview

import android.content.Context
import android.util.AttributeSet
import com.neverlose.android.components.shapeimageview.shader.ShaderHelper
import com.neverlose.android.components.shapeimageview.shader.SvgShader
import com.neverlose.android.components.shapeimageview.ShaderImageView
import com.neverlose.android.R

class SquareImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : ShaderImageView(context, attrs, defStyle) {

    override fun createImageViewHelper(): ShaderHelper {
        return SvgShader(R.raw.nl_shape_rounded_square)
    }
}
