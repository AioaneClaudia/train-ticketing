package com.trainticket.model;

import java.time.LocalTime;

/**
 * Represents a physical train that operates a specific route.
 */
public class Train {
    private String id;
    private String name;
    private Route route;
    private int totalSeats;
    private int delayMinutes; // 0 means on time

    public Train(String id, String name, Route route, int totalSeats) {
        this.id = id;
        this.name = name;
        this.route = route;
        this.totalSeats = totalSeats;
        this.delayMinutes = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Route getRoute() { return route; }
    public int getTotalSeats() { return totalSeats; }
    public int getDelayMinutes() { return delayMinutes; }
    public boolean isDelayed() { return delayMinutes > 0; }

    public void setName(String name) { this.name = name; }
    public void setRoute(Route route) { this.route = route; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public void setDelayMinutes(int delayMinutes) { this.delayMinutes = delayMinutes; }

    /**
     * Returns the effective departure time from a station, accounting for delay.
     */
    public LocalTime getEffectiveDepartureTime(String stationId) {
        return route.getStopForStation(stationId)
                .map(s -> s.getDepartureTime() != null
                        ? s.getDepartureTime().plusMinutes(delayMinutes)
                        : null)
                .orElse(null);
    }

    /**
     * Returns the effective arrival time at a station, accounting for delay.
     */
    public LocalTime getEffectiveArrivalTime(String stationId) {
        return route.getStopForStation(stationId)
                .map(s -> s.getArrivalTime() != null
                        ? s.getArrivalTime().plusMinutes(delayMinutes)
                        : null)
                .orElse(null);
    }

    @Override
    public String toString() {
        String delayStr = isDelayed() ? String.format(" [DELAYED: +%d min]", delayMinutes) : " [ON TIME]";
        return String.format("Train: %s [ID: %s] | Route: %s | Seats: %d%s",
                name, id, route.getName(), totalSeats, delayStr);
    }
}
