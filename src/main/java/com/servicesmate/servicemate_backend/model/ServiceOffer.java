package com.servicesmate.servicemate_backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "services")
public class ServiceOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Link to Provider
    @ManyToOne
    @JoinColumn(name = "provider_id", referencedColumnName = "id")
    private Provider provider;

    // ✅ Changed: category String → proper Category relationship
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // ✅ Changed: title → name  (frontend sends "name")
    private String name;

    private String description;

    // ✅ Changed: price → basePrice  (frontend sends "basePrice")
    private BigDecimal basePrice;

    // ✅ Changed: duration → durationMinutes  (frontend sends "durationMinutes")
    private Integer durationMinutes;

    // ─── Getters ────────────────────────────────
    public Long getId() { return id; }
    public Provider getProvider() { return provider; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getBasePrice() { return basePrice; }
    public Integer getDurationMinutes() { return durationMinutes; }

    // ─── Setters ────────────────────────────────
    public void setId(Long id) { this.id = id; }
    public void setProvider(Provider provider) { this.provider = provider; }
    public void setCategory(Category category) { this.category = category; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
}