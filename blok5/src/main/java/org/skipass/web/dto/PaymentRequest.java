package org.skipass.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Входящий JSON для оплаты: {"email": "user@mail.com"}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentRequest {

    private String email;

    public PaymentRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
