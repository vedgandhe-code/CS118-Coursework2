/*

CS118/Coursework2/Ex1.java

Ved Gandhe u5771782

Preamble:
I had written nonwallExits, passageExits, beenbeforeExits with identical code twsting for three different things.
So I combined them into one function: cellTypeExits().
This function takes the robot and a cell type (Wall, BeenBefore, or Passage) as its two arguments and returns the count.
nonCellTypeExits just calls cellTypeExits and takes the result away from 4.
Both Explorer and Backtracker control functions use switch statements checking the non-Wall exits to figure out where the robot is.
Then the accoring steps are carried out. The function, and variable names, and the layout have been chosen specifically to make the code readable.
Javadocs comments have also been used to make it even more readable for anyone.
On the fist step of the run, a new RobotData object is made and explorer mode is turned on.

The Explorer will always find its way towards the target in a Prim's generated maze.
In a loopy maze, there is no guarantee of reaching the exit, because the robot can get stuck in a singular loop forever.
The worst case in a Prim's Maze would have to traverse every passage to every deadend to get to the target as the last position.
If you enter x and y for the dimentions of the maze, it makes a 2x+1 by 2y+1 cell maze. you can have at max, 2xy-1 passag cells, excluding the target.
(These numbers have been figured out from reading the prims generation code.)
All but the target cell can be traversed once on explore mode and once while backtracking. So that gives us 4xy-2 steps as the worst case.
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;

/**
 * Records a single junction the robot has visited: where it is and
 * which direction the robot was heading when it first arrived.
 * Instances are not changed once created.
 */
class JunctionRecorder {

    /** The x coordinate of the junction. */
    private int juncX;

    /** The y coordinate of the junction. */
    private int juncY;

    /** The absolute heading the robot arrived from. */
    private int arrived;

    /**
     * Creates a record of a junction.
     *
     * @param x       the x coordinate of the junction
     * @param y       the y coordinate of the junction
     * @param heading the absolute heading of the robot when it arrived
     */
    public JunctionRecorder(int x, int y, int heading) {
        juncX = x;
        juncY = y;
        arrived = heading;
    }

    /**
     * Returns the x coordinate of the junction.
     * @return the junction's x coordinate
     */
    public int getJuncX() {
        return juncX;
    }

    /**
     * Returns the y coordinate of the junction.
     * @return the junction's y coordinate
     */
    public int getJuncY() {
        return juncY;
    }

    /**
     * Returns the heading the robot had when it first arrived at the junction.
     * @return the absolute arrival heading
     */
    public int getArrived() {
        return arrived;
    }

}

/**
 * Data store for the junctions encountered by the robot while exploring.
 * Junctions are kept in an array in the order they were discovered.
 * This allows the robot to backtrack along its path. The junction counter
 * is static, so it is shared between all instances of this class.
 */
class RobotData {
    /** The maximum number of junctions that can be stored. */
    private static int maxJunctions = 100000;

    /** The number of junctions recorded so far. */
    private static int junctionCounter = 0;

    /** The recorded junctions, in order of discovery. */
    private JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    /**
     * Resets the junction counter to zero, effectively forgetting all
     * previously recorded junctions.
     */
    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    /**
     * Returns the number of junctions recorded so far.
     * @return the current junction count
     */
    public int getJunctionCounter() {
        return junctionCounter;
    }

    /**
     * Returns the underlying array of recorded junctions. Only the first
     * {@link #getJunctionCounter()} entries are valid.
     * @return junctions the array of junction records
     */
    public JunctionRecorder[] getJunctions() {
        return junctions;
    }

    /**
     * Increments the junction counter by one. Call this after storing a new
     * junction in the array.
     */
    public void incrementJunctionCounter() {
        junctionCounter++;
    }

    /**
     * Converts an absolute heading integer into a readable name String for printing.
     * @param heading : absolute heading constant
     * @return "NORTH", "EAST" or "SOUTH"; any other value is reported as "WEST"
     */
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

    /**
     * Prints the details of a stored junction to standard output.
     * @param i the index of the junction in the junction array, {@link junctionCounter}.
     */
    public void printJunction(int i) {
        JunctionRecorder j = junctions[i];
        System.out.println("Junction " + i + " created. (x=" + j.getJuncX() + ", y=" + j.getJuncY() + ")" + " Heading: " + headingName(j.getArrived()));
    }

    /**
     * Searches the recorded junctions for one at the given coordinates and
     * returns the heading the robot had when it first arrived there.
     * @param Xcoord the x coordinate to look for
     * @param Ycoord the y coordinate to look for
     * @return the arrival heading of the matching junction, or -1
     * if no junction was recorded at those coordinates
     */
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

/**
 * Maze robot controller that explores a maze and backtracks when it hits a
 * dead end.
 * The robot operates in one of two modes:
 * Explore when it traverses through the maze to find new cells and recordings new junctions.
 * Backtrack (entered after a dead end) - retraces its steps to the most recent junction that
 * still has an unexplored passage, using the arrival headings.
 * It has functions that read and write to the Robotdata class. {@link RobotData}
 */
public class Ex1 {
    /** Number of times the controller has been called; incremented after each pass. */
    private int pollRun = 0;

