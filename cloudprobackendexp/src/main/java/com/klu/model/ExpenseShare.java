package com.klu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "expense_shares")
public class ExpenseShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference back to expense
    @ManyToOne
    @JoinColumn(name = "expense_id")
    @JsonIgnore   // ❗ Prevent infinite recursion
    private Expense expense;

    // Member who owes this amount
    @ManyToOne
    @JoinColumn(name = "member_id")
    private GroupMember member;

    private Double amount;

    public ExpenseShare() {}

    public ExpenseShare(Expense expense, GroupMember member, Double amount) {
        this.expense = expense;
        this.member = member;
        this.amount = amount;
    }

    // -------------------
    // GETTERS / SETTERS
    // -------------------

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Expense getExpense() { return expense; }

    public void setExpense(Expense expense) { this.expense = expense; }

    public GroupMember getMember() { return member; }

    public void setMember(GroupMember member) { this.member = member; }

    public Double getAmount() { return amount; }

    public void setAmount(Double amount) { this.amount = amount; }
}
