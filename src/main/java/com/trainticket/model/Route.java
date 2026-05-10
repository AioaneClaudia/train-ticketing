package com.trainticket.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Represents a train route with an ordered list of stations and their times.
 */
public class Route {
    private String id;
    private String name;
    private List<RouteStop> stops;

    public Route(String id, String name) {
        this.id = id;
        this.name = name;
        this.stops = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<RouteStop> getStops() { return stops; }

    public void setName(String name) { this.name = name; }

    public void addStop(RouteStop stop) {
        stops.add(stop);
        stops.sort((a, b) -> Integer.compare(a.getStopOrder(), b.getStopOrder()));
    }

    public boolean removeStop(String stationId) {
        return stops.removeIf(s -> s.getStation().getId().equals(stationId));
    }

    public Optional<RouteStop> getStopForStation(String stationId) {
        return stops.stream()
                .filter(s -> s.getStation().getId().equals(stationId))
                .findFirst();
    }

    public boolean servesStation(String stationId) {
        return stops.stream().anyMatch(s -> s.getStation().getId().equals(stationId));
    }

    /**
     * Returns true if this route goes from 'fromStationId' to 'toStationId'
     * (i.e., the 'from' stop comes before the 'to' stop in sequence).
     */
    public boolean connectsInOrder(String fromStationId, String toStationId) {
        Optional<RouteStop> from = getStopForStation(fromStationId);
        Optional<RouteStop> to = getStopForStation(toStationId);
        if (from.isEmpty() || to.isEmpty()) return false;
        return from.get().getStopOrder() < to.get().getStopOrder();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Route: %s [ID: %s]\n", name, id));
        for (RouteStop stop : stops) {
            sb.append(stop.toString()).append("\n");
        }
        return sb.toString();
    }
}
