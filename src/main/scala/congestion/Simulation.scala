package congestion

import scala.collection.mutable.Buffer
import java.awt.{Color, Graphics2D}

// Gather components of simulation here... also run one timestep of a simulation here
class Simulation(spaceW: Int, spaceH: Int, val roomW: Int, val roomH: Int, val doorW: Int, val numOfInd: Int, maxSpeed: Int, maxForce: Int, indivMass: Int) {
  private val wallThickness = 20
  require( (spaceH >= roomH + wallThickness) && (spaceW >= roomW + wallThickness) ) // The room cant go out of the space (main frame)

  // These coordinates helps when placing the walls
  val roomLeftXCoord = (spaceW - roomW) / 2
  val roomRightXCoord = spaceW - roomLeftXCoord - wallThickness
  val roomTopYCoord = (spaceH - roomH) / 2
  val roomBottomYCoord = spaceH - roomTopYCoord - wallThickness
  val upLeft = Vector2D(roomLeftXCoord, roomTopYCoord)
  val upRight = Vector2D(roomRightXCoord, roomTopYCoord)
  val bottomLeft = Vector2D(roomLeftXCoord, roomBottomYCoord)
  val bottomRight = Vector2D(roomRightXCoord, roomBottomYCoord)

  // place the target door in the middle of the right wall
  val doorPos = Vector2D(roomRightXCoord, (roomBottomYCoord - roomTopYCoord) / 2 )
  // Will probably not a couple of target points one before the exit (1) door one at the door (2) and one outside of the room (3)? (to possibly make the exit of the individuals smoother)
  //val target1 = new TargetPoint(Vector2D(doorPos.x - 50, doorPos.y), 1, true)
  val target3 = new TargetPoint(Vector2D(doorPos.x + 1000, doorPos.y), 1, true)
  val door = new TargetPoint(doorPos, doorW, true) // = target2

  val topWall = new TopWall(upLeft, upRight, roomW, wallThickness)
  val bottomWall = new BottomWall(bottomLeft, bottomRight, roomW, wallThickness)
  val lefWall = new LeftWall(upLeft - Vector2D(0, wallThickness), bottomLeft, wallThickness, roomH + wallThickness) // move the upper y-coordinate of the wall with the wall thickness and add 2 x wallThickness to heigth of the side walls so that the outer corners of the wall are filled with wall graphics
  val rightWallDoor = new RightWallDoor(upRight - Vector2D(0, wallThickness), bottomRight, wallThickness, roomH + wallThickness, door)

  val walls = Array(topWall, bottomWall, lefWall, rightWallDoor)

  // *FOR TESTING*
  val testLines = Array( (roomLeftXCoord, roomTopYCoord, roomRightXCoord, roomTopYCoord), (roomLeftXCoord, roomBottomYCoord, roomRightXCoord, roomBottomYCoord), (roomLeftXCoord, roomTopYCoord, roomLeftXCoord, roomBottomYCoord),
    (roomRightXCoord, roomTopYCoord, roomRightXCoord, (doorPos.y.round.toInt - (doorW / 2.0).round.toInt)), (roomRightXCoord, (doorPos.y.round.toInt + (doorW / 2.0).round.toInt), roomRightXCoord, roomBottomYCoord) )

  val room = new Area(walls, door)

  // init individuals here with random position and with zero velocity
  val individuals = Buffer.fill(numOfInd)(new Individual(room, indivMass, room.randomPos, Vector2D.randVector(10), maxForce, maxSpeed, door))

  individuals.foreach(room.addIndividual(_))

  def draw(g: Graphics2D) = {
    room.draw(g)

    // *FOR TESTING*
    // Draw red lines for testing
    g.setColor(Color.red)
    testLines.foreach( x => g.drawLine(x._1, x._2, x._3, x._4) )

    // *FOR TESTING/DEBUGGING*
    // Set color that the target point is drawn with
    g.setColor(Color.RED)
    // Draw the test target point (so that the target point is in the middle of the red rectangle)
    g.fillRect(doorPos.x.round.toInt - 5, doorPos.y.round.toInt - 5, 5, 5)
    //g.fillRect(target1.targetPos.x.round.toInt - 5, target1.targetPos.y.round.toInt - 5, 5, 5)
    //g.fillRect(target3.targetPos.x.round.toInt - 5, target3.targetPos.y.round.toInt - 5, 5, 5)

    individuals.foreach(_.draw(g)) // Guess it's simpler to call individual.draw here (in simulation.scala) ? <--> Other option is to do the drawing in Area.scala...
  }

  // TODO: ei mee oikein tää kolmen eri targetin käyttö... --> käytetään nyt alkuun kahta targettia!
  def simulate() = {
    // change target points if needed before making individuals decide their next moves
    val indsAtTarget = individuals.filter(_.atTarget)
    //val atTarget1 = indsAtTarget.filter(_.area.targetPoint == target1)
    val atTarget2 = indsAtTarget.filter(_.area.targetPoint == door)
    //atTarget1.foreach(_.targetPoint = door)
    atTarget2.foreach(_.targetPoint = target3)
    atTarget2.foreach(_.goingToTarget3 = true)
    individuals.foreach(_.act())
  }

  def run() = {
    this.simulate()
  }

  def updateMaxSpeed(mspeed: Int) = {
    require(mspeed >= 0, "illegal max speed for individuals! can't be negative!")
    individuals.foreach( _.maxSpeed = mspeed )
  }

}
