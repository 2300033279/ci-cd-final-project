package com.klu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "expense_groups")   // ✅ FIXED: avoid MySQL reserved keyword
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Owner (creator)
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore    // ❗ prevents infinite recursion
    private List<GroupMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore    // ❗ prevents infinite recursion
    private List<Expense> expenses = new ArrayList<>();

    public Group() {}

    public Group(String name, User owner) {
        this.name = name;
        this.owner = owner;
    }

    // ------------------
    // GETTERS / SETTERS
    // ------------------

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public User getOwner() { return owner; }

    public void setOwner(User owner) { this.owner = owner; }

    public List<GroupMember> getMembers() { return members; }

    public List<Expense> getExpenses() { return expenses; }
}
