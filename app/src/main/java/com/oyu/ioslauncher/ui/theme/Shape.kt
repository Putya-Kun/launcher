package com.oyu.ioslauncher.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

/**
 * iOS のアプリアイコンに使われている「スーパー楕円 (squircle)」形状。
 * 単純な角丸四角形より角の遷移がなだらかで、iOSらしい柔らかい印象になる。
 *
 * n が大きいほど四角に近づき、小さいほど円に近づく。iOS実機の見た目は n ≈ 5 に近い。
 */
val SquircleShape = GenericShape { size, _ ->
    val path = squirclePath(size.width, size.height, exponent = 5.0)
    addPath(path)
}

private fun squirclePath(width: Float, height: Float, exponent: Double, steps: Int = 90): Path {
    val path = Path()
    val a = width / 2f
    val b = height / 2f
    val cx = width / 2f
    val cy = height / 2f
    val n = exponent

    fun pointAt(t: Double): Offset {
        val angle = t * 2 * Math.PI
        val cosT = Math.cos(angle)
        val sinT = Math.sin(angle)
        val x = a * sign(cosT) * abs(cosT).pow(2.0 / n)
        val y = b * sign(sinT) * abs(sinT).pow(2.0 / n)
        return Offset((cx + x).toFloat(), (cy + y).toFloat())
    }

    val start = pointAt(0.0)
    path.moveTo(start.x, start.y)
    for (i in 1..steps) {
        val t = i.toDouble() / steps
        val p = pointAt(t)
        path.lineTo(p.x, p.y)
    }
    path.close()
    return path
}
