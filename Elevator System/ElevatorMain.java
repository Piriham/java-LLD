import java.util.*;
enum Direction {
    UP, DOWN, IDLE;
}
enum ElevatorState {
    GOING_UP,GOING_DOWN,OPEN_DOOR,IDLE;
}
class Request {
    int floor;
    Direction direction;
    Request(int floor,Direction direction) {
        this.floor = floor;
        this.direction = direction;
    }
    int getFloor() {
        return floor;
    }
    Direction getDirection() {
        return direction;
    }
}
class Elevator {
    private int id;
    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private ElevatorState elevatorState = ElevatorState.IDLE;
    // stops above current floor, serve in natural order
    private TreeSet <Integer> upStops = new TreeSet<>();
    // stops below current floor, serve in reverse order
    private TreeSet <Integer> downStops = new TreeSet<>(Collections.reverseOrder());

    Elevator(int id) {
        this.id = id;
    }
    int getId() {
        return id;
    }
    int getFloor() {
        return currentFloor;
    }
    Direction getDirection() {
        return direction;
    }
    ElevatorState getElevatorState() {
        return elevatorState;
    }
    boolean isIdle() {
        return upStops.isEmpty() && downStops.isEmpty();
    }
    // register a new floor
    void addStop(int floor) {
        if (floor>currentFloor) {
            upStops.add(floor);
        }
        else if (floor<currentFloor) {
            downStops.add(floor);
        }
        // if the direction is currently idle, only then we determine the new direction elevator will go in
        if (direction==Direction.IDLE) {
            direction = (floor>currentFloor)? Direction.UP:Direction.DOWN;
        }
    }
    // step towards the correct direction
    void step() {
        if (isIdle()) {
            elevatorState = ElevatorState.IDLE;
            direction = Direction.IDLE;
            return;
        }
        else if (direction == Direction.UP) {
            // we have serviced all up stops, reverse direction
            if (upStops.isEmpty()) {
                direction = Direction.DOWN;
            }
            // if we have not yet serviced all up stops
            // find the next floor to be serviced
            int target = upStops.first();
            currentFloor++;
            elevatorState = ElevatorState.GOING_UP;
            System.out.println("Elevator: "+id+" is moving UP and is currently in floor "+currentFloor);
        
        if (currentFloor == target) {
            upStops.remove(target);
            openDoor();
        } 
    }
    else if (direction == Direction.DOWN) {
            // all down floors serviced, reverse direction
            if (downStops.isEmpty()) {
                direction = Direction.UP;
                return;
            }
            // servicing down floors
            int target = downStops.first();
            currentFloor--;
            elevatorState = ElevatorState.GOING_DOWN;
            System.out.println("Elevator: "+id+" is moving DOWN and is currently in floor "+currentFloor);

            if (currentFloor == target) {
                downStops.remove(target);
                openDoor();
            }
        }  
    }
    private void openDoor() {
        elevatorState = ElevatorState.OPEN_DOOR;
        System.out.println("Elevator: "+id+" doors open at "+currentFloor);
        // after opening door, we see state is idle => all passengers have got off
        if (isIdle()) {
            direction = Direction.IDLE;
            elevatorState = ElevatorState.IDLE;
        }
    }
}
interface ElevatorSelectionStrategy {
    Elevator selectElevator(List <Elevator> elevators, Request req);
}
class NearestElevatorStrategy implements ElevatorSelectionStrategy {
    @Override
    public Elevator selectElevator(List <Elevator> elevators, Request req) {
        int minDist = Integer.MAX_VALUE;
        Elevator best = null;
        for (Elevator e:elevators) {
            int dist = Math.abs(e.getFloor() - req.getFloor());
            if (dist < minDist) {
                minDist = dist;
                best = e;
            }
        }
        return best;
    }
}
class ElevatorController {
    List <Elevator> elevators;
    ElevatorSelectionStrategy strategy;
    ElevatorController(List <Elevator> elevators,ElevatorSelectionStrategy strategy) {
        this.elevators = elevators;
        this.strategy = strategy;
    }
    // external request
    void requestElevator(Request req) {
        Elevator e = strategy.selectElevator(elevators, req);
        if (e == null) {
            System.out.println("No elevators available");
            return;
        }
        System.out.println("Request at floor "+ req.getFloor() + " has been assigned to elevator "+e.getId());
        e.addStop(req.getFloor());
    }
    // internal request
    void chooseFloor(int id,int floor) {
        for (Elevator e:elevators) {
            if (e.getId()==id) {
                System.out.println("Elevator "+id + " selected floor "+floor);
                e.addStop(floor);
                return;
            }
        }
    }
    // whole system moves one step ahead
    void step() {
        for (Elevator e:elevators) {
            e.step();
        }
    }
    // check if all elevators are idle
    boolean allIdle() {
        for (Elevator e:elevators) {
            if (!e.isIdle()) return false;
        }
        return true;
    }
}
public class ElevatorMain {
    public static void main(String[] args) {
        List <Elevator> ele = new ArrayList<>();
        ele.add(new Elevator(1));
        ele.add(new Elevator(2));

        ElevatorController ec = new ElevatorController(ele, new NearestElevatorStrategy());
        // external
        ec.requestElevator(new Request(5, Direction.UP));
        ec.chooseFloor(1, 3);
        ec.requestElevator(new Request(2, Direction.DOWN));
        // internal
        // ec.chooseFloor(2, 6);
        
        int ticks = 0;
        while(!ec.allIdle() && ticks<20) {
            ec.step();
            ticks++;
        }
        System.out.println("All elevators idle");
    }
}
