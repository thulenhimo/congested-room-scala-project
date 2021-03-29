package congestion

import scala.swing._
import java.awt.{Color, Graphics2D}
import java.awt.event.ActionListener
import scala.util.Random // this is here to test the animation with random steering forces

// GUI for the simulation
object Main extends SimpleSwingApplication {
 //run the app with GUI here

  // Dimensions for the main frame
  val width = 1000
  val height = 600

  def top = new MainFrame {

    title = "Congestion Simulator"

    resizable = false

    // Dimensions that the layout manager can follow if necessary
    minimumSize = new Dimension(width, height)
    preferredSize = new Dimension(width, height)
    maximumSize = new Dimension(width, height)

    // The (test-)simulation with default parameters (these should eventually be changeable
    val simulation = new Simulation(width, height, 900, 500, 50, 1)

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

    contents = ground

    // This event listener and swing timer allow periodic repetitive
    // activity in the event listening thread. The game is light enough
    // to be drawn in the thread without additional buffers or threads.

    val listener = new ActionListener(){
      def actionPerformed(e : java.awt.event.ActionEvent) = {
        simulation.run()
        ground.repaint()
      }
    }

    // Timer sends ActionEvent to ActionListener every t ms,
    // when the individual moves forward and the screen is redrawn.
    // This code therefore allows animation
    val timer = new javax.swing.Timer(20, listener) // t = 20
    timer.start()
  }





}
