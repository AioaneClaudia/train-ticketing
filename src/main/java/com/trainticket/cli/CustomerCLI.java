package com.trainticket.cli;

import com.trainticket.model.*;
import com.trainticket.repository.StationRepository;
import com.trainticket.service.BookingService;
import com.trainticket.service.JourneySearchService;
import com.trainticket.util.ConsoleInput;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Customer-facing CLI menus.
 */
public class CustomerCLI {

    private final BookingService bookingService;
    private final JourneySearchService journeySearchService;
    private final StationRepository stationRepository;
    private final ConsoleInput input;

    public CustomerCLI(BookingService bookingService,
                       JourneySearchService journeySearchService,
                       StationRepository stationRepository,
                       ConsoleInput input) {
        this.bookingService = bookingService;
        this.journeySearchService = journeySearchService;
        this.stationRepository = stationRepository;
        this.input = input;
    }

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n+══════════════════════════════+");
            System.out.println("|     CUSTOMER MENU            |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  1. Search journeys          |");
            System.out.println("|  2. Book a ticket            |");
            System.out.println("|  3. Book multiple tickets    |");
            System.out.println("|  4. View my bookings         |");
            System.out.println("|  5. List all stations        |");
            System.out.println("|  0. Back to main menu        |");
            System.out.println("+══════════════════════════════+");

            String choice = input.readLine("Select option: ");
            switch (choice) {
                case "1" -> searchJourneys();
                case "2" -> bookSingleTicket();
                case "3" -> bookMultipleTickets();
                case "4" -> viewMyBookings();
                case "5" -> listStations();
                case "0" -> running = false;
                default  -> System.out.println("  Invalid option. Please try again.");
            }
        }
    }

    private void searchJourneys() {
        System.out.println("\n--- Search Journeys ---------------------------------------");
        listStationsInline();
        String fromId = input.readLine("Enter FROM station ID: ").toUpperCase();
        String toId   = input.readLine("Enter TO   station ID: ").toUpperCase();

        if (fromId.equals(toId)) {
            System.out.println("  ERROR: Departure and arrival station cannot be the same.");
            return;
        }

        Optional<Station> from = stationRepository.findById(fromId);
        Optional<Station> to   = stationRepository.findById(toId);

        if (from.isEmpty()) { System.out.println("  ERROR: Station not found: " + fromId); return; }
        if (to.isEmpty())   { System.out.println("  ERROR: Station not found: " + toId);   return; }

        System.out.println("\nSearching journeys from " + from.get().getName() + " to " + to.get().getName() + "...\n");

        List<JourneyOption> journeys = journeySearchService.findJourneys(fromId, toId);

        if (journeys.isEmpty()) {
            System.out.println("  No journeys found between " + from.get().getName() +
                    " and " + to.get().getName() + ".");
            System.out.println("  There may be no direct or connecting train service between these stations.");
            return;
        }

        System.out.println("Found " + journeys.size() + " journey option(s):\n");
        for (int i = 0; i < journeys.size(); i++) {
            System.out.println("Option " + (i + 1) + ":");
            System.out.println(journeys.get(i));
        }
    }

    private void bookSingleTicket() {
        System.out.println("\n--- Book a Single Ticket ----------------------------------");
        String trainId    = input.readLine("Enter Train ID: ").toUpperCase();
        String fromId     = input.readLine("Enter FROM station ID: ").toUpperCase();
        String toId       = input.readLine("Enter TO   station ID: ").toUpperCase();
        String name       = input.readLine("Your name: ");
        String email      = input.readLine("Your email: ");

        Passenger passenger = new Passenger(name, email);
        bookingService.bookTicket(trainId, fromId, toId, passenger);
    }

    private void bookMultipleTickets() {
        System.out.println("\n--- Book Multiple Tickets ---------------------------------");
        String trainId = input.readLine("Enter Train ID: ").toUpperCase();
        String fromId  = input.readLine("Enter FROM station ID: ").toUpperCase();
        String toId    = input.readLine("Enter TO   station ID: ").toUpperCase();
        int count      = input.readInt("Number of tickets: ");

        List<Passenger> passengers = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            System.out.println("  Passenger " + i + ":");
            String name  = input.readLine("    Name: ");
            String email = input.readLine("    Email: ");
            passengers.add(new Passenger(name, email));
        }

        List<Ticket> booked = bookingService.bookMultipleTickets(trainId, fromId, toId, passengers);
        System.out.println("\n  " + booked.size() + " of " + count + " tickets booked successfully.");
    }

    private void viewMyBookings() {
        System.out.println("\n--- My Bookings -------------------------------------------");
        String email = input.readLine("Enter your email: ");
        List<Ticket> tickets = bookingService.getBookingsForPassenger(email);

        if (tickets.isEmpty()) {
            System.out.println("  No bookings found for " + email);
            return;
        }

        System.out.println("\nFound " + tickets.size() + " booking(s):\n");
        tickets.forEach(t -> System.out.println(t));
    }

    private void listStations() {
        System.out.println("\n--- All Stations ------------------------------------------");
        stationRepository.findAll().forEach(s ->
            System.out.printf("  %-6s  %s%n", "[" + s.getId() + "]", s.getName() + ", " + s.getCity())
        );
    }

    private void listStationsInline() {
        System.out.println("Available stations:");
        stationRepository.findAll().forEach(s ->
            System.out.printf("  %-6s %s%n", s.getId(), s.getName())
        );
    }
}
