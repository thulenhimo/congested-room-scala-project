import congestion.Vector2D


class Vector2DSpec extends UnitSpec {
  // Test vectors here for example Vector2D.sum should be tested before use!!!
  val a = new Vector2D(1, 1)
  val b = new Vector2D(2, 2)
  val c = new Vector2D(3, 3)

  "sum of vectors a and b" should "be equal to Vector2D(3, 3)" in {
    assert(Vector2D.sum(a, b) == Vector2D(3, 3))
  }

  "sum of vectors a, b and c" should "be equal to Vector2D(6, 6)" in {
    assert(Vector2D.sum(a, b, c) == Vector2D(6, 6))
  }

}