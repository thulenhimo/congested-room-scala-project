# Congestion Simulation

Congestion simulation  – Project document  (see pdf for pictures as well)
Date: 2 6.4.2021  
 
General description  
The idea in general was to Make a congestion simulation that simulates the movement of a group to reach 
a given point.  In this program the certain point that the group tried to reach to was an exit door of a room.  
The movement of groups is simulated simply by giving each individ ual a few conditions  on how they 
navigate.  The program created in this project  carries out a kind of “rush simulation” where all individuals in 
a big room want to leave the room through its only small door at the same time and as quickly as possible.  
The f ollowing principles guide the movement of individuals:  
• People in the room slow down on seeing others close in front of them moving slower than  
themselves (Braking).  
• The door attracts the people (Seeking).  
• The people avoid walls (Avoidance) (they don’ t want to end up facing a wall or especially into a  
wall, since that’s impossible.).  
• The people avoid collisions where possible by adjusting their speed vector (Separation).  
 By using these conditions,  it is possible to find and adjust the so -called sweet spot between some  
parameters. The sweet spot is a point where the individuals do not collide with each other and do not run  
into the wall (at least deeper than the surface!) but still get out of the ro om as quickly as possible.  
 The individuals’ movement is adjusted by parameters such as velocity, acceleration, position , and  mass. 
The environment and individuals’ positions are described with coordinates. The non -scalar quantities are 
implemented with 2- dimensional  vectors . Most of the logic behind individual’s steering is borrowed from 
Graig W. Reynolds’ paper “ Steering Behaviours For Autonomous Characters ” [1]  and from many other texts 
written by Reynolds that are mentioned in his sites [2] .  
 
I was pl anning that if eventually I would have  time left, I would make the simulation to present some 
concrete  situation such as people rushing to the store at the morning of the black Friday or people rushing 
out of a  burning building or something like that. But as time passed by so quickly, I had to keep the graphics 
simple. That is, the program’s visual is presenting simple shapes  – in this case  triangles , rushing out of a 
room which is presented by a rectangle.  I was aiming to make my program to match the “Diff icult” – level 
requirements. And I think that my program mostly has all the required features apart some small features 
mentioned in the project topic introduction (such as “ Features such as the ability to change the size of the 
area to be simulated and the size of the doorway ”). So I would say that my program at least fulfills the 
“Intermediate” – level requirements, if not “Difficult”.  
 
User interface  
 the program has a simple GUI. The individuals rushing in simulation are presented as sm all blue triangles. 
These triangles are moving out of a room that is presented by a rectangular shape. The whole graphics are 
in 2D (triangles rushing on a floor plan). Here is a picture of the GUI:  
 
 I was planning on to make the simulation runnable with one packaged jar -file but I wasn’t able to do that 
(I’m new with sbt), so I recommend to open the whole project in IntelliJ and run the Main.scala.  
 You start the congestion simulation by starting the program  and clicking the button “start” at the right side 
of the program window (window should pop up when starting the program). You can pause the simulation 
at any time by clicking the button “pause”. The simulation can be reloaded by clicking the button “reloa d”. 
Note that the starting positions of individuals are randomly chosen every time the simulation is reloaded. 
This means that the starting positions are going to change when clicking “reload”.  User can change the 
speed of the simulation (the timestep frequency increases) by changing the value of the upper slider. Below 
the simulation speed slider there is another slider that allows the user  to change th e maximum speed that 
individual can have. The sliders change the values in the simulation right away. Note that when the 
simulation is reloaded, the maximum speed resets back to the value that the defaultsave.txt file has (more 
on file managing below!).  
 

Program structure  
 
Above you can see the c lass structure of the program (some parameters and methods left out for 
convenience). The whole logic of the simulation gets together in one class called Simulation. Simulation 
contains the information about the environment and about all the individuals wi thin it. The simulation class 
also work s as important interface between the game logic and the GUI.   
 Comparing this to the class structure introduced in planning phase (technical plan), you can see that some 
