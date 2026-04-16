/*package com.inventory.model.product;
import java.io.Serializable;

public class Phone extends Product {
    private static final long serialVersionUID = 1L;
    private String os;
    private int storageGB;

    public Phone() {}

    public Phone(String id, String name, String company, String productTag,
                 double price, int quantity, double weightKg, String imageEmoji,
                 String description, String os, int storageGB) {
        super(id, name, company, productTag, price, quantity, weightKg, imageEmoji, description);
        this.os = os;
        this.storageGB = storageGB;
        setCategory("Phones");
    }

    @Override public String getCategoryLabel() { return "Phones"; }
    @Override public String getCategoryColor() { return "#8E44AD"; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }
    public int getStorageGB() { return storageGB; }
    public void setStorageGB(int storageGB) { this.storageGB = storageGB; }
}
*/
package com.inventory.model.product;
public class Phone extends Product {
private static final long serialVersionUID = 1L;
private String os;
private int storageGB;
public Phone() {}
public Phone(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String imageEmoji,
String description, String os, int storageGB) {
super(id, name, company, productTag, price, quantity, weightKg,
imageEmoji, description);
this.os = os;
this.storageGB = storageGB;
setCategory("Phones");
}
@Override public String getCategoryLabel() { return "Phones"; }
@Override public String getCategoryColor() { return "#8E44AD"; }
public String getOs() { return os; }
public void setOs(String os) { this.os = os; }
public int getStorageGB() { return storageGB; }
public void setStorageGB(int storageGB) { this.storageGB = storageGB; }
}   