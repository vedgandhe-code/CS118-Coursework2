import uk.ac.warwick.dcs.maze.logic.IRobot;

public class Explorer {
    int directions[] = {IRobot.LEFT, IRobot.AHEAD, IRobot.RIGHT, IRobot.BEHIND};
    int exits[] = new int[4];

    public int nonwallExits(IRobot robot) {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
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
        int junctionExits = -1;

        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) == IRobot.PASSAGE) {
                junctionExits++;
                exits[junctionExits] = directions[i];
            }
        }
        if (junctionExits != -1) {
            return exits[((int) (Math.random() * (junctionExits+1)))]; 
        }
        for (int i = 0; i < 4; i++) {
            if (robot.look(directions[i]) != IRobot.WALL) {
                junctionExits++;
                exits[junctionExits] = directions[i];
            }
        }
        
        return exits[((int) (Math.random() * (junctionExits+1)))];
    }

    // public int crossroads(IRobot robot) {
    //     return 0;
    // }

    public void controlRobot(IRobot robot) {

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
                break;
            case 4:
                direction = junction(robot);
                System.out.println("At Crossroads");
                // direction = crossroads(robot);
                break;
            default:
                System.out.println("The robot is trapped.");
                direction = IRobot.AHEAD;
        }

        robot.face(direction);

    }


}
