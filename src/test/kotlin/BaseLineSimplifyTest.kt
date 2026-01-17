import org.example.Point
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Базовый класс с тестами для алгоритма упрощения линий.
 * Наследники должны реализовать метод simplify().
 */
abstract class BaseLineSimplifyTest {

    abstract fun simplify(points: List<Point>, tolerance: Double): List<Point>

    @Test
    fun testAllPointsIdentical() {
        val points = List(6) { Point(1.0, 1.0) }

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        // Only the extreme points remain
        val expected = listOf(points.first(), points.last())

        assertEquals(expected, simplified)
    }

    //   y
    //   |
    // 0 +--*---*---*---*---*-- x
    //      0   1   2   3   4
    @Test
    fun testStraightLine() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.0),
            Point(2.0, 0.0),
            Point(3.0, 0.0),
            Point(4.0, 0.0)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[points.size - 1], simplified[1])
    }

    //       y
    //     2 +          * 4
    //       |          |
    //     1 +          * 3
    //       |          |
    //     0 +--*---*---*-- x
    //          0   1   2
    @Test
    fun testRightAngleTurn() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.0),
            Point(2.0, 0.0),
            Point(2.0, 1.0),
            Point(2.0, 2.0)
        )

        val tolerance = 0.5
        val simplified = simplify(points, tolerance)

        assertTrue(simplified.contains(points[0]))
        assertTrue(simplified.contains(points[2]))
        assertTrue(simplified.contains(points[4]))
        assertTrue(simplified.size <= points.size)
    }

    //             y
    //       0.05  |   * 1
    //       0.04  |
    //       0.03  |
    //       0.02  |              * 3
    //       0.01  |
    //       0.00  * 0
    //      -0.01  |                   * 4
    //      -0.02  |
    //      -0.03  |
    //      -0.04  |
    //      -0.05  |         * 2
    //             +----+----+----+----+--- x
    //             0    1    2    3    4
    //      → movement direction (rightward, angle ≈ 0)
    @Test
    fun testSmallDeviation() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.05),
            Point(2.0, -0.05),
            Point(3.0, 0.02),
            Point(4.0, -0.01)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[4], simplified[1])
    }

    //       y
    //     4 |                      * 4
    //     3 |                 * 3
    //     2 |            * 2
    //     1 |       * 1
    //     0 |  * 0
    //          +----+----+----+----+--- x
    //          0    1    2    3    4
    @Test
    fun testDiagonalLine() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 1.0),
            Point(2.0, 2.0),
            Point(3.0, 3.0),
            Point(4.0, 4.0)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        assertEquals(2, simplified.size)
        assertEquals(points[0], simplified[0])
        assertEquals(points[4], simplified[1])
    }

    //        y
    //    1.0 | * 4
    //        |      * 3
    //    0.7 |           * 2
    //        |                * 1
    //    0.0   +----+----+----+----* 0
    //          0        0.5       1.0  x
    //    ↖ movement direction (leftward and upward)
    @Test
    fun testReverseCurvedArcQuadrantI() {
        val points = listOf(
            Point(1.0, 0.0),
            Point(0.9239, 0.3827),
            Point(0.7071, 0.7071),
            Point(0.3827, 0.9239),
            Point(0.0, 1.0)
        )

        val tolerance = 0.08
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4]
        )

        assertEquals(expected, simplified)
    }

    //        y
    //    1.0 | * 0
    //        |      * 1
    //    0.7 |           * 2
    //        |                * 3
    //    0.0   +----+----+----+----* 4
    //          0        0.5       1.0   x
    //    ↘ movement direction (rightward and downward)
    @Test
    fun testCurvedArcQuadrantI() {
        val points = listOf(
            Point(0.0, 1.0),
            Point(0.3827, 0.9239),
            Point(0.7071, 0.7071),
            Point(0.9239, 0.3827),
            Point(1.0, 0.0)
        )

        val tolerance = 0.08
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4]
        )

        assertEquals(expected, simplified)
    }

    //                          y
    //                      0 * | 1.0
    //                 1 *      |
    //            2 *           | 0.7
    //       3 *                |
    //  4 *----+----+----+----+   0.0
    //   -1.0     -0.5        0  x
    //    ↙ movement direction (leftward and downward)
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
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4]
        )

        assertEquals(expected, simplified)
    }

    //  x -1.0      -0.5        0
    //    0 *----+----+----+----+   0.0
    //         1 *                |
    //              2 *           | -0.7
    //                   3 *      |
    //                        4 * | -1.0
    //    ↘ movement direction (rightward and downward)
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
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4]
        )

        assertEquals(expected, simplified)
    }

    //       0          0.5       1.0  x
    //   0.0   +----+----+----+----* 4
    //       |                * 3
    //  -0.7 |           * 2
    //       |      * 1
    //  -1.0 | * 0
    //    ↗ movement direction (rightward and upward)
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
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4]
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
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 0.3),
            Point(2.0, 0.7),
            Point(3.0, 0.3),
            Point(4.0, 1.1),
            Point(5.0, 0.0),
            Point(6.0, 1.1)
        )

        val tolerance = 0.15
        val simplified = simplify(points, tolerance)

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
            Point(0.0, 0.0),
            Point(1.0, 0.0),
            Point(2.0, 0.0),
            Point(2.0, 1.0),
            Point(2.0, 2.0),
            Point(1.8, 2.6),
            Point(1.5, 3.2),
            Point(1.2, 3.8),
            Point(1.0, 4.5),
            Point(1.0, 6.0)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[2],
            points[4],
            points[8],
            points[9]
        )

        assertEquals(expected, simplified)
    }

    //         y
    //       2 |       * 2
    //         |     /   \
    //       1 | 3 *       * 1
    //         |     \   /
    //       0 |       X   (0 - start, 4, 8 - end)
    //         |     /   \
    //      -1 | 7 *       * 5
    //         |     \   /
    //      -2 |       * 6
    //         +---+---+---+-- x
    //            -1   0   1
    @Test
    fun testFigureEightFlightPath() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 1.0),
            Point(0.0, 2.0),
            Point(-1.0, 1.0),
            Point(0.0, 0.0),
            Point(1.0, -1.0),
            Point(0.0, -2.0),
            Point(-1.0, -1.0),
            Point(0.0, 0.0)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        val expected = listOf(
            points[0],
            points[1],
            points[2],
            points[3],
            points[5],
            points[6],
            points[7],
            points[8]
        )

        assertEquals(expected, simplified)
    }

    //                                            y
    //                                            |  0.075
    //                                 * 1        |  0.05
    //                    * 3                     |  0.025
    //     * 5                                * 0 |  0.00
    //            * 4                             | -0.025
    //                          * 2               | -0.05
    //                                            | -0.075
    //  x -+------+------+------+------+------+   |
    //    -5     -4     -3     -2     -1      0
    //   ← movement direction (leftward, angle almost equals ±Pi)
    /**
     * Bugfix: handling ±π boundary where atan2 result depends on the sign of vertical deviation.
     *
     * Explanation: When moving leftward, the angle is close to ±π. A small vertical deviation
     * causes the angle to "jump" across the ±π boundary (e.g., from +3.09 to -3.12),
     * even though geometrically the difference is only a few degrees.
     *
     * This test verifies that the algorithm correctly normalizes angles and doesn't
     * incorrectly break the segment due to this numerical discontinuity.
     */
    @Test
    fun testSmallDeviationLeftward() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(-1.0, 0.05),
            Point(-2.0, -0.05),
            Point(-3.0, 0.025),
            Point(-4.0, -0.025),
            Point(-5.0, 0.0)
        )

        val tolerance = 0.1
        val simplified = simplify(points, tolerance)

        assertEquals(2, simplified.size, "Leftward movement with small deviation should simplify to 2 points")
        assertEquals(points[0], simplified[0])
        assertEquals(points[5], simplified[1])
    }

    @Test
    fun testNegativeToleranceThrowsException() {
        val points = listOf(
            Point(0.0, 0.0),
            Point(1.0, 1.0),
            Point(2.0, 2.0)
        )

        assertThrows<IllegalArgumentException> {
            simplify(points, -0.1)
        }
    }
}
