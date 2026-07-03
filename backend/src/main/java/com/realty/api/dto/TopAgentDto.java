package com.realty.api.dto;

public class TopAgentDto {
    private int agentId;
    private String agentName;
    private long totalSales;
    private int dealCount;

    public TopAgentDto() {}

    public TopAgentDto(int agentId, String agentName, long totalSales, int dealCount) {
        this.agentId = agentId;
        this.agentName = agentName;
        this.totalSales = totalSales;
        this.dealCount = dealCount;
    }

    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public long getTotalSales() { return totalSales; }
    public void setTotalSales(long totalSales) { this.totalSales = totalSales; }

    public int getDealCount() { return dealCount; }
    public void setDealCount(int dealCount) { this.dealCount = dealCount; }
}
