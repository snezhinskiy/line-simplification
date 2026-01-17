import org.example.Point
import org.example.SimplificationUtil

class BatchSimplifyTest : BaseLineSimplifyTest() {

    override fun simplify(points: List<Point>, tolerance: Double): List<Point> {
        return SimplificationUtil.simplify(points, tolerance)
    }
}
