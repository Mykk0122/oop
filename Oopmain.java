package ooppd;

import java.sql.*;
import javax.swing.*;

public class Oopmain {
    public static void main(String[] args) {
        System.out.println("Starting application..."); // Debug
        
        SwingUtilities.invokeLater(() -> {
            DefaultListModel<String> toShip = new DefaultListModel<>();
            DefaultListModel<String> transit = new DefaultListModel<>();
            DefaultListModel<String> completed = new DefaultListModel<>();

            loadAllOrders(toShip, transit, completed);

            adminDispatch adminWindow = new adminDispatch(toShip, transit, completed);
            customerStatus customerWindow = new customerStatus(toShip, transit, completed);

            adminWindow.setVisible(true);
            customerWindow.setVisible(true);
            
            System.out.println("Windows initialized."); // Debug
        }); 
    }

    public static void loadAllOrders(DefaultListModel<String> toShip, DefaultListModel<String> transit, DefaultListModel<String> completed) {
        String query = "SELECT order_id, status FROM orders";
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                String id = rs.getString("order_id");
                String status = rs.getString("status");
                
                if ("Pending".equals(status)) toShip.addElement(id);
                else if ("In Transit".equals(status)) transit.addElement(id);
                else if ("Completed".equals(status)) completed.addElement(id);
            }
            System.out.println("Load complete. Total items found: " + count); // Debug
            
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Could not load data from database!");
            e.printStackTrace(); // This will now show the actual error in the Output window
        }
    }
}