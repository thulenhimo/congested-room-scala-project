package congestion

import java.awt.Graphics2D

class Area(val walls: Array[WallElement]) {

  // Returns the room's x-coordinate "borders" (sidewalls of the room!)
  private def xBounds = walls.filter( _.isVertical ).map( _.oneTipPos.x )

  private def yBounds = walls.filter( _.isHorizontal ).map( _.oneTipPos.y )

  def leftWallX = xBounds.min

  def rightWallX = xBounds.max

  def upperWallY = yBounds.min

  def lowerWallY = yBounds.max

  // Draws the walls and of course one wall has the door so that's drawn too (as a hole in a wall) TODO: SHOULD ALSO DRAW INDIVIDUALS!
  def draw(g: Graphics2D) = walls.foreach( _.draw(g) )

}
