import uk.ac.warwick.dcs.maze.logic.IRobot;

class JunctionRecorder {
    private int juncX;
    private int juncY;
    private int arrived;
    private int[] markers;
    private int finalExit;

    public JunctionRecorder(int x, int y, int heading, int[] exitData) {
        juncX = x;
        juncY = y;
        arrived = heading;
        markers = exitData;
        finalExit = heading;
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
    
    public int getFinalExit() {
        return finalExit;
    }

    public int[] getMarkers() {
        return markers;
    }

    public int getMarker(int cardinalDirectionIndex) {
        return markers[cardinalDirectionIndex];
    }

    public void setMarker(int cardinalDirectionIndex, int value) {
        markers[cardinalDirectionIndex] = value;
    }

    public void setFinalExit(int heading) {
        finalExit = heading;
    }

}

class RobotData {
    private static int maxJunctions = 100000;
    private int junctionCounter = 0;
    public JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    public int getJunctionCounter() {
        return junctionCounter;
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
        System.out.println("Junction " + i + " created (x=" + j.getJuncX() + ", y=" + j.getJuncY() + ")" + " heading: " + headingName(j.getArrived()) + " markers: [" + j.getMarker(0) + ", " + j.getMarker(1) + ", " + j.getMarker(2) + ", " + j.getMarker(3) + "]");
    }

    public int getJunctionIndex(int Xcoord, int Ycoord) {
        for (int i = 0; i < junctionCounter; i++) {
            if (junctions[i].getJuncX() == Xcoord && junctions[i].getJuncY() == Ycoord) {
                return i;
            }
        }
        return -1;
    }

    public int addJunction(int x, int y, int heading) {
        junctions[junctionCounter] = new JunctionRecorder(x, y, heading, new int[]{0, 0, 0, 0});
        return junctionCounter++;
    }

}

public class GrandFinale {
    private int pollRun = 0;
    private RobotData robotData;
    private IRobot lastRobot;
    private boolean routeValid = false;
    int[] cardinalDirections = {IRobot.NORTH, IRobot.EAST, IRobot.SOUTH, IRobot.WEST};
    int[] directions = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};

    public void reset() {
        pollRun = 0;
        routeValid = (lastRobot != null) && (robotData != null) && lastRobot.getLocation().equals(lastRobot.getTargetLocation());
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

    private int oppositeHeading(int heading) {
        switch (heading) {
            case IRobot.NORTH:
                return IRobot.SOUTH;
            case IRobot.SOUTH:
                return IRobot.NORTH;
            case IRobot.EAST:
                return IRobot.WEST;
            case IRobot.WEST:
                return IRobot.EAST;
            default:
                throw new IllegalArgumentException("Invalid heading: " + heading);
        }
    }

    public int getArrivalIndex(int heading) {
        for (int i = 0; i < 4; i++) {
            if (heading == cardinalDirections[i]) {
                return i;
            }
        }
        throw new IllegalArgumentException("Invalid heading: " + heading);
    }

    public void incrementMark(JunctionRecorder junction, int heading, int value) {
        int index = getArrivalIndex(heading);
        junction.setMarker(index, junction.getMarker(index) + value);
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
        System.out.println("The robot is trapped at a dead end.");
        return pickRandomDirection(robot);
    }

    public int findMinMarkRoute(IRobot robot, JunctionRecorder junction) {
        int originalHeading = robot.getHeading();
        int[] candidates = new int[4];
        int count = 0;
        int minMark = 5;

        for (int i = 0; i < 4; i++) {
            robot.setHeading(cardinalDirections[i]);
            if (robot.look(IRobot.AHEAD) == IRobot.WALL) {
                continue;
            }
            int mark = junction.getMarker(i);
            if (mark < minMark) {
                minMark = mark;
                count = 0;
            }
            if (mark == minMark) {
                candidates[count++] = cardinalDirections[i];
            }
        }

        robot.setHeading(originalHeading);
        return candidates[(int) (Math.random() * count)];
    }

    public int junctionControl(IRobot robot) {
        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int entryHeading = oppositeHeading(robot.getHeading());
        int junctionindex = robotData.getJunctionIndex(robotX, robotY);
        boolean visitedBefore = (junctionindex != -1);

        if (visitedBefore == false) {
            junctionindex = robotData.addJunction(robotX, robotY, robot.getHeading());
        }

        JunctionRecorder junction = robotData.junctions[junctionindex];
        int exit;

        if (pollRun == 0) {
            exit = findMinMarkRoute(robot, junction);
        } else {
            int entryMark = junction.getMarker(getArrivalIndex(entryHeading));
            incrementMark(junction, entryHeading, 1);

            if (visitedBefore && entryMark == 0) {
                exit = entryHeading;
            } else {
                exit = findMinMarkRoute(robot, junction);
            }
        }

        incrementMark(junction, exit, 1);
        junction.setFinalExit(exit);

        if (visitedBefore == false) {
            robotData.printJunction(junctionindex);
        }
        return exit;
    }

    public int followRoute(IRobot robot) {
        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int junctionindex = robotData.getJunctionIndex(robotX, robotY);

        if (junctionindex == -1) {
            return pickRandomDirection(robot);
        }

        int originalHeading = robot.getHeading();
        robot.setHeading(robotData.junctions[junctionindex].getFinalExit());

        if (robot.look(IRobot.AHEAD) == IRobot.WALL) {
            robot.setHeading(originalHeading);
            return pickRandomDirection(robot);
        }
        return IRobot.AHEAD;
    }

    public void controlRobot(IRobot robot) {
        lastRobot = robot;

        if ((robot.getRuns() == 0) && (pollRun == 0)) {
            robotData = new RobotData();
            routeValid = false;
        }
        if ((routeValid == false) && (robot.getRuns() > 0) && (pollRun == 0)) {
            robotData = new RobotData();
        }

        switch (nonwallExits(robot)) {
            case 1:
                robot.face(deadEnd(robot));
                break;
            case 2:
                robot.face(corridor(robot));
                break;
            case 3:
            case 4:
                if (routeValid) {
                    robot.face(followRoute(robot));
                } else {
                    robot.setHeading(junctionControl(robot));
                }
                break;
            default:
                System.out.println("The robot is trapped.");
                robot.face(pickRandomDirection(robot));
        }

        pollRun++;
    }

}
