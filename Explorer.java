/*

CS118/Coursework1/Broken.java

Ved Gandhe u5771782

Preamble:

*/


import uk.ac.warwick.dcs.maze.logic.IRobot;

public class Explorer {

     public void reset() {
          ControlTest.printResults();
     }

     private byte isTargetEast(IRobot robot) {
          byte result;
          int RobotX = robot.getLocation().x;
          int TargetX = robot.getTargetLocation().x;

          if (RobotX == TargetX)
               result = 0;
          else if (RobotX < TargetX)
               result = 1;
          else
               result = -1;
          return result;
     }

     private byte isTargetNorth(IRobot robot) {
          byte result;
          int RobotY = robot.getLocation().y;
          int TargetY = robot.getTargetLocation().y;

          if (RobotY == TargetY)
               result = 0;
          else if (RobotY > TargetY)
               result = 1;
          else
               result = -1;
          return result;
     }
     
     private int headingController(IRobot robot) {
          int heading;
          int direction = IRobot.AHEAD; // Defaults direction as AHEAD
          int options[] = new int[4];
          int i = 0;

          switch (isTargetEast(robot)) {
			case 1:
                    robot.setHeading(IRobot.EAST);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
     				options[i++] = IRobot.EAST;
                    break;
               case -1:
                    robot.setHeading(IRobot.WEST);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                         options[i++] = IRobot.WEST;
                    break;
               case 0:
                    robot.setHeading(IRobot.EAST);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
     				options[i++] = IRobot.EAST;
                    robot.setHeading(IRobot.WEST);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                         options[i++] = IRobot.WEST;
                    break;
          }

          switch (isTargetNorth(robot)) {
               case 1:
                    robot.setHeading(IRobot.NORTH);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                    options[i++] = IRobot.NORTH;
                    break;
               case -1:
                    robot.setHeading(IRobot.SOUTH);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                         options[i++] = IRobot.SOUTH;
                    break;
               case 0:
                    robot.setHeading(IRobot.NORTH);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                         options[i++] = IRobot.NORTH;
                    robot.setHeading(IRobot.SOUTH);
                    if (robot.look(IRobot.AHEAD) != IRobot.WALL)
                         options[i++] = IRobot.SOUTH;
                    break;
          }
          
          switch (i) {
               case 0:
                    do {
                         int randno = (int) Math.round(Math.random()*3);
                         if (randno == 0)
                              direction = IRobot.LEFT;
                         else if (randno == 1)
                              direction = IRobot.RIGHT;
                         else if (randno == 2)
                              direction = IRobot.BEHIND;
                         else
                              direction = IRobot.AHEAD;
                    } while (robot.look(direction)==IRobot.WALL);
                    robot.face(direction);
                    return robot.getHeading();
               case 1:
                    return options[0];
               default:
                    int randno = (int) Math.round(Math.random() * (i - 1));
                    return options[randno];
          }
     }
     public void controlRobot(IRobot robot) {

          int heading = headingController(robot);
          ControlTest.test(heading, robot);
          robot.setHeading(heading);

          

		int walls = 0; // Find how many walls are around the robot
		if (robot.look(IRobot.LEFT) == IRobot.WALL)
			walls++;
		if (robot.look(IRobot.RIGHT) == IRobot.WALL)
			walls++;
		if (robot.look(IRobot.BEHIND) == IRobot.WALL)
			walls++;
		if (robot.look(IRobot.AHEAD) == IRobot.WALL)
			walls++;

		
		System.out.print("Walls:"walls);
		System.out.println(walls);
          
     }
}
