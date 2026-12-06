
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DashboardFrame extends JFrame {

    private User user;
    private JTextArea outputArea;

    private DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM-uuuu")
        .withResolverStyle(ResolverStyle.STRICT);

    public DashboardFrame(User user) {

        this.user = user;
        setTitle("Student Assignment Tracker - Dashboard");
        setSize(750, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel heading = new JLabel(
            "Welcome, " + this.user.getName(),
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        mainPanel.add(heading, BorderLayout.NORTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
            new GridLayout(5, 2, 10, 10)
        );
        addButton(buttonPanel, "Add Assignment", e -> addAssignment());
        addButton(buttonPanel, "View Assignments", e -> viewAssignments());
        addButton(buttonPanel, "Update Assignment", e -> updateAssignment());
        addButton(buttonPanel, "Delete Assignment", e -> deleteAssignment());
        addButton(buttonPanel, "Upcoming Assignments", e -> viewUpcoming());
        addButton(buttonPanel, "Overdue Assignments", e -> viewOverdue());
        addButton(buttonPanel, "Search Assignment", e -> searchAssignment());
        addButton(buttonPanel, "Filter by Priority", e -> filterPriority());
        addButton(buttonPanel, "Back to Main Menu", e -> backToMainMenu());
        addButton(buttonPanel, "Logout", e -> logout());

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private void addButton(
        JPanel panel,
        String name,
        java.awt.event.ActionListener action
    ) {
        JButton button = new JButton(name);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.addActionListener(action);
        panel.add(button);
    }

    private void addAssignment() {

        String title = JOptionPane.showInputDialog(
            this, "Enter Assignment Title:"
        );

        if (title == null || title.trim().isEmpty()) return;

        String course = JOptionPane.showInputDialog(
            this, "Enter Course Name:"
        );

        if (course == null || course.trim().isEmpty()) return;

        String dueDate = JOptionPane.showInputDialog(
            this, "Enter Due Date (DD-MM-YYYY):"
        );

        if (dueDate == null) return;

        if (!isValidDate(dueDate)) {
            showMessage("Invalid date! Use DD-MM-YYYY format.");
            return;
        }

        String[] priorities = {"High", "Medium", "Low"};

        String priority = (String) JOptionPane.showInputDialog(
            this,
            "Select Priority:",
            "Priority",
            JOptionPane.QUESTION_MESSAGE,
            null,
            priorities,
            priorities[1]
        );

        if (priority == null) return;

        Assignment assignment = new Assignment(
            title.trim(),
            course.trim(),
            dueDate.trim(),
            priority,
            "Pending"
        );

        FileManager.saveAssignment(assignment);

        showMessage("Assignment added successfully!");
        viewAssignments();
    }

    private void viewAssignments() {

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        outputArea.setText("===== ALL ASSIGNMENTS =====\n\n");

        if (assignments.isEmpty()) {
            outputArea.append("No assignments found.\n");
            return;
        }

        for (int i = 0; i < assignments.size(); i++) {

            Assignment a = assignments.get(i);

            outputArea.append(
                "Assignment " + (i + 1) + "\n" +
                "Title: " + a.getTitle() + "\n" +
                "Course: " + a.getCourse() + "\n" +
                "Due Date: " + a.getDueDate() + "\n" +
                "Priority: " + a.getPriority() + "\n" +
                "Status: " + a.getStatus() + "\n\n"
            );
        }
    }

    private void updateAssignment() {

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        if (assignments.isEmpty()) {
            showMessage("No assignments available!");
            return;
        }

        String[] titles = new String[assignments.size()];

        for (int i = 0; i < assignments.size(); i++) {
            titles[i] = assignments.get(i).getTitle();
        }

        int index = JOptionPane.showOptionDialog(
            this,
            "Select an assignment to update:",
            "Update Assignment",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            titles,
            titles[0]
        );

        if (index == -1) return;

        String[] statuses = {"Pending", "Completed"};

        String status = (String) JOptionPane.showInputDialog(
            this,
            "Select New Status:",
            "Update Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            assignments.get(index).getStatus()
        );

        if (status == null) return;

        assignments.get(index).setStatus(status);

        FileManager.saveAllAssignments(assignments);

        showMessage("Assignment updated successfully!");
        viewAssignments();
    }

    private void deleteAssignment() {

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        if (assignments.isEmpty()) {
            showMessage("No assignments available!");
            return;
        }

        String[] titles = new String[assignments.size()];

        for (int i = 0; i < assignments.size(); i++) {
            titles[i] = assignments.get(i).getTitle();
        }

        int index = JOptionPane.showOptionDialog(
            this,
            "Select an assignment to delete:",
            "Delete Assignment",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            titles,
            titles[0]
        );

        if (index == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this assignment?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            assignments.remove(index);

            FileManager.saveAllAssignments(assignments);

            showMessage("Assignment deleted successfully!");
            viewAssignments();
        }
    }

    private void viewUpcoming() {

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        outputArea.setText(
            "===== UPCOMING ASSIGNMENTS =====\n\n"
        );

        LocalDate today = LocalDate.now();
        boolean found = false;

        for (Assignment a : assignments) {

            if (a.getStatus().equalsIgnoreCase("Pending")) {

                try {
                    LocalDate due =
                        LocalDate.parse(a.getDueDate(), formatter);

                    if (!due.isBefore(today)) {

                        outputArea.append(
                            "Title: " + a.getTitle() + "\n" +
                            "Course: " + a.getCourse() + "\n" +
                            "Due Date: " + a.getDueDate() + "\n\n"
                        );

                        found = true;
                    }

                } catch (DateTimeParseException e) {
                    // Skip invalid dates
                }
            }
        }

        if (!found) {
            outputArea.append("No upcoming assignments found.\n");
        }
    }

    private void viewOverdue() {

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        outputArea.setText(
            "===== OVERDUE ASSIGNMENTS =====\n\n"
        );

        LocalDate today = LocalDate.now();
        boolean found = false;

        for (Assignment a : assignments) {

            if (a.getStatus().equalsIgnoreCase("Pending")) {

                try {
                    LocalDate due =
                        LocalDate.parse(a.getDueDate(), formatter);

                    if (due.isBefore(today)) {

                        outputArea.append(
                            "Title: " + a.getTitle() + "\n" +
                            "Course: " + a.getCourse() + "\n" +
                            "Due Date: " + a.getDueDate() + "\n" +
                            "Priority: " + a.getPriority() + "\n" +
                            "Status: " + a.getStatus() + "\n\n"
                        );

                        found = true;
                    }

                } catch (DateTimeParseException e) {
                    // Skip invalid dates
                }
            }
        }

        if (!found) {
            outputArea.append("No overdue assignments found.\n");
        }
    }

    private void searchAssignment() {

        String[] options = {
            "Search by Title",
            "Search by Course"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            "Choose search option:",
            "Search Assignment",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == -1) return;

        String keyword = JOptionPane.showInputDialog(
            this, "Enter search keyword:"
        );

        if (keyword == null || keyword.trim().isEmpty()) return;

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        outputArea.setText("===== SEARCH RESULTS =====\n\n");

        boolean found = false;

        for (Assignment a : assignments) {

            boolean match;

            if (choice == 0) {
                match = a.getTitle().toLowerCase()
                    .contains(keyword.trim().toLowerCase());
            } else {
                match = a.getCourse().toLowerCase()
                    .contains(keyword.trim().toLowerCase());
            }

            if (match) {

                outputArea.append(
                    "Title: " + a.getTitle() + "\n" +
                    "Course: " + a.getCourse() + "\n" +
                    "Due Date: " + a.getDueDate() + "\n" +
                    "Priority: " + a.getPriority() + "\n" +
                    "Status: " + a.getStatus() + "\n\n"
                );

                found = true;
            }
        }

        if (!found) {
            outputArea.append("No matching assignment found.\n");
        }
    }

    private void filterPriority() {

        String[] priorities = {"High", "Medium", "Low"};

        String priority = (String) JOptionPane.showInputDialog(
            this,
            "Select Priority:",
            "Filter by Priority",
            JOptionPane.QUESTION_MESSAGE,
            null,
            priorities,
            priorities[0]
        );

        if (priority == null) return;

        List<Assignment> assignments =
            FileManager.getAllAssignments();

        outputArea.setText(
            "===== " + priority.toUpperCase() +
            " PRIORITY ASSIGNMENTS =====\n\n"
        );

        boolean found = false;

        for (Assignment a : assignments) {

            if (a.getPriority().equalsIgnoreCase(priority)) {

                outputArea.append(
                    "Title: " + a.getTitle() + "\n" +
                    "Course: " + a.getCourse() + "\n" +
                    "Due Date: " + a.getDueDate() + "\n" +
                    "Status: " + a.getStatus() + "\n\n"
                );

                found = true;
            }
        }

        if (!found) {
            outputArea.append(
                "No assignments found for this priority.\n"
            );
        }
    }

    private boolean isValidDate(String date) {

        try {
            LocalDate.parse(date.trim(), formatter);
            return true;

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void backToMainMenu() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Return to Main Menu?",
            "Back to Main Menu",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }
}

