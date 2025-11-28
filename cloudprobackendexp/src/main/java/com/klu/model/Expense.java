package com.klu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private Double amount;

    // who paid
    @ManyToOne
    @JoinColumn(name = "paid_by_member_id")
    private GroupMember paidBy;

    // reference back to group
    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonIgnore   // ❗ prevents infinite recursion
    private Group group;

    @Column(name = "split_type")
    private String splitType; // "equal" or "custom"

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore    // ❗ handled manually in controller DTO
    private List<ExpenseShare> shares = new ArrayList<>();

    public Expense() {}

    public Expense(String title, Double amount, GroupMember paidBy, Group group, String splitType) {
        this.title = title;
        this.amount = amount;
        this.paidBy = paidBy;
        this.group = group;
        this.splitType = splitType;
    }

    // -------------------------------
    // GETTERS & SETTERS
    // -------------------------------
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public Double getAmount() { return amount; }

    public void setAmount(Double amount) { this.amount = amount; }

    public GroupMember getPaidBy() { return paidBy; }

    public void setPaidBy(GroupMember paidBy) { this.paidBy = paidBy; }

    public Group getGroup() { return group; }

    public void setGroup(Group group) { this.group = group; }

    public String getSplitType() { return splitType; }

    public void setSplitType(String splitType) { this.splitType = splitType; }

    public List<ExpenseShare> getShares() { return shares; }
}
