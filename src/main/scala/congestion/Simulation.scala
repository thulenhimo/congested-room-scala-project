package congestion

import scala.collection.mutable.Buffer
import java.awt.{Color, Graphics2D}

// Gather components of simulation here... also run one timestep of a simulation here
class Simulation(spaceW: Int, spaceH: Int, val roomW: Int, val roomH: Int, val doorW: Int, val numOfInd: Int) {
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

  val testLines = Array( (roomLeftXCoord, roomTopYCoord, roomRightXCoord, roomTopYCoord), (roomLeftXCoord, roomBottomYCoord, roomRightXCoord, roomBottomYCoord), (roomLeftXCoord, roomTopYCoord, roomLeftXCoord, roomBottomYCoord), (roomRightXCoord, roomTopYCoord, roomRightXCoord, roomBottomYCoord) )


  // place the target door in the middle of the right wall
  val doorPos = Vector2D(roomRightXCoord, (roomBottomYCoord - roomTopYCoord) / 2 )
  val door = new TargetDoor(doorPos, doorW, true)

  val topWall = new TopWall(upLeft, upRight, roomW, wallThickness)
  val bottomWall = new BottomWall(bottomLeft, bottomRight, roomW, wallThickness)
  val lefWall = new LefWall(upLeft - Vector2D(0, wallThickness), bottomLeft, wallThickness, roomH + wallThickness) // move the upper y-coordinate of the wall with the wall thickness and add 2 x wallThickness to heigth of the side walls so that the outer corners of the wall are filled with wall graphics
  val rightWallDoor = new RightWallDoor(upRight - Vector2D(0, wallThickness), bottomRight, wallThickness, roomH + wallThickness, door)

  val walls = Array(topWall, bottomWall, lefWall, rightWallDoor)

  val room = new Area(walls)

  // init individuals here

  def draw(g: Graphics2D) = {
    room.draw(g)

    //Draw red lines for testing
    g.setColor(Color.red)
    testLines.foreach( x => g.drawLine(x._1, x._2, x._3, x._4) )
  }

  def simulate() = {
    ???
  }

}
