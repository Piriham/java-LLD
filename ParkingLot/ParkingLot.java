import java.util.*;
import java.math.*;
enum VehicleType {
    CAR,BIKE,TRUCK;
}
abstract class Vehicle {
    protected String id;
    protected VehicleType vt;
    // default parameterized constructor
    Vehicle(String id,VehicleType vt) {
        this.id = id;
        this.vt = vt;
    }
    String getId() {
        return id;
    }
    VehicleType getType() {
        return vt;
    }
}
class Bike extends Vehicle {
    Bike(String id) {
        super(id, VehicleType.BIKE);
    }
}

class Car extends Vehicle {
    Car(String id) {
        super(id, VehicleType.CAR);
    }
}

class Truck extends Vehicle {
    Truck(String id) {
        super(id, VehicleType.TRUCK);
    }
}

class ParkingSpot {
    private Integer spotId;
    private VehicleType spotType;
    private boolean isOccupied = false;
    private Vehicle vehicle;
    ParkingSpot(int spotId,VehicleType spotType) {
        this.spotId = spotId;
        this.spotType = spotType;
    }
    Integer getId() {
        return spotId;
    }
    VehicleType getSpotType() {
        return spotType;
    }
    Boolean getIsOccupied() {
        return isOccupied;
    }
    Vehicle getVehicle() {
        return vehicle;
    }
    void park(Vehicle v) {
        this.vehicle = v;
        this.isOccupied = true;
    }
    void unpark() {
        this.vehicle = null;
        this.isOccupied = false;
    }
}
class Ticket {
    String ticketID;
    long parkTime;
    Vehicle vehicle;
    ParkingSpot spot;
    Ticket(String ticketID,long parkTime,Vehicle vehicle,ParkingSpot spot) {
        this.ticketID = ticketID;
        this.parkTime = parkTime;
        this.vehicle = vehicle;
        this.spot = spot;
    }
    String getTicketId() {
        return ticketID;
    }
    long getParkTime() {
        return parkTime;
    }
    Vehicle getVehicle() {
        return vehicle;
    }
    ParkingSpot getParkingSpot() {
        return spot;
    }
}
// parking strategy to be implemented accoding to required logic
interface spotStrategy {
    ParkingSpot findSpot(List<ParkingSpot> spots,Vehicle v);
}
// nearest Spot Strategy
class nearestFirst implements spotStrategy {
    @Override
    public ParkingSpot findSpot(List <ParkingSpot> spots,Vehicle v) {
        for (ParkingSpot s:spots) {
            if (!s.getIsOccupied() && s.getSpotType()==v.getType()) {
                // found spot
                return s;
            }
        }
        // not able to find spot
        return null;
    }
}
// fee strategy
interface feeStrategy {
    double calculateFee(Ticket t,long exitTime);
}
// hourly fee strategy
class HourlyFee implements feeStrategy {
    // existing fee for each vehicle
    private Map <VehicleType,Double> vehicleRates = Map.of(
        VehicleType.BIKE,10.00,
        VehicleType.CAR,20.00,
        VehicleType.TRUCK,30.00
    );
    @Override
    public double calculateFee(Ticket t,long exitTime) {
        long entryTime = t.getParkTime();
        VehicleType vt = t.getVehicle().getType();
        // even if 30 mins round to 1 hr
        long hours = Math.max(1, (long) Math.ceil((exitTime - entryTime)/3600000)); // ms to hrs
        return hours*vehicleRates.get(vt);
    }
}
class ParkingLogic {
    private List <ParkingSpot> spots;
    private Map <String,Ticket> activeTickets = new HashMap<>();
    private spotStrategy ss;
    private feeStrategy fs;
    int ticketCounter = 0;
    ParkingLogic(List <ParkingSpot> spots,spotStrategy ss,feeStrategy fs) {
        this.spots = spots;
        this.ss = ss;
        this.fs = fs;
    }
    Ticket parkVehicle(Vehicle v) {
        ParkingSpot spot = ss.findSpot(spots, v);
        if (spot==null) {
            System.out.println("No spots remaining for this vehicle "+v.getId());
            return null;
        }
        String TicketId = "T" + (++ticketCounter);
        Ticket t = new Ticket(TicketId, System.currentTimeMillis(), v, spot);
        activeTickets.put(TicketId,t);
        spot.park(v);
        System.out.println("Vehicle "+v.getId()+" has been parked at spot "+t.getParkingSpot().getId() + " ticket assigned "+ t.getTicketId());
        return t;
    }
    double unparkVehicle(String TicketID) {
        Ticket rem = activeTickets.remove(TicketID);
        if (rem == null) {
            System.out.println("Invalid ticket");
            return -1.00;
        }
        rem.getParkingSpot().unpark();
        double fee = fs.calculateFee(rem,System.currentTimeMillis());
        System.out.println(rem.getVehicle().getId() + " exited | fee is "+fee);
        return fee;
    }
}
class ParkingLot {
    public static void main(String[] args) {
        List <ParkingSpot> spots = new ArrayList<>();
        spots.add(new ParkingSpot(1, VehicleType.CAR));
        spots.add(new ParkingSpot(2, VehicleType.CAR));
        spots.add(new ParkingSpot(3, VehicleType.BIKE));
        spots.add(new ParkingSpot(4, VehicleType.TRUCK));
        ParkingLogic pl = new ParkingLogic(spots, new nearestFirst(), new HourlyFee());
        Ticket t1 = pl.parkVehicle(new Car("KA-04-1234"));
        Ticket t2 = pl.parkVehicle(new Car("KA-04-5678"));
        Ticket t3 = pl.parkVehicle(new Car("KA-05-1023"));
        Ticket t4 = pl.parkVehicle(new Car("KA-35-3212"));
        
        if (t1!=null) pl.unparkVehicle(t1.getTicketId());
        pl.parkVehicle(new Car("KA-35-3212"));
    }
}