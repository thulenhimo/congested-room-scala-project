package congestion

import java.awt.{Graphics2D, Image}
import javax.imageio.ImageIO
import java.io.File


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

  // Draw an image (png pic of a triangle) of an individual
  def draw(g: Graphics2D) = {
    val pic = ImageIO.read(new File("src/main/resources/triangle_scaled.png")) // The image should be scaled somehow (also the mass of an individual could maby affect the scaling size?)
    val scaledTriangle = pic.getScaledInstance(30, 54, Image.SCALE_SMOOTH) // Scale the image here --> the mass could affect this!


    // *FOR TESTING* println(pic)

    g.drawImage(scaledTriangle, position.x.round.toInt, position.y.round.toInt, null) // The coordinates are now rounded to nearest integer which of course makes this a tiny bit inaccurate....
  }

}
