package congestion


// Contains all of the logic/algorithms behind the steering of the individuals

object SteeringBehaviours {

  // Returns a velocity-vector that with an individual can seek towards a target point
  def seek(position: Vector2D, velocity: Vector2D, targetPos: Vector2D): Vector2D = {
    ???
  }

  // Returns a velocity-vector that with an individual can seek towards a target point and brake before arriving
  def brakeBeforeTarget(position: Vector2D, targetPos:Vector2D, slowingDistance: Int): Vector2D = {
    ???
  }

  // def dodgeWall()

  // def separation()

}