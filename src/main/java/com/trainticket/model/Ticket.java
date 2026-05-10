package com.trainticket.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a booked ticket for a passenger on a specific train segment.
 */
public class Ticket {
    private String ticketId;
    private Passenger passenger;
    private Train train;
    private Station fromStation;
    private Station toStation;
    private LocalDateTime bookingTime;
    private int seatNumber;

    public Ticket(Passenger passenger, Train train, Station fromStation, Station toStation, int seatNumber) {
        this.ticketId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.passenger = passenger;
        this.train = train;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.bookingTime = LocalDateTime.now();
        this.seatNumber = seatNumber;
    }

    public String getTicketId() { return ticketId; }
    public Passenger getPassenger() { return passenger; }
    public Train getTrain() { return train; }
    public Station getFromStation() { return fromStation; }
    public Station getToStation() { return toStation; }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public int getSeatNumber() { return seatNumber; }

    @Override
    public String toString() {
        return String.format(
            "=== TICKET [%s] ===\n" +
            "  Passenger   : %s\n" +
            "  Train       : %s\n" +
            "  From        : %s  ->  To: %s\n" +
            "  Seat        : %d\n" +
            "  Booked on   : %s\n",
            ticketId,
            passenger,
            train.getName() + " (" + train.getId() + ")",
            fromStation.getName(),
            toStation.getName(),
            seatNumber,
            bookingTime.toString().replace("T", " ").substring(0, 16)
        );
    }
}
