package com.flc.model;

import java.util.Objects;

public class Exercise {
    private final String name;
    private final double price;

    public Exercise(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Exercise name must not be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Exercise price must not be negative");
        }
        this.name = name.trim();
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Exercise other)) return false;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("%s (£%.2f)", name, price);
    }
}
