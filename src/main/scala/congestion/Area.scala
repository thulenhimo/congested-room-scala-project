package congestion

import java.awt.Graphics2D
import scala.util.Random

class Area(val walls: Array[WallElement], var targetPoint: TargetPoint) {

  // Returns the room's x-coordinate "borders" (sidewalls of the room!)
  private def xBounds = walls.filter( _.isVertical ).map( _.oneTipPos.x )

  private def yBounds = walls.filter( _.isHorizontal ).map( _.oneTipPos.y )

  def leftWallX = xBounds.min

  def rightWallX = xBounds.max

  def upperWallY = yBounds.min

  def lowerWallY = yBounds.max

  // returns a random position (Vector2D) that's inside the room
  def randomPos: Vector2D = {
    val x = leftWallX.round.toInt + 10 + Random.nextInt(rightWallX.round.toInt - leftWallX.round.toInt - 9) // keep at least a distance of 10 from the walls!
    val y = upperWallY.round.toInt + 10 + Random.nextInt(lowerWallY.round.toInt - upperWallY.round.toInt - 9)
    new Vector2D(x, y)
  }

  // returns a position vector in the middle of the room
  def centerPos: Vector2D = {
    val x = (rightWallX - leftWallX) * 1/2
    val y = (lowerWallY - upperWallY) * 1/2
    new Vector2D(x, y)
  }


  // Draws the walls and of course one wall has the door so that's drawn too (as a hole in a wall)
  def draw(g: Graphics2D) = walls.foreach( _.draw(g) )

}
