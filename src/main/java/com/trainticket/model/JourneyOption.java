package com.trainticket.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a possible journey between two stations, potentially with connections.
 */
public class JourneyOption {

    public static class Leg {
        public final Train train;
        public final Station from;
        public final Station to;
        public final LocalTime departure;
        public final LocalTime arrival;

        public Leg(Train train, Station from, Station to, LocalTime departure, LocalTime arrival) {
            this.train = train;
            this.from = from;
            this.to = to;
            this.departure = departure;
            this.arrival = arrival;
        }

        @Override
        public String toString() {
            return String.format(
                "  Train %-20s | %-20s %s --> %-20s %s",
                train.getName() + " (" + train.getId() + ")",
                from.getName(),
                departure != null ? departure.toString() : "??:??",
                to.getName(),
                arrival != null ? arrival.toString() : "??:??"
            );
        }
    }

    private final List<Leg> legs;

    public JourneyOption() {
        this.legs = new ArrayList<>();
    }

    public void addLeg(Leg leg) { legs.add(leg); }
    public List<Leg> getLegs() { return legs; }
    public boolean isDirect() { return legs.size() == 1; }

    public LocalTime getOverallDeparture() {
        if (legs.isEmpty()) return null;
        return legs.get(0).departure;
    }

    public LocalTime getOverallArrival() {
        if (legs.isEmpty()) return null;
        return legs.get(legs.size() - 1).arrival;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(isDirect() ? "Direct journey:\n" : String.format("Journey with %d connection(s):\n", legs.size() - 1));
        for (int i = 0; i < legs.size(); i++) {
            if (i > 0) sb.append("  --- CONNECTION ---\n");
            sb.append(legs.get(i)).append("\n");
        }
        return sb.toString();
    }
}
