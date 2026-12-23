import java.util.*;

enum Direction {
    UP,DOWN,IDLE;
}
enum ElevatorState{
    MOVING_UP,MOVING_DOWN,OPENING_DOOR,IDLE;
}
class Request {
    private int floor;
    private Direction direction;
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
// elevator => add stop, open door, step
class Elevator {
    private int id;
    private int currentFloor = 0;
    private Direction direction = Direction.IDLE;
    private ElevatorState es = ElevatorState.IDLE;

    private TreeSet<Integer> upStops = new TreeSet<>();
    private TreeSet<Integer> downStops = new TreeSet<>(Collections.reverseOrder());

    Elevator(int id) {
        this.id = id;
    }

    int getId() {
        return id;
    }
    int getCurrentFloor() {
        return currentFloor;
    }
    Direction getDirection() {
        return direction;
    }
    ElevatorState getElevatorState() {
        return es;
    }
    boolean isIdle() {
        return upStops.isEmpty() && downStops.isEmpty();
    }
    // add a stop and put in the correct queue 
    void addStop(int floor) {
        if (floor > currentFloor) {
            upStops.add(floor);
        }
        else {
            downStops.add(floor);
        }
        if (direction == Direction.IDLE) {
            direction = (floor>currentFloor)?Direction.UP:Direction.DOWN;
        }
    }
    // advance the elevator by a step
    void step() {
        if (isIdle()) {
            direction = Direction.IDLE;
            es = ElevatorState.IDLE;
            return;
        }
        // elevator is going up now
        if (direction == Direction.UP) {
            // if all up floors serviced, rev direction
            if (upStops.isEmpty()) {
                direction = Direction.DOWN;
                return;
            }
            int nextStop = upStops.first();
            currentFloor++;
            es = ElevatorState.MOVING_UP;
            System.out.println("Elevator " + id + " moving UP -> floor " + currentFloor);
            if (currentFloor == nextStop) {
                upStops.remove(nextStop);
                openDoor();
                return;
            }
        }
        else if (direction == Direction.DOWN) {
            // if all down floors serviced, rev direction
            if (downStops.isEmpty()) {
                direction = Direction.DOWN;
                return;
            }
            int nextStop = downStops.first();
            currentFloor--;
            System.out.println("Elevator "+id+" moving DOWN -> floor "+ currentFloor);
            if (currentFloor == nextStop) {
                downStops.remove(nextStop);
                openDoor();
                return;
            }
        }
    }
    void openDoor() {
        es = ElevatorState.OPENING_DOOR;
        System.out.println("Elevator "+id+" Doors open at floor "+currentFloor);
        if (isIdle()) {
            direction = Direction.IDLE;
            es = ElevatorState.IDLE;
        }
    }
}
interface ElevatorStrategy {
    Elevator selectElevator(List <Elevator> elevators,Request request);
}
class NearestFirst implements ElevatorStrategy {
    @Override
    public Elevator selectElevator(List <Elevator> elevators, Request request) {
        int currFloor = request.getFloor();
        Elevator best = null;
        int minDist = Integer.MAX_VALUE;
        for (Elevator e:elevators) {
            int floor = e.getCurrentFloor();
            int dist = Math.abs(currFloor - floor);
            if (dist<minDist) {
                minDist = dist;
                best = e;
            }
        }
        return best;
    }
}
class ElevatorController {
    List <Elevator> elevators;
    ElevatorStrategy es;
    ElevatorController(List <Elevator> elevators,ElevatorStrategy es) {
        this.elevators = elevators;
        this.es = es;
    }
    // external request
    void requestElevator(Request request) {
        Elevator e = es.selectElevator(elevators, request);
        if (e == null) {
            System.out.println("No Elevator is currently free");
            return;
        }
        System.out.println("Request at floor " + request.getFloor()
                + " assigned to elevator " + e.getId());
        e.addStop(request.getFloor());
    }
    // internal request
    void selectFloor(int elevatorId,int floor) {
        for (Elevator e:elevators) {
            if (e.getId() == elevatorId) {
                System.out.println("Elevator " + elevatorId + " selected floor " + floor);
                e.addStop(floor);
                return;
            }
        }
    }
    void step() {
        for (Elevator e:elevators) {
            e.step();
        }
    }
    boolean allIdle() {
        for (Elevator e:elevators) {
            if (!e.isIdle()) return false;
        }
        return true;
    }
}
public class ElevatorMain1 {
    public static void main(String[] args) {
        List<Elevator> elevators = new ArrayList<>();
        elevators.add(new Elevator(1));
        elevators.add(new Elevator(2));

        ElevatorController ec = new ElevatorController(elevators, new NearestFirst());
        ec.requestElevator(new Request(1, Direction.UP));
        ec.requestElevator(new Request(5, Direction.UP));   
        ec.requestElevator(new Request(3, Direction.UP));
        ec.selectFloor(1, 2); 
        ec.selectFloor(1, 4); 
        ec.selectFloor(2, 4); 
        ec.selectFloor(1, 6); 
        int ticks = 0;
        while(!ec.allIdle() && ticks<25) {
            ec.step();
            ticks++;
        }
        System.out.println("All elevators idle");
        }
    }

