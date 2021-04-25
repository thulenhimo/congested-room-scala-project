package io

import congestion._
import java.io._


class FileManager {

  private def saveSimulation(filepath: String, simulation: Simulation) = { // Keep this private until it is implemented
    ???
  }

  def loadSimulation(filepath: String): Simulation = {
    try {
      val fr = new FileReader(filepath)
      val bufr = new BufferedReader(fr)

      try {
        var spacesz: Option[(Int, Int)] = None
        var roomsz: Option[(Int, Int)] = None
        var doorw: Option[Int] = None
        var inds: Option[Int] = None
        var maxs: Option[Int] = None
        var maxf: Option[Int] = None
        var mass: Option[Int] = None

        var oneLine = bufr.readLine()
        while (oneLine != null) {
          // read lines one by one here
          val csv = oneLine.filterNot(_.isWhitespace).toUpperCase().split(",")
          if (csv.headOption.getOrElse("") != "") { // Don't know why csv.nonEmpty won't work here so that's why this odd kind of predicate
            val header = csv.head

            header match {
              case "SPACESZ" => {
                // collect data about dimensions
                val widHei = csv.drop(1).map(_.toInt)
                if (widHei.length != 2) {
                  throw new CorruptedSimulationFileException("Illegal space dimensions in file: " + filepath)
                }
                spacesz = Some( (widHei(0), widHei(1)) )
              }
              case "ROOMSZ" => {
                // collect data about dimensions
                val widHei = csv.drop(1).map(_.toInt)
                if (widHei.length != 2) {
                  throw new CorruptedSimulationFileException("Illegal room dimensions in file: " + filepath)
                }
                roomsz = Some( (widHei(0), widHei(1)) )
              }
              case "DOORW" => {
                // collect data about door width
                val width = csv.drop(1).map(_.toInt)
                if (width.length != 1) {
                  throw new CorruptedSimulationFileException("Illegal door width")
                }
                doorw = Some(width.head)
              }
              case "INDS" => {
                // collect qty of individuals
                val qty = csv.drop(1).map(_.toInt)
                if (qty.length != 1) {
                  throw new CorruptedSimulationFileException("Illegal quantity of individuals")
                }
                inds = Some(qty.head)
              }
              case "MAXS" => {
                // collect max speed
                val speed = csv.drop(1).map(_.toInt)
                if (speed.length != 1) {
                  throw new CorruptedSimulationFileException("Illegal max speed")
                }
                maxs = Some(speed.head)
              }
              case "MAXF" => {
                // collect max force
                val force = csv.drop(1).map(_.toInt)
                if (force.length != 1) {
                  throw new CorruptedSimulationFileException("Illegal max force")
                }
                maxf = Some(force.head)
              }
              case "MASS" => {
                // collect mass
                val ms = csv.drop(1).map(_.toInt)
                if (ms.length != 1) {
                  throw new CorruptedSimulationFileException("Illegal mass value")
                }
                mass = Some(ms.head)
              }
              case x => {
                if (x.head != '#') // if not a comment throw exception
                  throw new CorruptedSimulationFileException("Unknown data header in file: " + filepath)
              }
            }
          }

          oneLine = bufr.readLine()
        }

        if (spacesz.isEmpty || roomsz.isEmpty || doorw.isEmpty || inds.isEmpty || maxs.isEmpty || maxf.isEmpty || mass.isEmpty) {
          throw new CorruptedSimulationFileException("data missing!")
        }
        val spaceW = spacesz.get._1
        val spaceH = spacesz.get._2
        val roomW = roomsz.get._1
        val roomH = roomsz.get._2
        val doorW = doorw.get
        val numOfInd = inds.get
        val maxSpeed = maxs.get
        val maxForce = maxf.get
        val indivMass = mass.get

        val values = Array(spaceW, spaceH, roomW, roomH, doorW, numOfInd, maxSpeed, maxForce, indivMass)
        if (values.exists( _ < 0 ) ) {
          throw new CorruptedSimulationFileException("Illegal value in file: " + filepath)
        }

        // *** FOR TESTING!
        //if (spaceH > 0) {
          //throw new CorruptedSimulationFileException("Testing!")
        //}
        // ***

        new Simulation(spaceW, spaceH, roomW, roomH, doorW, numOfInd, maxSpeed, maxForce, indivMass)

      } finally {
        fr.close()
        bufr.close()
      }
    }
    catch {
      case notFoundException: FileNotFoundException => {
        // throw forward and show a pop up window in GUI?
        val corrupt = new CorruptedSimulationFileException("couldn't find file: " + filepath)
        corrupt.initCause(notFoundException)
        throw corrupt
      }
      case io: IOException => {
        val corrupt = new CorruptedSimulationFileException("IO exception in file: " + filepath)
        corrupt.initCause(io)
        throw corrupt
      }
      case valueer: NumberFormatException => {
        val corrupt = new CorruptedSimulationFileException("Illegal value in file: " + filepath)
        corrupt.initCause(valueer)
        throw corrupt
      }
    }
  }

}