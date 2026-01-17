package org.example

import kotlin.math.*

object SimplificationUtil {
    const val INITIAL_CONE_MIN_ANGLE = -2 * PI
    const val INITIAL_CONE_MAX_ANGLE = 2 * PI

    fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        require(tolerance >= 0) { "Tolerance must be non-negative" }

        if (points.size <= 2) {
            return points
        }

        var coneMinAngle = INITIAL_CONE_MIN_ANGLE
        var coneMaxAngle = INITIAL_CONE_MAX_ANGLE

        var startPoint: Point? = null
        var lastAccepted: Point? = null

        val result = mutableListOf<Point>()

        for (i in points.indices) {
            val currentPoint = points[i]

            if (startPoint == null) {
                result.add(currentPoint)
                startPoint = currentPoint
                continue
            }

            var distance = calculateDistance(startPoint, currentPoint)
            if (distance <= tolerance) {
                // point is too close: distance <= tolerance, accept it and continue
                lastAccepted = currentPoint
                continue
            }

            var startToCurrentDirectionAngle = calculateAngleBetweenPoints(startPoint, currentPoint)

            // Normalize angle to current cone
            if (coneMinAngle != INITIAL_CONE_MIN_ANGLE) {
                startToCurrentDirectionAngle = normalizeAngle(startToCurrentDirectionAngle, coneMinAngle, coneMaxAngle)
            }

            if (startToCurrentDirectionAngle < coneMinAngle || startToCurrentDirectionAngle > coneMaxAngle) {
                if (lastAccepted != null) {
                    result.add(lastAccepted)
                }

                startPoint = lastAccepted

                // overwrite calculations with new start point
                distance = calculateDistance(startPoint!!, currentPoint)

                // check again if the new distance is too small
                if (distance <= tolerance) {
                    lastAccepted = currentPoint
                    coneMinAngle = INITIAL_CONE_MIN_ANGLE
                    coneMaxAngle = INITIAL_CONE_MAX_ANGLE
                    continue
                }

                startToCurrentDirectionAngle = calculateAngleBetweenPoints(startPoint, currentPoint)

                coneMinAngle = INITIAL_CONE_MIN_ANGLE
                coneMaxAngle = INITIAL_CONE_MAX_ANGLE
            }

            lastAccepted = currentPoint

            // update angles constraints
            val deltaAngle = asin(tolerance / distance)

            coneMinAngle = max(coneMinAngle, startToCurrentDirectionAngle - deltaAngle)
            coneMaxAngle = min(coneMaxAngle, startToCurrentDirectionAngle + deltaAngle)
        }

        if (lastAccepted != null) {
            result.add(lastAccepted)
        }

        return result
    }

    private fun normalizeAngle(angle: Double, coneMinAngle: Double, coneMaxAngle: Double): Double {
        val coneCenter = (coneMinAngle + coneMaxAngle) / 2
        var normalizedAngle = angle
        while (normalizedAngle < coneCenter - PI) normalizedAngle += 2 * PI
        while (normalizedAngle > coneCenter + PI) normalizedAngle -= 2 * PI
        return normalizedAngle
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
