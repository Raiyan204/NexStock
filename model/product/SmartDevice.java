/*package com.inventory.model.product;
import java.io.Serializable;

public class SmartDevice extends Product {
    private static final long serialVersionUID = 1L;
    private String voiceAssistant; // Alexa, Google, Siri, None

    public SmartDevice() {}

    public SmartDevice(String id, String name, String company, String productTag,
                       double price, int quantity, double weightKg, String imageEmoji,
                       String description, String voiceAssistant) {
        super(id, name, company, productTag, price, quantity, weightKg, imageEmoji, description);
        this.voiceAssistant = voiceAssistant;
        setCategory("Smart Devices");
    }

    @Override public String getCategoryLabel() { return "Smart Devices"; }
    @Override public String getCategoryColor() { return "#27AE60"; }

    public String getVoiceAssistant() { return voiceAssistant; }
    public void setVoiceAssistant(String v) { this.voiceAssistant = v; }
}*/


package com.inventory.model.product;
public class SmartDevice extends Product {
private static final long serialVersionUID = 1L;
private String voiceAssistant; // Alexa, Google, Siri, None
public SmartDevice() {}
public SmartDevice(String id, String name, String company, String productTag,
double price, int quantity, double weightKg, String
imageEmoji,
String description, String voiceAssistant) {
super(id, name, company, productTag, price, quantity, weightKg,
imageEmoji, description);
this.voiceAssistant = voiceAssistant;
setCategory("Smart Devices");
}
@Override public String getCategoryLabel() { return "Smart Devices"; }
@Override public String getCategoryColor() { return "#27AE60"; }
public String getVoiceAssistant() { return voiceAssistant; }
public void setVoiceAssistant(String v) { this.voiceAssistant = v; }
}