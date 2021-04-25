import congestion.Vector2D


class Vector2DSpec extends UnitSpec {
  // Test vectors here for example Vector2D.sum should be tested before use!!!
  val veca = new Vector2D(1, 1)
  val vecb = new Vector2D(2, 2)
  val vecc = new Vector2D(3, 3)

  "sum of vectors a and b" should "be equal to Vector2D(3, 3)" in {
    assert(Vector2D.sum(veca, vecb) == Vector2D(3, 3))
  }

  "sum of vectors a, b and c" should "be equal to Vector2D(6, 6)" in {
    assert(Vector2D.sum(veca, vecb, vecc) == Vector2D(6, 6))
  }

}