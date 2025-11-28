package com.klu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "group_members")
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference to Group
    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonIgnore     // ❗ Prevent infinite recursion
    private Group group;

    // Optional reference to User
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    @JsonIgnore     // ❗ Optional - prevents recursion issues
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String email;

    public GroupMember() {}

    public GroupMember(Group group, User user, String name, String email) {
        this.group = group;
        this.user = user;
        this.name = name;
        this.email = email;
    }

    // ------------------
    // GETTERS / SETTERS
    // ------------------

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Group getGroup() { return group; }

    public void setGroup(Group group) { this.group = group; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }
}
