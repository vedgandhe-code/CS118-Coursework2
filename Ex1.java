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

    private static int maxJunctions = 100000;
    private static int junctionCounter = 0;
    private JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    public int getJunctionCounter() {
        return junctionCounter;
    }

    public JunctionRecorder[] getJunctions() {
        return junctions;
    }

    public void incrementJunctionCounter() {
        junctionCounter++;
    }

    private String headingName(int heading) {
        switch (heading) {
            case IRobot.NORTH:
                return "NORTH";
            case IRobot.EAST:
                return "EAST";
            case IRobot.SOUTH:
                return "SOUTH";
            default:
                return "WEST";
        }
    }

    public void printJunction(int i) {
        JunctionRecorder j = junctions[i];
        System.out.println("Junction " + i + " created (x=" + j.getJuncX() + ", y=" + j.getJuncY() + ")" + " heading: " + headingName(j.getArrived()));
    }

    public int searchJunction(int Xcoord, int Ycoord) {
        for (int i = 0; i < junctionCounter; i++) {
            JunctionRecorder JuncI = junctions[i];
            if (JuncI.getJuncX() == Xcoord && JuncI.getJuncY() == Ycoord) {
                return JuncI.getArrived();
            }
        }
        System.out.println("Junction not found for coordinates (x=" + Xcoord + ", y=" + Ycoord + ")");
        return -1;
    }

}

public class Ex1 {
    private int pollRun = 0; // Incremented after each pass
    private RobotData robotData; // Data store for junctions
    int[] directions = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};
    private int explorerMode = 1;

    public void reset() {
        robotData.resetJunctionCounter();
        explorerMode = 1;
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

    public int beenbeforeExits(IRobot robot) {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.BEENBEFORE) {
                count++;
            }
        }
        return count;
    }
    
    public int pickRandomDirection(IRobot robot) {
        int[] valid = new int[4];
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
        System.out.println("The robot is trapped at a dead end.");
        return pickRandomDirection(robot);
    }

    public int junction(IRobot robot) {
        int junctionExits = -1;
        int[] passages = new int[4];

        if (passageExits(robot) == 0) {
            return pickRandomDirection(robot);
        }
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                junctionExits++;
                passages[junctionExits] = directions[i];
            }
        }
        return passages[((int) (Math.random() * (junctionExits+1)))]; 
    }

    public int exploreControl(IRobot robot) {
        switch(nonwallExits(robot)) {
            case 1:
                explorerMode = 0;
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                if (beenbeforeExits(robot) == 1) {
                    robotData.getJunctions()[robotData.getJunctionCounter()] = new JunctionRecorder(robot.getLocation().x, robot.getLocation().y, robot.getHeading());
                    robotData.printJunction(robotData.getJunctionCounter());
                    robotData.incrementJunctionCounter();
                }
                return junction(robot);

            default:
                System.out.println("The robot is trapped.");
                return pickRandomDirection(robot);
        }
    }

    public int backtrackControl(IRobot robot) {
        switch(nonwallExits(robot)) {
            case 1:
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                if (passageExits(robot) != 0) {
                    explorerMode = 1;
                    return junction(robot);
                }
                int arrivalheading = robotData.searchJunction(robot.getLocation().x, robot.getLocation().y);
                robot.setHeading(arrivalheading);
                robot.face(IRobot.RIGHT);
                robot.face(IRobot.RIGHT);
                return IRobot.AHEAD;
            default:
                System.out.println("The robot is trapped.");
                return pickRandomDirection(robot);
        }
    }

    public void controlRobot(IRobot robot) {
        int direction;

        if ((robot.getRuns() == 0) && (pollRun == 0)){
            robotData = new RobotData(); //reset the data store
            explorerMode = 1; // 1 = explore, 0 = backtrack
        }
        if (explorerMode == 1) {
            direction = exploreControl(robot);
        }
        else {
            direction = backtrackControl(robot);
        }
        robot.face(direction);
        pollRun++;
    }

}
