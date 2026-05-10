package com.trainticket.model;

/**
 * Represents a passenger who can book tickets.
 */
public class Passenger {
    private String name;
    private String email;

    public Passenger(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("%s <%s>", name, email);
    }
}
