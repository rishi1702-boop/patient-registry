import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.*;

// HTTP Helper Class
class HttpHelper {
    public static String sendPostRequest(String requestUrl, String payload) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = payload.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        try (InputStream is = connection.getInputStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return response.toString();
        }
    }

    public static String sendGetRequest(String requestUrl) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");

        try (InputStream is = connection.getInputStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return response.toString();
        }
    }
}

// PatientInfo Class
class PatientInfo {
    String name;
    int age;
    String gender;
    String healthIssue;

    public PatientInfo(String name, int age, String gender, String healthIssue) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.healthIssue = healthIssue;
    }

    public String toString() {
        return "Name: " + name + ", Age: " + age + ", Gender: " + gender + ", Health Issue: " + healthIssue;
    }
}

// Admin Class
class Admin {
    private String username;
    private String password;

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }
}

// Database Helper Class
class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/patient_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void createTable() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS patients ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "name VARCHAR(255),"
                + "age INT,"
                + "gender VARCHAR(50),"
                + "healthIssue VARCHAR(255)"
                + ")";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTableSQL);
        }
    }

    public static void addPatient(PatientInfo patient) throws SQLException {
        String insertSQL = "INSERT INTO patients (name, age, gender, healthIssue) VALUES (?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, patient.name);
            preparedStatement.setInt(2, patient.age);
            preparedStatement.setString(3, patient.gender);
            preparedStatement.setString(4, patient.healthIssue);
            preparedStatement.executeUpdate();
        }
    }
}

// Patient Registry Management System Class
public class Patient extends JFrame {
    private JTextField nameField;
    private JTextField ageField;
    private JTextField genderField;
    private JTextField healthIssueField;
    private JTextArea outputArea;

    public Patient() {
        setTitle("Patient Registry Management System");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2));

        panel.add(new JLabel("Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Age:"));
        ageField = new JTextField();
        panel.add(ageField);

        panel.add(new JLabel("Gender:"));
        genderField = new JTextField();
        panel.add(genderField);

        panel.add(new JLabel("Health Issue:"));
        healthIssueField = new JTextField();
        panel.add(healthIssueField);

        JButton addButton = new JButton("Add Patient");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addPatient();
            }
        });
        panel.add(addButton);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        
        getContentPane().add(panel, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);

        // Create the patients table if it doesn't exist
        try {
            DatabaseHelper.createTable();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addPatient() {
        String name = nameField.getText();
        int age = Integer.parseInt(ageField.getText());
        String gender = genderField.getText();
        String healthIssue = healthIssueField.getText();

        PatientInfo patient = new PatientInfo(name, age, gender, healthIssue);
        try {
            DatabaseHelper.addPatient(patient);
            outputArea.append(patient.toString() + "\n");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Patient().setVisible(true);
            }
        });
    }
}
