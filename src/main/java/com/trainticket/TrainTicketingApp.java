package com.trainticket;

import com.trainticket.cli.AdminCLI;
import com.trainticket.cli.CustomerCLI;
import com.trainticket.email.EmailService;
import com.trainticket.repository.*;
import com.trainticket.service.*;
import com.trainticket.util.ConsoleInput;
import com.trainticket.util.DataSeeder;

import java.util.Scanner;

/**
 * Main entry point for the Train Ticketing Application.
 *
 * Architecture:
 *  - model/       : domain objects (Station, Route, Train, Ticket, Passenger, JourneyOption)
 *  - repository/  : in-memory data stores
 *  - service/     : business logic (BookingService, JourneySearchService, AdminService)
 *  - email/       : email simulation (EmailService)
 *  - cli/         : interactive menus (CustomerCLI, AdminCLI)
 *  - util/        : helpers (DataSeeder, ConsoleInput)
 */
public class TrainTicketingApp {

    public static void main(String[] args) {
        System.out.println("+══════════════════════════════════════════════════+");
        System.out.println("|         TRAIN TICKETING APPLICATION              |");
        System.out.println("+══════════════════════════════════════════════════+");
        System.out.println("\nInitialising system...");

        // --- Repositories -----------------------------------------------------
        StationRepository stationRepo = new StationRepository();
        RouteRepository   routeRepo   = new RouteRepository();
        TrainRepository   trainRepo   = new TrainRepository();
        TicketRepository  ticketRepo  = new TicketRepository();

        // --- Seed data --------------------------------------------------------
        System.out.print("Loading predefined data... ");
        DataSeeder.seed(stationRepo, routeRepo, trainRepo);

        // --- Services ---------------------------------------------------------
        EmailService        emailService        = new EmailService();
        BookingService      bookingService      = new BookingService(trainRepo, ticketRepo, emailService);
        JourneySearchService journeyService     = new JourneySearchService(trainRepo);
        AdminService        adminService        = new AdminService(
                stationRepo, routeRepo, trainRepo, ticketRepo, emailService);

        // --- CLI --------------------------------------------------------------
        Scanner      scanner     = new Scanner(System.in);
        ConsoleInput consoleInput= new ConsoleInput(scanner);
        CustomerCLI  customerCLI = new CustomerCLI(bookingService, journeyService, stationRepo, consoleInput);
        AdminCLI     adminCLI    = new AdminCLI(adminService, consoleInput);

        // --- Main loop --------------------------------------------------------
        boolean running = true;
        while (running) {
            System.out.println("\n+══════════════════════════════+");
            System.out.println("|       MAIN MENU              |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  1. Customer portal          |");
            System.out.println("|  2. Admin portal             |");
            System.out.println("|  0. Exit                     |");
            System.out.println("+══════════════════════════════+");

            String choice = consoleInput.readLine("Select option: ");
            switch (choice) {
                case "1" -> customerCLI.showMenu();
                case "2" -> adminCLI.showMenu();
                case "0" -> {
                    System.out.println("\nGoodbye! Thank you for using the Train Ticketing System.");
                    running = false;
                }
                default  -> System.out.println("  Invalid option. Please try again.");
            }
        }

        scanner.close();
    }
}
