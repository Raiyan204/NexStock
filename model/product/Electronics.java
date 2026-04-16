/*package com.inventory.model.product;
import java.io.Serializable;

public class Electronics extends Product {
    private static final long serialVersionUID = 1L;
    private int warrantyMonths;

    public Electronics() {}

    public Electronics(String id, String name, String company, String productTag,
                       double price, int quantity, double weightKg, String imageEmoji,
                       String description, int warrantyMonths) {
        super(id, name, company, productTag, price, quantity, weightKg, imageEmoji, description);
        this.warrantyMonths = warrantyMonths;
        setCategory("Electronics");
    }

    @Override public String getCategoryLabel() { return "Electronics"; }
    @Override public String getCategoryColor() { return "#4A90D9"; }

    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }
}
*/  
package com.inventory.model.product;
public class Electronics extends Product {
private static final long serialVersionUID = 1L;
private int warrantyMonths;
public Electronics() {}
public Electronics(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String
imageEmoji,
String description, int warrantyMonths) {
super(id, name, company, productTag, price, quantity, weightKg,
imageEmoji, description);
this.warrantyMonths = warrantyMonths;
setCategory("Electronics");
}
@Override public String getCategoryLabel() { return "Electronics"; }
@Override public String getCategoryColor() { return "#4A90D9"; }
public int getWarrantyMonths() { return warrantyMonths; }
public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths =
warrantyMonths; }
}