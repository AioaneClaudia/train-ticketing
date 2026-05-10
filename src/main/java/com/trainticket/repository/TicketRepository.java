package com.trainticket.repository;

import com.trainticket.model.Ticket;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory repository for tickets.
 */
public class TicketRepository {
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();

    public void add(Ticket ticket) {
        tickets.put(ticket.getTicketId(), ticket);
    }

    public Optional<Ticket> findById(String id) {
        return Optional.ofNullable(tickets.get(id));
    }

    public List<Ticket> findAll() {
        return new ArrayList<>(tickets.values());
    }

    public List<Ticket> findByTrainId(String trainId) {
        return tickets.values().stream()
                .filter(t -> t.getTrain().getId().equals(trainId))
                .collect(Collectors.toList());
    }

    public List<Ticket> findByPassengerEmail(String email) {
        return tickets.values().stream()
                .filter(t -> t.getPassenger().getEmail().equalsIgnoreCase(email))
                .collect(Collectors.toList());
    }

    /**
     * Returns the count of booked seats on a given train.
     */
    public int countBookingsForTrain(String trainId) {
        return (int) tickets.values().stream()
                .filter(t -> t.getTrain().getId().equals(trainId))
                .count();
    }

    /**
     * Returns the highest seat number booked for a train, or 0 if none.
     */
    public int getMaxSeatForTrain(String trainId) {
        return tickets.values().stream()
                .filter(t -> t.getTrain().getId().equals(trainId))
                .mapToInt(Ticket::getSeatNumber)
                .max()
                .orElse(0);
    }
}
