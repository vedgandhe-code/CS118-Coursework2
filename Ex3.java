/*

CS118/Coursework2/Ex3.java

Ved Gandhe u5771782

Preamble:
Ex1 and Ex2 could not solve loopy mazes because they only record a junction the first time the robot walks into it from an unvisited cell, and backtrack using that stored arrival heading.
In a loop the robot can come back to a junction through a different exit, so the stored heading is not always the way back.
The robot also only knows which squares it has visited, not which exits it has used.
With no dead ends to make it backtrack, it picks a random direction and can go round the same loop forever.

Ex3 fixes this by using Tremaux's algorithm. This works by giving every exit of every junction a marker which counts how many times it has been used.
Each junction is stored once and found again by its coordinates, so returning by another route updates the same record.
At a junction the robot marks the exit it came in by.
If the junction was visited before and that exit was unmarked, it has found a loop, so it goes back out the same way.
Otherwise it picks randomly between the exits with the lowest marker, so unused exits are chosen first.
It then marks the exit it leaves by. Tremaux's algorithm is always able to find a solution to a loopy maze.
Each junction stores its coordinates and four markers again, and is found by a search, because the stack from Ex2 cannot work with loops.
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;

/**
 * Records one junction that the robot has visited: where it is, which
 * direction the robot was heading when it first arrived, and a marker for
 * each of the four exits.
 * The location and arrival heading are not changed once created, but the
 * markers are updated each time the robot passes through the junction.
 */
class JunctionRecorder {

    /** The x coordinate of the junction. */
    private int juncX;

    /** The y coordinate of the junction. */
    private int juncY;

    /** The absolute heading the robot arrived from. */
    private int arrived;

    /**
     * The markers for the four exits, in the order north, east, south, west.
     * Each one counts how many times the robot has used that exit to enter or leave the junction.
     */
    private int[] markers;
    
    /**
     * Creates a record of a junction.
     *
     * @param x        the x coordinate of the junction
     * @param y        the y coordinate of the junction
     * @param heading  the absolute heading of the robot when it arrived
     * @param exitData the starting markers for the four exits (north, east, south, west)
     */
    public JunctionRecorder(int x, int y, int heading, int[] exitData) {
        juncX = x;
        juncY = y;
        arrived = heading;
        markers = exitData;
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

    /**
     * Returns the array of markers for all four exits.
     * @return the markers in the order north, east, south, west
     */
    public int[] getMarkers() {
        return markers;
    }

    /**
     * Returns the marker for one exit of the junction.
     * @param cardinalDirectionIndex the index of the exit: 0 = north, 1 = east, 2 = south, 3 = west
     * @return the number of times that exit has been used
     */
    public int getMarker(int cardinalDirectionIndex) {
        return markers[cardinalDirectionIndex];
    }

    /**
     * Sets the marker for one exit of the junction.
     * @param cardinalDirectionIndex the index of the exit: 0 = north, 1 = east, 2 = south, 3 = west
     * @param value the new value of the marker
     */
    public void setMarker(int cardinalDirectionIndex, int value) {
        markers[cardinalDirectionIndex] = value;
    }

}

/**
 * Stores data for the junctions encountered by the robot.
 * The junctions are stored in an array in the order they are discovered,
 * and each junction is only stored once. Its markers are updated every time
 * the robot goes through it again.
 * The junction counter is static, so it is shared between all instances.
 */
class RobotData {

    /** The maximum number of junctions that can be stored. */
    private static int maxJunctions = 100000;

    /** The number of junctions currently stored - also the index of the next free slot. */
    private static int junctionCounter = 0;

    /** The stored junctions, in order of discovery. {@link JunctionRecorder} */
    public JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];

    /**
     * Resets the junction counter to zero
     * Forgets all previously recorded junctions.
     */
    public void resetJunctionCounter() {
        junctionCounter = 0;
    }

