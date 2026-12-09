
package attendance;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class AttendanceServer {

    private static final int PORT = 5009;
    private static final AttendanceManager manager =
            new AttendanceManager();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Attendance Server Started...");
            System.out.println("Waiting for client on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client Connected.");

                Thread clientThread = new Thread(() -> handleClient(socket));
                clientThread.start();
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
            Socket client = socket;
            DataInputStream in = new DataInputStream(
                    client.getInputStream());
            DataOutputStream out = new DataOutputStream(
                    client.getOutputStream())
        ) {
            while (true) {
                String request = in.readUTF();
                String[] parts = request.split("\\|", -1);

                String response;

                switch (parts[0]) {
                    case "ADD":
                        if (parts.length >= 3) {
                            response = manager.addStudent(parts[1], parts[2]);
                        } else {
                            response = "Invalid ADD request.";
                        }
                        break;

                    case "EDIT":
                        if (parts.length >= 3) {
                            response = manager.editStudent(parts[1], parts[2]);
                        } else {
                            response = "Invalid EDIT request.";
                        }
                        break;

                    case "DELETE":
                        if (parts.length >= 2) {
                            response = manager.deleteStudent(parts[1]);
                        } else {
                            response = "Invalid DELETE request.";
                        }
                        break;

                    case "MARK":
                        if (parts.length >= 3) {
                            response = manager.markAttendance(
                                    parts[1], parts[2]);
                        } else {
                            response = "Invalid MARK request.";
                        }
                        break;

                    case "VIEW":
                        response = manager.viewAllStudents();
                        break;

                    case "SEARCH":
                        if (parts.length >= 2) {
                            response = manager.searchStudent(parts[1]);
                        } else {
                            response = "Invalid SEARCH request.";
                        }
                        break;

                    case "REPORT":
                        if (parts.length >= 2) {
                            response = manager.attendanceReport(parts[1]);
                        } else {
                            response = "Invalid REPORT request.";
                        }
                        break;

                    default:
                        response = "Invalid request.";
                }

                out.writeUTF(response);
                out.flush();
            }

        } catch (IOException e) {
            System.out.println("Client Disconnected.");
        }
    }
}
