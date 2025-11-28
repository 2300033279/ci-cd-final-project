package com.klu.controller;

import com.klu.dto.*;
import com.klu.model.*;
import com.klu.service.GroupService;
import com.klu.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")   // ✅ IMPORTANT
@CrossOrigin(origins = "*")       // ✅ Prevents CORS errors
public class GroupController {

    private final GroupService groupService;
    private final UserService userService;

    public GroupController(GroupService groupService, UserService userService){
        this.groupService = groupService;
        this.userService = userService;
    }

    // ---------------------------------------------------------
    // GET /api/groups
    // ---------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<GroupDto>> list() {
        List<Group> groups = groupService.listAll();
        List<GroupDto> dto = groups.stream()
                .map(this::toDtoSummary)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dto);
    }

    // ---------------------------------------------------------
    // POST /api/groups
    // ---------------------------------------------------------
    @PostMapping
    public ResponseEntity<GroupDto> create(@RequestBody Map<String,String> body,
                                           Principal principal) {
        String name = body.get("name");
        User owner = userService.findByEmail(principal.getName());

        Group g = groupService.createGroup(name, owner.getId());
        return ResponseEntity.ok(toDtoFull(g));
    }

    // ---------------------------------------------------------
    // GET /api/groups/{id}
    // ---------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<GroupDto> details(@PathVariable Long id) {
        Group g = groupService.getGroup(id);
        if (g == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toDtoFull(g));
    }

    // ---------------------------------------------------------
    // POST /api/groups/{id}/members
    // ---------------------------------------------------------
    @PostMapping("/{id}/members")
    public ResponseEntity<MemberDto> addMember(@PathVariable Long id,
                                               @RequestBody Map<String,String> body) {
        String name = body.get("name");
        String email = body.get("email");

        GroupMember gm = groupService.addMember(id, name, email);
        MemberDto md = new MemberDto(gm.getId(), gm.getName(), gm.getEmail());
        return ResponseEntity.ok(md);
    }

    // ---------------------------------------------------------
    // POST /api/groups/{id}/expenses
    // ---------------------------------------------------------
    @PostMapping("/{id}/expenses")
    public ResponseEntity<ExpenseDto> addExpense(@PathVariable Long id,
                                                 @RequestBody ExpenseDto req) {

        Map<Long, Double> sharesMap =
                req.getShares() == null ? Map.of() : req.getShares();

        Expense e = groupService.addExpense(
                id,
                req.getTitle(),
                req.getAmount(),
                req.getPaid_by(),
                req.getSplit_type(),
                sharesMap
        );

        return ResponseEntity.ok(toExpenseDto(e));
    }

    // ---------------------------------------------------------
    // GET /api/groups/{id}/expenses
    // ---------------------------------------------------------
    @GetMapping("/{id}/expenses")
    public ResponseEntity<List<ExpenseDto>> listExpenses(@PathVariable Long id) {

        List<Expense> exps = groupService.listExpenses(id);

        List<ExpenseDto> dto = exps.stream()
                .map(this::toExpenseDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dto);
    }

    // =========================================================
    // Helper Methods (DTO Builders)
    // =========================================================

    private GroupDto toDtoSummary(Group g){
        GroupDto d = new GroupDto(g.getId(), g.getName());
        List<MemberDto> members = g.getMembers().stream()
                .map(m -> new MemberDto(m.getId(), m.getName(), m.getEmail()))
                .collect(Collectors.toList());
        d.getMembers().addAll(members);
        return d;
    }

    private GroupDto toDtoFull(Group g){
        GroupDto d = new GroupDto(g.getId(), g.getName());

        d.getMembers().addAll(g.getMembers().stream()
                .map(m -> new MemberDto(m.getId(), m.getName(), m.getEmail()))
                .collect(Collectors.toList()));

        d.getExpenses().addAll(g.getExpenses().stream()
                .map(this::toExpenseDto)
                .collect(Collectors.toList()));

        return d;
    }

    private ExpenseDto toExpenseDto(Expense e){
        ExpenseDto ed = new ExpenseDto();
        ed.setId(e.getId());
        ed.setTitle(e.getTitle());
        ed.setAmount(e.getAmount());
        ed.setSplit_type(e.getSplitType());

        if (e.getPaidBy() != null) {
            ed.setPaid_by(e.getPaidBy().getId());
            ed.setPaid_by_name(e.getPaidBy().getName());
        }

        Map<Long, Double> shares = new HashMap<>();
        for (ExpenseShare s : e.getShares()){
            shares.put(s.getMember().getId(), s.getAmount());
        }

        ed.setShares(shares);
        return ed;
    }
}
