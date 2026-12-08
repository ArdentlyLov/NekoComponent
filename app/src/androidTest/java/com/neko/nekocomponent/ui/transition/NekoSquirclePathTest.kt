package com.neko.nekocomponent.ui.transition

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.vector.PathParser
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NekoSquirclePathTest {
    // Reference outlines were captured from the previous transition on Android.
    @Test
    fun leadingCornerPairsMatchInBothLayoutDirections() {
        assertOutline(
            """
                M83.6 0 H640 V1428 H123.200005
                C43.9824 1428 0 1384.0176 0 1304.8 V83.6
                C0 29.8452 29.8452 0 83.6 0 Z
            """.trimIndent(),
            outline(640f, 1428f, topLeft = 76f, bottomLeft = 112f),
        )
        assertOutline(
            """
                M0 0 H556.4 C610.1548 0 640 29.8452 640 83.6
                V1304.8 C640 1384.0176 596.0176 1428 516.8 1428 H0 V0 Z
            """.trimIndent(),
            outline(640f, 1428f, topRight = 76f, bottomRight = 112f),
        )
    }

    @Test
    fun mixedRadiiMatchIncludingAClampedCorner() {
        assertOutline(
            """
                M13.475 0 H158.7 C174.3483 0 184 9.651698 184 25.300001
                V30 C184 46.568542 170.56854 60 154 60 H0 V13.475
                C0 4.810575 4.810575 0 13.475 0 Z
            """.trimIndent(),
            outline(184f, 60f, 12.25f, 23f, Float.POSITIVE_INFINITY, Float.NaN),
        )
    }

    @Test
    fun diagonalCrossingsMatchAsTheCornerFillsTheEdge() {
        val samples = listOf(730f to 207.87662, 731.8182f to 208.48812, 872.72723f to 271.66641)
        for ((radius, expected) in samples) {
            val points = outline(2048f, 2304f, topLeft = radius).iterator().asSequence()
                .single { it.type == PathSegment.Type.Cubic }.points
            val diagonalX = (points[0] + 3.0 * points[2] + 3.0 * points[4] + points[6]) / 8.0
            assertEquals("radius $radius", expected, diagonalX, 0.001)
        }
    }

    @Test
    fun invalidRadiiLeaveSquareCorners() {
        val expected = Path().apply { addRect(Rect(0f, 0f, 59.75f, 103.25f)) }
        val actual = outline(59.75f, 103.25f, 0f, -3f, Float.NaN, Float.NEGATIVE_INFINITY)
        assertSegments(expected, actual)
    }

    @Test
    fun invalidDimensionsDoNotAddAnOutline() {
        for ((width, height) in listOf(0f to 50f, 50f to 0f, -1f to 50f, 50f to Float.NaN)) {
            assertTrue(outline(width, height, topLeft = 20f).isEmpty)
        }
    }

    private fun outline(
        width: Float,
        height: Float,
        topLeft: Float = 0f,
        topRight: Float = 0f,
        bottomRight: Float = 0f,
        bottomLeft: Float = 0f,
    ) = Path().apply { addNekoSquircleRect(width, height, topLeft, topRight, bottomRight, bottomLeft) }

    private fun assertOutline(expected: String, actual: Path) =
        assertSegments(PathParser().parsePathString(expected).toPath(), actual)

    private fun assertSegments(expected: Path, actual: Path) {
        val reference = expected.iterator().asSequence().toList()
        val result = actual.iterator().asSequence().toList()
        assertEquals(reference.map { it.type }, result.map { it.type })
        reference.zip(result).forEachIndexed { index, (expectedSegment, actualSegment) ->
            assertArrayEquals("segment $index", expectedSegment.points, actualSegment.points, 0.001f)
        }
    }
}
