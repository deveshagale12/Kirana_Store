package com.example.Kirana_Store;


import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "kirana_users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @Column(unique = true)
    private String email;
    private String password;
    private String address;
    private LocalDate dob;
    private String apiKey;

    // Default Constructor
    public User() {}

    // Parameterized Constructor
    public User(String name, String email, String password, String address, LocalDate dob, String apiKey) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
        this.dob = dob;
        this.apiKey = apiKey;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
}