    /**
     * Returns the number of junctions stored.
     * @return the current junction count
     */
    public int getJunctionCounter() {
        return junctionCounter;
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
     * Prints the details of a stored junction to standard output:
     * its location, arrival heading and the four markers.
     * @param i the index of the junction in the junction array, up to {@link #getJunctionCounter()}.
     */
    public void printJunction(int i) {
        JunctionRecorder j = junctions[i];
        System.out.println("Junction " + i + " created (x=" + j.getJuncX() + ", y=" + j.getJuncY() + ")" + " heading: " + headingName(j.getArrived()) + " markers: [" + j.getMarker(0) + ", " + j.getMarker(1) + ", " + j.getMarker(2) + ", " + j.getMarker(3) + "]");
    }

    /**
     * Searches the stored junctions for one at the given coordinates.
     * @param Xcoord the x coordinate to look for
     * @param Ycoord the y coordinate to look for
     * @return the index of the matching junction, or -1
     * if no junction was recorded at those coordinates
     */
    public int junctionIndex(int Xcoord, int Ycoord) {
        for (int i = 0; i < junctionCounter; i++) {
            if (junctions[i].getJuncX() == Xcoord && junctions[i].getJuncY() == Ycoord) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Stores a new junction with all four markers set to zero.
     * @param x       the x coordinate of the junction
     * @param y       the y coordinate of the junction
     * @param heading the absolute heading of the robot when it arrived
     * {0,0,0,0} as the markers since it is new. 
     * @return the index the junction was stored at
     */
    public int addJunction(int x, int y, int heading) {
        junctions[junctionCounter] = new JunctionRecorder(x, y, heading, new int[]{0, 0, 0, 0});
        return junctionCounter++;
    }
}

/**
 * Maze robot controller that uses markers at every junction to find its way
 * around a maze, including mazes with loops.
 * Every time the robot enters or leaves a junction, the marker for that exit is increased.
 * At a junction the robot then prefers the exits with the lowest markers, so it
 * avoids paths it has used before.
 * It has functions that read and write to the Robotdata class. {@link RobotData}
 */
public class Ex3 {
    /** Number of times the controller has been called; incremented after each pass. */
    private int pollRun = 0;

    /** Data store for the junctions the robot has visited. */
    private RobotData robotData;

    /** The four absolute directions, in the same order as the markers of a junction. */
    int[] cardinalDirections = {IRobot.NORTH, IRobot.EAST, IRobot.SOUTH, IRobot.WEST};

    /** The four relative directions the robot can go. */
    int[] directions = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};

    /**
     * Resets the controller's state:
     * Clears the recorded junctions, if the data store has been made yet.
     */
    public void reset() {
        if (robotData != null) {
            robotData.resetJunctionCounter();
        }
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
     * Returns the absolute heading facing the opposite way.
     *
     * @param heading an absolute heading constant
     * @return the opposite heading, e.g. SOUTH for NORTH
     * @throws IllegalArgumentException if heading is not NORTH, EAST, SOUTH or WEST
     */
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

    /**
     * Converts an absolute heading into its index in {@link #cardinalDirections},
     * which is also its index in a junction's markers.
     *
     * @param heading an absolute heading constant
     * @return the index: 0 = north, 1 = east, 2 = south, 3 = west
     * @throws IllegalArgumentException if heading is not NORTH, EAST, SOUTH or WEST
     */
    public int getArrivalIndex(int heading) {
        for (int i = 0; i < 4; i++) {
            if (heading == cardinalDirections[i]) {
                return i;
            }
        }
        throw new IllegalArgumentException("Invalid heading: " + heading);
    }

    /**
     * Adds to the marker of one exit of a junction.
     *
     * @param junction the junction to update
     * @param heading  the absolute heading of the exit to mark
     * @param value    the amount to add to the marker
     */
    public void incrementMark(JunctionRecorder junction, int heading, int value) {
        int index = getArrivalIndex(heading);
        junction.setMarker(index, junction.getMarker(index) + value);
    }

    /**
     * Picks a random direction from those that are not blocked by a wall.
     *
     * @param robot the robot to choose a direction for
     * @return a direction leading to a random non-wall square
     */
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
     * Finds the exits of a junction that have the lowest marker, and picks one at random.
     * Exits blocked by a wall are ignored. The robot's heading is changed to look
     * in each direction, but is put back afterwards.
     *
     * @param robot    the robot at the junction
     * @param junction the record of the junction the robot is at
     * @return the absolute heading of the chosen exit
     */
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

    /**
     * Decides the robot's move at a junction.
     * If the junction is new, it is stored. The exit the robot came in by is then marked.
     * If the robot has been to this junction before, but came in by an exit that had
     * no marks, then it has found a loop, so it goes back out the way it came.
     * Otherwise it takes a random exit with the lowest marker.
     * The exit it leaves by is also marked.
     *
     * @param robot the robot at the junction
     * @return the absolute heading the robot should move in
     */
    public int junctionControl(IRobot robot) {
        int robotX = robot.getLocation().x;
        int robotY = robot.getLocation().y;
        int entryHeading = oppositeHeading(robot.getHeading());
        int junctionindex = robotData.junctionIndex(robotX, robotY);
        boolean visitedBefore = (junctionindex != -1);

        if (visitedBefore == false) {
            junctionindex = robotData.addJunction(robotX, robotY, robot.getHeading());
        }

        JunctionRecorder junction = robotData.junctions[junctionindex];
        int entryMark = junction.getMarker(getArrivalIndex(entryHeading));
        incrementMark(junction, entryHeading, 1);

        int exit;
        if (visitedBefore && entryMark == 0) {
            exit = entryHeading;
        } else {
            exit = findMinMarkRoute(robot, junction);
        }

        incrementMark(junction, exit, 1);

        if (visitedBefore == false) {
            robotData.printJunction(junctionindex);
        }
        return exit;
    }

    /**
     * On the first call of the function on the first run,
     * the junction data store is created.
     * The method then checks what type of square the robot is on (dead end, corridor
     * or junction) and moves the robot in the chosen direction.
     *
     * @param robot the robot being controlled
     */
    public void controlRobot(IRobot robot) {
        if ((robot.getRuns() == 0) && (pollRun == 0)) {
            robotData = new RobotData();
        }

        switch (nonCellTypeExits(robot, IRobot.WALL)) {
            case 1:
                robot.face(deadEnd(robot));
                break;
            case 2:
                robot.face(corridor(robot));
                break;
            case 3:
            case 4:
                robot.setHeading(junctionControl(robot));
                break;
            default:
                System.out.println("The robot is trapped.");
                robot.face(pickRandomDirection(robot));
        }

        pollRun++;
    }

}
