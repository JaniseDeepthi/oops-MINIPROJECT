package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

public class RecruitmentUI extends JFrame {

    private JTextField idField, nameField, emailField, positionField, statusField;
    private JTextArea displayArea;
    private JButton addBtn, viewBtn, updateBtn, deleteBtn;

    public RecruitmentUI() {
        setTitle("Employee Recruitment Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        Color bgColor = new Color(245, 247, 250);
        Color accent = new Color(60, 120, 200);
        Color panelBg = new Color(255, 255, 255);

        getContentPane().setBackground(bgColor);
        setLayout(new BorderLayout(10, 10));

        // === Header ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(accent);
        headerPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

        JLabel headerLabel = new JLabel("Employee Recruitment Tracker", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // === Input Panel ===
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 12, 10));
        inputPanel.setBackground(panelBg);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        idField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        positionField = new JTextField();
        statusField = new JTextField();

        inputPanel.add(createLabel("ID (for Update/Delete):", labelFont));
        inputPanel.add(setFieldFont(idField, fieldFont));
        inputPanel.add(createLabel("Name:", labelFont));
        inputPanel.add(setFieldFont(nameField, fieldFont));
        inputPanel.add(createLabel("Email:", labelFont));
        inputPanel.add(setFieldFont(emailField, fieldFont));
        inputPanel.add(createLabel("Position:", labelFont));
        inputPanel.add(setFieldFont(positionField, fieldFont));
        inputPanel.add(createLabel("Status:", labelFont));
        inputPanel.add(setFieldFont(statusField, fieldFont));

        // === Button Panel ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(bgColor);

        addBtn = createStyledButton("Add", new Color(70, 130, 180));
        viewBtn = createStyledButton("View All", new Color(34, 139, 34));
        updateBtn = createStyledButton("Update", new Color(255, 165, 0));
        deleteBtn = createStyledButton("Delete", new Color(220, 20, 60));

        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(0, 10));
        topPanel.setBackground(bgColor);
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);

        // === Display Area ===
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        displayArea.setBackground(Color.WHITE);
        displayArea.setBorder(new CompoundBorder(
                new EmptyBorder(10, 10, 10, 10),
                BorderFactory.createLineBorder(new Color(220, 220, 220))
        ));

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(accent),
                "Candidate Records",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                accent
        ));
        add(scrollPane, BorderLayout.SOUTH);

        // === Actions ===
        addBtn.addActionListener(e -> {
            addCandidate();
            viewCandidates();
        });
        viewBtn.addActionListener(e -> viewCandidates());
        updateBtn.addActionListener(e -> {
            updateCandidate();
            viewCandidates();
        });
        deleteBtn.addActionListener(e -> {
            deleteCandidate();
            viewCandidates();
        });
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private JTextField setFieldFont(JTextField field, Font font) {
        field.setFont(font);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hover = bgColor.darker();
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(hover); }
            public void mouseExited(MouseEvent e) { button.setBackground(bgColor); }
        });
        return button;
    }

    private void addCandidate() {
        String name = nameField.getText();
        String email = emailField.getText();
        String position = positionField.getText();
        String status = statusField.getText();

        if (name.isEmpty() || email.isEmpty() || position.isEmpty() || status.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO candidates (name, email, position, status) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, position);
            ps.setString(4, status);
            ps.executeUpdate();
            clearFields();
            JOptionPane.showMessageDialog(this, "Candidate added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void viewCandidates() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM candidates";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-5s %-20s %-25s %-20s %-15s%n", "ID", "Name", "Email", "Position", "Status"));
            sb.append("-------------------------------------------------------------------------------\n");

            while (rs.next()) {
                sb.append(String.format("%-5d %-20s %-25s %-20s %-15s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("position"),
                        rs.getString("status")));
            }
            displayArea.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching candidates: " + ex.getMessage());
        }
    }

    private void updateCandidate() {
        String idText = idField.getText();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter ID to update");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE candidates SET name=?, email=?, position=?, status=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nameField.getText());
            ps.setString(2, emailField.getText());
            ps.setString(3, positionField.getText());
            ps.setString(4, statusField.getText());
            ps.setInt(5, Integer.parseInt(idText));
            ps.executeUpdate();
            clearFields();
            JOptionPane.showMessageDialog(this, "Candidate updated successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteCandidate() {
        String idText = idField.getText();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter ID to delete");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM candidates WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idText));
            ps.executeUpdate();
            clearFields();
            JOptionPane.showMessageDialog(this, "Candidate deleted successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        positionField.setText("");
        statusField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RecruitmentUI().setVisible(true));
    }
}
