package congestion

// Individual describes one person/vehicle

class Individual(val mass: Double, var position: Vector2D, var velocity: Vector2D, val maxForce: Double,
                 val maxSpeed: Double, var orientation: Vector2D) {
  // orientation is Vector2D but making a subclass from vector2D for it _might_ come handy in some point

  // Steers the individual according to the given steering force -> this is bound to be called at every timestep taken
  def steer(steeringDirection: Vector2D) = {
    val finalForce = steeringDirection.truncate(maxForce) //make sure that the steering of an individual is within the limits
    val acceleration = finalForce / mass
    this.velocity = (velocity + acceleration).truncate(maxSpeed)
    this.position = position + velocity
  }

}
