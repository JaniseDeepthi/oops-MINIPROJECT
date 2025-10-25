package model;

public class Candidate {
    private int id;
    private String name;
    private String email;
    private String position;
    private String status;

    public Candidate(String name, String email, String position, String status) {
        this.name = name;
        this.email = email;
        this.position = position;
        this.status = status;
    }

    public Candidate(int id, String name, String email, String position, String status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.position = position;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPosition() { return position; }
    public String getStatus() { return status; }
}
