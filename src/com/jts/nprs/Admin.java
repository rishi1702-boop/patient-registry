package com.jts.nprs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Admin {
    private Connection conn;
    Scanner sc = new Scanner(System.in);

    public Admin(Connection conn) {
        this.conn = conn;
    }

    // Add a new user
    public void addUser() throws SQLException {
        System.out.print("Enter Username: ");
        String username = sc.next();

        System.out.print("Enter Password: ");
        String password = sc.next();

        System.out.print("Enter Role (admin/user): ");
        String role = sc.next();

        String query = "insert into users(username, password, role) values (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            if (ps.executeUpdate() > 0) {
                System.out.println("User added successfully.");
            } else {
                System.out.println("Failed to add user.");
            }
        }
    }

    // View all appointments
    public void viewAppointments() throws SQLException {
        String query = "select * from appointments";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("Appointments details:");

                while (rs.next()) {
                    int id = rs.getInt("id");
                    int patientId = rs.getInt("patient_id");
                    int doctorId = rs.getInt("doctor_id");
                    String appointmentDate = rs.getString("appointment_date");

                    System.out.println("Appointment ID: " + id);
                    System.out.println("Patient ID: " + patientId);
                    System.out.println("Doctor ID: " + doctorId);
                    System.out.println("Appointment Date: " + appointmentDate);
                }
            }
        }
    }

    // Delete a user
    public void deleteUser() throws SQLException {
        System.out.print("Enter User ID to delete: ");
        int userId = sc.nextInt();

        String query = "delete from users where id = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);

            if (ps.executeUpdate() > 0) {
                System.out.println("User deleted successfully.");
            } else {
                System.out.println("Failed to delete user.");
            }
        }
    }
}
