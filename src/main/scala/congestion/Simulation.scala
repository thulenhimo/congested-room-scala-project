package congestion

// Gather components of simulation here... also run one timestep of a simulation here
class Simulation(spaceW: Int, spaceH: Int, val roomW: Int, val roomH: Int, val doorW: Int, val numOfInd: Int) {

  // These coordinates helps when placing the wall elements
  val roomLeftXCoord = (spaceW - roomW) / 2
  val roomRightXCoord = spaceW - roomLeftXCoord
  val roomTopYCoord = (spaceH - roomH) / 2
  val roomBottomYCoord = spaceH - roomTopYCoord

}
