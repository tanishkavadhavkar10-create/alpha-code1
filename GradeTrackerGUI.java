import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class GradeTrackerGUI extends JFrame {
    private GradeManager manager;
    private JTextField nameField;
    private JTextField gradeField;
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JLabel statTotalLabel, statAvgLabel, statHighLabel, statLowLabel;

    public GradeTrackerGUI() {
        manager = new GradeManager();
        setTitle("Student Grade Tracker");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        
        // Auto-load if file exists
        try {
            manager.loadFromFile("grades.txt");
            refreshTable();
            updateStatistics();
        } catch (IOException e) {
            // Ignore if file doesn't exist yet
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));

        // --- TOP PANEL: Input ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Add New Student"));

        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField(15);
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Grade (0-100):"));
        gradeField = new JTextField(5);
        inputPanel.add(gradeField);

        JButton addButton = new JButton("Add Student");
        addButton.addActionListener(e -> addStudent());
        inputPanel.add(addButton);

        add(inputPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Table ---
        String[] columns = {"Name", "Grade", "Letter Grade"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getTableHeader().setReorderingAllowed(false);
        studentTable.setRowHeight(25);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Student Records"));
        add(scrollPane, BorderLayout.CENTER);

        // --- RIGHT PANEL: Action Buttons ---
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        Dimension btnSize = new Dimension(160, 35);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteBtn.setMaximumSize(btnSize);
        deleteBtn.addActionListener(e -> deleteSelectedStudent());

        JButton clearBtn = new JButton("Clear All");
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearBtn.setMaximumSize(btnSize);
        clearBtn.addActionListener(e -> clearAllData());

        JButton sortNameBtn = new JButton("Sort by Name");
        sortNameBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sortNameBtn.setMaximumSize(btnSize);
        sortNameBtn.addActionListener(e -> sortByName());

        JButton sortGradeBtn = new JButton("Sort by Grade");
        sortGradeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sortGradeBtn.setMaximumSize(btnSize);
        sortGradeBtn.addActionListener(e -> sortByGrade());

        JButton saveBtn = new JButton("Save Data");
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setMaximumSize(btnSize);
        saveBtn.addActionListener(e -> saveData());

        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(deleteBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(clearBtn);
        rightPanel.add(Box.createVerticalStrut(40));
        rightPanel.add(sortNameBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(sortGradeBtn);
        rightPanel.add(Box.createVerticalStrut(40));
        rightPanel.add(saveBtn);
        rightPanel.add(Box.createVerticalGlue());

        add(rightPanel, BorderLayout.EAST);

        // --- BOTTOM PANEL: Statistics ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Overall Statistics"));

        statTotalLabel = new JLabel("Total Students: 0", SwingConstants.CENTER);
        statAvgLabel = new JLabel("Average Grade: 0.00", SwingConstants.CENTER);
        statHighLabel = new JLabel("Highest Grade: 0.00", SwingConstants.CENTER);
        statLowLabel = new JLabel("Lowest Grade: 0.00", SwingConstants.CENTER);

        Font statFont = new Font("SansSerif", Font.BOLD, 15);
        statTotalLabel.setFont(statFont);
        statAvgLabel.setFont(statFont);
        statHighLabel.setFont(statFont);
        statLowLabel.setFont(statFont);

        statsPanel.add(statTotalLabel);
        statsPanel.add(statAvgLabel);
        statsPanel.add(statHighLabel);
        statsPanel.add(statLowLabel);

        add(statsPanel, BorderLayout.SOUTH);
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String gradeStr = gradeField.getText().trim();

        if (name.isEmpty() || gradeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and grade.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double grade = Double.parseDouble(gradeStr);
            if (grade < 0 || grade > 100) {
                JOptionPane.showMessageDialog(this, "Grade must be between 0 and 100.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            manager.addStudent(new Student(name, grade));
            nameField.setText("");
            gradeField.setText("");
            refreshTable();
            updateStatistics();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric grade.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this student?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.removeStudent(selectedRow);
                refreshTable();
                updateStatistics();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearAllData() {
        if (manager.getStudents().isEmpty()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear all data?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.clearAll();
            refreshTable();
            updateStatistics();
        }
    }

    private void sortByName() {
        manager.sortByName();
        refreshTable();
    }

    private void sortByGrade() {
        manager.sortByGrade();
        refreshTable();
    }

    private void saveData() {
        try {
            manager.saveToFile("grades.txt");
            JOptionPane.showMessageDialog(this, "Data saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0); // clear existing
        for (Student s : manager.getStudents()) {
            Object[] row = {s.getName(), String.format("%.2f", s.getGrade()), s.getLetterGrade()};
            tableModel.addRow(row);
        }
    }

    private void updateStatistics() {
        int total = manager.getStudents().size();
        if (total == 0) {
            statTotalLabel.setText("Total Students: 0");
            statAvgLabel.setText("Average Grade: 0.00");
            statHighLabel.setText("Highest Grade: 0.00");
            statLowLabel.setText("Lowest Grade: 0.00");
        } else {
            statTotalLabel.setText("Total Students: " + total);
            statAvgLabel.setText(String.format("Average Grade: %.2f", manager.getAverageGrade()));
            statHighLabel.setText(String.format("Highest Grade: %.2f", manager.getHighestGrade()));
            statLowLabel.setText(String.format("Lowest Grade: %.2f", manager.getLowestGrade()));
        }
    }

    public static void main(String[] args) {
        // Build the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Feel free to use the system look and feel for native appearance
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Ignore if it fails
            }
            GradeTrackerGUI app = new GradeTrackerGUI();
            app.setVisible(true);
        });
    }
}
