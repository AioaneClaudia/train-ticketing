package com.trainticket.service;

import com.trainticket.email.EmailService;
import com.trainticket.model.*;
import com.trainticket.repository.*;

import java.util.List;
import java.util.Optional;

/**
 * Handles administrator operations: managing routes, trains, and delays.
 */
public class AdminService {

    private final StationRepository stationRepository;
    private final RouteRepository routeRepository;
    private final TrainRepository trainRepository;
    private final TicketRepository ticketRepository;
    private final EmailService emailService;

    public AdminService(StationRepository stationRepository,
                        RouteRepository routeRepository,
                        TrainRepository trainRepository,
                        TicketRepository ticketRepository,
                        EmailService emailService) {
        this.stationRepository = stationRepository;
        this.routeRepository = routeRepository;
        this.trainRepository = trainRepository;
        this.ticketRepository = ticketRepository;
        this.emailService = emailService;
    }

    // --- STATION MANAGEMENT ---------------------------------------------------

    public void addStation(Station station) {
        stationRepository.add(station);
        System.out.println("  Station added: " + station);
    }

    public boolean removeStation(String stationId) {
        if (stationRepository.remove(stationId)) {
            System.out.println("  Station removed: " + stationId);
            return true;
        }
        System.out.println("  ERROR: Station not found: " + stationId);
        return false;
    }

    public boolean modifyStation(String stationId, String newName, String newCity) {
        Optional<Station> opt = stationRepository.findById(stationId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Station not found: " + stationId);
            return false;
        }
        Station s = opt.get();
        if (newName != null && !newName.isBlank()) s.setName(newName);
        if (newCity != null && !newCity.isBlank()) s.setCity(newCity);
        System.out.println("  Station updated: " + s);
        return true;
    }

    public List<Station> listStations() {
        return stationRepository.findAll();
    }

    // --- ROUTE MANAGEMENT -----------------------------------------------------

    public void addRoute(Route route) {
        routeRepository.add(route);
        System.out.println("  Route added: " + route.getName() + " [" + route.getId() + "]");
    }

    public boolean removeRoute(String routeId) {
        // Check if any train uses this route
        boolean inUse = trainRepository.findAll().stream()
                .anyMatch(t -> t.getRoute().getId().equals(routeId));
        if (inUse) {
            System.out.println("  ERROR: Cannot remove route " + routeId + " — it is used by one or more trains.");
            return false;
        }
        if (routeRepository.remove(routeId)) {
            System.out.println("  Route removed: " + routeId);
            return true;
        }
        System.out.println("  ERROR: Route not found: " + routeId);
        return false;
    }

    public boolean modifyRouteName(String routeId, String newName) {
        Optional<Route> opt = routeRepository.findById(routeId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Route not found: " + routeId);
            return false;
        }
        opt.get().setName(newName);
        System.out.println("  Route name updated to: " + newName);
        return true;
    }

    public boolean addStopToRoute(String routeId, RouteStop stop) {
        Optional<Route> opt = routeRepository.findById(routeId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Route not found: " + routeId);
            return false;
        }
        opt.get().addStop(stop);
        System.out.println("  Stop added to route: " + stop.getStation().getName());
        return true;
    }

    public boolean removeStopFromRoute(String routeId, String stationId) {
        Optional<Route> opt = routeRepository.findById(routeId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Route not found: " + routeId);
            return false;
        }
        if (opt.get().removeStop(stationId)) {
            System.out.println("  Stop removed from route: " + stationId);
            return true;
        }
        System.out.println("  ERROR: Station " + stationId + " not found in route " + routeId);
        return false;
    }

    public List<Route> listRoutes() {
        return routeRepository.findAll();
    }

    // --- TRAIN MANAGEMENT -----------------------------------------------------

    public void addTrain(Train train) {
        trainRepository.add(train);
        System.out.println("  Train added: " + train);
    }

    public boolean removeTrain(String trainId) {
        // Check for existing bookings
        int bookingCount = ticketRepository.countBookingsForTrain(trainId);
        if (bookingCount > 0) {
            System.out.println("  WARNING: Train " + trainId + " has " + bookingCount +
                    " booking(s). Removing anyway...");
        }
        if (trainRepository.remove(trainId)) {
            System.out.println("  Train removed: " + trainId);
            return true;
        }
        System.out.println("  ERROR: Train not found: " + trainId);
        return false;
    }

    public boolean modifyTrain(String trainId, String newName, Integer newSeats, String newRouteId) {
        Optional<Train> opt = trainRepository.findById(trainId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Train not found: " + trainId);
            return false;
        }
        Train t = opt.get();
        if (newName != null && !newName.isBlank()) t.setName(newName);
        if (newSeats != null && newSeats > 0) t.setTotalSeats(newSeats);
        if (newRouteId != null) {
            Optional<Route> route = routeRepository.findById(newRouteId);
            if (route.isEmpty()) {
                System.out.println("  ERROR: Route not found: " + newRouteId);
                return false;
            }
            t.setRoute(route.get());
        }
        System.out.println("  Train updated: " + t);
        return true;
    }

    public List<Train> listTrains() {
        return trainRepository.findAll();
    }

    // --- BOOKINGS VIEW --------------------------------------------------------

    public List<Ticket> getBookingsForTrain(String trainId) {
        return ticketRepository.findByTrainId(trainId);
    }

    public List<Ticket> getAllBookings() {
        return ticketRepository.findAll();
    }

    // --- DELAY MANAGEMENT -----------------------------------------------------

    /**
     * Sets or updates a delay for a train, notifying all affected passengers via email.
     */
    public boolean setTrainDelay(String trainId, int delayMinutes) {
        Optional<Train> opt = trainRepository.findById(trainId);
        if (opt.isEmpty()) {
            System.out.println("  ERROR: Train not found: " + trainId);
            return false;
        }

        Train train = opt.get();
        train.setDelayMinutes(delayMinutes);

        if (delayMinutes <= 0) {
            System.out.println("  Train " + train.getName() + " (" + trainId + ") is now marked as ON TIME.");
            return true;
        }

        System.out.println("  Train " + train.getName() + " (" + trainId + ") is delayed by " + delayMinutes + " minutes.");

        List<Ticket> affectedPassengers = ticketRepository.findByTrainId(trainId);
        System.out.println("  Notifying " + affectedPassengers.size() + " passenger(s)...");
        emailService.sendDelayNotification(train, affectedPassengers, delayMinutes);

        return true;
    }

    public StationRepository getStationRepository() { return stationRepository; }
    public RouteRepository getRouteRepository() { return routeRepository; }
    public TrainRepository getTrainRepository() { return trainRepository; }
}
