package com.klu.service;

import com.klu.model.*;
import com.klu.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GroupService {

    private final GroupRepository groupRepo;
    private final GroupMemberRepository memberRepo;
    private final ExpenseRepository expenseRepo;
    private final UserRepository userRepo;

    public GroupService(GroupRepository groupRepo,
                        GroupMemberRepository memberRepo,
                        ExpenseRepository expenseRepo,
                        UserRepository userRepo) {

        this.groupRepo = groupRepo;
        this.memberRepo = memberRepo;
        this.expenseRepo = expenseRepo;
        this.userRepo = userRepo;
    }

    // ---------------------------------------------------------
    // GROUP OPERATIONS
    // ---------------------------------------------------------

    public List<Group> listAll() {
        return groupRepo.findAll();
    }

    public Group createGroup(String name, Long ownerId) {
        User owner = userRepo.findById(ownerId).orElseThrow();

        Group g = new Group(name, owner);
        groupRepo.save(g);

        // Add owner as first member
        GroupMember gm = new GroupMember(g, owner, owner.getName(), owner.getEmail());
        memberRepo.save(gm);

        g.getMembers().add(gm); // in-memory update only
        return g;
    }

    public Group getGroup(Long id) {
        return groupRepo.findById(id).orElse(null);
    }

    public GroupMember addMember(Long groupId, String name, String email) {
        Group g = groupRepo.findById(groupId).orElseThrow();

        User user = (email != null && !email.isBlank())
                ? userRepo.findByEmail(email).orElse(null)
                : null;

        GroupMember gm = new GroupMember(g, user, name, email);
        memberRepo.save(gm);

        g.getMembers().add(gm); // add in-memory only
        return gm;
    }

    // ---------------------------------------------------------
    // EXPENSE OPERATIONS
    // ---------------------------------------------------------

    @Transactional
    public Expense addExpense(Long groupId,
                              String title,
                              Double amount,
                              Long paidByMemberId,
                              String splitType,
                              Map<Long, Double> sharesMap) {

        Group g = groupRepo.findById(groupId).orElseThrow();
        GroupMember paidBy = memberRepo.findById(paidByMemberId).orElseThrow();

        String type = (splitType == null) ? "equal" : splitType.toLowerCase();

        Expense expense = new Expense(title, amount, paidBy, g, type);

        // Fetch all members of group
        List<GroupMember> members = memberRepo.findByGroupId(groupId);

        // --------------------------
        // EQUAL SPLIT
        // --------------------------
        if (type.equals("equal")) {
            int count = members.size();
            double each = amount / Math.max(count, 1);

            for (GroupMember m : members) {
                ExpenseShare s = new ExpenseShare(expense, m, each);
                expense.getShares().add(s);
            }
        }

        // --------------------------
        // CUSTOM SPLIT
        // --------------------------
        else {
            for (Map.Entry<Long, Double> entry : sharesMap.entrySet()) {
                GroupMember m = memberRepo.findById(entry.getKey()).orElseThrow();

                ExpenseShare s = new ExpenseShare(expense, m, entry.getValue());
                expense.getShares().add(s);
            }
        }

        // Save once — saves shares too because cascade = ALL
        expenseRepo.save(expense);

        // DO NOT re-save group; expense already contains group_id FK
        g.getExpenses().add(expense); // in-memory only

        return expense;
    }

    public List<Expense> listExpenses(Long groupId) {
        return expenseRepo.findByGroupId(groupId);
    }
}
