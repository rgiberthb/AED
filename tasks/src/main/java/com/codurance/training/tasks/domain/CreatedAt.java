package com.codurance.training.tasks.domain;

import java.time.LocalDate;

public final class CreatedAt implements Comparable<CreatedAt> {
    private final LocalDate date;

    public CreatedAt(LocalDate date) {
        if (date == null) {
            throw new DomainException("A creation date is required.");
        }
        this.date = date;
    }

    @Override
    public int compareTo(CreatedAt other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof CreatedAt && date.equals(((CreatedAt) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
