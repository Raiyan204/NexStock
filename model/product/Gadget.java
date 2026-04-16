/*package com.inventory.model.product;
import java.io.Serializable;

public class Gadget extends Product {
    private static final long serialVersionUID = 1L;
    private String connectivity; // e.g. Bluetooth, WiFi, USB

    public Gadget() {}

    public Gadget(String id, String name, String company, String productTag,
                  double price, int quantity, double weightKg, String imageEmoji,
                  String description, String connectivity) {
        super(id, name, company, productTag, price, quantity, weightKg, imageEmoji, description);
        this.connectivity = connectivity;
        setCategory("Gadgets");
    }

    @Override public String getCategoryLabel() { return "Gadgets"; }
    @Override public String getCategoryColor() { return "#E67E22"; }

    public String getConnectivity() { return connectivity; }
    public void setConnectivity(String connectivity) { this.connectivity = connectivity; }
}*/

package com.inventory.model.product;
public class Gadget extends Product {
private static final long serialVersionUID = 1L;
private String connectivity; // e.g. Bluetooth, WiFi, USB
public Gadget() {}
public Gadget(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String imageEmoji,
String description, String connectivity) {
super(id, name, company, productTag, price, quantity, weightKg,
imageEmoji, description);
this.connectivity = connectivity;
setCategory("Gadgets");
}
@Override public String getCategoryLabel() { return "Gadgets"; }
@Override public String getCategoryColor() { return "#E67E22"; }
public String getConnectivity() { return connectivity; }
public void setConnectivity(String connectivity) { this.connectivity = connectivity; }
}   