import org.example.Point
import org.example.StreamSimplificationUtil

class StreamSimplifyTest : BaseLineSimplifyTest() {

    override fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        return StreamSimplificationUtil.simplify(points, tolerance)
    }
}
