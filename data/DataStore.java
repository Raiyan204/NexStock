package com.inventory.data;

import com.inventory.model.DeliveryRecord;
import com.inventory.model.User;
import com.inventory.model.product.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataStore {
    private static DataStore instance;
    private static final String DATA_DIR       = System.getProperty("user.home") + "/.nexstock";
    private static final String USERS_FILE     = DATA_DIR + "/users.dat";
    private static final String PRODUCTS_FILE  = DATA_DIR + "/products.dat";
    private static final String DELIVERIES_FILE= DATA_DIR + "/deliveries.dat";

    private List<User>           users      = new ArrayList<>();
    private List<Product>        products   = new ArrayList<>();
    private List<DeliveryRecord> deliveries = new ArrayList<>();

    private DataStore() {}

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    public void initialize() {
        try { Files.createDirectories(Paths.get(DATA_DIR)); } catch (IOException e) { e.printStackTrace(); }
        loadAll();
        if (users.isEmpty())    seedAdmin();
        if (products.isEmpty()) seedProducts();
    }

    private void seedAdmin() {
        users.add(new User("admin", hashPassword("admin123"), User.Role.ADMIN));
        saveUsers();
    }

    private void seedProducts() {
        products.add(new Phone("P001","iPhone 15 Pro","Apple","flagship-phone",1199.99,25,0.19,"📱","6.1 Super Retina XDR, A17 Pro chip","iOS",256));
        products.add(new Phone("P002","Galaxy S24 Ultra","Samsung","flagship-phone",1299.99,18,0.22,"📱","6.8 Dynamic AMOLED, Snapdragon 8 Gen 3","Android",512));
        products.add(new Phone("P003","Pixel 8 Pro","Google","ai-phone",999.99,30,0.21,"📱","6.7 LTPO OLED, Tensor G3","Android",128));
        products.add(new Phone("P004","OnePlus 12","OnePlus","performance-phone",799.99,22,0.22,"📱","6.82 ProXDR, Snapdragon 8 Gen 3","Android",256));
        products.add(new Laptop("L001","MacBook Pro 14","Apple","pro-laptop",1999.99,12,1.55,"💻","M3 Pro chip, 18GB RAM, Liquid Retina XDR","Apple M3 Pro",18,512));
        products.add(new Laptop("L002","ThinkPad X1 Carbon","Lenovo","business-laptop",1499.99,15,1.12,"💻","Intel Core Ultra 7, 16GB RAM, 4K OLED","Intel Core Ultra 7",16,512));
        products.add(new Laptop("L003","Dell XPS 15","Dell","creator-laptop",1749.99,10,1.86,"💻","Intel i9-13900H, 32GB RAM, OLED touch","Intel i9-13900H",32,1024));
        products.add(new Laptop("L004","ASUS ROG Zephyrus","ASUS","gaming-laptop",1599.99,8,1.99,"💻","Ryzen 9 7940HS, RTX 4070, 240Hz","AMD Ryzen 9",32,1024));
        products.add(new Electronics("E001","Sony WH-1000XM5","Sony","noise-cancelling",349.99,40,0.25,"🎧","Industry-leading ANC, 30hr battery",24));
        products.add(new Electronics("E002","LG C3 OLED 55","LG","premium-tv",1299.99,5,17.5,"📺","4K OLED evo, 120Hz, G-Sync, Dolby Vision",36));
        products.add(new Electronics("E003","Canon EOS R6 Mark II","Canon","mirrorless-camera",2499.99,7,0.67,"📷","24.2MP FF CMOS, 6K RAW, 40fps burst",24));
        products.add(new Electronics("E004","Bose SoundLink Max","Bose","portable-speaker",399.99,35,0.9,"🔊","360 surround sound, 20hr battery, IP67",12));
        products.add(new Gadget("G001","Apple Watch Ultra 2","Apple","smartwatch",799.99,20,0.06,"⌚","49mm Titanium, GPS, Cellular, 60hr battery","Bluetooth, WiFi, LTE"));
        products.add(new Gadget("G002","DJI Mini 4 Pro","DJI","drone",759.99,10,0.29,"🚁","4K/60fps, 3-axis gimbal, 34min flight","WiFi, OcuSync"));
        products.add(new Gadget("G003","Meta Quest 3","Meta","vr-headset",499.99,14,0.515,"🥽","Mixed Reality, Snapdragon XR2 Gen 2","WiFi, Bluetooth"));
        products.add(new Gadget("G004","GoPro Hero 12 Black","GoPro","action-camera",349.99,28,0.154,"🎥","5.3K/60fps, HyperSmooth 6.0, HDR","WiFi, Bluetooth"));
        products.add(new SmartDevice("S001","Amazon Echo Show 10","Amazon","smart-display",249.99,22,2.57,"🖥","10.1 HD display, 360 motion, Alexa","Alexa"));
        products.add(new SmartDevice("S002","Google Nest Hub Max","Google","smart-hub",229.99,18,0.963,"🖥","10 display, Google Photos, Duo calls","Google"));
        products.add(new SmartDevice("S003","Philips Hue Starter Kit","Philips","smart-lighting",199.99,45,0.8,"💡","3x Color bulbs + Bridge, 16M colors","Alexa"));
        products.add(new SmartDevice("S004","Ring Video Doorbell Pro 2","Ring","smart-security",249.99,25,0.34,"🔔","Head-to-Toe HD, 3D Motion Detection, Alexa","Alexa"));
        saveProducts();
    }

    public List<User> getUsers() { return users; }
    public User findUser(String username) {
        return users.stream().filter(u -> u.getUsername().equals(username)).findFirst().orElse(null);
    }
    public boolean addEmployee(String username, String password) {
        if (findUser(username) != null) return false;
        users.add(new User(username, hashPassword(password), User.Role.EMPLOYEE));
        saveUsers();
        return true;
    }
    public boolean validateLogin(String username, String password) {
        User u = findUser(username);
        return u != null && u.getPasswordHash().equals(hashPassword(password));
    }

    public List<Product> getProducts() { return products; }
    public Product findProduct(String id) {
        return products.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }
    public void updateProductQuantity(String id, int delta) {
        Product p = findProduct(id);
        if (p != null) { p.setQuantity(Math.max(0, p.getQuantity() + delta)); saveProducts(); }
    }

    public List<DeliveryRecord> getDeliveries() { return deliveries; }
    public void addDelivery(DeliveryRecord record) { deliveries.add(0, record); saveDeliveries(); }

    @SuppressWarnings("unchecked")
    private void loadAll() {
        users      = loadList(USERS_FILE);
        products   = loadList(PRODUCTS_FILE);
        deliveries = loadList(DELIVERIES_FILE);
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> loadList(String path) {
        File f = new File(path);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) in.readObject();
        } catch (Exception e) { return new ArrayList<>(); }
    }

    private void saveUsers()      { saveList(users, USERS_FILE); }
    public  void saveProducts()   { saveList(products, PRODUCTS_FILE); }
    private void saveDeliveries() { saveList(deliveries, DELIVERIES_FILE); }

    private void saveList(List<?> list, String path) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(list);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return password; }
    }
}
