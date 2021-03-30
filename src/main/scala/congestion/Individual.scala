package congestion

import java.awt.{Graphics2D, Image}
import javax.imageio.ImageIO
import java.io.File


// Individual describes one person/vehicle

class Individual(val area: Area, val mass: Double, var position: Vector2D, var velocity: Vector2D, val maxForce: Double,
                 val maxSpeed: Double/*, var orientation: Vector2D*/) {
  // orientation is Vector2D but making a subclass from vector2D for it _might_ come handy in some point

  val pic = ImageIO.read(new File("src/main/resources/small_triangle_icon_centered.png")) // The image should be scaled somehow (also the mass of an individual could maby affect the scaling size?)

  // This bounding sphere comes useful in obstacle/collision avoidance
  private val sphereRadius = math.max(pic.getWidth, pic.getHeight) + 10

  // Steers the individual according to the given steering force -> this is bound to be called at every timestep taken
  def steer(steeringDirection: Vector2D) = {
    val finalForce = steeringDirection.truncate(maxForce) //make sure that the steering of an individual is within the limits
    val acceleration = finalForce / mass
    this.velocity = (velocity + acceleration).truncate(maxSpeed)
    this.position = position + velocity
  }

  def seek(targetPos: Vector2D): Vector2D = {
    val desiredVelocity =  (targetPos - this.position) * maxSpeed // if (this.position.length > targetPos.length) (this.position - targetPos).normalize * maxSpeed else (targetPos - this.position) * maxSpeed
    val steeringDirection = desiredVelocity - this.velocity
    steeringDirection
  }

  def seekAndArrive(targetPos: Vector2D): Vector2D = {
    val slowingDistance = 600
    val targetOffset = targetPos - this.position
    val distance = targetOffset.length
    val ramped_speed = maxSpeed * (distance / slowingDistance)
    val clippedSpeed = math.min(ramped_speed, maxSpeed)
    val desiredVelocity = targetOffset * (clippedSpeed / distance)
    val steering = desiredVelocity - this.velocity
    steering
  }

  // Returns a steering force vector that brakes the individual with the maximum force
  def fullBraking() = {
    val normalizedVelocity = this.velocity.normalize
    val braking = Vector2D.nullVector - (normalizedVelocity * maxForce) // this is now a force vector to the opposite direction from the velocity.. its length is equal to the maxForce
    braking
  }

  // counts the distance that it takes to an individual to stop
  def distanceToFullBrake = (mass * velocity.length * velocity.length) / (2 * maxForce) // From conservation of energy --> Work = Kinetic Energy

  // Do all the needed acts in individual's steering logic here! (For now, this means just the seeking/arrival function)
  def act() = {
    //this.steer(this.seek(area.targetPoint.targetPos))
    //this.steer(this.seekAndArrive(area.targetPoint.targetPos))
    this.steer(this.fullBraking())
  }




  // Draw an image (it's png pic of a triangle) of an individual
  def draw(g: Graphics2D) = {

    val picWidth = pic.getWidth
    val picHeight = pic.getHeight
    val scaledTriangle = pic.getScaledInstance(picWidth, picHeight, Image.SCALE_SMOOTH) // Scale the image here --> the mass could affect this! (Still, let's not make that happen yet!)


    // *FOR TESTING* println(pic)

    // Picture should be rotated here according to the velocity (does that mean that the orientation parameter has no use?)

    def rotationToDirection(direction: Vector2D) = { // Encapsulate this rotating to its own function so that we can make this a metod of its own if needed elsewhere
      val toRotate = {
         // What about the situtations where x == 0 or y == 0 ?? ( --> do nothing?)
        if (direction.x > 0 && direction.y > 0) {
          math.Pi / 2 + direction.angle
        }
        else if (direction.x > 0 && direction.y < 0) {
          math.Pi / 2 + direction.angle
        }
        else if (direction.x < 0 && direction.y > 0) {
          math.Pi / 2 + direction.angle
        }
        else if (direction.x < 0 && direction.y < 0) {
          (3.0/2.0) * math.Pi + (math.Pi - math.abs(direction.angle))
        }
        else // Don't rotate when x==0 or y==0
          0
      }
      toRotate
    }

    val rotation = rotationToDirection(this.velocity)
    g.rotate(rotation, this.position.x, this.position.y)
    g.drawImage(scaledTriangle, position.x.round.toInt - scaledTriangle.getWidth(null) / 2, position.y.round.toInt - scaledTriangle.getHeight(null) / 2, null) // The coordinates are now rounded to nearest integer which of course makes this a tiny bit inaccurate....
                                                                                                                                                               // Also the coordinates are given so that the picture would land on right place --> Maby there's more neat way of doing this? idk...
  }                                                                                                                                                            // Doesn't land precisly on right spot --> can be seen when using seek method!

}
