import uk.ac.warwick.dcs.maze.logic.IRobot;

import java.util.ArrayDeque;   // NEW
import java.util.Deque;       // NEW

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

public class Ex3 {
    private int pollRun = 0;
    private RobotData robotData;

    int directions[] = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};
    int exits[] = new int[4];
    private int explorerMode = 1;

    // NEW: the actual cells walked through, top = current cell
    private Deque<int[]> path = new ArrayDeque<>();

    public void reset() {
        if (robotData != null) {
            robotData.resetJunctionCounter();
        }
        explorerMode = 1;      // CHANGED: was "int explorerMode = 1;" (shadowed the field)
        path.clear();          // NEW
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
        return IRobot.BEHIND;
    }

    public int corridor(IRobot robot) {
        // CHANGED: prefer an unexplored passage so we never walk backwards while exploring
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                return directions[i];
            }
        }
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
            return exits[(int) (Math.random() * (junctionExits + 1))];
        }

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                junctionExits++;
                exits[junctionExits] = directions[i];
            }
        }
        return exits[(int) (Math.random() * (junctionExits + 1))];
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
        // NEW: nothing unexplored here (e.g. we looped back) -> backtrack
        if (passageExits(robot) == 0) {
            explorerMode = 0;
            return backtrackControl(robot);
        }

        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int robotHeading = robot.getHeading();

        switch (nonwallExits(robot)) {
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
        // Found an unexplored passage on the way back -> resume exploring
        if (passageExits(robot) != 0) {
            explorerMode = 1;
            return junction(robot);
        }

        // CHANGED: retrace the real path instead of the junction counter / arrival heading
        if (path.size() > 1) {
            path.pop();                 // remove current cell
            int[] prev = path.peek();
            int x = robot.getLocation().x;
            int y = robot.getLocation().y;
            if (prev[0] > x)      robot.setHeading(IRobot.EAST);
            else if (prev[0] < x) robot.setHeading(IRobot.WEST);
            else if (prev[1] > y) robot.setHeading(IRobot.SOUTH);
            else                  robot.setHeading(IRobot.NORTH);
            return IRobot.AHEAD;
        }

        // Fully explored and back at the start — nothing left to do
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        return IRobot.BEHIND;
    }

    public void controlRobot(IRobot robot) {
        if ((robot.getRuns() == 0) && (pollRun == 0)) {
            robotData = new RobotData();
            explorerMode = 1;
            path.clear();               // NEW
        }

        // NEW: keep the path stack in step with the robot's actual position
        int x = robot.getLocation().x;
        int y = robot.getLocation().y;
        if (path.isEmpty()) {
            path.push(new int[]{x, y});
        } else if (path.peek()[0] != x || path.peek()[1] != y) {
            path.push(new int[]{x, y});
        }

        int direction;
        if (explorerMode == 1) {
            direction = exploreControl(robot);
        } else {
            direction = backtrackControl(robot);
        }

        robot.face(direction);
        pollRun++;
    }
}
