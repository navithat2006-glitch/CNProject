
package attendance;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class AttendanceManager {

    private static final String STUDENT_FILE = "students.txt";
    private static final String ATTENDANCE_FILE = "attendance.txt";

    public synchronized String addStudent(String id, String name) {
        if (id.isEmpty() || name.isEmpty()) {
            return "Please enter Student USN and Name.";
        }

        Map<String, String> students = readStudents();

        if (students.containsKey(id)) {
            return "Student already exists.\nUSN: " + id
                    + "\nName: " + students.get(id);
        }

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(STUDENT_FILE, true))) {
            bw.write(id + "|" + name);
            bw.newLine();
            return "Student added successfully.\nUSN: " + id
                    + "\nName: " + name;
        } catch (IOException e) {
            return "Error adding student: " + e.getMessage();
        }
    }

    public synchronized String editStudent(String id, String name) {
        Map<String, String> students = readStudents();

        if (!students.containsKey(id)) {
            return "Student not found.\nUSN: " + id;
        }

        String oldName = students.get(id);
        students.put(id, name);

        if (saveStudents(students)) {
            return "Student updated successfully.\n"
                    + "USN: " + id + "\n"
                    + "Old Name: " + oldName + "\n"
                    + "New Name: " + name + "\n"
                    + "Attendance Percentage: "
                    + getPercentage(id) + "%";
        }

        return "Error updating student.";
    }

    public synchronized String deleteStudent(String id) {
        Map<String, String> students = readStudents();

        if (!students.containsKey(id)) {
            return "Student not found.\nUSN: " + id;
        }

        String name = students.get(id);
        double percentage = getPercentage(id);

        students.remove(id);

        if (!saveStudents(students)) {
            return "Error deleting student.";
        }

        removeAttendance(id);

        return "Student deleted successfully.\n"
                + "Name: " + name + "\n"
                + "USN: " + id + "\n"
                + "Attendance Percentage: " + percentage + "%";
    }

    public synchronized String markAttendance(String id, String status) {
        Map<String, String> students = readStudents();

        if (!students.containsKey(id)) {
            return "Student not found.\nUSN: " + id;
        }

        String name = students.get(id);
        String today = LocalDate.now().toString();

        List<String> records = readAttendance();
        boolean updated = false;

        for (int i = 0; i < records.size(); i++) {
            String[] parts = records.get(i).split("\\|");

            if (parts.length == 3
                    && parts[0].equals(id)
                    && parts[1].equals(today)) {
                records.set(i, id + "|" + today + "|" + status);
                updated = true;
                break;
            }
        }

        if (!updated) {
            records.add(id + "|" + today + "|" + status);
        }

        if (!saveAttendance(records)) {
            return "Error saving attendance.";
        }

        return "Attendance marked successfully.\n"
                + "Name: " + name + "\n"
                + "USN: " + id + "\n"
                + "Status: " + status + "\n"
                + "Attendance Percentage: "
                + getPercentage(id) + "%";
    }

    public synchronized String viewAllStudents() {
        Map<String, String> students = readStudents();

        if (students.isEmpty()) {
            return "No student records found.";
        }

        StringBuilder result = new StringBuilder();
        result.append("========== ALL STUDENT RECORDS ==========\n\n");

        for (Map.Entry<String, String> student : students.entrySet()) {
            String id = student.getKey();
            String name = student.getValue();

            result.append("Name: ").append(name).append("\n");
            result.append("USN: ").append(id).append("\n");
            result.append("Attendance Percentage: ")
                    .append(getPercentage(id)).append("%\n");
            result.append("----------------------------------------\n");
        }

        return result.toString();
    }

    public synchronized String searchStudent(String id) {
        Map<String, String> students = readStudents();

        if (!students.containsKey(id)) {
            return "Student not found.\nUSN: " + id;
        }

        String name = students.get(id);

        return "========== STUDENT DETAILS ==========\n"
                + "Name: " + name + "\n"
                + "USN: " + id + "\n"
                + "Attendance Percentage: "
                + getPercentage(id) + "%\n";
    }

    public synchronized String attendanceReport(String id) {
        Map<String, String> students = readStudents();

        if (!students.containsKey(id)) {
            return "Student not found.\nUSN: " + id;
        }

        String name = students.get(id);
        int present = 0;
        int absent = 0;

        for (String record : readAttendance()) {
            String[] parts = record.split("\\|");

            if (parts.length == 3 && parts[0].equals(id)) {
                if (parts[2].equalsIgnoreCase("PRESENT")) {
                    present++;
                } else if (parts[2].equalsIgnoreCase("ABSENT")) {
                    absent++;
                }
            }
        }

        int total = present + absent;
        double percentage = total == 0
                ? 0.0 : (present * 100.0) / total;

        return "========== ATTENDANCE REPORT ==========\n"
                + "Name: " + name + "\n"
                + "USN: " + id + "\n"
                + "Present Days: " + present + "\n"
                + "Absent Days: " + absent + "\n"
                + "Total Classes: " + total + "\n"
                + String.format(Locale.US,
                    "Attendance Percentage: %.2f%%", percentage);
    }

    private double getPercentage(String id) {
        int present = 0;
        int total = 0;

        for (String record : readAttendance()) {
            String[] parts = record.split("\\|");

            if (parts.length == 3 && parts[0].equals(id)) {
                if (parts[2].equalsIgnoreCase("PRESENT")
                        || parts[2].equalsIgnoreCase("ABSENT")) {
                    total++;

                    if (parts[2].equalsIgnoreCase("PRESENT")) {
                        present++;
                    }
                }
            }
        }

        if (total == 0) {
            return 0.0;
        }

        return Math.round((present * 10000.0) / total) / 100.0;
    }

    private Map<String, String> readStudents() {
        Map<String, String> students = new LinkedHashMap<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(STUDENT_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 2);

                if (parts.length == 2) {
                    students.put(parts[0], parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            // The file will be created when the first student is added.
        } catch (IOException e) {
            System.out.println("Error reading students: " + e.getMessage());
        }

        return students;
    }

    private List<String> readAttendance() {
        List<String> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(ATTENDANCE_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                records.add(line);
            }
        } catch (FileNotFoundException e) {
            // The file will be created when attendance is first marked.
        } catch (IOException e) {
            System.out.println("Error reading attendance: " + e.getMessage());
        }

        return records;
    }

    private boolean saveStudents(Map<String, String> students) {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(STUDENT_FILE))) {
            for (Map.Entry<String, String> student : students.entrySet()) {
                bw.write(student.getKey() + "|" + student.getValue());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving students: " + e.getMessage());
            return false;
        }
    }

    private boolean saveAttendance(List<String> records) {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ATTENDANCE_FILE))) {
            for (String record : records) {
                bw.write(record);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving attendance: " + e.getMessage());
            return false;
        }
    }

    private void removeAttendance(String id) {
        List<String> records = readAttendance();
        records.removeIf(record -> {
            String[] parts = record.split("\\|");
            return parts.length == 3 && parts[0].equals(id);
        });
        saveAttendance(records);
    }
}
