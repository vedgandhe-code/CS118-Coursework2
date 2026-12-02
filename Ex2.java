import uk.ac.warwick.dcs.maze.logic.IRobot;

class JunctionRecorder {
    private int arrived;

    public JunctionRecorder(int heading) {
        arrived = heading;
    }

    public int getArrived() {
        return arrived;
    }
}

class RobotData {

    private static int maxJunctions = 100000;
    public static int junctionCounter = 0;
    public JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    public void incrementJunctionCounter() {
        junctionCounter++;
    }

    public void decrementJunctionCounter() {
        junctionCounter--;
    }
    
    public void printJunction(IRobot robot, JunctionRecorder[] junctions) {
        switch (junctions[junctionCounter].getArrived()) {
            case IRobot.NORTH:
                System.out.println("Junction " + junctionCounter + " created. Heading: NORTH");
                break;
            case IRobot.EAST:
                System.out.println("Junction " + junctionCounter + " created. Heading: EAST");
                break;
            case IRobot.SOUTH:
                System.out.println("Junction " + junctionCounter + " created. Heading: SOUTH");
                break;
            case IRobot.WEST:
                System.out.println("Junction " + junctionCounter + " created. Heading: WEST");
                break;
        }
    }

    public int getJunctionIArrived(int I) {
        return junctions[I].getArrived();
    }   

}

public class Ex2 {
    private int pollRun = 0; // Incremented after each pass
    private RobotData robotData; // Data store for junctions

    int directions[] = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};
    int exits[] = new int[4];
    private int explorerMode = 1;


    public void reset() {

        robotData.resetJunctionCounter();
        int explorerMode = 1;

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

    public int pickRandomDirection(IRobot robot) {
        int [] valid = new int[4];
        int counter = 0;

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                valid[counter++] = directions[i];
            }
        }
        return valid[((int) (Math.random() * counter+1)) - 1];
    }

    public int deadEnd(IRobot robot) {

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        System.out.println("The robot is trapped at a dead end.");
        return pickRandomDirection(robot);
    }

    public int corridor(IRobot robot) {

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        return pickRandomDirection(robot);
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

    public int exploreControl(IRobot robot) {
        
        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int robotHeading = robot.getHeading();

        int exits = nonwallExits(robot);

        
        switch(exits) {
            case 1:
                explorerMode = 0;
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                if (beenbeforeExits(robot) == 1) {
                    robotData.junctions[robotData.junctionCounter] = new JunctionRecorder(robotHeading);
                    robotData.printJunction(robot, robotData.junctions);
                    robotData.incrementJunctionCounter();
                }

                return junction(robot);

            default:
                System.out.println("The robot is trapped.");
        }
        return deadEnd(robot);


    }

    public int backtrackControl(IRobot robot) {
        
        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int robotHeading = robot.getHeading();

        switch(nonwallExits(robot)) {
            case 1:
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                int passages = passageExits(robot);
                if (passages != 0) {
                    explorerMode = 1;
                    return junction(robot);
                }
                else {
                    robotData.decrementJunctionCounter();
                    int arrivalheading = robotData.getJunctionIArrived(RobotData.junctionCounter);
                    robot.setHeading(arrivalheading);
                    robot.face(IRobot.RIGHT);
                    robot.face(IRobot.RIGHT);
                    return IRobot.AHEAD;

                }
                

        }
        


        return deadEnd(robot);
    }

    public void controlRobot(IRobot robot) {

        if ((robot.getRuns() == 0) && (pollRun == 0)){
            robotData = new RobotData(); //reset the data store
            explorerMode = 1; // 1 = explore, 0 = backtrack
        }

        int direction;
        if (explorerMode == 1) {
            direction = exploreControl(robot);
        }
        else {
            direction = backtrackControl(robot);
        }


        robot.face(direction);
        pollRun++; // Increment pollRun so that the data is not
                   // reset each time the robot moves

    }

}
