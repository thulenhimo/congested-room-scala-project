package congestion

import scala.util.Random


// a 2D mathematical vector. //This class is based on the same-named class in Asteroids-example seen in chapter 19.3

case class Vector2D(x: Double, y: Double) {

  val length = math.hypot(x, y)
  val angle  = math.atan2(y, x)


  // create a new vector with a revised angle and scaled length

  def derive(angleOff: Double, lengthTimes: Double) = {
    val newLen   = length * lengthTimes
    val newAngle = angle + angleOff
    Vector2D(math.cos(newAngle) * newLen, math.sin(newAngle) * newLen)
  }

  // Here's some simple basic operations with vectors

  def + (other: Vector2D) = Vector2D(x + other.x, y + other.y)

  def - (other: Vector2D) = Vector2D(x - other.x, y - other.y)

  def * (scale: Double): Vector2D = Vector2D(x * scale, y * scale)

  def / (scale: Double): Vector2D = Vector2D(x / scale, y / scale)


  // Returns a new normalized unit vector
  def normalize: Vector2D = Vector2D(this.x / this.length, this.y / this.length)

  // makes sure that the given vector's length won't exceed the given limit
  def truncate(maxLength: Double) = {
    if (this.length > maxLength)  // if true -> normalize the given vector and then scale it by maxLength (that's how the orientation is conserved!)
      this.normalize * maxLength
    else
      this
}

  def angleDegrees = math.toDegrees(angle)

  // this is used mainly with position vectors... returns true if the other position is within the given radius
  def isNear(otherPos: Vector2D, radius: Int): Boolean = (this - otherPos).length <= radius

}

// The companion object
object Vector2D {

  def nullVector = Vector2D(0, 0)

  def randVector(maxLength: Int) = {
    val x = Random.nextInt
    val y = Random.nextInt
    new Vector2D(x, y).truncate(maxLength)
  }

  // Todo: test this method!!!
  // returns a sum vector of all the given vectors vecs
  def sum(vecs: Vector2D*) = {
    val xs = vecs.foldLeft(0.0)(_ + _.x)
    val ys = vecs.foldLeft(0.0)(_ + _.y)
    Vector2D(xs, ys)
  }


}