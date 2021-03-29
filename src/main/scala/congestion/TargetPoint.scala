package congestion

// only vertical or horizontal. 1 - dimensional line! (has width = length)
class TargetPoint(val targetPos: Vector2D, val width: Int, val vertical: Boolean) {

  // Returns two position vector that describe the edges of the door (the targetPos is considered to be in the middle of the door)
  // The door is considered as 1-dimensional line but is drawn as two dimensional rectangle
  def edgesPos: Array[Vector2D] = {
    if (vertical)
      Array(new Vector2D(targetPos.x, targetPos.y - width/2), new Vector2D(targetPos.x, targetPos.y + width/2))
    else
      Array(new Vector2D(targetPos.x - width/2, targetPos.y), new Vector2D(targetPos.x + width/2, targetPos.y))
  }

}
