package com.klu.dto;

import java.util.Map;
import java.util.HashMap;

public class ExpenseDto {
    private Long id;
    private String title;
    private Double amount;
    private Long paid_by; // member id
    private String paid_by_name;
    private String split_type;
    private Map<Long, Double> shares = new HashMap<>();

    // getters setters
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id; }
    public String getTitle(){ return title; }
    public void setTitle(String title){ this.title = title; }
    public Double getAmount(){ return amount; }
    public void setAmount(Double amount){ this.amount = amount; }
    public Long getPaid_by(){ return paid_by; }
    public void setPaid_by(Long paid_by){ this.paid_by = paid_by; }
    public String getPaid_by_name(){ return paid_by_name; }
    public void setPaid_by_name(String paid_by_name){ this.paid_by_name = paid_by_name; }
    public String getSplit_type(){ return split_type; }
    public void setSplit_type(String split_type){ this.split_type = split_type; }
    public Map<Long, Double> getShares(){ return shares; }
    public void setShares(Map<Long, Double> shares){ this.shares = shares; }
}
