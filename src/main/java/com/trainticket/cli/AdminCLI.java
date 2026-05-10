package com.trainticket.cli;

import com.trainticket.model.*;
import com.trainticket.service.AdminService;
import com.trainticket.util.ConsoleInput;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Administrator CLI menus.
 */
public class AdminCLI {

    private static final String ADMIN_PASSWORD = "admin123";

    private final AdminService adminService;
    private final ConsoleInput input;

    public AdminCLI(AdminService adminService, ConsoleInput input) {
        this.adminService = adminService;
        this.input = input;
    }

    public void showMenu() {
        String pwd = input.readLine("Enter admin password: ");
        if (!ADMIN_PASSWORD.equals(pwd)) {
            System.out.println("  ERROR: Incorrect password.");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n+══════════════════════════════+");
            System.out.println("|     ADMIN MENU               |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  STATIONS                    |");
            System.out.println("|  1. Add station              |");
            System.out.println("|  2. Remove station           |");
            System.out.println("|  3. Modify station           |");
            System.out.println("|  4. List stations            |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  ROUTES                      |");
            System.out.println("|  5. Add route                |");
            System.out.println("|  6. Remove route             |");
            System.out.println("|  7. Modify route name        |");
            System.out.println("|  8. Add stop to route        |");
            System.out.println("|  9. Remove stop from route   |");
            System.out.println("| 10. List routes              |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  TRAINS                      |");
            System.out.println("| 11. Add train                |");
            System.out.println("| 12. Remove train             |");
            System.out.println("| 13. Modify train             |");
            System.out.println("| 14. List trains              |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  BOOKINGS & DELAYS           |");
            System.out.println("| 15. View bookings for train  |");
            System.out.println("| 16. View all bookings        |");
            System.out.println("| 17. Set/clear train delay    |");
            System.out.println("+══════════════════════════════+");
            System.out.println("|  0. Back to main menu        |");
            System.out.println("+══════════════════════════════+");

            String choice = input.readLine("Select option: ");
            switch (choice) {
                case "1"  -> addStation();
                case "2"  -> removeStation();
                case "3"  -> modifyStation();
                case "4"  -> listStations();
                case "5"  -> addRoute();
                case "6"  -> removeRoute();
                case "7"  -> modifyRouteName();
                case "8"  -> addStopToRoute();
                case "9"  -> removeStopFromRoute();
                case "10" -> listRoutes();
                case "11" -> addTrain();
                case "12" -> removeTrain();
                case "13" -> modifyTrain();
                case "14" -> listTrains();
                case "15" -> viewBookingsForTrain();
                case "16" -> viewAllBookings();
                case "17" -> setTrainDelay();
                case "0"  -> running = false;
                default   -> System.out.println("  Invalid option.");
            }
        }
    }

    // --- STATION ------------------------------------------------------------

    private void addStation() {
        System.out.println("\n--- Add Station ------------------------------------------");
        String id   = input.readLine("Station ID (e.g. LIV): ").toUpperCase();
        String name = input.readLine("Station name: ");
        String city = input.readLine("City: ");
        adminService.addStation(new Station(id, name, city));
    }

    private void removeStation() {
        System.out.println("\n--- Remove Station ---------------------------------------");
        String id = input.readLine("Station ID to remove: ").toUpperCase();
        adminService.removeStation(id);
    }

    private void modifyStation() {
        System.out.println("\n--- Modify Station ---------------------------------------");
        String id      = input.readLine("Station ID: ").toUpperCase();
        String newName = input.readLine("New name (leave blank to keep): ");
        String newCity = input.readLine("New city (leave blank to keep): ");
        adminService.modifyStation(id,
                newName.isBlank() ? null : newName,
                newCity.isBlank() ? null : newCity);
    }

    private void listStations() {
        System.out.println("\n--- All Stations -----------------------------------------");
        List<Station> stations = adminService.listStations();
        if (stations.isEmpty()) { System.out.println("  No stations."); return; }
        stations.forEach(s ->
            System.out.printf("  %-6s  %-30s  %s%n", s.getId(), s.getName(), s.getCity())
        );
    }

    // --- ROUTES -------------------------------------------------------------

    private void addRoute() {
        System.out.println("\n--- Add Route --------------------------------------------");
        String id   = input.readLine("Route ID (e.g. R7): ").toUpperCase();
        String name = input.readLine("Route name: ");
        adminService.addRoute(new Route(id, name));
        System.out.println("  Route created. Use 'Add stop to route' to add stations.");
    }

    private void removeRoute() {
        System.out.println("\n--- Remove Route -----------------------------------------");
        String id = input.readLine("Route ID to remove: ").toUpperCase();
        adminService.removeRoute(id);
    }

    private void modifyRouteName() {
        System.out.println("\n--- Modify Route Name ------------------------------------");
        String id      = input.readLine("Route ID: ").toUpperCase();
        String newName = input.readLine("New name: ");
        adminService.modifyRouteName(id, newName);
    }

