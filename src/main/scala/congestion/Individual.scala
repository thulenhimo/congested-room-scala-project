package congestion

import java.awt.{ Graphics2D, Image}
import javax.imageio.ImageIO
import java.io.File
import scala.collection.mutable.Buffer


// Individual describes one person/vehicle

class Individual(val area: Area, val mass: Double, var position: Vector2D, var velocity: Vector2D, val maxForce: Int,
                 var maxSpeed: Int, var targetPoint: TargetPoint/*, var orientation: Vector2D*/) {
  // orientation is Vector2D but making a subclass from vector2D for it _might_ come handy in some point

 // private var braking = Vector2D(0, 0)

  val pic = ImageIO.read(new File("src/main/resources/small_triangle_icon_centered.png")) // The image should be scaled somehow (also the mass of an individual could maby affect the scaling size?)

  // This bounding sphere comes useful in obstacle/collision avoidance --> represents a sphere bounded around the pic of an individual
  private val sphereRadius = math.max(pic.getWidth, pic.getHeight) * 1/2 - 10
  private def boundingSpehere = Array(Vector2D(position.x, position.y - sphereRadius), Vector2D(position.x + sphereRadius, position.y), Vector2D(position.x, position.y + sphereRadius), Vector2D(position.x - sphereRadius, position.y))

  // specifies a certain neighborhood for an individual when using separation method
  private val separationRadius = 10

  // This is used when deciding if individual is close enough the target point to say that it has reached its target
  private val targetOffset = 20

  var goingToTarget3 = false

  def atTargetDoor: Boolean = (this.position - this.targetPoint.targetPos).length <= targetOffset

  // Steers the individual according to the given steering force -> this is bound to be called at every timestep taken
  def steer(steeringDirection: Vector2D) = {
    val finalForce = steeringDirection.truncate(maxForce) //make sure that the steering of an individual is within the limits
    val acceleration = finalForce / mass
    this.velocity = (velocity + acceleration).truncate(maxSpeed)
    //this.velocity = wontGoThroughWall // make sure that won't go through wall
    this.position = position + velocity
    if (this.touchesWall) {
      this.wontGoThroughWall()
    } else {
    this.wontOverlapWithOther() // make sure that won't overlap
    }
  }

  def seek(targetPos: Vector2D): Vector2D = {
    val desiredVelocity =  (targetPos - this.position) * maxSpeed
    val steeringDirection = desiredVelocity - this.velocity
    steeringDirection
  }

  def seekAndArrive(targetPos: Vector2D): Vector2D = {
    val slowingDistance = 100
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
    if (this.velocity.length < 1)
      braking * 0.1
      //Vector2D.nullVector // this way individual doesn't start to reverse (even tough this means that we cant't really fully stop)
    else
      braking
  }

  // counts the distance that it takes to an individual to stop
  private def distanceToFullBrake = (mass * velocity.length * velocity.length) / (2 * maxForce) // From conservation of energy --> Work = Kinetic Energy

  private def stop() = {
    this.velocity = Vector2D.nullVector
  }

  def avoidWalls: Vector2D = {
    val extrapolatePos = this.position + (this.velocity.normalize * distanceToFullBrake) // with this individual can predict its future position and if it's going to collide with a wall
    if (!area.inBounds(extrapolatePos) && !this.goingToTarget3) {
      val correctorPoint = area.nearestWallPointWithOffset(extrapolatePos, 500)
      val steering = seek(correctorPoint) // return a steering force that seeks towards this corrector point to awoid wall
      steering
    }
    else
      Vector2D.nullVector
  }

  // theres a bounding spehere around the pic of an individual.. this returns true if the sphere is out of the room
  def touchesWall = {
    boundingSpehere.exists( !area.inBounds(_) ) || (this.goingToTarget3 && boundingSpehere.exists( !area.betweenDoorway(_) ) && !this.throughDoorway )
  }

  def wontGoThroughWall() = {
    // make sure that the individual cant't go through the wall...
    if (this.touchesWall && !this.goingToTarget3) {
      if ( boundingSpehere.exists( b => b.y >= area.lowerWallY) ) {
        //Vector2D(velocity.x, -0.2) //* 0.9
        this.position = this.position + Vector2D(0, -0.5)
      }
      else if ( boundingSpehere.exists( b => b.y <= area.upperWallY) ) {
        //Vector2D(velocity.x, 0.2) //* 0.9
        this.position = this.position + Vector2D(0, 0.5)
      }
      else if ( boundingSpehere.exists( b => b.x <= area.leftWallX) ) {
        //Vector2D(0.2, velocity.y) //* 0.9
        this.position = this.position + Vector2D(0.5, 0)
      }
      else {
        //Vector2D(-0.2, velocity.y) //* 0.9
        this.position = this.position + Vector2D(-0.5, 0)
      }
      this.velocity = this.velocity * 0.95 // touching wall slows down speed
    }
    else if (this.goingToTarget3 && touchesWall && !this.throughDoorway) { // in this case the individual is touching the side of the doorstep so we have watch for that too!
      if ( boundingSpehere.exists( _.y <= area.targetDoor.edgesPos.minBy(_.y).y - 5 ) ) {
        //Vector2D(velocity.x, 0.2)
        this.position = this.position + Vector2D(0, 0.5)
        this.velocity = this.velocity * 0.95 // touching wall slows down speed
      }
      else if ( boundingSpehere.exists( _.y >= area.targetDoor.edgesPos.maxBy(_.y).y - 5 ) ) {
        //Vector2D(velocity.x, -0.2)
        this.position = this.position + Vector2D(0, -0.5)
        this.velocity = this.velocity * 0.95 // touching wall slows down speed
      }
    }
    //else
      //velocity
  }

  // Look for other individuals that are within the given radius
  def scanForOthers(radius: Int) = area.individuals.getOrElse(Buffer[Individual]()).filter(x => math.abs((x.position - this.position).length) <= radius && x != this )

  def separation: Vector2D = {
    val othersNear = scanForOthers(separationRadius)
    if (othersNear.nonEmpty) {
      val subs = othersNear.map( this.position - _.position ) // subtract the positions of our character and the nearby character
      val distances = subs.map( _.length )
      val subsNormalized = subs.map(_.normalize)
      val weighted = subsNormalized.zip(distances).map(x => x._1 / x._2) // apply a weighting of 1/r
      weighted.fold(Vector2D.nullVector)( _ + _ ) // * 0.5 //TODO: Kokeillaan tähän tällasta pehmennyskerrointa 0,5!!
    }
    else
      Vector2D.nullVector
  }

  def brakeWhenSomeoneInfront: Vector2D = { //TODO: tehään seuraavaks jarrutus kun joku eessä ks. http://www.red3d.com/cwr/steer/Doorway.html
    val others = area.individuals match {
      case Some(inds) => inds.filter( _ != this )
      case None => Buffer[Individual]()
    }
    val slowingDistance = 50
    val possibleCollisions = others.filter( i => i.position.isNear(this.position, slowingDistance) && this.otherIsInFront(i) && i.velocity.length < this.velocity.length ) // huomioidaan vain ne jotka on edessäpäin
    if (possibleCollisions.nonEmpty) {
      brakeWithForce(this.maxForce)
    }
    else
      Vector2D.nullVector
  }

  def futurePosition(distance: Int) = this.position + (this.velocity.normalize * distance)

  def throughDoorway: Boolean = area.throughDoorway(this.position)

  // returns true if other individual is in front of us... other is considered to be in front of us if the angle between the direction from this to other and this.velocity is within 75 degrees.
  def otherIsInFront(other: Individual): Boolean = (this.velocity.angle - ( other.position - this.position ).angleDegrees).abs < 75

  // makes sure that the individuals don't overlap by changing the positions if needed
  def wontOverlapWithOther() = {
    val others = area.individuals.getOrElse(Buffer[Individual]()).filter( _ != this )
    for (other <- others) {
      val overlap = this.position - other.position
      val distance = overlap.length
      val sumOfsphereRadii = 2 * sphereRadius * 1.25 // add some margin with 1.1 scaling
      if (distance < sumOfsphereRadii) {
        val overlapScaled = overlap * ((sumOfsphereRadii - distance) / distance)
        this.position = this.position + overlapScaled
        this.velocity = this.velocity * 0.99 // touching others slows down speed a tiny bit
      }
    }
  }

  def targetPointasedOnDoorWAndIndivPos(offsetFromWall: Int): TargetPoint = {
    val halfDoorw = area.targetDoor.width / 2
    val doory = area.targetDoor.targetPos.y
    val doorx = area.targetDoor.targetPos.x
    if (position.y < doory - halfDoorw + offsetFromWall)
      new TargetPoint( Vector2D( doorx, doory - halfDoorw + offsetFromWall ), 1, true )
    else if (position.y > doory + halfDoorw - offsetFromWall)
      new TargetPoint( Vector2D( doorx, doory + halfDoorw - offsetFromWall ), 1, true )
    else
      new TargetPoint( Vector2D( doorx, position.y ), 1, true )
  }

  // Do all the needed acts in individual's steering logic here
  def act() = {
    var separationSteering: Option[Vector2D] = None
    val brakeOnOthers = this.brakeWhenSomeoneInfront
    val wallAvoidSteering = this.avoidWalls
    // !!!prioritize wall collision avoidance over separation!!!
    if (wallAvoidSteering.length == 0) {
      separationSteering = Some(this.separation)
    }
    val seeking = seekAndArrive(this.targetPoint.targetPos)
    val sumSteering = Vector2D.sum( brakeOnOthers, wallAvoidSteering, separationSteering.getOrElse(Vector2D.nullVector), seeking )
    this.steer(sumSteering)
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
    //val extrapolatePos = this.position + (this.velocity.normalize * distanceToFullBrake)
    //g.setColor(Color.magenta)
    //g.drawLine(this.position.x.round.toInt, this.position.y.round.toInt, extrapolatePos.x.round.toInt, extrapolatePos.y.round.toInt)
    //*FOR TESTING* --> Draw the four lines representing the bounding sphere
    //boundingSpehere.foreach( b => g.drawLine(this.position.x.round.toInt, this.position.y.round.toInt, b.x.round.toInt, b.y.round.toInt))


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
