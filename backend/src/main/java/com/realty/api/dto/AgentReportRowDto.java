package com.realty.api.dto;

import java.time.LocalDate;

/**
 * One row of an agent's sales or rentals report, as required by the
 * spec's Office interface: "sale dates, property details and selling
 * price" / "properties given on rent, for what amount, in which area, when".
 */
public class AgentReportRowDto {
    private String transactionId;
    private LocalDate dealDate;
    private int propertyId;
    private String address;
    private String locality;
    private Long salePrice;
    private Integer monthlyRent;
    private String clientName;

    public AgentReportRowDto() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDate getDealDate() { return dealDate; }
    public void setDealDate(LocalDate dealDate) { this.dealDate = dealDate; }

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }

    public Long getSalePrice() { return salePrice; }
    public void setSalePrice(Long salePrice) { this.salePrice = salePrice; }

    public Integer getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(Integer monthlyRent) { this.monthlyRent = monthlyRent; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
}
