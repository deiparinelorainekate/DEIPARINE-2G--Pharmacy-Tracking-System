package com.scc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MedicineDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public boolean addMedicine(int userId, String batchNumber, String name, String category, int quantity, String expirationDate) {
        String sql = "INSERT INTO medicines (batch_number, name, category, quantity, expiration_date, status, added_by) VALUES (?, ?, ?, ?, ?, 'AVAILABLE', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, batchNumber);
            pstmt.setString(2, name);
            pstmt.setString(3, category);
            pstmt.setInt(4, quantity);
            pstmt.setString(5, expirationDate);
            pstmt.setInt(6, userId);

            if (pstmt.executeUpdate() > 0) {
                activityLogDao.logAction(
                        userId,
                        "MEDICINE_ADDED",
                        "Added batch " + batchNumber + " (" + name + ", Qty: " + quantity + ")"
                );
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to add medicine: " + e.getMessage());
        }
        return false;
    }

    public boolean updateMedicineStatus(int userId, String batchNumber, String newStatus) {
        String sql = "UPDATE medicines SET status = ? WHERE batch_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus.toUpperCase());
            pstmt.setString(2, batchNumber);

            if (pstmt.executeUpdate() > 0) {
                activityLogDao.logAction(
                        userId,
                        "BATCH_STATUS_UPDATED",
                        "Updated Batch " + batchNumber + " status to " + newStatus.toUpperCase()
                );
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to update medicine status: " + e.getMessage());
        }
        return false;
    }
}