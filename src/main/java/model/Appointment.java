package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Appointment implements Serializable {

    private String customerName;
    private String email;
    private LocalDateTime time;
    private Service service;
    private Status status;

    public Appointment(String customerName, String email, LocalDateTime time, Service service) {
        this.customerName = customerName;
        this.email = email;
        this.time = time;
        this.service = service;
        this.status = Status.PENDING;
    }

    // =============================
    // GETTER
    // =============================
    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public Service getService() {
        return service;
    }

    public Status getStatus() {
        return status;
    }
    
    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    // =============================
    // SETTER
    // =============================
    public void setStatus(Status status) {
        this.status = status;
    }

    public void setService(Service service) {
        this.service = service;
    }

    // =============================
    // TO STRING
    // =============================
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String serviceName = (service != null) ? service.getName() : "Unknown";

        return customerName + " | "
                + serviceName + " | "
                + time.format(formatter) + " | "
                + status;
    }
}