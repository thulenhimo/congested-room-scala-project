package congestion

import java.awt.{Color, Graphics2D, Image}
import javax.imageio.ImageIO
import java.io.File
import scala.collection.mutable.Buffer


// Individual describes one person/vehicle

class Individual(val area: Area, val mass: Double, var position: Vector2D, var velocity: Vector2D, val maxForce: Int,
                 var maxSpeed: Int, var targetPoint: TargetPoint/*, var orientation: Vector2D*/) {
  // orientation is Vector2D but making a subclass from vector2D for it _might_ come handy in some point

  val pic = ImageIO.read(new File("src/main/resources/small_triangle_icon_centered.png")) // The image should be scaled somehow (also the mass of an individual could maby affect the scaling size?)

  // This bounding sphere comes useful in obstacle/collision avoidance --> represents a sphere bounded around the pic of an individual
  private val sphereRadius = math.max(pic.getWidth, pic.getHeight) * 1/2 - 5
  private def boundingSpehere = Array(Vector2D(position.x, position.y - sphereRadius), Vector2D(position.x + sphereRadius, position.y), Vector2D(position.x, position.y + sphereRadius), Vector2D(position.x - sphereRadius, position.y))

  // specifies a certain neighborhood for an individual when using separation method
  private val separationRadius = 10

  // This is used when deciding if individual is close enough the target point to say that it has reached its target
  private val targetOffset = 20

  var goingToTarget3 = false

  def atTarget: Boolean = (this.position - this.targetPoint.targetPos).length <= targetOffset

  // Steers the individual according to the given steering force -> this is bound to be called at every timestep taken
  def steer(steeringDirection: Vector2D) = {
    val finalForce = steeringDirection.truncate(maxForce) //make sure that the steering of an individual is within the limits
    val acceleration = finalForce / mass
    this.velocity = (velocity + acceleration).truncate(maxSpeed)
    this.velocity = wontGoThroughWall // make sure that won't go through wall
    this.position = position + velocity
  }

  def seek(targetPos: Vector2D): Vector2D = {
    val desiredVelocity =  (targetPos - this.position) * maxSpeed // if (this.position.length > targetPos.length) (this.position - targetPos).normalize * maxSpeed else (targetPos - this.position) * maxSpeed
    val steeringDirection = desiredVelocity - this.velocity
    steeringDirection
  }

  def seekAndArrive(targetPos: Vector2D): Vector2D = {
    val slowingDistance = 50
    val targetOffset = targetPos - this.position
    val distance = targetOffset.length
    val ramped_speed = maxSpeed * (distance / slowingDistance)
    val clippedSpeed = math.min(ramped_speed, maxSpeed)
    val desiredVelocity = targetOffset * (clippedSpeed / distance)
    val steering = desiredVelocity - this.velocity
    steering
  }

  // Returns a steering force vector that brakes the individual with the maximum force
  def fullBraking = {
    val normalizedVelocity = this.velocity.normalize
    val braking = Vector2D.nullVector - (normalizedVelocity * maxForce) // this is now a force vector to the opposite direction from the velocity.. its length is equal to the maxForce
    braking
  }

  def brakeWithForce(force: Int) = {
    val normalizedVelocity = this.velocity.normalize
    val braking = Vector2D.nullVector - (normalizedVelocity * force) // this is now a force vector to the opposite direction from the velocity.. its length is equal to the force
    braking
  }

  // counts the distance that it takes to an individual to stop
  private def distanceToFullBrake = (mass * velocity.length * velocity.length) / (2 * maxForce) // From conservation of energy --> Work = Kinetic Energy

  private def stop() = {
    this.velocity = Vector2D.nullVector
  }

  def avoidWalls: Option[Vector2D] = {
    val extrapolatePos = this.position + (this.velocity.normalize * distanceToFullBrake) // with this individual can predict its future position and if it's going to collide with a wall
    if (!area.inBounds(extrapolatePos) && !this.goingToTarget3) {
      val correctorPoint = area.nearestWallPointWithOffset(extrapolatePos, 500)
      val steering = seek(correctorPoint) // return a steering force that seeks towards this corrector point to awoid wall
      Some(steering)
    }
    else
      None
  }

  // theres a bounding spehere around the pic of an individual.. this returns true if the sphere is out of the room
  def touchesWall = {
    boundingSpehere.exists( !area.inBounds(_) )
  }

  def wontGoThroughWall = {
    // make sure that the individual cant't go through the wall... if it touches a wall it's pushed against it (by making its velocity's x or y component to one... depending on the wall "type")
    if (this.touchesWall && !this.goingToTarget3) {
      if ( boundingSpehere.exists( b => b.y >= area.lowerWallY) ) {
        Vector2D(velocity.x, -1)
      }
      else if ( boundingSpehere.exists( b => b.y <= area.upperWallY) ) {
        Vector2D(velocity.x, 1)
      }
      else if ( boundingSpehere.exists( b => b.x <= area.leftWallX) ) {
        Vector2D(1, velocity.y)
      }
      else
        Vector2D(-1, velocity.y)
    }
    else
      velocity
  }

  // Look for other individuals that are within the given radius
  def scanForOthers(radius: Int) = area.individuals.getOrElse(Buffer[Individual]()).filter(x => math.abs((x.position - this.position).length) <= radius && x != this )

  def separation: Option[Vector2D] = {
    val othersNear = scanForOthers(separationRadius)
    if (othersNear.nonEmpty) {
      val subs = othersNear.map( this.position - _.position ) // subtract the positions of our character and the nearby character
      val subsNormalized = subs.map(_.normalize)
      val weighted = subsNormalized.map( _ * (1.0 / separationRadius) )
      Some(weighted.fold(Vector2D.nullVector)( _ + _ ))
    }
    else
      None
  }

  def brakeWhenSomeoneInfront: Option[Vector2D] = { //TODO: tehään seuraavaks jarrutus kun joku eessä ks. http://www.red3d.com/cwr/steer/Doorway.html
    val others = area.individuals match {
      case Some(inds) => inds.filter( _ != this )
      case None => Buffer[Individual]()
    }
    val slowingDistance = 100
    //val futurePos = this.futurePosition((distanceToFullBrake + 40).round.toInt)
    //val futurePos = this.futurePosition(slowingDistance)
    val possibleCollisions = others.filter( i => i.position.isNear(this.position, slowingDistance) && this.otherIsInFront(i) && i.velocity.length < this.velocity.length ) // huomioidaan vain ne jotka on edessäpäin
    if (possibleCollisions.nonEmpty) {
      val threatening = possibleCollisions.minBy( i => (i.position - this.position).length )

      val offset = threatening.position - this.position
      val distance = offset.length

      val ramped_speed = this.velocity.length * (distance / slowingDistance)
      val clippedSpeed = math.min(ramped_speed, this.velocity.length)
      val desiredVelocity = this.velocity * (clippedSpeed / distance)
      val steering = desiredVelocity

      Some(brakeWithForce(steering.length.round.toInt))
    }
    else
      None
  }

  def futurePosition(distance: Int) = this.position + (this.velocity.normalize * distance)

  def throughDoorway: Boolean = ???

  // return's true if other individual is in front of us... other is considered to be in front of us if the angle between the direction from this to other and this.velocity is within 20 degrees.
  def otherIsInFront(other: Individual): Boolean = (this.velocity.angle - ( other.position - this.position ).angle).abs < 20

  // Do all the needed acts in individual's steering logic here! (For now, this means just the seeking/arrival function)
  def act() = {
    //this.steer(this.seek(this.targetPoint.targetPos))
    //this.steer(this.fullBraking())
    // !!!prioritize collision avoidance!!!
    val separationSteering = None //this.separation LETS NOT USE SEPARATION FOR NOW! SINCE IT SEEMS THAT IT DOESN'T WORK AS WANTED!!!
    val brakeOnOthers = this.brakeWhenSomeoneInfront
    val wallAvoidSteering = this.avoidWalls
    //val collisionSteering = if (wallAvoidSteering.isDefined) wallAvoidSteering else separationSteering // prioritize wall avoidance over separation!
    val collisionSteering = if (brakeOnOthers.isDefined) brakeOnOthers else wallAvoidSteering
    if (!goingToTarget3) {
      this.steer( collisionSteering.getOrElse( this.seekAndArrive(this.targetPoint.targetPos)) ) // if there's no potential collitions seek towards the target --> FIRST USE SEEK AND ARRIVE TO ARRIVE TO THE DOOR AND ONLY AFTER THEN USE SEEK TO GET OUT FAST
    }
    else {
      this.steer( collisionSteering.getOrElse( this.seekAndArrive(this.targetPoint.targetPos)) ) // if there's no potential collitions arrive towards the target (trgt 3)
    }
    //this.steer( collisionSteering.getOrElse( Vector2D.nullVector ) )
  }




  // Store the latest rotation here so it can be used again if needed
  private var latestRotation = 0.0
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
        else if (direction.x == 0 && direction.y != 0) {
          if (direction.y > 0) {
            math.Pi
          }
          else
            0
        }
        else if (direction.x != 0 && direction.y == 0) {
          if (direction.x > 0) {
            math.Pi / 2
          }
          else
            (3.0/2.0) * math.Pi
        }
        else // Don't rotate when x==0 or y==0
          latestRotation
      }
      toRotate
    }

    // *FOR TESTING* this way we can see the extrapolated pos that the individual uses to avoid collisions... also represents individual's velocity (scaled)
    val extrapolatePos = this.position + (this.velocity.normalize * distanceToFullBrake)
    g.setColor(Color.magenta)
    g.drawLine(this.position.x.round.toInt, this.position.y.round.toInt, extrapolatePos.x.round.toInt, extrapolatePos.y.round.toInt)
    //*FOR TESTING* --> Draw the four lines representing the bounding sphere
    boundingSpehere.foreach( b => g.drawLine(this.position.x.round.toInt, this.position.y.round.toInt, b.x.round.toInt, b.y.round.toInt))


    val rotation = rotationToDirection(this.velocity)
    latestRotation = rotation
    val oldTransform = g.getTransform()

    //g.translate(this.position.x, this.position.y)
    g.rotate(rotation, this.position.x, this.position.y)
    g.drawImage(scaledTriangle, position.x.round.toInt - scaledTriangle.getWidth(null) / 2, position.y.round.toInt - scaledTriangle.getHeight(null) / 2, null) // The coordinates are now rounded to nearest integer which of course makes this a tiny bit inaccurate....
                                                                                                                                                               // Also the coordinates are given so that the picture would land on right place --> Maby there's more neat way of doing this? idk...
                                                                                                                                                              // Doesn't land precisly on right spot --> can be seen when using seek method!
    g.setTransform(oldTransform)
  }

}
