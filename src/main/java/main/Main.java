package main;

import dao.ServiceDAO;
import dao.AppointmentDAO;
import model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ServiceDAO serviceDAO = new ServiceDAO();
        AppointmentDAO appointmentDAO = new AppointmentDAO();

        while (true) {
            System.out.println("============================");
            System.out.println("1. View service");
            System.out.println("2. Schedule");
            System.out.println("3. View schedule");
            System.out.println("4. Admin - Manage appointment");
            System.out.println("5. Test multi-thread booking");
            System.out.println("0. Exit");
            System.out.println();
            System.out.print("Select: ");

            int choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {

                // =============================
                // VIEW SERVICE
                // =============================
                case 1:
                    List<Service> services = serviceDAO.getAll();

                    System.out.println("============================");
                    for (int i = 0; i < services.size(); i++) {
                        System.out.println(i + ". " + services.get(i));
                    }
                    System.out.println("============================");
                    break;

                // =============================
                // BOOK APPOINTMENT
                // =============================
                case 2:
                    List<Service> serviceList = serviceDAO.getAll();

                    System.out.println("============================");
                    for (int i = 0; i < serviceList.size(); i++) {
                        System.out.println(i + ". " + serviceList.get(i));
                    }

                    System.out.println("============================");
                    System.out.print("Select service: ");
                    int serviceIndex = sc.nextInt();
                    sc.nextLine();

                    if (serviceIndex < 0 || serviceIndex >= serviceList.size()) {
                        System.out.println("❌ Invalid service!");
                        break;
                    }

                    Service selectedService = serviceList.get(serviceIndex);

                    System.out.println("============================");
                    System.out.print("Name: ");
                    String name = sc.nextLine();

                    System.out.println("============================");
                    System.out.print("Email: ");
                    String email = sc.nextLine();

                    System.out.println("============================");
                    System.out.print("Enter time (yyyy-MM-dd HH:mm): ");
                    String input = sc.nextLine();

                    try {
                        LocalDateTime time = LocalDateTime.parse(
                                input,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                        );

                        if (time.isBefore(LocalDateTime.now())) {
                            System.out.println("❌ Cannot book past time!");
                            break;
                        }

                        Appointment a = new Appointment(
                                name,
                                email,
                                time,
                                selectedService
                        );

                        appointmentDAO.insert(a, serviceIndex + 1);

                        System.out.println("============================");
                        System.out.println("👉 Check result above (success or conflict)");

                    } catch (Exception e) {
                        System.out.println("============================");
                        System.out.println("❌ Wrong date format!");
                    }

                    break;

                // =============================
                // VIEW APPOINTMENTS
                // =============================
                case 3:
                    List<Appointment> list = appointmentDAO.getAll();

                    System.out.println("============================");
                    for (int i = 0; i < list.size(); i++) {
                        System.out.println(i + ". " + list.get(i));
                    }
                    System.out.println("============================");
                    break;

                // =============================
                // ADMIN UPDATE STATUS
                // =============================
                case 4:
                    List<Appointment> adminList = appointmentDAO.getAll();

                    System.out.println("============================");
                    for (int i = 0; i < adminList.size(); i++) {
                        System.out.println(i + ". " + adminList.get(i));
                    }

                    System.out.println("============================");
                    System.out.print("Select appointment: ");
                    int appIndex = sc.nextInt();
                    sc.nextLine();

                    if (appIndex < 0 || appIndex >= adminList.size()) {
                        System.out.println("❌ Invalid selection!");
                        break;
                    }

                    Appointment selectedApp = adminList.get(appIndex);

                    if (selectedApp.getStatus() != Status.PENDING) {
                        System.out.println("❌ Only PENDING can update!");
                        break;
                    }

                    System.out.println("1. Confirm");
                    System.out.println("2. Cancel");
                    System.out.print("Choice: ");
                    int opt = sc.nextInt();
                    sc.nextLine();

                    int realId = selectedApp.getId();

                    if (opt == 1) {
                        appointmentDAO.updateStatus(realId, "CONFIRMED");
                        System.out.println("✅ Confirmed!");
                    } else if (opt == 2) {
                        appointmentDAO.updateStatus(realId, "CANCELLED");
                        System.out.println("✅ Cancelled!");
                    } else {
                        System.out.println("❌ Invalid option!");
                    }

                    break;

                case 5:
                    List<Service> servicesTest = serviceDAO.getAll();

                    if (servicesTest.isEmpty()) {
                        System.out.println("❌ No service found!");
                        break;
                    }

                    Service s = servicesTest.get(0);

                    System.out.println("🚀 Running multi-thread test...");

                    for (int i = 0; i < 5; i++) {
                        new Thread(new manager.BookingTask(appointmentDAO, s, i)).start();
                    }

                    break;    
                    
                case 0:
                    System.out.println("Bye!");
                    System.exit(0);
                    return;
            }
        }
    }
}