parts are left out in this final realized class  structure (such as “SteeringBehaviours” and “Orientation”). 
There is also couple new classes, FileManager and TargetPoint.   
The information, such as the locations of the walls of the room and the exit door are in the Area -class. The 
walls are long straight lines, or at least in the class WallElement they are depicted as one -dimensional lines, 
but they are drawn to two -dimension al rectangles in the GUI. All the information of a single individual in 
the simulation is in Individual class. The individual has a lot of information related to its kinetics. Many of 
these parameters are adjustable in the UI or by changing the values in t he defaultSave.txt. Many of 
individual’s parameters are implemented with Vectors. Vector -class represents a basic two -dimensional 
vector it also has a companion object that has useful functions related to vectors. Many of the things that 
could be implement ed with their own classes are here implemented with vectors. Parameters such as 
position or velocity are vectors in this simulation.   
 At start, I was still a bit uncertain about the Area -class, and I also considered a model where the whole 
area is impleme nted as grid that has its own coordinates (or tiles). Eventually, I had to make the decision 
which was t o use the one seen  in the current model . This one felt  better for me when considering the 

implementation of the graphics in the GUI.  I also thought abou t making its own class for coordinates but 
that didn’t come handy after all .  
 
Algorithms  
 The program’s most important algorithms are found in the logic of an individual’s steering behavior. Three 
most important actions in the individual’s steering are br aking when approaching another individual, 
seeking towards the target point, avoiding walls and avoiding collisions with other individuals through 
separation. These different kinds of steering behaviors are explained below. To make things easier to 
calcula te, all the individuals are considered as point masses. This means that the shape of the individual 
(which here is triangle) doesn’t affect its the kinematics. Only thing that it can affect is the behavior when 
avoiding collisions between obstacles or anot her individual (For better explanation see Reynolds text that is 
linked in references - part). 
Seek  
When the individual is seeking its way towards the target (door) the goal is to calculate a velocity vector 
that the individual tries to achieve and a vector that tells the individual its actual steering. The desired 
velocity vector is obtained by calculating a unit vector that points straight towards the target (from 
individuals’ point of view) then the unit vector is scaled with the individual’s max speed. The actual steering 
vector (that steers the individual) is the difference between this desired velocity and the character’s current 
velocity.  
 
Braking  
The individual break s when  seeing others close in front of them moving slower than themselves  (this way 
they avoid colliding). This is achieved by constantly checking if there is someone on its predicted future 
position. The future position is predicted for some constant units of length  ahead. If it sees someone on its 
path close enough it starts slowing down. When there’s no one ahead of it, it starts speeding up back to its 
maximum speed  (of course not by full speed if there’s something else to watch out for, like walls) . 
Individ ual consider one to be in front of it if the angle between the  line connecting  individuals and 
individual’s velocity is less than 75 degrees.  
  
Figure 1: IIndividual seeking towards the target  
Avoiding walls  
The individual avoids walls by predicting its future position. If the future position is inside the allowed 
region, there is no need for corrective steering. Otherwise, we steer towards the allowed region. This is 
accomplished by projecting the future posi tion to the surface of the wall and then extending this offset to 
obtain a target point. After that, we can use seek feature to seek towards this correcting target point. In 
this algorithm the future position  is count as far as it takes one individual to f ully stop with the current 
speed.  
Avoiding collisions with other individuals (separation)  
 The separation steering force is obtained exactly like  Graig Reynolds explains  in his paper: “Separation 
steering behavior gives a character the ability to maintain a certain separation distance from others nearby. 
This can be used to prevent characters from crowding together. To compute steering for separation, first a 
search is made to find other characters within t he specified neighborhood. This might be an exhaustive 
search of all characters in the simulated world, or might use some sort of spatial partitioning or caching 
scheme to limit the search to local characters. For each nearby character, a repulsive force i s computed by 
subtracting the positions of our character and the nearby character, normalizing, and then applying a 1/r 
weighting. (That is, the position offset vector is scaled by 1/r 2.) Note that 1/r is just a setting that has 
worked well, not a fundame ntal value. These repulsive forces for each nearby character are summed 
together to produce the overall steering force ”. 
 
 
 
 
 
 
 
  
Figure 2 [1] 
Figure 3 [1] 
Data structures  
 For keeping information of individuals, I  decided that  it is necessary to have dynamic structures such as 
