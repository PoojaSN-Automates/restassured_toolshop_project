
package com.api.automation.models;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    private String id;
    private String name;
    private String description;
    private BigDecimal price;

    private Boolean in_stock;
    private Boolean is_rental;
    private Boolean is_eco_friendly;
    private String co2_rating;

    public Product() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getIn_stock() {
        return in_stock;
    }

    public void setIn_stock(Boolean in_stock) {
        this.in_stock = in_stock;
    }

    public Boolean getIs_rental() {
        return is_rental;
    }

    public void setIs_rental(Boolean is_rental) {
        this.is_rental = is_rental;
    }

    public Boolean getIs_eco_friendly() {
        return is_eco_friendly;
    }

    public void setIs_eco_friendly(Boolean is_eco_friendly) {
        this.is_eco_friendly = is_eco_friendly;
    }

    public String getCo2_rating() {
        return co2_rating;
    }

    public void setCo2_rating(String co2_rating) {
        this.co2_rating = co2_rating;
    }
}
