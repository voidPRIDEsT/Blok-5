package org.skipass.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Опция подписки во входящем JSON: {"name": "4K Ultra HD", "price": 200.0, "hours": 1}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OptionRequest {

    private String name;
    private double price;
    private int hours = 1;

    public OptionRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }
}
