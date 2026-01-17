package org.example

import kotlin.math.PI

class RestrictionCone {
    companion object {
        const val INITIAL_CONE_MIN_ANGLE = -2 * PI
        const val INITIAL_CONE_MAX_ANGLE = 2 * PI
    }

    var minAngle = INITIAL_CONE_MIN_ANGLE
    var maxAngle = INITIAL_CONE_MAX_ANGLE

    fun isDefined(): Boolean {
        return minAngle != INITIAL_CONE_MIN_ANGLE || maxAngle != INITIAL_CONE_MAX_ANGLE
    }

    fun isOutsideOfCone(normalized: Double): Boolean {
        return normalized < minAngle || normalized > maxAngle
    }

    fun updateMinAngle(angle: Double) {
        minAngle = maxOf(minAngle, angle)
    }

    fun updateMaxAngle(angle: Double) {
        maxAngle = minOf(maxAngle, angle)
    }

    fun reset() {
        minAngle = INITIAL_CONE_MIN_ANGLE
        maxAngle = INITIAL_CONE_MAX_ANGLE
    }
}