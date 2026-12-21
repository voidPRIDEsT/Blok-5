package org.skipass.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

/** Входящий JSON при создании подписки. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateSubscriptionRequest {

    private String email;
    private String phone;
    private String ownerName;
    private String type;          // "USER" или "CORPORATE"
    private String planName;      // название плана для отображения
    private String tariff = "1day"; // 1day | 3days | morning
    private double basePrice;
    private int licensesCount = 1;
    private double balance = 0.0; // начальный баланс (чтобы можно было сразу оплатить)
    private List<OptionRequest> options = new ArrayList<>();

    public CreateSubscriptionRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getTariff() {
        return tariff;
    }

    public void setTariff(String tariff) {
        this.tariff = tariff;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public int getLicensesCount() {
        return licensesCount;
    }

    public void setLicensesCount(int licensesCount) {
        this.licensesCount = licensesCount;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<OptionRequest> getOptions() {
        return options;
    }

    public void setOptions(List<OptionRequest> options) {
        this.options = options;
    }
}
