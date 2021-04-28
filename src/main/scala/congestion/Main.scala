package congestion

import io.{CorruptedSimulationFileException, FileManager}

import scala.swing._
import java.awt.{Color, ComponentOrientation, Graphics2D}
import java.awt.event.ActionListener
import javax.swing.UIManager
import scala.collection.mutable.HashMap
import scala.swing.event.{ButtonClicked, ValueChanged}
import javax.swing.JSlider
import scala.collection.mutable
import scala.util.Random // this is here to test the animation with random steering forces

// GUI for the simulation
object Main extends SimpleSwingApplication {
 //run the app with GUI here

  UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName)

  // Dimensions for the main frame
  val width = 1250
  val height = 650

  val spaceWidth = 900
  val spaceHeight = 500

  val roomWidth = 800
  val roomHeight = 400

  // Defaults
  val numberOfIndividuals = 20
  val individualMinSpeed = 1
  val individualMaxSpeed = 50
  val individualDefaultMaxSpeed = 5
  val individualDefaultMaxForce = 35
  val individualDefaultMass = 40
  val minTimestepFreq = 5 // ms
  val maxTimestepFreq = 500 // ms
  private val defaultTimerSpeed = 20

  val defaultLoadFilePath = "./src/main/scala/io/defaultSave.txt"

  // With this we can load/save simulations
  val fileManager = new FileManager

  // flag that tells us if we want't the simulation to run (we can run/pause the simulation with this)
  var running = false

  def top = new MainFrame {


    title = "Congestion Simulator"

    resizable = false

    // Dimensions that the layout manager can follow if necessary
    minimumSize = new Dimension(width, height)
    preferredSize = new Dimension(width, height)
    maximumSize = new Dimension(width, height)

    try {

      // The (test-)simulation with default parameters (these should eventually be changeable
      //var simulation = new Simulation(spaceWidth, spaceHeight, roomWidth, roomHeight, 50, numberOfIndividuals, individualDefaultMaxSpeed, individualDefaultMaxForce, individualDefaultMass)

      var simulation = fileManager.loadSimulation(defaultLoadFilePath)

      // Background for the whole simulator
      val ground = new Panel {

        // Draw our own graphics by overridinf this method
        override def paintComponent(g: Graphics2D) = {
          // Background color
          g.setColor(new Color(250, 224, 132))
          // draw the background with the wanted color
          g.fillRect(0, 0, width, height)
          // draw the simulation, namely it's components
          simulation.draw(g)
        }

      }

      // Buttons to control the flow of the simulation:
      val startButton = new Button("START")
      val pauseButton = new Button("PAUSE")
      val stopButton = new Button("RELOAD")
      val buttonBox = new BoxPanel(Orientation.Vertical) {
        contents += startButton
        contents += pauseButton
        contents += stopButton
      }

      // Sliders to control the simulation:
      val simulationSpeed = new Slider {
        orientation = Orientation.Horizontal
        min = minTimestepFreq
        max = maxTimestepFreq
        majorTickSpacing = 5
        paintTicks = true

        minimumSize = new Dimension(1000, 100)

        val labelTable = new HashMap[Int, Label]()
        labelTable += maxTimestepFreq -> new Label("Simulation speed")

        labels = labelTable
        paintLabels = true

        value = defaultTimerSpeed

        peer.setInverted(true)

      }

      val individualSpeed = new Slider {
        orientation = Orientation.Horizontal
        min = individualMinSpeed
        max = if (simulation.maxSpeed > individualDefaultMaxSpeed) simulation.maxSpeed else individualMaxSpeed // If there's a big value in simulation loading file --> make it the max in slider!
        majorTickSpacing = 10
        paintTicks = true

        minimumSize = new Dimension(1000, 100)

        val labelTable = new HashMap[Int, Label]()
        labelTable += min -> new Label("individual max speed")

        labels = labelTable
        paintLabels = true

        value = simulation.maxSpeed

      }

      /*val doorPos = new Slider {
        orientation = Orientation.Horizontal
        min = simulation.roomBottomYCoord + simulation.doorW
        max = simulation.roomBottomYCoord - simulation.doorW
        majorTickSpacing = 1
        paintTicks = true

        minimumSize = new Dimension(1000, 100)

        val labelTable = new mutable.HashMap[Int, Label]()
        labelTable += min -> new Label("Position of the door")

        labels = labelTable
        paintLabels = true

        value = simulation.doorPos.y.round.toInt
      }*/

      val sliderBox = new BoxPanel(Orientation.Vertical) {
        contents += simulationSpeed
        contents += individualSpeed
        //contents += doorPos
      }

      val upperRow = new BoxPanel(Orientation.Horizontal)
      upperRow.contents += ground
      upperRow.contents += buttonBox

      val wholeLayout = new BoxPanel(Orientation.Vertical)
      wholeLayout.contents += upperRow
      wholeLayout.contents += sliderBox

      contents = wholeLayout

      // This event listener and swing timer allow periodic repetitive
      // activity in the event listening thread. The game is light enough
      // to be drawn in the thread without additional buffers or threads.

      val listener = new ActionListener(){
        def actionPerformed(e : java.awt.event.ActionEvent) = {
          if (running) {
            simulation.run()
            ground.repaint() // OR SHOULD THIS BE "wholeLayout.repaint()"???
          }
        }
      }

      // Timer sends ActionEvent to ActionListener every t ms,
      // when the individual moves forward and the screen is redrawn.
      // This code therefore allows animation
      val timer = new javax.swing.Timer(defaultTimerSpeed, listener) // t = 20
      timer.start()


      def resetSimulation() = {
        running = false
        simulation = fileManager.loadSimulation(defaultLoadFilePath)
        individualSpeed.value = simulation.maxSpeed
        ground.repaint()
      }

      this.listenTo(startButton)
      this.listenTo(pauseButton)
      this.listenTo(stopButton)
      this.listenTo(simulationSpeed)
      this.listenTo(individualSpeed)
      //this.listenTo(doorPos)

      this.reactions += {
        case button: ButtonClicked => {
          val buttonSrc = button.source
          if (buttonSrc == startButton) {
            running = true
          }
          else if (buttonSrc == pauseButton) {
            running = false
          }
          else if (buttonSrc == stopButton) {
            resetSimulation()
          }
        }

        case ValueChanged(src) => {
          val slider = src.asInstanceOf[Slider]

          if (slider == simulationSpeed) {
            timer.setDelay(slider.value)
          }
          if (slider == individualSpeed) {
            simulation.updateMaxSpeed(slider.value)
          }
          /*if (slider == doorPos) {
            simulation.updateTargetDoor( Vector2D(simulation.door.targetPos.x, slider.value) )
          }*/
        }

      }
    }
    catch {
      case e: CorruptedSimulationFileException => {
        Dialog.showMessage(this,"Failed to load simulation!\nException happened: " + e.getMessage + "\nMake sure that file " + defaultLoadFilePath + " is correct!")
      }
    }




  }





}
