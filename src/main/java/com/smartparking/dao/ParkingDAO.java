package com.smartparking.dao;

import com.smartparking.db.DBConnection;
import com.smartparking.model.ParkingRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ParkingDAO {

    /**
     * Finds the first available slot matching the given vehicle type.
     */
    public String findAvailableSlot(String vehicleType) throws SQLException {
        String sql = "SELECT slot_number FROM parking_slots WHERE vehicle_type=? AND status='EMPTY' ORDER BY slot_id LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleType);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("slot_number") : null;
            }
        }
    }

    /**
     * Updates the status of a parking slot (e.g., OCCUPIED or EMPTY).
     */
    public boolean updateSlotStatus(String slotNumber, String status) throws SQLException {
        String sql = "UPDATE parking_slots SET status=? WHERE slot_number=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, slotNumber);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Saves a parking entry/exit record into the database.
     */
    public void saveRecord(ParkingRecord record) throws SQLException {
        String sql = "INSERT INTO parking_records(vehicle_number, vehicle_type, slot_number, entry_time, exit_time, fee) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getVehicleNumber());
            ps.setString(2, record.getVehicleType());
            ps.setString(3, record.getSlotNumber());
            ps.setTimestamp(4, Timestamp.valueOf(record.getEntryTime()));
            ps.setTimestamp(5, record.getExitTime() != null ? Timestamp.valueOf(record.getExitTime()) : null);
            ps.setDouble(6, record.getFee());
            ps.executeUpdate();
        }
    }

    /**
     * Fetches all parking slots and their current statuses.
     */
    public List<String> getAllSlots() throws SQLException {
        List<String> slotList = new ArrayList<>();
        String sql = "SELECT slot_number, vehicle_type, status FROM parking_slots ORDER BY slot_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String slotInfo = String.format("Slot: %-8s | Type: %-6s | Status: %-8s",
                        rs.getString("slot_number"),
                        rs.getString("vehicle_type"),
                        rs.getString("status"));
                slotList.add(slotInfo);
            }
        }
        return slotList;
    }

    /**
     * Seeds initial slots into parking_slots table if it is currently empty.
     */
    public void seedDefaultSlotsIfEmpty() throws SQLException {
        String countSql = "SELECT COUNT(*) FROM parking_slots";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO parking_slots (slot_number, vehicle_type, status) VALUES " +
                        "('B-101', 'BIKE', 'EMPTY'), " +
                        "('B-102', 'BIKE', 'EMPTY'), " +
                        "('C-201', 'CAR', 'EMPTY'), " +
                        "('C-202', 'CAR', 'EMPTY'), " +
                        "('T-301', 'TRUCK', 'EMPTY'), " +
                        "('T-302', 'TRUCK', 'EMPTY')";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.executeUpdate();
                }
            }
        }
    }
}
