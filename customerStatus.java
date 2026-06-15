package ooppd;

import java.awt.*;
import java.sql.*; 
import javax.swing.*;
import javax.swing.border.LineBorder;

public class customerStatus extends JFrame {

    private DefaultListModel<String> toShipModel;
    private DefaultListModel<String> transitModel;
    private DefaultListModel<String> completedModel;
    
    private final Color COLOR_BG = new Color(245, 245, 247);           
    private final Color COLOR_PANEL_BG = Color.WHITE;    
    private final Color COLOR_AMBER = new Color(225, 150, 0);      
    private final Color COLOR_TEXT_DARK = new Color(40, 40, 40); 

    public customerStatus(DefaultListModel<String> toShip, 
                          DefaultListModel<String> transit, 
                          DefaultListModel<String> completed) {
        
        this.toShipModel = toShip;
        this.transitModel = transit;
        this.completedModel = completed;

        setTitle("Customer Order Tracking Panel");
        setSize(950, 520); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        setupUI();
        loadOrdersFromDatabase();
        setLocationRelativeTo(null);
    }

    private void loadOrdersFromDatabase() {
        String query = "SELECT order_id, status FROM orders";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            toShipModel.clear();
            transitModel.clear();
            completedModel.clear();

            while (rs.next()) {
                String orderInfo = rs.getString("order_id");
                String status = rs.getString("status");

                if ("Pending".equals(status)) {
                    toShipModel.addElement(orderInfo);
                } else if ("In Transit".equals(status)) {
                    transitModel.addElement(orderInfo);
                } else if ("Completed".equals(status)) {
                    completedModel.addElement(orderInfo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel yellowHeaderPanel = new JPanel(new BorderLayout(10, 10));
        yellowHeaderPanel.setBackground(COLOR_AMBER);
        yellowHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("CUSTOMER PANEL");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        yellowHeaderPanel.add(titleLabel, BorderLayout.WEST);
        mainPanel.add(yellowHeaderPanel, BorderLayout.NORTH);

        JPanel splitGrid = new JPanel(new GridLayout(1, 3, 20, 0));
        splitGrid.setOpaque(false);
        
        splitGrid.add(createColumn("Pending Shipment", toShipModel));
        splitGrid.add(createColumn("In Transit", transitModel));
        splitGrid.add(createColumn("Completed", completedModel));
        
        mainPanel.add(splitGrid, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createColumn(String title, DefaultListModel<String> model) {
        JPanel column = new JPanel(new BorderLayout(5, 12));
        column.setBackground(COLOR_PANEL_BG);
        column.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_AMBER, 1, true), 
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        column.add(label, BorderLayout.NORTH);
        
        column.add(new JScrollPane(createStyledList(model)), BorderLayout.CENTER);
        return column;
    }

    private JList<String> createStyledList(DefaultListModel<String> model) {
        JList<String> list = new JList<>(model);
        list.setBackground(Color.WHITE);
        list.setForeground(COLOR_TEXT_DARK);
        list.setSelectionBackground(new Color(240, 240, 240));
        list.setSelectionForeground(COLOR_TEXT_DARK);
        list.setFont(new Font("SansSerif", Font.PLAIN, 12));
        list.setFixedCellHeight(28);
        return list;
    }
}