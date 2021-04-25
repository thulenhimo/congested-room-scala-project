package congestion

import java.awt.{Color, Graphics2D}


// One wall in the simulator
// One wallElement is supposed to be only vertical or horizontal!
// With the two tips the wall is theoretically a straight 1 dimensional line but can be drawn as 2 dimensional rectangle
abstract class WallElement(val oneTipPos: Vector2D, val otherTipPos: Vector2D, val width: Int, val height: Int) {

  // *NOT USED (FOR NOW AT LEAST)!* var hasDoor = false // boolean to implicit if this is the wall with the target door within it

  def isHorizontal = oneTipPos.y == otherTipPos.y

  def isVertical = oneTipPos.x == otherTipPos.x

  // Returns the position vector of the tip that's closer to origo (this is useful when drawing a wall)
  def tipCloserOrigo = if (oneTipPos.length < otherTipPos.length) oneTipPos else otherTipPos

  def draw(g: Graphics2D): Unit

}


// Every four wall is its own subclass of WallElement --> this way it's easier to draw the walls --> Let's still keep the superclass for now!

class TopWall(oneTip: Vector2D, otherTip: Vector2D, width: Int, height: Int) extends WallElement(oneTip, otherTip, width, height) {

  def draw(g: Graphics2D) = {
    // Set color elsewhere?? So we don't have to repeat it in every draw of a wall
    g.setColor(Color.lightGray)
    val wallPos = this.tipCloserOrigo
    g.fillRect(wallPos.x.round.toInt, (wallPos.y - height).round.toInt, width, height)
  }

}

class BottomWall(oneTip: Vector2D, otherTip: Vector2D, width: Int, height: Int) extends WallElement(oneTip, otherTip, width, height) {

  def draw(g: Graphics2D) = {
    // Set color elsewhere?? So we don't have to repeat it in every draw of a wall
    g.setColor(Color.lightGray)
    val wallPos = this.tipCloserOrigo
    g.fillRect(wallPos.x.round.toInt, wallPos.y.round.toInt, width, height)
  }

}

class LeftWall(oneTip: Vector2D, otherTip: Vector2D, width: Int, height: Int) extends WallElement(oneTip, otherTip, width, height) {

  def draw(g: Graphics2D) = {
    // Set color elsewhere?? So we don't have to repeat it in every draw of a wall
    g.setColor(Color.lightGray)
    val wallPos = this.tipCloserOrigo
    g.fillRect((wallPos.x - width).round.toInt, wallPos.y.round.toInt, width, height)
  }

}

// This is the wall with the target door
class RightWallDoor(oneTip: Vector2D, otherTip: Vector2D, width: Int, height: Int, door: TargetPoint)
  extends WallElement(oneTip, otherTip, width, height) {

    private val doorUpperEdge = door.edgesPos.minBy( _.y )
    private val doorLowerEdge = door.edgesPos.maxBy( _.y )

  def draw(g: Graphics2D) = {
    // Set color elsewhere?? So we don't have to repeat it in every draw of a wall
    g.setColor(Color.lightGray)
    val wallPos = this.tipCloserOrigo
    g.fillRect(wallPos.x.round.toInt, wallPos.y.round.toInt, width, (doorUpperEdge.y - wallPos.y).round.toInt)
    g.fillRect(doorLowerEdge.x.round.toInt, doorLowerEdge.y.round.toInt , width, (height - (doorLowerEdge.y - wallPos.y)).round.toInt)
  }

  def betweenDoor(pos: Vector2D): Boolean = {
    pos.y >= doorUpperEdge.y && pos.y <= doorLowerEdge.y && pos.x >= this.oneTipPos.x && pos.x <= this.oneTipPos.x + width // >= door.targetPos.x
  }

}
