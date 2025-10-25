package client;

import model.Candidate;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unchecked")
public class RecruitmentClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    public static List<Candidate> getCandidates() {
        try (Socket s = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            out.writeObject("GET_CANDIDATES");
            Object resp = in.readObject();
            if (resp instanceof List<?>) return (List<Candidate>) resp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public static String addCandidate(Candidate c) {
        try (Socket s = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            out.writeObject("ADD_CANDIDATE");
            out.writeObject(c);
            return (String) in.readObject();

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    public static String updateStatus(int id, String status) {
        try (Socket s = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            out.writeObject("UPDATE_STATUS");
            out.writeInt(id);
            out.writeObject(status);
            return (String) in.readObject();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "ERROR";
    }

    public static String deleteCandidate(int id) {
        try (Socket s = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            out.writeObject("DELETE_CANDIDATE");
            out.writeInt(id);
            return (String) in.readObject();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "ERROR";
    }
}
