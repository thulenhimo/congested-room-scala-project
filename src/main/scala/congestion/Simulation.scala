package congestion


import scala.collection.mutable.Buffer
import java.awt.{Color, Graphics2D}
import scala.util.Random

// Gather components of simulation here... also run one timestep of a simulation here
class Simulation(val spaceW: Int, val spaceH: Int, val roomW: Int, val roomH: Int, val doorW: Int, val numOfInd: Int, val maxSpeed: Int, val maxForce: Int, val indivMass: Int) {
  private val wallThickness = 20
  require( (spaceH >= roomH + wallThickness) && (spaceW >= roomW + wallThickness), "ROOM HAS TO BE SMALLER THEN THE SPACE!" ) // The room cant go out of the space (main frame)

  // These coordinates helps when placing the walls
  private val roomLeftXCoord = (spaceW - roomW) / 2
  private val roomRightXCoord = spaceW - roomLeftXCoord - wallThickness
  private val roomTopYCoord = (spaceH - roomH) / 2
  private val roomBottomYCoord = spaceH - roomTopYCoord - wallThickness
  private val upLeft = Vector2D(roomLeftXCoord, roomTopYCoord)
  private val upRight = Vector2D(roomRightXCoord, roomTopYCoord)
  private val bottomLeft = Vector2D(roomLeftXCoord, roomBottomYCoord)
  private val bottomRight = Vector2D(roomRightXCoord, roomBottomYCoord)

  // place the target door in the middle of the right wall
  val doorPos = Vector2D(roomRightXCoord, (roomBottomYCoord - roomTopYCoord) / 2 + roomTopYCoord )
  // Will probably not a couple of target points one before the exit (1) door one at the door (2) and one outside of the room (3)? (to possibly make the exit of the individuals smoother)
  //val target1 = new TargetPoint(Vector2D(doorPos.x - 50, doorPos.y), 1, true)
  def target3 = new TargetPoint(Vector2D(doorPos.x + 1000, doorPos.y - 200 + Random.nextInt(doorPos.y.toInt + 201)), 1, true)
  val door = new TargetPoint(doorPos, doorW, true) // = target2
  //def doorwayTarget: TargetPoint = new TargetPoint( door.targetPos + Vector2D(0, Random.nextInt( ( door.width/2 - 20 ) - (-door.width/2 + 20) ) + (-door.width/2 + 20) ), 1, true ) // returns a random target point within the doorway

  val topWall = new TopWall(upLeft, upRight, roomW, wallThickness)
  val bottomWall = new BottomWall(bottomLeft, bottomRight, roomW, wallThickness)
  val lefWall = new LeftWall(upLeft - Vector2D(0, wallThickness), bottomLeft, wallThickness, roomH + wallThickness) // move the upper y-coordinate of the wall with the wall thickness and add 2 x wallThickness to heigth of the side walls so that the outer corners of the wall are filled with wall graphics
  val rightWallDoor = new RightWallDoor(upRight - Vector2D(0, wallThickness), bottomRight, wallThickness, roomH + wallThickness, door)

  val walls = Array(topWall, bottomWall, lefWall, rightWallDoor)

  // *FOR TESTING*
  val testLines = Array( (roomLeftXCoord, roomTopYCoord, roomRightXCoord, roomTopYCoord), (roomLeftXCoord, roomBottomYCoord, roomRightXCoord, roomBottomYCoord), (roomLeftXCoord, roomTopYCoord, roomLeftXCoord, roomBottomYCoord),
    (roomRightXCoord, roomTopYCoord, roomRightXCoord, (doorPos.y.round.toInt - (doorW / 2.0).round.toInt)), (roomRightXCoord, (doorPos.y.round.toInt + (doorW / 2.0).round.toInt), roomRightXCoord, roomBottomYCoord) )

  val room = new Area(walls, door)

  // *** FOR DEBUGGING***
  //room.randomPos(40)

  // init individuals here with random position and with zero velocity
  val individuals = Buffer.fill(numOfInd)(new Individual(room, indivMass, room.randomPos(40), Vector2D.randVector(maxSpeed/2), maxForce, maxSpeed, door)) // individuals have initial speed with random direction and half of the max speed
  individuals.foreach(room.addIndividual(_))
  individuals.foreach{i => while (i.scanForOthers(40).nonEmpty) {i.position = room.randomPos(40)} } // make sure that individuals don't overlap when initializin positions
  if (doorW > 60) { // if door is wide enough change the targets of each individual to be as optimal as possible for rushing out (closest exit point)
    individuals.foreach( i => i.targetPoint = i.targetPointasedOnDoorWAndIndivPos( doorW / 3 ) ) // keep an offset of one third of the door width from the walls at the doorway
  }

  def draw(g: Graphics2D) = {
    room.draw(g)

    // *FOR TESTING*
    // Draw red lines for testing
    //g.setColor(Color.red)
    //testLines.foreach( x => g.drawLine(x._1, x._2, x._3, x._4) )

    // *FOR TESTING/DEBUGGING*
    // Set color that the target point is drawn with
    //g.setColor(Color.RED)
    // Draw the test target point (so that the target point is in the middle of the red rectangle)
    //g.fillRect(doorPos.x.round.toInt - 5, doorPos.y.round.toInt - 5, 5, 5)
    //g.fillRect(target1.targetPos.x.round.toInt - 5, target1.targetPos.y.round.toInt - 5, 5, 5)
    //g.fillRect(target3.targetPos.x.round.toInt - 5, target3.targetPos.y.round.toInt - 5, 5, 5)

    individuals.foreach(_.draw(g)) // Guess it's simpler to call individual.draw here (in simulation.scala) ? <--> Other option is to do the drawing in Area.scala...
  }

  // TODO: ei mee oikein tää kolmen eri targetin käyttö... --> käytetään nyt alkuun kahta targettia!
  def simulate() = {
    // change target points if needed before making individuals decide their next moves
    val indsAtTargetDoor = individuals.filter(_.atTargetDoor)
    //val atTarget1 = indsAtTarget.filter(_.area.targetDoor == target1)
    //val atTarget2 = indsAtTarget.filter(_.targetPoint == door)
    //atTarget1.foreach(_.targetDoor = door)
    //atTarget2.foreach(_.targetPoint = target3)
    indsAtTargetDoor.foreach{i => i.targetPoint = target3; i.goingToTarget3 = true}
    //atTarget2.foreach(_.goingToTarget3 = true)
    individuals.foreach(_.act())
  }

  def run() = {
    this.simulate()
  }

  def updateMaxSpeed(mspeed: Int) = {
    require(mspeed >= 0, "illegal max speed for individuals! can't be negative!")
    individuals.foreach( _.maxSpeed = mspeed )
  }

  //def updateTargetDoor(newPos: Vector2D) = {
    //this.door.targetPos = newPos
 // }

}
