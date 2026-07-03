package com.realty.api.model;

import java.time.LocalDate;

public class Property {
    private int propertyId;
    private String address;
    private String locality;
    private String city;
    private Integer yearBuild;
    private LocalDate listingDate;
    private String status;       // Available, Sold, Rented
    private Integer bedrooms;
    private Integer size;
    private String ownerName;
    private Integer agentId;
    private Long price;          // sale price or monthly rent, see listingType
    private String listingType;  // sale | rent

    // Convenience field populated by joined queries (not a column)
    private String agentName;

    public Property() {}

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Integer getYearBuild() { return yearBuild; }
    public void setYearBuild(Integer yearBuild) { this.yearBuild = yearBuild; }

    public LocalDate getListingDate() { return listingDate; }
    public void setListingDate(LocalDate listingDate) { this.listingDate = listingDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public Integer getAgentId() { return agentId; }
    public void setAgentId(Integer agentId) { this.agentId = agentId; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public String getListingType() { return listingType; }
    public void setListingType(String listingType) { this.listingType = listingType; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
}
