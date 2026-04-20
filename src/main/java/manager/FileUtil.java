package manager;

import model.Appointment;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {

    private static final String FILE_NAME = "appointments.dat";

    public static void save(List<Appointment> list) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            oos.writeObject(list);
            System.out.println("✔ Backup saved!");

        } catch (Exception e) {
            System.out.println("❌ Save file error");
            e.printStackTrace();
        }
    }

    public static List<Appointment> load() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            return (List<Appointment>) ois.readObject();

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}