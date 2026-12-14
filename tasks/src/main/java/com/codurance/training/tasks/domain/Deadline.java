package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class Deadline implements Comparable<Deadline> {
    private static final Deadline NONE = new Deadline();

    private final LocalDate date;

    public Deadline(LocalDate date) {
        if (date == null) {
            throw new DomainException("A deadline needs a date.");
        }
        this.date = date;
    }

    private Deadline() {
        this.date = null;
    }

    public static Deadline none() {
        return NONE;
    }

    boolean isSet() {
        return date != null;
    }

    boolean falls(LocalDate day) {
        return isSet() && date.equals(day);
    }

    @Override
    public int compareTo(Deadline other) {
        if (!isSet() || !other.isSet()) {
            return Boolean.compare(!isSet(), !other.isSet());
        }
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline && Objects.equals(date, ((Deadline) other).date);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(date);
    }

    @Override
    public String toString() {
        return isSet() ? date.toString() : "No deadline";
    }
}
