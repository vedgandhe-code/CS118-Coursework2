/*

CS118/Coursework2/Ex2.java

Ved Gandhe u5771782

Preamble:
In Ex1 every junction was stored as an x coordinate, a y coordinate and an arrival heading,
and junctions were never overwritten, so the array length grew at every new junction.
Finding the junction when backtracking also needed an O(n) search through the array.

In Ex2 the store is used as a stack instead. This means that:
1) Only the arrival heading is stored. So while backtracking the coordinates are not needed.
2) Useless junction are overwritten once the robot has finished backtracking out of them.

Hence, the number of JunctionRecorder objects is only the junctions on the path from the start to the robot.
This also means that at the end, the junctions array will store all the junctions on the path from the start to the target.
The junctionCounter is also incremented and decremented such that it always poins to the top of the useful stack.
Therefore, there is no need for a searchJunction() function.
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;

/**
 * Records one junction that the robot has visited.
 * It only stores the robot was heading when it first arrived.
 * You can create a JunctionRecorder object, or get its heading.
 * The value of arrived is not changed once created.
 */
class JunctionRecorder {

    /** The absolute heading the robot arrived from. */
    private int arrived;

    /**
     * Creates a record of a junction.
     * @param heading the absolute heading of the robot when it arrived
     */
    public JunctionRecorder(int heading) {
        arrived = heading;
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
 * Stores data for the junctions encountered by the robot.
 * The junctions array is used as a stack. The junctions are stored in the order they are discovered.
 * The newest junction is at the top, and is removed if it is backtracked through.
 * This allows the robot to only storing the junctions on the path from the start to the robot.
 * The junction counter is static, so it is shared between all instances.
 */
class RobotData {
    /** The maximum number of junctions that can be stored. */
    private static int maxJunctions = 100000;

    /** The number of junctions currently stored - also the index of the next free slot. */
    private static int junctionCounter = 0;

    /** The stored junctions, the most recently is at the top of the stack. {@link JunctionRecorder} */
    private JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    /**
     * Resets the junction counter to zero
     * Forgets all previously recorded junctions.
     */
    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    /**
     * Returns the number of useful junctions stored.
     * @return the current junction count
     */
    public int getJunctionCounter() {
        return junctionCounter;
    }

    /**
     * Returns the array of JunctionRecorder objects.
     * Only the first {@link getJunctionCounter} entries matter.
     * @return the array junctions
     */
    public JunctionRecorder[] getJunctions() {
        return junctions;
    }

    /**
     * Increments the junction counter by one.
     * This is called after storing a new junction in the array.
     */
    public void incrementJunctionCounter() {
        junctionCounter++;
    }

    /**
     * Decrements the junction counter by one.
     * This effectively removes the top junction from the stack so the slot can be reused.
     * This is called when the robot has backtracked out of a junction.
     */
    public void decrementJunctionCounter() {
        junctionCounter--;
    }

    /**
     * Converts an absolute heading integer into a readable name String for printing.
     * Only used for printing.
     * @param heading absolute heading constant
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
     * @param i the index of the junction in the junction array, up to {@link #getJunctionCounter()}.
     */
    public void printJunction(int i) {
        JunctionRecorder j = junctions[i];
        System.out.println("Junction " + i + " created. Heading: " + headingName(j.getArrived()));
    }

    /**
     * Returns the heading the robot had when it first arrived at the junction
     * stored at the given index. The robot backtracks out of the junction on
     * top of the stack, so this is looked up directly by index with no searching.
     * @param I the index of the junction in the junction array, up to {@link #getJunctionCounter()}.
     * @return the absolute arrival heading of that junction
     */
    public int getJunctionIArrived(int I) {
        return junctions[I].getArrived();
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
public class Ex2 {
    /** Number of times the controller has been called; incremented after each pass. */
    private int pollRun = 0; // Incremented after each pass

    /** Data store for the junctions the robot has visited. */
    private RobotData robotData; // Data store for junctions

    /** The four relative directions the robot can go. */
    int[] directions = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};

    /** Current mode: 1 = explore, 0 = backtrack. Initialised as explore. */
    private int explorerMode = 1;

    /**
     * Resets the controller's state:
     * Clears the recorded junctions and switches back to explore mode.
     */
    public void reset() {
        robotData.resetJunctionCounter();
        int explorerMode = 1;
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
     * then the junction gets pushed onto the stack with only its arrival heading.
     * Then a new direction is chosen.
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
                    robotData.getJunctions()[robotData.getJunctionCounter()] = new JunctionRecorder(robot.getHeading());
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
     * Junction with no unexplored passage: pops the junction off the top of the stack,
     * turns to face back the way the robot first arrived, then moves ahead.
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
                robotData.decrementJunctionCounter();
                int arrivalheading = robotData.getJunctionIArrived(robotData.getJunctionCounter());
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
