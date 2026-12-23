import java.util.*;
// car type, car state, car, user, resevation - user,car,days,amt, pricing strategy,parking controller, main
enum Type {
    SUV,SEDAN,HATCHBACK;
}
enum CarState {
    RENTED,AVAILABLE,MAINTENANCE;
}
class Car {
    Type type;
    String regNum;
    String model;
    CarState state = CarState.AVAILABLE;
    Car(Type type,String regNum,String model) {
        this.type = type;
        this.regNum = regNum;
        this.model = model;
    }
    Type getType() {
        return type;
    }
    String getNum() {
        return regNum;
    }
    String getModel() {
        return model;
    }
    CarState getState() {
        return state;
    }
    void setState(CarState state) {
        this.state = state;
    }
    boolean isAvailable() {
        return state == CarState.AVAILABLE;
    }
}
class User {
    String name;
    String userID;
    String licenseNumber;
    User(String name,String userID,String licenseNumber) {
        this.name = name;
        this.userID = userID;
        this.licenseNumber = licenseNumber;
    }
    String getName() {
        return name;
    }
    String getUserID() {
        return userID;
    }
    String getLicenseNumber() {
        return licenseNumber;
    }
}
class Reservation {
    String reservationID;
    User user;
    Car car;
    Integer days;
    Double amount;
    Reservation(String reservatationID,User user,Car car,Integer days,Double amount) {
        this.reservationID = reservatationID;
        this.user = user;
        this.car = car;
        this.days = days;
        this.amount = amount;
    }
    String getReservationID() {
        return reservationID;
    }
    User getUser() {
        return user;
    }
    Car getCar() {
        return car;
    }
    Integer getDays() {
        return days;
    }
    Double getAmount() {
        return amount;
    }
}
class Store {
    private String storeID;
    private String location;
    // list of cars in store
    private Map <String,Car> cars = new HashMap<>();

    Store(String storeID,String location) {
        this.storeID = storeID;
        this.location = location;
    }
    String getStoreID() {
        return storeID;
    }
    String getLocation() {
        return location;
    }
    void addCar(Car car) {
        cars.put(car.getNum(),car);
    }
    Car getCar(String regNumber) {
        return cars.get(regNumber);
    }
    List <Car> getCars(Type type) {
        List <Car> l = new ArrayList<>();
        for (Car c:cars.values()) {
            if (c.isAvailable() && c.getType()==type) {
                l.add(c);
            }
        }
        return l;
    }
}
interface pricingStrategy {
    Double returnAmount(Type type,Integer days);
}
class BasePricing implements pricingStrategy {
    Map<Type,Double> prices = Map.of(
        Type.HATCHBACK,1000.00,
        Type.SEDAN,2000.00,
        Type.SUV,3000.00
    );
    @Override
    public Double returnAmount(Type type,Integer days) {
        return prices.get(type)*days;
    }
}
class SurgePricing implements pricingStrategy {
    private pricingStrategy ps;
    private Integer multiplier;
    SurgePricing(pricingStrategy ps,Integer multiplier) {
        this.ps = ps;
        this.multiplier = multiplier;
    }
    @Override
    public Double returnAmount(Type type,Integer days) {
        return ps.returnAmount(type, days)*multiplier;
    }
}
class RentalSystem {
    private List <Store> stores = new ArrayList<>();
    private Map <String,Reservation> activeReservations = new HashMap<>();
    private pricingStrategy ps;
    int counter = 0;
    RentalSystem(pricingStrategy ps) {
        this.ps = ps;
    }
    void addStore(Store s) {
        stores.add(s);
    } 
    
    List <Car> searchCars(String storeID,Type type) {
        for (Store s:stores) {
            if (s.getStoreID().equals(storeID)) {
                return s.getCars(type);
            }
        }
        return new ArrayList<>();
    }

    Reservation reserveCar(User user,Type type,int days,String storeID) {
        List <Car> available = searchCars(storeID, type);
        if (available.isEmpty()) {
            System.out.println("No car of type: "+type+" present at store: "+storeID);
            return null;
        }
        Car car = available.get(0);
        car.setState(CarState.RENTED);
        String res = "R"+ (++counter);
        Double amount = ps.returnAmount(type, days);
        Reservation r = new Reservation(res, user, car,days,amount);
        System.out.println("Reservation made for car "+car.getModel()+" by "+user.getName() + " for "+days+" days ");
        activeReservations.put(res, r);
        return r;
    }
    double returnCar(String reservationID) {
        Reservation r = activeReservations.remove(reservationID);
        if (r == null) {
            System.out.println("Invalid reservationID");
            return 0.00;
        }
        r.getCar().setState(CarState.AVAILABLE);
        System.out.println(r.getUser().getName()+" returned the car "+r.getCar().getModel()+" | Payment made for Rs "+r.getAmount());
        return r.getAmount();
    }
}
public class CarRental {
    public static void main(String[] args) {
        RentalSystem rs = new RentalSystem(new SurgePricing(new BasePricing(),2));
        Store s1 = new Store("1", "Bengaluru");
        s1.addCar(new Car(Type.HATCHBACK, "2010", "Alto"));
        s1.addCar(new Car(Type.SEDAN, "1342", "City"));
        s1.addCar(new Car(Type.SUV, "2165", "Innova"));
        rs.addStore(s1);
        Reservation r = rs.reserveCar(new User("Roy", "01", "2316"), Type.SEDAN,5,s1.getStoreID());
        rs.returnCar(r.getReservationID());
        Reservation r1 = rs.reserveCar(new User("Priyam", "02", "5352"), Type.SEDAN,5,s1.getStoreID());
        rs.returnCar(r1.getReservationID());
    }
}
