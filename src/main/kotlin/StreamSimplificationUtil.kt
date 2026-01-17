package org.example

object StreamSimplificationUtil {

    fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        if (points.isEmpty()) {
            return emptyList()
        }

        val simplifier = PointsStreamSimplifier(tolerance)
        val result = mutableListOf<Point>()

        // Первую точку добавляем сразу
        result.add(points.first())

        for (point in points) {
            simplifier.addPoint(point)?.let { result.add(it) }
        }

        simplifier.finish()?.let { result.add(it) }

        return result
    }
}
