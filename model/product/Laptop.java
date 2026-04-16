/*package com.inventory.model.product;
import java.io.Serializable;

public class Laptop extends Product {
    private static final long serialVersionUID = 1L;
    private String processor;
    private int ramGB;
    private int storageGB;

    public Laptop() {}

    public Laptop(String id, String name, String company, String productTag,
                  double price, int quantity, double weightKg, String imageEmoji,
                  String description, String processor, int ramGB, int storageGB) {
        super(id, name, company, productTag, price, quantity, weightKg, imageEmoji, description);
        this.processor = processor;
        this.ramGB = ramGB;
        this.storageGB = storageGB;
        setCategory("Laptops");
    }

    @Override public String getCategoryLabel() { return "Laptops"; }
    @Override public String getCategoryColor() { return "#C0392B"; }

    public String getProcessor() { return processor; }
    public void setProcessor(String processor) { this.processor = processor; }
    public int getRamGB() { return ramGB; }
    public void setRamGB(int ramGB) { this.ramGB = ramGB; }
    public int getStorageGB() { return storageGB; }
    public void setStorageGB(int storageGB) { this.storageGB = storageGB; }
}*/

package com.inventory.model.product;
public class Laptop extends Product {
private static final long serialVersionUID = 1L;
private String processor;
private int ramGB;
private int storageGB;
public Laptop() {}
public Laptop(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String imageEmoji,
String description, String processor, int ramGB, int storageGB)
{
super(id, name, company, productTag, price, quantity, weightKg,
imageEmoji, description);
this.processor = processor;
this.ramGB = ramGB;
this.storageGB = storageGB;
setCategory("Laptops");
}
@Override public String getCategoryLabel() { return "Laptops"; }
@Override public String getCategoryColor() { return "#C0392B"; }
public String getProcessor() { return processor; }
public void setProcessor(String processor) { this.processor = processor; }
public int getRamGB() { return ramGB; }
public void setRamGB(int ramGB) { this.ramGB = ramGB; }
public int getStorageGB() { return storageGB; }
public void setStorageGB(int storageGB) { this.storageGB = storageGB; }
}   
