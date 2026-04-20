package manager;
import java.time.LocalDateTime;
import java.util.*;
import model.*;

public class BookingManager {
    private List<Service> services = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();

    // SERVICE CRUD
    public void addService(Service s) {
        services.add(s);
    }

    public void showServices() {
        System.out.println("============================");
        
        for (int i = 0; i < services.size(); i++) {
            System.out.println(i + ". " + services.get(i));
        }
    }

    public Service getService(int index) {
        return services.get(index);
    }

    // BOOKING
    public boolean isConflict(LocalDateTime time) {
        for (Appointment a : appointments) {
            if (a.getTime().equals(time) && a.getStatus() != Status.CANCELLED) {
                return true;
            }
        }
        return false;
    }

    public void book(Appointment a) {
        appointments.add(a);
    }

    public void showAppointments() {
        for (int i = 0; i < appointments.size(); i++) {
            System.out.println(i + ". " + appointments.get(i));
        }
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}