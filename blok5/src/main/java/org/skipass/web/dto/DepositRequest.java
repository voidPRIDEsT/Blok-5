package org.skipass.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Входящий JSON для пополнения баланса: {"email": "user@mail.com", "amount": 5000}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DepositRequest {

    private String email;
    private double amount;

    public DepositRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
