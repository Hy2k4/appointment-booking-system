package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.*;
import manager.DBConnection;

public class AppointmentDAO {
    
    private static final Object LOCK = new Object();
    
    public boolean isConflict(LocalDateTime time, int duration) {
        String sql = """
            SELECT 1 FROM appointments a
            JOIN services s ON a.service_id = s.id
            WHERE a.status != 'CANCELLED'
            AND (
                (? BETWEEN a.appointment_time AND DATEADD(MINUTE, s.duration, a.appointment_time))
                OR
                (DATEADD(MINUTE, ?, ?) BETWEEN a.appointment_time AND DATEADD(MINUTE, s.duration, a.appointment_time))
            )
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(time));
            ps.setInt(2, duration);
            ps.setTimestamp(3, Timestamp.valueOf(time));

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =============================
    // INSERT APPOINTMENT
    // =============================
    public void insert(Appointment a, int serviceId) {

        synchronized (LOCK) {

            Connection conn = null;

            try {
                conn = DBConnection.getConnection();

                // Tắt auto commit để dùng transaction
                conn.setAutoCommit(false);

                // =========================
                // 1. CHECK CONFLICT (atomic)
                // =========================
                String checkSql = """
                    SELECT 1 FROM appointments a
                    JOIN services s ON a.service_id = s.id
                    WHERE a.status != 'CANCELLED'
                    AND (
                        (? BETWEEN a.appointment_time AND DATEADD(MINUTE, s.duration, a.appointment_time))
                        OR
                        (DATEADD(MINUTE, ?, ?) BETWEEN a.appointment_time AND DATEADD(MINUTE, s.duration, a.appointment_time))
                    )
                """;

                PreparedStatement checkPs = conn.prepareStatement(checkSql);
                checkPs.setTimestamp(1, Timestamp.valueOf(a.getTime()));
                checkPs.setInt(2, a.getService().getDuration());
                checkPs.setTimestamp(3, Timestamp.valueOf(a.getTime()));

                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {
                    System.out.println("❌ Conflict (atomic check)");
                    conn.rollback();
                    return;
                }

                // =========================
                // 2. INSERT
                // =========================
                String insertSql = """
                    INSERT INTO appointments(customer_name, email, appointment_time, status, service_id)
                    VALUES (?, ?, ?, ?, ?)
                """;

                PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setString(1, a.getCustomerName());
                insertPs.setString(2, a.getEmail());
                insertPs.setTimestamp(3, Timestamp.valueOf(a.getTime()));
                insertPs.setString(4, a.getStatus().name());
                insertPs.setInt(5, serviceId);

                insertPs.executeUpdate();

                // =========================
                // 3. COMMIT
                // =========================
                conn.commit();

                System.out.println("✔ Insert success (atomic)");

                // =========================
                // 4. BACKUP FILE
                // =========================
                List<Appointment> list = getAll();
                manager.FileUtil.save(list);

            } catch (Exception e) {

                try {
                    if (conn != null) conn.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

                e.printStackTrace();

            } finally {
                try {
                    if (conn != null) conn.setAutoCommit(true);
                    if (conn != null) conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // =============================
    // LẤY DANH SÁCH APPOINTMENT
    // =============================
    public List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();

        String sql = """
            SELECT a.id, a.customer_name, a.email, a.appointment_time, a.status,
                   s.name AS service_name
            FROM appointments a
            JOIN services s ON a.service_id = s.id
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Service s = new Service(
                    rs.getString("service_name"),
                    "", 0, 0
                );

                Appointment a = new Appointment(
                    rs.getString("customer_name"),
                    rs.getString("email"),
                    rs.getTimestamp("appointment_time").toLocalDateTime(),
                    s
                );
                a.setId(rs.getInt("id"));
                a.setStatus(Status.valueOf(rs.getString("status")));
                list.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    
    public void updateStatus(int id, String status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
}