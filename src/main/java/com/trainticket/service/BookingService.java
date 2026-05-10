package com.trainticket.service;

import com.trainticket.email.EmailService;
import com.trainticket.model.*;
import com.trainticket.repository.TicketRepository;
import com.trainticket.repository.TrainRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles ticket booking operations.
 */
public class BookingService {

    private final TrainRepository trainRepository;
    private final TicketRepository ticketRepository;
    private final EmailService emailService;

    public BookingService(TrainRepository trainRepository,
                          TicketRepository ticketRepository,
                          EmailService emailService) {
        this.trainRepository = trainRepository;
        this.ticketRepository = ticketRepository;
        this.emailService = emailService;
    }

    /**
     * Books a single ticket for a passenger on the given train between two stations.
     *
     * @return the booked Ticket, or empty if booking failed.
     */
    public Optional<Ticket> bookTicket(String trainId,
                                       String fromStationId,
                                       String toStationId,
                                       Passenger passenger) {
        Optional<Train> trainOpt = trainRepository.findById(trainId);
        if (trainOpt.isEmpty()) {
            System.out.println("  ERROR: Train not found: " + trainId);
            return Optional.empty();
        }

        Train train = trainOpt.get();

        // Validate route
        if (!train.getRoute().connectsInOrder(fromStationId, toStationId)) {
            System.out.println("  ERROR: Train " + train.getName() +
                    " does not connect those stations in that direction.");
            return Optional.empty();
        }

        // Check seat availability
        int booked = ticketRepository.countBookingsForTrain(trainId);
        if (booked >= train.getTotalSeats()) {
            System.out.println("  ERROR: No seats available on train " + train.getName() +
                    ". All " + train.getTotalSeats() + " seats are booked.");
            return Optional.empty();
        }

        int seatNumber = ticketRepository.getMaxSeatForTrain(trainId) + 1;

        Station from = train.getRoute().getStopForStation(fromStationId).get().getStation();
        Station to = train.getRoute().getStopForStation(toStationId).get().getStation();

        Ticket ticket = new Ticket(passenger, train, from, to, seatNumber);
        ticketRepository.add(ticket);

        System.out.println("  SUCCESS: Ticket " + ticket.getTicketId() + " booked (Seat " + seatNumber + ").");
        emailService.sendBookingConfirmation(ticket);

        return Optional.of(ticket);
    }

    /**
     * Books multiple tickets for a list of passengers on the same train segment.
     *
     * @return the list of successfully booked tickets.
     */
    public List<Ticket> bookMultipleTickets(String trainId,
                                            String fromStationId,
                                            String toStationId,
                                            List<Passenger> passengers) {
        List<Ticket> booked = new ArrayList<>();

        Optional<Train> trainOpt = trainRepository.findById(trainId);
        if (trainOpt.isEmpty()) {
            System.out.println("  ERROR: Train not found: " + trainId);
            return booked;
        }

        Train train = trainOpt.get();
        int currentBooked = ticketRepository.countBookingsForTrain(trainId);
        int available = train.getTotalSeats() - currentBooked;

        if (available < passengers.size()) {
            System.out.printf("  ERROR: Only %d seat(s) available, but %d requested.%n",
                    available, passengers.size());
            return booked;
        }

        System.out.println("  Booking " + passengers.size() + " ticket(s) on train " + train.getName() + "...");
        for (Passenger passenger : passengers) {
            Optional<Ticket> ticket = bookTicket(trainId, fromStationId, toStationId, passenger);
            ticket.ifPresent(booked::add);
        }

        return booked;
    }

    /**
     * Returns all tickets for a given train.
     */
    public List<Ticket> getBookingsForTrain(String trainId) {
        return ticketRepository.findByTrainId(trainId);
    }

    /**
     * Returns all tickets for a given passenger email.
     */
    public List<Ticket> getBookingsForPassenger(String email) {
        return ticketRepository.findByPassengerEmail(email);
    }

    public TicketRepository getTicketRepository() {
        return ticketRepository;
    }
}
