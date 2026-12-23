import java.util.*;

enum Category {
    ELECTRONICS,APPAREL,GROCERIES;
}
class Product {
    // unique identifier
    String sku;
    String name;
    Category category;
    Double price;
    Product(String sku,String name,Category category,Double price) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.price = price;
    }
    String getSku() {
        return sku;
    }
    String getName() {
        return name;
    }
    Category getCategory() {
        return  category;
    }
    Double getPrice() {
        return price;
    }
}
class InventoryItem {
    Product product;
    Integer quantity;
    // amount below which we need to re order
    Integer threhshold;
    InventoryItem(Product product,Integer quantity,Integer threhshold) {
        this.product = product;
        this.quantity = quantity;
        this.threhshold = threhshold;
    }
    Product getProduct() {
        return product;
    }
    Integer getQuantity() {
        return quantity;
    }
    Integer getThreshold() {
        return threhshold;
    }
    void addQuantity(Integer q) {
        quantity+=q;
    }
    void removeQuantity(Integer q) {
        quantity-=q;
    }
    boolean isBelowThreshold() {
        return quantity<threhshold;
    }
}
class Warehouse {
    String id;
    Map <String,InventoryItem> itemList = new HashMap<>();
    Warehouse(String id) {
        this.id = id;
    }
    String getId() {
        return id;
    }
    void addProduct(Product p,int qty,int threhshold) {
        InventoryItem it = new InventoryItem(p, qty, threhshold);
        InventoryItem exists = itemList.get(it);
        if (exists!=null) {
            exists.addQuantity(qty);
        }
        else {
            itemList.put(p.getSku(),it);
        }
    }
    Integer getQuantity(String sku) {
        InventoryItem exists = itemList.get(sku);
        if (exists!=null) {
            return exists.getQuantity();
        }
        else {
            return 0;
        }
    }
    InventoryItem getItem(String sku) {
        return itemList.get(sku);
    }
    Collection <InventoryItem> getItems() {
        return itemList.values();
    }
}
interface Replenish {
    int reorderQuantity(InventoryItem it);
}
class FixedReplenish implements Replenish {
    private int amount;
    FixedReplenish(int amount) {
        this.amount = amount;
    }
    @Override
    public int reorderQuantity(InventoryItem it) {
        return amount;
    }
}
interface InventoryObserver {
    void onLowStock(InventoryItem it);
}
class RestockAlert implements InventoryObserver {
    @Override
    public void onLowStock(InventoryItem it) {
            System.out.println("  [ALERT] Low stock: " + it.getProduct().getName()
            + " qty=" + it.getQuantity()
            + " (threshold " + it.getThreshold() + ")");
    }
}
class InventoryManager {
    List <Warehouse> warehouses = new ArrayList<>();
    List <InventoryObserver> ios = new ArrayList<>();
    Replenish repStrat;
    InventoryManager(Replenish rep) {
        this.repStrat = rep;
    }
    void addWarehouse(Warehouse w) {
        warehouses.add(w);
    }
    void addObserver(InventoryObserver io) {
        ios.add(io);
    }
    void addStock (String warehouseID,Product p,int qty,int threhshold) {
        for (Warehouse w1:warehouses) {
            if (w1.getId().equals(warehouseID)) {
                w1.addProduct(p, qty, threhshold);
                System.out.println("Added " + qty + " x " + p.getName() + " to " + warehouseID);
                return;
            }
        }
    }
    boolean removeStock(String sku,int quantity) {
        for (Warehouse w:warehouses) {
            InventoryItem it = w.getItem(sku);
            if (it!=null && it.getQuantity()>=quantity) {
                it.removeQuantity(quantity);
                System.out.println("Removed qty "+quantity+" x "+it.getProduct().getName() + " from warehouse "+ w.getId()+ " | "+" remaining qty "+it.getQuantity());
                if (it.isBelowThreshold()) notifyObservers(it);
                return true;
            }
        }
        System.out.println("Not enough quantity");
        return false;
    }
    void notifyObservers(InventoryItem it) {
        for (InventoryObserver o:ios) {
            // all notification mechanisms: eg Email, SMS etc
            o.onLowStock(it);
        }
        int reorder = repStrat.reorderQuantity(it);
        System.out.println("  [REORDER] " + reorder + " units of " + it.getProduct().getName());
    }
    int totalQuantity(String sku) {
        int total = 0;
        for (Warehouse w:warehouses) {
            total+= w.getQuantity(sku);
        }
        return total;
    }
}
public class InventorySystem {
    public static void main(String[] args) {
        Product DellLaptop = new Product("lap", "dell", Category.ELECTRONICS,45000.00);
        Product Mac = new Product("mac", "mac", Category.ELECTRONICS,85000.00);

        Product gel = new Product("gel", "hair gel", Category.APPAREL, 300.00);
        Product banana = new Product("ban", "banana", Category.GROCERIES, 12.00);

        

        Warehouse w1 = new Warehouse("WH-1");
        Warehouse w2 = new Warehouse("WH-2");

        InventoryManager manager = new InventoryManager(new FixedReplenish(5));
        manager.addWarehouse(w1);
        manager.addWarehouse(w2);

        Product laptop = new Product("SKU-100", "Laptop", Category.ELECTRONICS, 899.99);
        Product rice   = new Product("SKU-200", "Rice 5kg", Category.GROCERIES, 12.50);

        manager.addStock("WH-1", laptop, 10, 5);
        manager.addStock("WH-2", laptop, 4, 5);
        manager.addStock("WH-1", rice, 100, 20);

        System.out.println("Total laptops: " + manager.totalQuantity("SKU-100"));

        manager.removeStock("SKU-100", 7);     // drops WH-1 to 3 → below threshold 5
        manager.removeStock("SKU-200", 85);    // drops to 15 → below threshold 20
        manager.removeStock("SKU-100", 999);   // insufficient → rejected

    }
}
