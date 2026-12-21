package com.toanbb.bankqrwidget.domain.qr

data class NormalizedPoint(val x: Float, val y: Float)

data class MappedQrDetection(
    val center: NormalizedPoint,
    val cornerDots: List<NormalizedPoint>
)

object QrPointMapper {
    /**
     * Maps raw ImageProxy coordinates into normalized [0f..1f] view coordinates
     * matching CameraX PreviewView FILL_CENTER scaling and sensor rotation.
     */
    fun mapPoints(
        rawPoints: List<Pair<Float, Float>>,
        imageWidth: Int,
        imageHeight: Int,
        rotationDegrees: Int,
        viewWidth: Float,
        viewHeight: Float
    ): MappedQrDetection? {
        if (rawPoints.isEmpty() || imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0f || viewHeight <= 0f) {
            return null
        }

        val normalizedRot = ((rotationDegrees % 360) + 360) % 360
        val rotatedWidth: Float
        val rotatedHeight: Float
        if (normalizedRot == 90 || normalizedRot == 270) {
            rotatedWidth = imageHeight.toFloat()
            rotatedHeight = imageWidth.toFloat()
        } else {
            rotatedWidth = imageWidth.toFloat()
            rotatedHeight = imageHeight.toFloat()
        }

        val scale = maxOf(viewWidth / rotatedWidth, viewHeight / rotatedHeight)
        val scaledWidth = rotatedWidth * scale
        val scaledHeight = rotatedHeight * scale
        val offsetX = (viewWidth - scaledWidth) / 2f
        val offsetY = (viewHeight - scaledHeight) / 2f

        val mapped = rawPoints.map { (x, y) ->
            val (rx, ry) = when (normalizedRot) {
                90 -> (imageHeight - y) to x
                180 -> (imageWidth - x) to (imageHeight - y)
                270 -> y to (imageWidth - x)
                else -> x to y
            }
            val vx = rx * scale + offsetX
            val vy = ry * scale + offsetY
            NormalizedPoint(
                x = (vx / viewWidth).coerceIn(0.02f, 0.98f),
                y = (vy / viewHeight).coerceIn(0.02f, 0.98f)
            )
        }

        // In ZXing QR decoding, points[0]=bottomLeft, [1]=topLeft, [2]=topRight,
        // so midpoint between [0] and [2] lies right on the QR code center.
        val center = if (mapped.size >= 3) {
            NormalizedPoint(
                x = (mapped[0].x + mapped[2].x) / 2f,
                y = (mapped[0].y + mapped[2].y) / 2f
            )
        } else {
            val minX = mapped.minOf { it.x }
            val maxX = mapped.maxOf { it.x }
            val minY = mapped.minOf { it.y }
            val maxY = mapped.maxOf { it.y }
            NormalizedPoint((minX + maxX) / 2f, (minY + maxY) / 2f)
        }

        return MappedQrDetection(center = center, cornerDots = mapped)
    }
}
