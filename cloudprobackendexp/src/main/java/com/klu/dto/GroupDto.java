package com.klu.dto;

import java.util.*;

public class GroupDto {
    private Long id;
    private String name;
    private List<MemberDto> members = new ArrayList<>();
    private List<ExpenseDto> expenses = new ArrayList<>();

    public GroupDto(){}
    public GroupDto(Long id, String name){ this.id = id; this.name = name; }
    // getters/setters...
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id; }
    public String getName(){ return name; }
    public void setName(String name){ this.name = name; }
    public List<MemberDto> getMembers(){ return members; }
    public List<ExpenseDto> getExpenses(){ return expenses; }
}
