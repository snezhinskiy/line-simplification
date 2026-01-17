package org.example

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.sqrt

object SimplificationUtil {

    fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        require(tolerance >= 0) { "Tolerance must be non-negative" }

        if (points.size <= 2) {
            return points
        }

        var cone = RestrictionCone()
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
            if (cone.isDefined()) {
                startToCurrentDirectionAngle =
                    normalizeAngle(startToCurrentDirectionAngle, cone.minAngle, cone.maxAngle)
            }

            if (cone.isOutsideOfCone(startToCurrentDirectionAngle)) {
                if (lastAccepted != null) {
                    result.add(lastAccepted)
                }

                startPoint = lastAccepted

                // overwrite calculations with new start point
                distance = calculateDistance(startPoint!!, currentPoint)

                // check again if the new distance is too small
                if (distance <= tolerance) {
                    lastAccepted = currentPoint
                    cone.reset()
                    continue
                }

                startToCurrentDirectionAngle = calculateAngleBetweenPoints(startPoint, currentPoint)
                cone.reset()
            }

            lastAccepted = currentPoint

            // update angles constraints
            val deltaAngle = asin(tolerance / distance)
            cone.updateMinAngle(startToCurrentDirectionAngle - deltaAngle)
            cone.updateMaxAngle(startToCurrentDirectionAngle + deltaAngle)
        }

        if (lastAccepted != null) {
            result.add(lastAccepted)
        }

        return result
    }

    fun normalizeAngle(angle: Double, coneMinAngle: Double, coneMaxAngle: Double): Double {
        val coneCenter = (coneMinAngle + coneMaxAngle) / 2
        var normalizedAngle = angle
        while (normalizedAngle < coneCenter - PI) normalizedAngle += 2 * PI
        while (normalizedAngle > coneCenter + PI) normalizedAngle -= 2 * PI
        return normalizedAngle
    }

    fun calculateAngleBetweenPoints(start: Point, cur: Point): Double {
        val dx = cur.x - start.x
        val dy = cur.y - start.y
        return atan2(dy, dx)
    }

    fun calculateDistance(a: Point, b: Point): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        return sqrt(dx * dx + dy * dy)
    }

}
