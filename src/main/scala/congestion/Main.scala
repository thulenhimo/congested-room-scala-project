package congestion

import scala.swing._
import java.awt.{Color, Graphics2D}
import java.awt.event.ActionListener
import scala.util.Random // this is here to test the animation with random steering forces

// TODO: NOTE! THIS MAIN CLASS HAS BEEN USED FOR TESTING FOR NOW! ULTIMATELY WILL MOVE THE IMPLEMENTATION OF THE SIMULATION TO THE SIMULATION CLASS!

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

    val testIndividual = new Individual(100, Vector2D(100, 100), Vector2D(5, -5), 10, 4, Vector2D(5, 5)) // Implement Vector2D object so that we can try to draw/animate it

    val testTarget = new Vector2D(500, 300) // test the seeking function of an individual with this target point

    // Background for the whole simulator
    val ground = new Panel {

      // Draw our own graphics by overridinf this method
      override def paintComponent(g: Graphics2D) = {

        // Background color
        g.setColor(new Color(250, 224, 132))
        // draw the background with the wanted color
        g.fillRect(0, 0, width, height)
        // Set color that the test target point is drawn with
        g.setColor(Color.RED)
        // Draw the test target point
        g.fillRect(testTarget.x.round.toInt, testTarget.y.round.toInt, 5, 5)

        // Quick testing of drawing the whole simulation room --> Some minor missalignment with placing the room in the middle of the space? but afterall works fine enough!
        new Simulation(width, height, width - 100, height - 100, 50, 1).draw(g)

        testIndividual.draw(g) // Draw a picture of an individual --> SUCCESS

      }

    }

    contents = ground

    // This event listener and swing timer allow periodic repetitive
    // activity in the event listening thread. The game is light enough
    // to be drawn in the thread without additional buffers or threads.

    val listener = new ActionListener(){
      def actionPerformed(e : java.awt.event.ActionEvent) = {
        testIndividual.steer(testIndividual.seek(testTarget))
        //testIndividual.steer(Vector2D(Random.nextInt()/10, Random.nextInt()/10)) // TEST: the animation with random steering forces
        //testIndividual.steer(Vector2D(-1, -1)) // TEST: animation when moving to a certain direction
        ground.repaint()
      }
    }

    // Timer sends ActionEvent to ActionListener every 50ms,
    // when the individual moves forward and the screen is redrawn.
    // This code therefore allows animation
    val timer = new javax.swing.Timer(20, listener)
    timer.start()


  }





}
