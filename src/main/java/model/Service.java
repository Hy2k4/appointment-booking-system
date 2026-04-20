package model;

import java.io.Serializable;

public class Service implements Serializable {
    private String name;
    private String description;
    private int duration;
    private double price;

    public Service(String name, String description, int duration, double price) {
        this.name = name;
        this.description = description;
        this.duration = duration;
        this.price = price;
    }

    public String getName() { return name; }

    @Override
    public String toString() {
        return name + " - " + description + " (" + duration + " minute) - $" + price;
    }
    
    public int getDuration() {
        return duration;
    }
}