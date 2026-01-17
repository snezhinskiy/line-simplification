package org.example

import kotlin.math.asin

class PointsStreamSimplifier(tolerance: Double) {
    init {
        require(tolerance >= 0) { "Tolerance must be non-negative" }
    }

    private val tolerance: Double = tolerance
    private var cone = RestrictionCone()
    private var startPoint: Point? = null
    private var lastAccepted: Point? = null

    fun addPoint(point: Point): Point? {

        if (startPoint == null) {
            startPoint = point
            return null
        }

        var distance = SimplificationUtil.calculateDistance(startPoint!!, point)
        if (distance <= tolerance) {
            // point is too close: distance <= tolerance, accept it and continue
            lastAccepted = point
            return null
        }

        var startToCurrentDirectionAngle = SimplificationUtil.calculateAngleBetweenPoints(startPoint!!, point)

        // Normalize angle to current cone
        if (cone.isDefined()) {
            startToCurrentDirectionAngle =
                SimplificationUtil.normalizeAngle(startToCurrentDirectionAngle, cone.minAngle, cone.maxAngle)
        }

        var result: Point? = null

        if (cone.isOutsideOfCone(startToCurrentDirectionAngle)) {
            if (lastAccepted != null) {
                result = lastAccepted
            }

            startPoint = lastAccepted

            // overwrite calculations with new start point
            distance = SimplificationUtil.calculateDistance(startPoint!!, point)

            // check again if the new distance is too small
            if (distance <= tolerance) {
                lastAccepted = point
                cone.reset()
                return result
            }

            startToCurrentDirectionAngle = SimplificationUtil.calculateAngleBetweenPoints(startPoint!!, point)
            cone.reset()
        }

        lastAccepted = point

        // update angles constraints
        val deltaAngle = asin(tolerance / distance)
        cone.updateMinAngle(startToCurrentDirectionAngle - deltaAngle)
        cone.updateMaxAngle(startToCurrentDirectionAngle + deltaAngle)

        return result
    }

    fun finish(): Point? {
        return lastAccepted
    }

}