import uk.ac.warwick.dcs.maze.logic.IRobot;

class JunctionRecorder {
    private int juncX;
    private int juncY;
    private int arrived;

    public JunctionRecorder(int x, int y, int heading) {
        juncX = x;
        juncY = y;
        arrived = heading;
    }

    public int getJuncX() {
        return juncX;
    }

    public int getJuncY() {
        return juncY;
    }

    public int getArrived() {
        return arrived;
    }
}

class RobotData {

    private static int maxJunctions = 10000;
    public static int junctionCounter = 0;
    public JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    public void incrementJunctionCounter() {
        junctionCounter++;
    }

    public void printJunction(IRobot robot, JunctionRecorder[] junctions) {
        switch (junctions[junctionCounter].getArrived()) {
            case IRobot.NORTH:
                System.out.println("Junction " + junctionCounter + " (x=" + junctions[junctionCounter].getJuncX() + ", y=" + junctions[junctionCounter].getJuncY() + ")" + " heading: NORTH");
                break;
            case IRobot.EAST:
                System.out.println("Junction " + junctionCounter + " (x=" + junctions[junctionCounter].getJuncX() + ", y=" + junctions[junctionCounter].getJuncY() + ")" + " heading: EAST");
                break;
            case IRobot.SOUTH:
                System.out.println("Junction " + junctionCounter + " (x=" + junctions[junctionCounter].getJuncX() + ", y=" + junctions[junctionCounter].getJuncY() + ")" + " heading: SOUTH");
                break;
            case IRobot.WEST:
                System.out.println("Junction " + junctionCounter + " (x=" + junctions[junctionCounter].getJuncX() + ", y=" + junctions[junctionCounter].getJuncY() + ")" + " heading: WEST");
                break;
        }
    }

}

public class Explorer {
    private int pollRun = 0; // Incremented after each pass
    private RobotData robotData; // Data store for junctions

    int directions[] = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};
    int exits[] = new int[4];

    public void reset() {

        robotData.resetJunctionCounter();
    }

    public int nonwallExits(IRobot robot) {

        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                count++;
            }
        }
        return count;
    }

    public int passageExits(IRobot robot) {

        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                count++;
            }
        }
        return count;
    }

    public int deadEnd(IRobot robot) {

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        System.out.println("The robot is trapped at a dead end.");
        return directions[((int) (Math.random() * (5)))-1]; 
    }

    public int corridor(IRobot robot) {

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        return IRobot.BEHIND;
    }

    public int junction(IRobot robot) {

        int numPassages = passageExits(robot);
        int junctionExits = -1;

        if (numPassages == 0) {
            for (int i = 0; i < 4; i++) {
                if (robot.look(directions[i]) != IRobot.WALL) {
                    junctionExits++;
                    exits[junctionExits] = directions[i];
                }
            }
            return exits[((int) (Math.random() * (junctionExits+1)))];
        }

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                junctionExits++;
                exits[junctionExits] = directions[i];
            }
        }
        return exits[((int) (Math.random() * (junctionExits+1)))]; 
    }

    public int beenbeforeExits(IRobot robot) {

        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.BEENBEFORE) {
                count++;
            }
        }
        return count;
    }

    public void controlRobot(IRobot robot) {

        if ((robot.getRuns() == 0) && (pollRun == 0)){
            robotData = new RobotData(); //reset the data store
        }

        int exits = nonwallExits(robot);
        int direction;

        switch(exits) {
            case 1: 
                direction = deadEnd(robot);
                System.out.println("At a Dead end");
                break;
            case 2:
                direction = corridor(robot);
                System.out.println("In a Corridor");
                break;
            case 3:
                direction = junction(robot);
                System.out.println("At a Junction");
                if (beenbeforeExits(robot) == 1) {
                    robotData.junctions[robotData.junctionCounter] = new JunctionRecorder(robot.getLocation().x, robot.getLocation().y, robot.getHeading());
                    robotData.printJunction(robot, robotData.junctions);
                    robotData.junctionCounter++;
                }
                break;
            case 4:
                direction = junction(robot);
                System.out.println("At Crossroads");
                if (beenbeforeExits(robot) == 1) {
                    robotData.junctions[robotData.junctionCounter] = new JunctionRecorder(robot.getLocation().x, robot.getLocation().y, robot.getHeading());
                    robotData.printJunction(robot, robotData.junctions);
                    robotData.junctionCounter++;
                }
                break;
            default:
                System.out.println("The robot is trapped.");
                direction = IRobot.AHEAD;
        }

        robot.face(direction);
        pollRun++; // Increment pollRun so that the data is not
                   // reset each time the robot moves

    }

}
