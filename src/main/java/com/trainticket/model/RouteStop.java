package com.trainticket.model;

import java.time.LocalTime;

/**
 * Represents a single stop along a route, with arrival/departure times.
 */
public class RouteStop {
    private Station station;
    private LocalTime arrivalTime;   // null for first stop
    private LocalTime departureTime; // null for last stop
    private int stopOrder;

    public RouteStop(Station station, LocalTime arrivalTime, LocalTime departureTime, int stopOrder) {
        this.station = station;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopOrder = stopOrder;
    }

    public Station getStation() { return station; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public LocalTime getDepartureTime() { return departureTime; }
    public int getStopOrder() { return stopOrder; }

    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    @Override
    public String toString() {
        String arr = arrivalTime != null ? arrivalTime.toString() : "  -   ";
        String dep = departureTime != null ? departureTime.toString() : "  -   ";
        return String.format("  [Stop %d] %-30s  arr: %-8s  dep: %-8s", stopOrder, station.getName(), arr, dep);
    }
}
