package congestion

import scala.swing._
import java.awt.{Color, ComponentOrientation, Graphics2D}
import java.awt.event.ActionListener
import javax.swing.UIManager
import scala.collection.mutable.HashMap
import scala.swing.event.{ButtonClicked, ValueChanged}
import javax.swing.JSlider
import scala.util.Random // this is here to test the animation with random steering forces

// GUI for the simulation
object Main extends SimpleSwingApplication {
 //run the app with GUI here

  // Dimensions for the main frame
  val width = 1250
  val height = 650

  val spaceWidth = 900
  val spaceHeight = 500

  val roomWidth = 800
  val roomHeight = 400

  // Defaults
  val numberOfIndividuals = 10
  val individualMinSpeed = 1
  val individualMaxSpeed = 50
  val individualDefaultMaxSpeed = 5
  val individualDefaultMaxForce = 20
  val individualDefaultMass = 40
  val minTimestepFreq = 5 // ms
  val maxTimestepFreq = 500 // ms
  private val defaultTimerSpeed = 20

  UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName)

  // flag that tells us if we want't the simulation to run (we can run/pause the simulation with this)
  var running = false

  def top = new MainFrame {


    title = "Congestion Simulator"

    resizable = false

    // Dimensions that the layout manager can follow if necessary
    minimumSize = new Dimension(width, height)
    preferredSize = new Dimension(width, height)
    maximumSize = new Dimension(width, height)

    // The (test-)simulation with default parameters (these should eventually be changeable
    var simulation = new Simulation(spaceWidth, spaceHeight, roomWidth, roomHeight, 50, numberOfIndividuals, individualDefaultMaxSpeed, individualDefaultMaxForce, individualDefaultMass)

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
    val stopButton = new Button("STOP")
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
      max = individualMaxSpeed
      majorTickSpacing = 10
      paintTicks = true

      minimumSize = new Dimension(1000, 100)

      val labelTable = new HashMap[Int, Label]()
      labelTable += min -> new Label("individual max speed")

      labels = labelTable
      paintLabels = true

      value = individualDefaultMaxSpeed

    }

    val sliderBox = new BoxPanel(Orientation.Vertical) {
      contents += simulationSpeed
      contents += individualSpeed
    }

    val upperRow = new BoxPanel(Orientation.Horizontal)
    upperRow.contents += ground
    upperRow.contents += buttonBox

    val wholeLayout = new BoxPanel(Orientation.Vertical)
    wholeLayout.contents += upperRow
    wholeLayout.contents += sliderBox

    contents = wholeLayout

    this.listenTo(startButton)
    this.listenTo(pauseButton)
    this.listenTo(stopButton)
    this.listenTo(simulationSpeed)
    this.listenTo(individualSpeed)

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
      }

    }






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
      simulation = new Simulation(spaceWidth, spaceHeight, roomWidth, roomHeight, 50, numberOfIndividuals, individualSpeed.value, individualDefaultMaxForce, individualDefaultMass)
      ground.repaint()
  }

  }





}
