import java.util.*;

enum Coin {
    PENNY(1),NICKEL(5),DIME(10),QUARTER(25);
    int value;
    Coin(int value) {
        this.value = value;
    }
    int getValue() {
        return value;
    }
}
class Item {
    private String name;
    private String code;
    private Integer price;
    Item(String name,String code,Integer price) {
        this.name = name;
        this.code = code;
        this.price = price;
    }
    String getName() {
        return name;
    }
    String getCode() {
        return code;
    }
    Integer getPrice() {
        return price;
    }
}
class Slot {
    private Item item;
    private Integer quantity;
    Slot(Item item,Integer quantity) {
        this.item = item;
        this.quantity = quantity;
    }
    Item getItem() {
        return item;
    }
    Integer getQuantity() {
        return quantity;
    }
    void decrement() {
        quantity--;
    }
    boolean isEmpty() {
        return quantity == 0;
    }
}
class Inventory {
    //          Code , Item
    private Map<String,Slot> stock = new HashMap<>();

    void addItem(Item item,int quantity) {
        stock.put(item.getCode(),new Slot(item,quantity));
    }
    Slot getSlot(String code) {
        return stock.get(code);
    }
}
// to be implemented by all the states
interface VendingState {
    void insertCoin(VendingMachine m,Coin coin);
    void selectItem(VendingMachine m,String code);
    void dispense(VendingMachine m);
    void refund(VendingMachine m);
    String getName();

}

class IdleState implements VendingState {
    @Override
    public void insertCoin(VendingMachine m,Coin coin) {
        int amt = coin.getValue();
        m.addBalance(amt);
        System.out.println("Coin of value "+amt+" inserted | current balance is "+m.getBalance());
        m.setState(new HasMoneyState());
    }
    @Override
    public void selectItem(VendingMachine m,String code) {
        System.out.println("Insert money");
    }
    @Override
    public void dispense(VendingMachine m) {
        System.out.println("Nothing selected");
    }
    @Override
    public void refund(VendingMachine m) {
        System.out.println("Money not yet added");
    } 
    @Override
    public String getName() {
        return "IDLE_STATE";
    }
}
class HasMoneyState implements VendingState {
    @Override
    public void insertCoin(VendingMachine m,Coin coin) {
        int amt = coin.getValue();
        int oldBal = m.getBalance();
        m.addBalance(amt);
        System.out.println("Coin of value "+amt+" added | Old Balance: "+oldBal+" New Balance: "+m.getBalance());
    }
    @Override
    public void selectItem(VendingMachine m,String code) {
        Slot s = m.getInventory().getSlot(code);
        if (s==null) {
            System.out.println("Invalid code");
            return;
        }
        if (s.isEmpty()) {
            System.out.println("Item is out of stock: "+s.getItem().getName());
            return;
        }
        if (m.getBalance()<s.getItem().getPrice()) {
            System.out.println("Insufficient balance. Need "
                + s.getItem().getPrice() + ", have " + m.getBalance());
            return;
        }
        m.setCode(code);
        System.out.println("Selected item " + s.getItem().getName());
        m.setState(new DispensingState());
        m.dispense();
    }
    @Override
    public void dispense(VendingMachine m) {
        System.out.println("Select an item first");
        return;
    }
    @Override
    public void refund(VendingMachine m) {
        System.out.println("Current balance: "+m.getBalance()+" to be refunded");
        m.resetBalance();
        m.setState(new IdleState());
    }
    @Override
    public String getName() {
        return "HAS_MONEY";
    }
}
class DispensingState implements VendingState {
    @Override
    public void insertCoin(VendingMachine m,Coin coin) {
        System.out.println("In dispensing state, try later");
    }
    @Override
    public void selectItem(VendingMachine m,String code) {
        System.out.println("In dispensing state, try later");
    }
    @Override
    public void dispense(VendingMachine m) {
        Slot s = m.getInventory().getSlot(m.getCode());
        s.decrement();
        int change = m.getBalance() - s.getItem().getPrice();
        System.out.println("Product "+s.getItem().getName()+" dispensed | Here is your change: "+change);
        m.resetBalance();
        m.setCode(null);
        m.setState(new IdleState());
    }
    @Override
    public void refund(VendingMachine m) {
        System.out.println("In dispensing state,try later");
    }
    @Override
    public String getName() {
        return "DISPENSING_STATE";
    }
}
class VendingMachine {
    private VendingState state = new IdleState();
    private Inventory inventory = new Inventory();
    private int balance = 0;
    private String selectedCode;
    
    void setState(VendingState state) {
        this.state = state;
    }
    VendingState getState() {
        return state;
    }
    void addBalance(int amount) {
        balance+=amount;
    }
    Integer getBalance() {
        return balance;
    }
    void setCode(String selectedCode) {
        this.selectedCode = selectedCode;
    }
    String getCode() {
        return selectedCode;
    }
    void resetBalance() {
        balance = 0;
    }
    Inventory getInventory() {
        return inventory;
    }
    // every vending machine action, delegates to the respective states
    void insertCoin(Coin c) {
        state.insertCoin(this, c);
    }
    void selectItem(String code) {
        state.selectItem(this, code);
    }
    void dispense() {
        state.dispense(this);
    }
    void refund() {
        state.refund(this);
    }
}
public class VendingMachineMain {
    public static void main(String[] args) {
        VendingMachine m = new VendingMachine();
        m.getInventory().addItem(new Item("Coke", "A1", 25), 2);
        m.getInventory().addItem(new Item("Chips", "A2", 50), 1);

        m.selectItem("A1");            // rejected — no money

        m.insertCoin(Coin.QUARTER);    // exact price
        m.selectItem("A1");

        m.insertCoin(Coin.DIME);       // not enough for chips
        m.selectItem("A2");
        m.refund();

        m.insertCoin(Coin.QUARTER);
        m.insertCoin(Coin.QUARTER);
        m.insertCoin(Coin.DIME);       // 60 for a 50 item
        m.selectItem("A2");

        m.insertCoin(Coin.QUARTER);
        m.insertCoin(Coin.QUARTER);
        m.selectItem("A2");            
    }
}
