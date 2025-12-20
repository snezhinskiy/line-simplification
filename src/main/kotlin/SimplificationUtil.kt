package org.example

import kotlin.math.*

object SimplificationUtil {
    const val INITIAL_MIN_ANGLE_TOLERANCE = -PI
    const val INITIAL_MAX_ANGLE_TOLERANCE = PI

    fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        if (points.size <= 2) {
            return points
        }

        var wMinAngleTolerance = INITIAL_MIN_ANGLE_TOLERANCE
        var wMaxAngleTolerance = INITIAL_MAX_ANGLE_TOLERANCE

        var wStartPoint: Point? = null
        var lastAccepted: Point? = null

        val result = mutableListOf<Point>()

        for (i in points.indices) {
            val currentPoint = points[i]

            if (wStartPoint == null) {
                result.add(currentPoint)
                wStartPoint = currentPoint
                continue
            }

            var distance = calculateDistance(wStartPoint, currentPoint)
            if (distance <= tolerance) {
                // point is too close: distance <= tolerance, accept it and continue
                lastAccepted = currentPoint
                continue
            }

            var startToCurrentDirectionAngle = calculateAngleBetweenPoints(wStartPoint, currentPoint)

            if (startToCurrentDirectionAngle < wMinAngleTolerance || startToCurrentDirectionAngle > wMaxAngleTolerance) {
                if (lastAccepted != null) {
                    result.add(lastAccepted)
                }

                wStartPoint = lastAccepted

                // overwrite calculations with new start point
                distance = calculateDistance(wStartPoint!!, currentPoint)

                // check again if the new distance is too small
                if (distance <= tolerance) {
                    lastAccepted = currentPoint
                    continue
                }

                startToCurrentDirectionAngle = calculateAngleBetweenPoints(wStartPoint, currentPoint)

                wMinAngleTolerance = INITIAL_MIN_ANGLE_TOLERANCE
                wMaxAngleTolerance = INITIAL_MAX_ANGLE_TOLERANCE
            }

            lastAccepted = currentPoint

            // update angles constraints
            val delta = asin(tolerance / distance)

            val localMin = startToCurrentDirectionAngle - delta
            val localMax = startToCurrentDirectionAngle + delta

            wMinAngleTolerance = max(wMinAngleTolerance, localMin)
            wMaxAngleTolerance = min(wMaxAngleTolerance, localMax)
        }

        if (lastAccepted != null) {
            result.add(lastAccepted)
        }

        return result
    }

    private fun calculateAngleBetweenPoints(start: Point, cur: Point): Double {
        val dx = cur.x - start.x
        val dy = cur.y - start.y
        return atan2(dy, dx)
    }

    private fun calculateDistance(a: Point, b: Point): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        return sqrt(dx * dx + dy * dy)
    }
}
