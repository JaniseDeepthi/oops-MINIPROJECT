package server;

import database.DBConnection;
import model.Candidate;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecruitmentServer {

    public static void main(String[] args) {
        int port = 5000;
        System.out.println("Starting Recruitment Server on port " + port + " ...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class ClientHandler extends Thread {
    private final Socket socket;

    ClientHandler(Socket s) { this.socket = s; }

    @Override
    public void run() {
        try ( // create ObjectOutputStream first on server side
              ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
              ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            Object request = in.readObject();
            if (!(request instanceof String)) {
                out.writeObject("INVALID_COMMAND");
                return;
            }

            String command = (String) request;
            switch (command) {
                case "GET_CANDIDATES":
                    out.writeObject(fetchCandidates());
                    break;

                case "ADD_CANDIDATE":
                    Object obj = in.readObject();
                    if (obj instanceof Candidate) {
                        addCandidate((Candidate) obj);
                        out.writeObject("OK");
                    } else {
                        out.writeObject("INVALID_DATA");
                    }
                    break;

                case "UPDATE_STATUS":
                    int id = in.readInt();
                    String status = (String) in.readObject();
                    updateStatus(id, status);
                    out.writeObject("OK");
                    break;

                case "DELETE_CANDIDATE":
                    int delId = in.readInt();
                    deleteCandidate(delId);
                    out.writeObject("OK");
                    break;

                default:
                    out.writeObject("UNKNOWN_COMMAND");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private List<Candidate> fetchCandidates() throws SQLException {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Candidate(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("position"),
                        rs.getString("status")
                ));
            }
        }
        return list;
    }

    private void addCandidate(Candidate c) throws SQLException {
        String sql = "INSERT INTO candidates (name, email, position, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPosition());
            ps.setString(4, c.getStatus());
            ps.executeUpdate();
        }
    }

    private void updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE candidates SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private void deleteCandidate(int id) throws SQLException {
        String sql = "DELETE FROM candidates WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
