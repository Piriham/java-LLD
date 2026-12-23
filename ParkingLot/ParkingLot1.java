import java.util.*;
enum Type {
    BIKE,CAR,TRUCK;
}
abstract class Vehicle {
    protected String number;
    protected Type type;
    Vehicle(String number,Type type) {
        this.number = number;
        this.type = type;
    }
    protected String getNumber() {
        return number;
    }
    protected Type getType() {
        return type;
    }
}
class Bike extends Vehicle {
    Bike(String number) {
        super(number,Type.BIKE);
    }
}
class Car extends Vehicle {
    Car(String number) {
        super(number,Type.CAR);
    }
}
class Truck extends Vehicle {
    Truck(String number) {
        super(number,Type.TRUCK);
    }
}
class ParkingSpot {
    private int spotID;
    private Type type;
    private boolean occupied = false;
    private Vehicle vehicle;
    ParkingSpot(int spotID,Type type) {
        this.spotID = spotID;
        this.type = type;
    }
    protected int getId() {
        return spotID;
    }
    protected Type getType() {
        return type;
    }
    protected boolean isOccupied() {
        return occupied;
    }
    void park(Vehicle v) {
        this.vehicle = v;
        this.occupied = true;
    }
    void unpark() {
        this.vehicle = null;
        this.occupied = false;
    }
}
interface SpotStrategy {
    // will be overridden by implementing classes
    ParkingSpot findSpot(List <ParkingSpot> available,Vehicle vehicle);
}
class NearestFirst implements SpotStrategy {
    @Override 
    public ParkingSpot findSpot(List <ParkingSpot> available,Vehicle vehicle) {
        for (ParkingSpot s:available) {
            if (!s.isOccupied() && s.getType()==vehicle.getType()) {
                return s;
            }
        }
        return null;
    }
}
class Ticket {
    private String ticketId;
    private Vehicle vehicle;
    private ParkingSpot spot;
    private long entryTime;
    Ticket(String ticketId,Vehicle vehicle,ParkingSpot spot,long entryTime) {
        this.ticketId = ticketId;
        this.spot = spot;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
    }
    protected String getId() {
        return ticketId;
    }
    protected Vehicle getVehicle() {
        return vehicle;
    }
    protected ParkingSpot getSpot() {
        return spot;
    }
    protected long getTime() {
        return entryTime;
    }
}
interface PricingStrategy {
    // will be implemented by implementing classes
    double findPrice(Ticket ticket);
}
class HourlyPricing implements PricingStrategy {
    Map <Type,Double> pricing = Map.of(
        Type.BIKE,10.00,
        Type.CAR,20.00,
        Type.TRUCK,30.00
    );

    @Override 
    public double findPrice(Ticket ticket) {
        Type vehicleType = ticket.getVehicle().getType();
        double price = pricing.get(vehicleType);
        long entryTime = ticket.getTime();
        // min cost is 1 hr, miliseconds to hr conversion
        double cost = price*Math.max(1,Math.ceil((System.currentTimeMillis()-entryTime)/(3600000.0)));
        return cost;
    }
}
class ParkingController {
    private List<ParkingSpot> spots;
    private Map <String,Ticket> activeTickets = new HashMap<>();
    private SpotStrategy sStrategy;
    private PricingStrategy pStrategy;
    private int ticketCounter = 0;
    ParkingController(List <ParkingSpot> spots,SpotStrategy sStrategy,PricingStrategy pStrategy) {
        this.spots = spots;
        this.sStrategy = sStrategy;
        this.pStrategy = pStrategy;
    }
    Ticket parkVehicle(Vehicle v) {
        ParkingSpot s = sStrategy.findSpot(spots, v);
        if (s==null) {
            System.out.println("No empty parking spot found");
            return null;
        }
        s.park(v);
        String ticketId = "T"+String.valueOf(++ticketCounter);
        Ticket t = new Ticket(ticketId, v,s, System.currentTimeMillis());
        activeTickets.put(ticketId,t);
        System.out.println(v.getNumber() + " parked at spot "
                + s.getId() + " | ticket " + ticketId);
        return t;
    }
    double unparkVehicle(String ticketId) {
        Ticket t = activeTickets.get(ticketId);
        if (t==null) {
            System.out.println("Invalid Ticket");
            return 0.00;
        }
        double cost = pStrategy.findPrice(t);
        activeTickets.remove(ticketId);
        t.getSpot().unpark();
        System.out.println(t.getVehicle().getNumber()
                + " exited | fee = " + cost);
        return cost;
    }
}
public class ParkingLot1 {
    public static void main(String[] args) {
        List <ParkingSpot> spots = new ArrayList<>();
        spots.add(new ParkingSpot(1,Type.CAR));
        spots.add(new ParkingSpot(2,Type.CAR));
        spots.add(new ParkingSpot(3,Type.BIKE));
        spots.add(new ParkingSpot(4,Type.BIKE));
        spots.add(new ParkingSpot(5,Type.TRUCK));
        ParkingController pc = new ParkingController(spots, new NearestFirst(), new HourlyPricing());
        Ticket t1 = pc.parkVehicle(new Bike("KA-01-1234"));
        Ticket t2 = pc.parkVehicle(new Bike("KA-02-4321"));
        Ticket t3 = pc.parkVehicle(new Bike("KA-03-1221"));
        Ticket t4 = pc.parkVehicle(new Car("MH-02-2391"));
        pc.unparkVehicle(t1.getId());
        pc.unparkVehicle(t2.getId());
        // t3 is null as spot is occupied, so will result in null pointer exception
        // pc.unparkVehicle(t3.getId());
        pc.unparkVehicle(t4.getId());
    }
}