    private void addStopToRoute() {
        System.out.println("\n--- Add Stop to Route ------------------------------------");
        String routeId    = input.readLine("Route ID: ").toUpperCase();
        String stationId  = input.readLine("Station ID: ").toUpperCase();
        int    order      = input.readInt("Stop order number: ");

        Optional<Station> stationOpt = adminService.getStationRepository().findById(stationId);
        if (stationOpt.isEmpty()) {
            System.out.println("  ERROR: Station not found: " + stationId); return;
        }

        LocalTime arrival   = readOptionalTime("Arrival time (HH:MM, blank for first stop): ");
        LocalTime departure = readOptionalTime("Departure time (HH:MM, blank for last stop): ");

        adminService.addStopToRoute(routeId, new RouteStop(stationOpt.get(), arrival, departure, order));
    }

    private void removeStopFromRoute() {
        System.out.println("\n--- Remove Stop from Route -------------------------------");
        String routeId   = input.readLine("Route ID: ").toUpperCase();
        String stationId = input.readLine("Station ID to remove: ").toUpperCase();
        adminService.removeStopFromRoute(routeId, stationId);
    }

    private void listRoutes() {
        System.out.println("\n--- All Routes -------------------------------------------");
        List<Route> routes = adminService.listRoutes();
        if (routes.isEmpty()) { System.out.println("  No routes."); return; }
        routes.forEach(r -> System.out.println(r));
    }

    // --- TRAINS -------------------------------------------------------------

    private void addTrain() {
        System.out.println("\n--- Add Train --------------------------------------------");
        String id      = input.readLine("Train ID (e.g. T901): ").toUpperCase();
        String name    = input.readLine("Train name: ");
        String routeId = input.readLine("Route ID: ").toUpperCase();
        int    seats   = input.readInt("Total seats: ");

        Optional<Route> routeOpt = adminService.getRouteRepository().findById(routeId);
        if (routeOpt.isEmpty()) {
            System.out.println("  ERROR: Route not found: " + routeId); return;
        }
        adminService.addTrain(new Train(id, name, routeOpt.get(), seats));
    }

    private void removeTrain() {
        System.out.println("\n--- Remove Train -----------------------------------------");
        String id = input.readLine("Train ID to remove: ").toUpperCase();
        adminService.removeTrain(id);
    }

    private void modifyTrain() {
        System.out.println("\n--- Modify Train -----------------------------------------");
        String id      = input.readLine("Train ID: ").toUpperCase();
        String newName = input.readLine("New name (blank to keep): ");
        String seatsStr= input.readLine("New seat count (blank to keep): ");
        String routeId = input.readLine("New route ID (blank to keep): ");

        adminService.modifyTrain(
            id,
            newName.isBlank()   ? null : newName,
            seatsStr.isBlank()  ? null : Integer.parseInt(seatsStr),
            routeId.isBlank()   ? null : routeId.toUpperCase()
        );
    }

    private void listTrains() {
        System.out.println("\n--- All Trains -------------------------------------------");
        List<Train> trains = adminService.listTrains();
        if (trains.isEmpty()) { System.out.println("  No trains."); return; }
        trains.forEach(t -> System.out.println("  " + t));
    }

    // --- BOOKINGS & DELAYS --------------------------------------------------

    private void viewBookingsForTrain() {
        System.out.println("\n--- Bookings for Train -----------------------------------");
        String trainId = input.readLine("Train ID: ").toUpperCase();
        List<Ticket> tickets = adminService.getBookingsForTrain(trainId);

        if (tickets.isEmpty()) {
            System.out.println("  No bookings found for train " + trainId);
            return;
        }

        Optional<Train> trainOpt = adminService.getTrainRepository().findById(trainId);
        trainOpt.ifPresent(t -> System.out.println("  Train: " + t.getName() +
                " | Total seats: " + t.getTotalSeats() +
                " | Booked: " + tickets.size() +
                " | Available: " + (t.getTotalSeats() - tickets.size())));
        System.out.println();
        tickets.forEach(System.out::println);
    }

    private void viewAllBookings() {
        System.out.println("\n--- All Bookings -----------------------------------------");
        List<Ticket> tickets = adminService.getAllBookings();
        if (tickets.isEmpty()) {
            System.out.println("  No bookings in the system.");
            return;
        }
        System.out.println("Total bookings: " + tickets.size() + "\n");
        tickets.forEach(System.out::println);
    }

    private void setTrainDelay() {
        System.out.println("\n--- Set Train Delay --------------------------------------");
        String trainId = input.readLine("Train ID: ").toUpperCase();
        int delay = input.readInt("Delay in minutes (0 to clear delay): ");
        adminService.setTrainDelay(trainId, delay);
    }

    // --- HELPERS ------------------------------------------------------------

    private LocalTime readOptionalTime(String prompt) {
        while (true) {
            String val = input.readLine(prompt);
            if (val.isBlank()) return null;
            try {
                return LocalTime.parse(val);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid time format. Use HH:MM (e.g. 09:30)");
            }
        }
    }
}
