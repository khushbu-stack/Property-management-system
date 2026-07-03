package com.realty.api.model;

public class Agent {
    private int agentId;
    private String name;
    private String phoneNo;

    public Agent() {}

    public Agent(int agentId, String name, String phoneNo) {
        this.agentId = agentId;
        this.name = name;
        this.phoneNo = phoneNo;
    }

    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
}
