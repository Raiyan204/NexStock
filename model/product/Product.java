/*package com.inventory.model.product;
import java.io.Serializable;

public abstract class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String company;
    private String productTag;
    private double price;
    private int quantity;
    private double weightKg;
    private String imageEmoji;
    private String description;
    private String category;

    public Product() {}

    public Product(String id, String name, String company, String productTag,
                   double price, int quantity, double weightKg, String imageEmoji, String description) {
        this.id = id;
        this.name = name;
        this.company = company;
        this.productTag = productTag;
        this.price = price;
        this.quantity = quantity;
        this.weightKg = weightKg;
        this.imageEmoji = imageEmoji;
        this.description = description;
    }

    public abstract String getCategoryLabel();
    public abstract String getCategoryColor();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getProductTag() { return productTag; }
    public void setProductTag(String productTag) { this.productTag = productTag; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    public String getImageEmoji() { return imageEmoji; }
    public void setImageEmoji(String imageEmoji) { this.imageEmoji = imageEmoji; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
*/

package com.inventory.model.product;
import java.io.Serializable;
public abstract class Product implements Serializable {
private static final long serialVersionUID = 1L;
private String id;
private String name;
private String company;
private String productTag;
private double price;
private int quantity;
private double weightKg;
private String imageEmoji;
private String description;
private String category;
public Product() {}
public Product(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String
imageEmoji, String description) {
this.id = id;
this.name = name;
this.company = company;
this.productTag = productTag;
this.price = price;
this.quantity = quantity;
this.weightKg = weightKg;
this.imageEmoji = imageEmoji;
this.description = description;
}
public abstract String getCategoryLabel();
public abstract String getCategoryColor();
public String getId() { return id; }
public void setId(String id) { this.id = id; }
public String getName() { return name; }
public void setName(String name) { this.name = name; }
public String getCompany() { return company; }
public void setCompany(String company) { this.company = company; }
public String getProductTag() { return productTag; }
public void setProductTag(String productTag) { this.productTag = productTag;
}
public double getPrice() { return price; }
public void setPrice(double price) { this.price = price; }
public int getQuantity() { return quantity; }
public void setQuantity(int quantity) { this.quantity = quantity; }
public double getWeightKg() { return weightKg; }
public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
public String getImageEmoji() { return imageEmoji; }
public void setImageEmoji(String imageEmoji) { this.imageEmoji = imageEmoji;
}

public String getDescription() { return description; }
public void setDescription(String description) { this.description =
description; }
public String getCategory() { return category; }
public void setCategory(String category) { this.category = category; }
}   