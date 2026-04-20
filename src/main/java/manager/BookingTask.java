package manager;

import dao.AppointmentDAO;
import model.*;

import java.time.LocalDateTime;

public class BookingTask implements Runnable {

    private AppointmentDAO dao;
    private Service service;
    private int index;

    public BookingTask(AppointmentDAO dao, Service service, int index) {
        this.dao = dao;
        this.service = service;
        this.index = index;
    }

    @Override
    public void run() {

        System.out.println("Thread " + index + " START");

        Appointment a = new Appointment(
                "User" + index,
                "user" + index + "@test.com",
                LocalDateTime.now().plusMinutes(1), // cùng thời điểm
                service
        );

        dao.insert(a, 1);

        System.out.println("Thread " + index + " END");
    }
}