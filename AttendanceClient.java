
package attendance;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class AttendanceClient extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JTextArea outputArea;

    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 5009;

    public AttendanceClient() {

        setTitle("Student Attendance Management System");
        setSize(700, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        add(mainPanel);

        JLabel heading = new JLabel(
                "STUDENT ATTENDANCE MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 20));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        inputPanel.add(new JLabel("Student USN / ID:"));
        idField = new JTextField();
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 8, 8));

        JButton addButton = new JButton("Add Student");
        JButton editButton = new JButton("Edit Student");
        JButton deleteButton = new JButton("Delete Student");
        JButton presentButton = new JButton("Mark Present");
        JButton absentButton = new JButton("Mark Absent");
        JButton viewButton = new JButton("View All Records");
        JButton searchButton = new JButton("Search Student");
        JButton reportButton = new JButton("Attendance Report");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(presentButton);
        buttonPanel.add(absentButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(reportButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.CENTER);

        outputArea = new JTextArea(12, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Student Details and Attendance Information"));

        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        // Add Student
        addButton.addActionListener(e -> {
            String id = getID();
            String name = getStudentName();

            if (id.isEmpty() || name.isEmpty()) {
                showMessage("Please enter Student USN and Name.");
                return;
            }

            sendRequest("ADD|" + id + "|" + name);
        });

        // Edit Student
        editButton.addActionListener(e -> {
            String id = getID();
            String name = getStudentName();

            if (id.isEmpty() || name.isEmpty()) {
                showMessage("Please enter Student USN and New Name.");
                return;
            }

            sendRequest("EDIT|" + id + "|" + name);
        });

        // Delete Student
        deleteButton.addActionListener(e -> {
            String id = getID();

            if (id.isEmpty()) {
                showMessage("Please enter Student USN.");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Do you want to delete this student?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                sendRequest("DELETE|" + id);
            }
        });

        // Mark Present
        presentButton.addActionListener(e -> {
            String id = getID();

            if (id.isEmpty()) {
                showMessage("Please enter Student USN.");
                return;
            }

            sendRequest("MARK|" + id + "|PRESENT");
        });

        // Mark Absent
        absentButton.addActionListener(e -> {
            String id = getID();

            if (id.isEmpty()) {
                showMessage("Please enter Student USN.");
                return;
            }

            sendRequest("MARK|" + id + "|ABSENT");
        });

        // View All Records
        viewButton.addActionListener(e -> sendRequest("VIEW"));

        // Search Student
        searchButton.addActionListener(e -> {
            String id = getID();

            if (id.isEmpty()) {
                showMessage("Please enter Student USN.");
                return;
            }

            sendRequest("SEARCH|" + id);
        });

        // Attendance Report
        reportButton.addActionListener(e -> {
            String id = getID();

            if (id.isEmpty()) {
                showMessage("Please enter Student USN.");
                return;
            }

            sendRequest("REPORT|" + id);
        });

        // Clear
        clearButton.addActionListener(e -> {
            idField.setText("");
            nameField.setText("");
            outputArea.setText("");
        });
    }

    private String getID() {
        return idField.getText().trim();
    }

    // Renamed to avoid conflict with JFrame's getName()
    private String getStudentName() {
        return nameField.getText().trim();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void sendRequest(String request) {

        try (
            Socket socket = new Socket(SERVER_IP, PORT);

            DataOutputStream out = new DataOutputStream(
                    socket.getOutputStream());

            DataInputStream in = new DataInputStream(
                    socket.getInputStream())
        ) {

            out.writeUTF(request);
            out.flush();

            String response = in.readUTF();
            outputArea.setText(response);

        } catch (IOException e) {

            outputArea.setText(
                    "Unable to connect to server.\n"
                    + "Please run AttendanceServer first.\n"
                    + "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            AttendanceClient client = new AttendanceClient();
            client.setVisible(true);
        });
    }
}
