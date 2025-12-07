import org.example.Point
import org.example.SimplificationUtil
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class LineSimplifyTest {

    @Test
    fun testAllPointsIdentical() {
        val points = List(6) { Point(1.0, 1.0) }

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        // Only the extreme points remain
        val expected = listOf(points.first(), points.last())

        assertEquals(expected, simplified)
    }

    @Test
    fun testStraightLine() {
        // Straight line along X
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.0),
            Point(2.0, 0.0),
            Point(3.0, 0.0),
            Point(4.0, 0.0)
        )

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        // Only the extreme points should remain
        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[points.size - 1], simplified[1])
    }

    @Test
    fun testRightAngleTurn() {
        // 90 degree polyline
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.0),
            Point(2.0, 0.0),
            Point(2.0, 1.0),
            Point(2.0, 2.0)
        )

        val tolerance = 0.5
        val simplified = SimplificationUtil.simplify(points, tolerance)

        // Points with turns should remain
        assertTrue(simplified.contains(points[0]))
        assertTrue(simplified.contains(points[2]))
        assertTrue(simplified.contains(points[4]))
        assertTrue(simplified.size <= points.size)
    }

    @Test
    fun testSmallDeviation() {
        // Line with small deviation
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.05),
            Point(2.0, -0.05),
            Point(3.0, 0.02),
            Point(4.0, -0.01)
        )

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        // Everything should simplify to the extreme points
        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[4], simplified[1])
    }

    @Test
    fun testDiagonalLine() {
        // 45 degree diagonal
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 1.0),
            Point(2.0, 2.0),
            Point(3.0, 3.0),
            Point(4.0, 4.0)
        )

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[4], simplified[1])
    }

    @Test
    fun testReverseCurvedArcQuadrantI() {
        // Quarter circle, 5 points - right to left, bottom to top
        val points = listOf(
            Point(1.0, 0.0), // start
            Point(0.9239, 0.3827),
            Point(0.7071, 0.7071),
            Point(0.3827, 0.9239),
            Point(0.0, 1.0)  // end
        )

        val tolerance = 0.08
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0], // 1.0, 0.0
            points[2], // 0.7071, 0.7071
            points[4]  // 0.0, 1.0
        )

        assertEquals(expected, simplified)
    }

    @Test
    fun testCurvedArcQuadrantI() {
        // Quarter circle, 5 points - left to right, top to bottom
        val points = listOf(
            Point(0.0, 1.0),
            Point(0.3827, 0.9239),
            Point(0.7071, 0.7071),
            Point(0.9239, 0.3827),
            Point(1.0, 0.0)
        )

        val tolerance = 0.08
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0], // 0.0, 1.0
            points[2], // 0.7071, 0.7071
            points[4]  // 1.0, 0.0
        )

        assertEquals(expected, simplified)
    }

    @Test
    fun testCurvedArcQuadrantII() {
        val points = listOf(
            Point(0.0, 1.0),
            Point(-0.3827, 0.9239),
            Point(-0.7071, 0.7071),
            Point(-0.9239, 0.3827),
            Point(-1.0, 0.0)
        )

        val tolerance = 0.08
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0],  // 0.0, 1.0
            points[2],  // -0.7071, 0.7071
            points[4]   // -1.0, 0.0
        )

        assertEquals(expected, simplified)
    }

    @Test
    fun testCurvedArcQuadrantIII() {
        val points = listOf(
            Point(-1.0, 0.0),
            Point(-0.9239, -0.3827),
            Point(-0.7071, -0.7071),
            Point(-0.3827, -0.9239),
            Point(0.0, -1.0)
        )

        val tolerance = 0.08
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0],  // -1.0, 0.0
            points[2],  // -0.7071, -0.7071
            points[4]   // 0.0, -1.0
        )

        assertEquals(expected, simplified)
    }

    @Test
    fun testCurvedArcQuadrantIV() {
        val points = listOf(
            Point(0.0, -1.0),
            Point(0.3827, -0.9239),
            Point(0.7071, -0.7071),
            Point(0.9239, -0.3827),
            Point(1.0, 0.0)
        )

        val tolerance = 0.08
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0],  // 0.0, -1.0
            points[2],  // 0.7071, -0.7071
            points[4]   // 1.0, 0.0
        )

        assertEquals(expected, simplified)
    }

    // y = sin(x) * x/5, x = 0..6 - increasing amplitude wave
    //   1.1 |                   * 4     * 6
    //       |
    //   0.7 |           * 2
    //       |
    //   0.3 |     1 *     3 *
    //       |
    //   0.0 | 0 *                   * 5
    //       +---+---+---+---+---+---+---+---
    //           0   1   2   3   4   5   6
    @Test
    fun testIncreasingAmplitudeWaveConcrete() {
        // y = sin(x) * x/5, x = 0..6 - increasing amplitude wave
        val points = listOf(
            Point(0.0, 0.0), // start
            Point(1.0, 0.3), // up
            Point(2.0, 0.7), // up
            Point(3.0, 0.3), // down
            Point(4.0, 1.1), // up
            Point(5.0, 0.0), // down
            Point(6.0, 1.1)  // up
        )

        val tolerance = 0.15
        val simplified = SimplificationUtil.simplify(points, tolerance)

        // Key segments should remain
        val expected = listOf(
            points[0],
            points[2],
            points[3],
            points[4],
            points[5],
            points[6]
        )

        assertEquals(expected, simplified)
    }

    //     6 |     * 9
    //       |
    //     4 |     * 8
    //       |      * 7
    //     3 |       * 6
    //       |        * 5
    //     2 |         * 4
    //       |
    //     1 |         * 3
    //       | 0   1
    //     0 | *   *   * 2
    //       +-+---+---+--
    //         0   1   2
    @Test
    fun testComplexPolyline() {
        val points = listOf(
            Point(0.0, 0.0),   // 0 start
            Point(1.0, 0.0),   // 1 straight
            Point(2.0, 0.0),   // 2 straight

            Point(2.0, 1.0),   // 3 turning up
            Point(2.0, 2.0),   // 4 90° turn

            Point(1.8, 2.6),   // 5 arc begins
            Point(1.5, 3.2),   // 6 arc mid
            Point(1.2, 3.8),   // 7 arc end
            Point(1.0, 4.5),   // 8 start straight up

            Point(1.0, 6.0)    // 9 end
        )

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0], // 0.0, 0.0
            points[2], // 2.0, 0.0
            points[4], // 2.0, 2.0
            points[8], // 1.0, 4.5
            points[9]  // 1.0, 6.0
        )

        assertEquals(expected, simplified)
    }

    //       2 |       * 2
    //         |     /   \
    //       1 | 3 *       * 1
    //         |     \   /
    //       0 |       X   (0 - start, 4, 8 - end)
    //         |     /   \
    //      -1 | 7 *       * 5
    //         |     \   /
    //      -2 |       * 6
    //         +---+---+---+--
    //            -1   0   1
    @Test
    fun testFigureEightFlightPath() {
        val points = listOf(
            Point(0.0, 0.0),   // 1
            Point(1.0, 1.0),   // 2
            Point(0.0, 2.0),   // 3
            Point(-1.0, 1.0),  // 4
            Point(0.0, 0.0),   // 5
            Point(1.0, -1.0),  // 6
            Point(0.0, -2.0),  // 7
            Point(-1.0, -1.0), // 8
            Point(0.0, 0.0)    // 9
        )

        val tolerance = 0.1
        val simplified = SimplificationUtil.simplify(points, tolerance)

        val expected = listOf(
            points[0], // 0.0, 0.0
            points[1], // 1.0, 1.0
            points[2], // 0.0, 2.0
            points[3], // -1.0, 1.0
            points[5], // 1.0, -1.0
            points[6], // 0.0, -2.0
            points[7], // -1.0, -1.0
            points[8], // 0.0, 0.0
        )

        assertEquals(expected, simplified)
    }

}