mutable Buffer. I d id say in my planning phase that, I would like  to get better at functional programming,  so 
I tried to keep the functional aspect in mind while making the program but at some points more  imperative 
solutions felt better . I used  Scala’s readily available data structu res through the  whole project . 
 
Files and Internet access  
 The program r eads the initial state  of a simulation  from a file . The project has default file  
(“defaultSave.txt”) which the program uses in default when loading a simulation. User can of course change 
the values of this file, but one has to be careful with the correct format and also use reasonable values 
when inserting them. For example , the size  of the room or space, or quantity of individuals shoul d 
reasonable. There’s couple of known bugs w hen inserting  some  arbitrary values  to this file  (More of that in 
“known bugs” section) . 
 The file containing the i nitial state information uses its own for mat, which is mainly CSV  (comma separated 
values). Here’s a picture of the defaultSave.txt  file with explanations:  
 
 
 
Testing  
  Most of the  testing mainly happened with the GUI, REPL, and with the debugger (IntelliJ ’s). The testing 
process was a bit different comparing to the plan introduced in technical plan.  In that plan many parts of 
the testing were about to happen by unit tests. Eventual ly, when I started making the program,  I realized 
how much easier and clearer it would be to test most of the functionality in by watching it happen by my 
bare eyes in the GUI. So, after all, using the  GUI was the best option. Of course, I first ha d to mak e sure that 
my GUI works fine but still , this one was also ensured by wat ching the frame drawn at my screen.  I did 
make some unit tests t hough. As thought in the technical plan, I tested my file managing features with 
couple of simple unit tests (should, asserts, matchers). I also made a couple unit tests for Vector 2D class, 
mainly to test the summing of multiple vectors with “varargs” -func tionality . Because the unit tests were 

such a new thing for me, I started the whole process by first  reading the tutorial that was given in A+ [3].  As 
the tutorial suggested, I first made a base class for all the tests to be implanted. After that I implant ed the 
tests for Vector2D, and later on when I had my FileManager.scala implemented, I made some tests for that 
too. The file managing was tested with few unit tests that tested three different scenarios: one with 
correctly formatted file, one with faulty data, and one empty file. These unit tests were successfully 
executed.  In conclusion, the technical plan wasn’t that much of realistic considering the amount of unit 
tests actually implemented.  
 
Known bugs and missing features  
 The Congestion Simulator program has at least a few bugs that are worth to mention. The first one is the 
fact that the file that contains the initial state of the program has fairly no  limits with the values within it. 
For example,  one could change the si ze of the space so big that it would not  fit in the main frame. Or one 
could  change the quantity of individuals so big that the simulation can’t fit them all in the room  which leads 
to infinite loop (the simulation tries to place individuals so that they w ouldn’t overlap) . Another  small bug 
can be seen when individual sometimes almost overlap with each other at the doorway. At the same time,  
they’re trying to avoid the walls of the doorstep. This occasion leads to situation where an individual 
randomly  teleports  a bit which can be seen in the GUI.  Also,  in some cases individuals can be seen 
overlapping even though that should be restricted  (this is probably mainly because of the triangular shape 
of individual).  
 The program misses couple o f features that it maybe  should have  had.  These missing features are the 
ability to change some parameters on the fly . I think it would have been good for this program to have 
features that allow to change not just the max speed and simulation speed , but a lso to change the size of 
the area to be simulated and the size of the doorway, or some other  parameters of the motion conditions 
on the fly . Fortunately, user can change these values by accessing the default file that has the initial state of 
the simulati on stored (one just must be careful with these values!).  There’s also a possibility to individuals 
to penetrate through the walls if user inserts too great of a value as max speed in the default file.  
 
3 best sides and 3 weaknesses  
 The three best sides  in this program  that I’d like to point are  mainly working steering logic,  file managing, 
and clear  and easy to use GUI. As seen in the GUI the individuals’ steering works as was required in the 
project instructions. The file managing works efficientl y and also has its own exception class, 
CorruptedSimulationFileException .scala.  The GUI also has a feature that shows a pop up window with a 
message  if something goes wrong with loading the file. Lastly, I’d like to point out that the GUI  presents the 
simu lation pretty clearly and is also easy to use.  
 The three weaknesses  in this program  that I’d like to point out  are the class structure,  drawing the GUI, 