    /** Data store for the junctions the robot has visited. */
    private RobotData robotData;

    /** The four relative directions the robot can look or move in. */
    private int[] directions = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};

    /** Current mode: 1 = explore, 0 = backtrack. */
    private int explorerMode = 1;

    /**
     * Resets the controller's state: clears the recorded junctions and
     * switches back to explore mode.
     */
    public void reset() {
        robotData.resetJunctionCounter();
        explorerMode = 1;
    }

    /**
     * Counts how many of the four surrounding squares are of the given type.
     *
     * @param robot    the robot whose surroundings are inspected
     * @param cellType the square type to count e.g. IRobot.PASSAGE
     * @return the number of adjacent squares of that type (0 to 4)
     */
    public int cellTypeExits(IRobot robot, int cellType) {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == cellType) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts how many of the four surrounding squares are not of the
     * given type.
     *
     * @param robot    the robot whose surroundings are inspected
     * @param cellType the square type to exclude
     * @return the number of adjacent squares that are not of that type (0 to 4)
     */
    public int nonCellTypeExits(IRobot robot, int cellType) {
        return 4 - cellTypeExits(robot, cellType); 
    }

    /**
     * Picks a random direction from those that are not blocked by a wall.
     *
     * @param robot the robot to choose a direction for
     * @return a direction leading to a random non-wall square
     */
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

    /**
     * Chooses a direction when the robot is at a dead end (only one exit).
     * Returns the first direction that is not a wall.
     *
     * @param robot the robot at the dead end
     * @return the direction of the only exit
     */
    public int deadEnd(IRobot robot) {
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        System.out.println("The robot is trapped at a dead end.");
        return pickRandomDirection(robot);
    }

    /**
     * Chooses a direction when the robot is in a corridor (two exits).
     * Returns the first direction that is not a wall, in the order
     * left, ahead, right, behind.
     *
     * @param robot the robot in the corridor
     * @return the first non-wall direction;
     */
    public int corridor(IRobot robot) {
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                return directions[i];
            }
        }
        System.out.println("The robot is trapped at a dead end.");
        return pickRandomDirection(robot);
    }

    /**
     * Chooses a direction at a junction (three or four exits). Unvisited
     * passages are preferred and one is chosen at random.
     *
     * @param robot the robot at the junction
     * @return a direction leading to a random new passage.
     */
    public int junction(IRobot robot) {
        int junctionExits = -1;
        int[] passages = new int[4];

        if (cellTypeExits(robot, IRobot.PASSAGE) == 0) {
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

    /**
     * Decides the robot's move while in explore mode.
     * Dead end: switches to backtrack mode and turns out of the dead end.
     * Corridor: follows the corridor.
     * Junction: if the robot has just arrived at a new junction,
     * then the junction gets recorded. Then a new direction is chosen.
     *
     * @param robot the robot to control
     * @return the relative direction the robot should move in
     */
    public int exploreControl(IRobot robot) {
        switch(nonCellTypeExits(robot, IRobot.WALL)) {
            case 1:
                explorerMode = 0;
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                if (cellTypeExits(robot, IRobot.BEENBEFORE) == 1) {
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

    /**
     * Decides the robot's moves while in backtrack mode.
     * Dead end / corridor: moves on like explore mode.
     * Junction with a passage: switches back to explore mode and picks passage.
     * Junction with no unexplored passage: returns back to the first arrival heading
     * of the junction, then moves ahead.
     *
     * @param robot the robot to control
     * @return the relative direction the robot should move in
     */
    public int backtrackControl(IRobot robot) {
        switch(nonCellTypeExits(robot, IRobot.WALL)) {
            case 1:
                return deadEnd(robot);
            case 2:
                return corridor(robot);
            case 3:
            case 4:
                if (cellTypeExits(robot, IRobot.PASSAGE) != 0) {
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

    /**
     * On the first call of the function on the first run,
     * the junction data store is created and explore mode is set.
     * The method then delegates to the {@link exploreControl} or
     * {@link backtrackControl} and turns the robot in the chosen direction.
     * 
     * @param robot the robot being controlled
     */
    public void controlRobot(IRobot robot) {
        int direction;
        if ((robot.getRuns() == 0) && (pollRun == 0)){
            robotData = new RobotData(); //reset the data store
            explorerMode = 1;
        }

        if (explorerMode == 1)
            direction = exploreControl(robot);
        else
            direction = backtrackControl(robot);

        robot.face(direction);
        pollRun++;
    }

}
