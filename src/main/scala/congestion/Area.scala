package congestion

import java.awt.Graphics2D
import scala.util.Random
import scala.collection.mutable.Buffer

class Area(val walls: Array[WallElement], var targetDoor: TargetPoint) {

  var individuals: Option[Buffer[Individual]] = None

  def addIndividual(ind: Individual) = {
    if (individuals.isDefined) {
      individuals.get += ind
    }
    else
      individuals = Some(Buffer(ind))
  }

  // Returns the room's x-coordinate "borders" (sidewalls of the room!)
  private def xBounds = walls.filter( _.isVertical ).map( _.oneTipPos.x )

  private def yBounds = walls.filter( _.isHorizontal ).map( _.oneTipPos.y )

  def leftWallX = xBounds.min

  def rightWallX = xBounds.max

  def upperWallY = yBounds.min

  def lowerWallY = yBounds.max

  def betweenDoorway(pos: Vector2D): Boolean = {
    val shouldBeDoorWall = walls.filter(_.isInstanceOf[RightWallDoor])
    shouldBeDoorWall match {
      case Array(w: RightWallDoor) => {
        w.betweenDoor(pos)
      }
      case _ => false
    }
  }

  def throughDoorway(pos: Vector2D): Boolean = {
    val shouldBeDoorWall = walls.filter(_.isInstanceOf[RightWallDoor])
    shouldBeDoorWall match {
      case Array(w: RightWallDoor) => {
        pos.x >= w.oneTipPos.x + w.width
      }
      case _ => false
    }
  }

  // returns true if given position "pos" is inside the room... This allows one to be inbetween/through the exit door
  def inBounds(pos: Vector2D): Boolean = {
    pos.x > leftWallX && pos.x < rightWallX && pos.y > upperWallY && pos.y < lowerWallY || betweenDoorway(pos)
  }

  //def isWallLine(pos: Vector2D) = xBounds.contains(pos.x) || yBounds.contains(pos.y)


  // This is ment to use only when extrapolated position is out of boundaries (this ofc makes this method a bit clumsy but let's keep this this way for now at least)
  def nearestWallPointWithOffset(extrapolatedPos: Vector2D, offset: Int): Vector2D = {
    val x = extrapolatedPos.x
    val y = extrapolatedPos.y
    if (x <= leftWallX) {
      val difference = leftWallX - x
      Vector2D(x + difference + offset, y)
    }
    else if (x >= rightWallX) {
      val difference = x - rightWallX
      Vector2D(x - difference - offset, y)
    }
    else if (y <= upperWallY) {
      val difference = upperWallY - y
      Vector2D(x, y + difference + offset)
    }
    else if (y >= lowerWallY) {
      val difference = y - lowerWallY
      Vector2D(x, y - difference - offset)
    }
    else
      targetDoor.targetPos // else return the targetpoint because this method was called for no reason
  }

  // returns a random position (Vector2D) that's inside the room
  def randomPos(offsetFromWall: Int): Vector2D = {
    val xmax = rightWallX.round.toInt - leftWallX.round.toInt - offsetFromWall
    val xmin = leftWallX.round.toInt + offsetFromWall
    val xrand = Random.nextInt(xmax)
    val ymax = lowerWallY.round.toInt - upperWallY.round.toInt - offsetFromWall
    val ymin = upperWallY.round.toInt + offsetFromWall
    val yrand = Random.nextInt(ymax)
    val x = if ((leftWallX.round.toInt + xrand + offsetFromWall) <= (leftWallX.round.toInt + xmax)) leftWallX.round.toInt + xrand + offsetFromWall else leftWallX.round.toInt + xrand // keep a given distance from the walls!
    val y = if ((upperWallY.round.toInt + yrand + offsetFromWall) <= (upperWallY.round.toInt + ymax)) upperWallY.round.toInt + yrand + offsetFromWall else upperWallY.round.toInt + yrand //Random.nextInt(lowerWallY.round.toInt - upperWallY.round.toInt - offsetFromWall)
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
