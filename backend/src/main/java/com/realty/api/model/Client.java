package com.realty.api.model;

public class Client {
    private String clientId;
    private String clientName;
    private String contact;

    public Client() {}

    public Client(String clientId, String clientName, String contact) {
        this.clientId = clientId;
        this.clientName = clientName;
        this.contact = contact;
    }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}