and the possibility to use some arbitrary values in the simulation. For example, the WallElement.scala  is an 
abstract class which is implemented in four different sub classes that each represent one wall of the 
simulation’s room. At the time, this decision seemed clever since it made the wall avoidance feature and 
doorway usage a lot easier than with using just on Wall -class for all.  For example, with its own subclass for 
the wall with the door I could make  some “special” methods j ust for this wall.  Eventually, I realized how 
clumsy the whole implementation got with this logic,  but I felt like it was too late to make changes to this.  
Also, program has its own class TargetPoint.scala for representing target points in the space. Later , this one 
also turned out to be a bit useless to have as its own class since the targets  could have been  presented with 
just coordinates in space (with Vector2D.scala). This class also has  couple a bit useless pararmeters, “width: 
Int” and “ vertical: Bool ean”. These were implemented to make it possible to place the door/targetPoint 
anywhere in the room, but as it turned out I did not  have time to go that far.  The third weakness I would  
like to point out is the fact that many of the values/parameters in the  simulation are not restricted by any 
boundaries. For example, one could go to the default save file and the change the number of individuals so 
large that it would crash the program. Or one could change the dimensions of the space/room so that it is 
not d rawn correctly in the GUI.  Fortunately,  there is some comments in the default file warning about these 
value changes!  
 
 
 
Deviations from the plan, realized process and schedule  
 There were some deviations from the plan. For example,  in contrast to the plan, I started to implement the 
GUI almost right away because that felt a safe way to start the debugging/testing process of other features. 
Also as mentioned before, I left out so me classes and brought up couple of new ones. Also, there was not  
that much of a testing with unit tests as I thought at first.  I also did not get as far with the project as I 
thought I would.  Otherwise, I’d like to say that  everything went  as planne d in the schedule . Through the 
process I learned that making a flawless program with enough testing takes a lot more working hours then 
what I had with this project!  
 
Final evaluation  
 In conclusion, I think that the project went well enough for me to be pleased with the work I had done. I’ve 
never done a project this big before so this one was a huge step for me! I’m happy that the GUI turned out 
to be good enough for presenting this kind of simulation, since there hasn’t been much of a teaching about 
graph ical interfaces so far in my studies. The one thing that felt bad was the clumsy implementation of the 
class structures, but after all I’m happy that they work as intended! I don’t think the current structure i s 
suitable enough for big changes or extension s, so I would probably think that structure through again if I 
was to start this whole project all over again from the beginning. I would probably think twice before 
splitting any parts of the program into its own subclasses and tried to keep the  DRY (do not repeat yourself) 
– aspect more in mind that time.  
 
 
References  
[1] http://www.red3d.com/cwr/steer/gdc99/  
[2] http://www.red3d.com/cwr/  
[3] https://www.scalatest.org/user_guide/writing_your_first_test  
 
 
Other references:
Using ScalaTest with sbt | Scala Book | Scala Documentation 
https://www.scala-lang.org/api/2.12.0/scala-swing/scala/swing/index.html 
https://docs.scala-lang.org/getting-started/intellij-track/building-a-scala-project-with-intellij-and-sbt.html 
https://www.youtube.com/watch?v=Fe3yB1pHq8w 
https://danielwestheide.com/books/the-neophytes-guide-to-scala/ 
https://gameprogrammingpatterns.com/
http://www.red3d.com/cwr/steer/ 
https://alvinalexander.com/scala/sbt-how-to-compile-run-package-scala-project/ 
https://www.scala-sbt.org/1.x/docs/Running.html
https://index.scala-lang.org/ 
https://stackoverflow.com/questions/19506927/how-to-get-scaled-instance-of-a-bufferedimage 
https://gist.github.com/sye8/edba2dfda1645b37bfcf5b9bd9ce3a75 
https://www.codota.com/code/java/methods/java.awt.Graphics2D/drawImage 
https://gamedevelopment.tutsplus.com/categories/programming
https://docs.scala-lang.org/overviews/scala-book/sbt-scalatest-tdd.html
 
 
 
