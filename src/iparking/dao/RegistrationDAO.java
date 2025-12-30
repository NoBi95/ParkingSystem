/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package iparking.dao;

import java.sql.*;
import java.time.LocalDate;
import iparking.util.DBConnection;

public class RegistrationDAO {

    public void registerVehicle(int userID, int vehicleID) {
    String checkSql = "SELECT COUNT(*) FROM registration WHERE UserID=? AND VehicleID=?";
    String insertSql = "INSERT INTO registration (VehicleID, UserID, DateRegistered) VALUES (?, ?, ?)";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
        
        checkStmt.setInt(1, userID);
        checkStmt.setInt(2, vehicleID);
        ResultSet rs = checkStmt.executeQuery();
        if (rs.next() && rs.getInt(1) > 0) return; // Already registered, skip insert
        
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, vehicleID);
            insertStmt.setInt(2, userID);
            insertStmt.setDate(3, Date.valueOf(LocalDate.now()));
            insertStmt.executeUpdate();
        }
        
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
}

}