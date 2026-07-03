package com.realty.api.dto;

public class AgentPerformanceDto {
    private int agentId;
    private String agentName;
    private Double avgSalePriceInYear; // nullable: agent may have no sales in the requested year
    private Double avgDaysOnMarket;    // nullable: agent may have no closed deals at all

    public AgentPerformanceDto() {}

    public AgentPerformanceDto(int agentId, String agentName, Double avgSalePriceInYear, Double avgDaysOnMarket) {
        this.agentId = agentId;
        this.agentName = agentName;
        this.avgSalePriceInYear = avgSalePriceInYear;
        this.avgDaysOnMarket = avgDaysOnMarket;
    }

    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public Double getAvgSalePriceInYear() { return avgSalePriceInYear; }
    public void setAvgSalePriceInYear(Double avgSalePriceInYear) { this.avgSalePriceInYear = avgSalePriceInYear; }

    public Double getAvgDaysOnMarket() { return avgDaysOnMarket; }
    public void setAvgDaysOnMarket(Double avgDaysOnMarket) { this.avgDaysOnMarket = avgDaysOnMarket; }
}
