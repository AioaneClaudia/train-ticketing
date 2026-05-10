package com.trainticket.util;

import com.trainticket.model.*;
import com.trainticket.repository.*;
import com.trainticket.service.AdminService;

import java.time.LocalTime;

/**
 * Seeds the application with predefined stations, routes, and trains for demonstration.
 */
public class DataSeeder {

    public static void seed(StationRepository stationRepo,
                            RouteRepository routeRepo,
                            TrainRepository trainRepo) {

        // --- STATIONS ----------------------------------------------------------
        Station london    = new Station("LON", "London Victoria",      "London");
        Station gatwick   = new Station("GTW", "Gatwick Airport",      "Gatwick");
        Station brighton  = new Station("BTN", "Brighton Central",     "Brighton");
        Station manchester= new Station("MAN", "Manchester Piccadilly","Manchester");
        Station birmingham= new Station("BHM", "Birmingham New Street","Birmingham");
        Station leeds     = new Station("LDS", "Leeds City",           "Leeds");
        Station edinburgh = new Station("EDI", "Edinburgh Waverley",   "Edinburgh");
        Station york      = new Station("YRK", "York",                 "York");
        Station cambridge = new Station("CBG", "Cambridge",            "Cambridge");
        Station oxford    = new Station("OXF", "Oxford",               "Oxford");

        for (Station s : new Station[]{london, gatwick, brighton, manchester,
                                       birmingham, leeds, edinburgh, york, cambridge, oxford}) {
            stationRepo.add(s);
        }

        // --- ROUTES ------------------------------------------------------------

        // Route 1: London → Gatwick → Brighton
        Route r1 = new Route("R1", "London–Brighton Express");
        r1.addStop(new RouteStop(london,    null,                  LocalTime.of(6, 0),  1));
        r1.addStop(new RouteStop(gatwick,   LocalTime.of(6, 30),   LocalTime.of(6, 35), 2));
        r1.addStop(new RouteStop(brighton,  LocalTime.of(7, 10),   null,                3));

        // Route 2: London → Birmingham → Manchester
        Route r2 = new Route("R2", "London–Manchester Intercity");
        r2.addStop(new RouteStop(london,     null,                   LocalTime.of(7, 0),   1));
        r2.addStop(new RouteStop(birmingham, LocalTime.of(8, 30),    LocalTime.of(8, 40),  2));
        r2.addStop(new RouteStop(manchester, LocalTime.of(10, 0),    null,                  3));

        // Route 3: Manchester → Leeds → York → Edinburgh
        Route r3 = new Route("R3", "North Express");
        r3.addStop(new RouteStop(manchester, null,                  LocalTime.of(11, 0),  1));
        r3.addStop(new RouteStop(leeds,      LocalTime.of(11, 45),  LocalTime.of(11, 55), 2));
        r3.addStop(new RouteStop(york,       LocalTime.of(12, 30),  LocalTime.of(12, 40), 3));
        r3.addStop(new RouteStop(edinburgh,  LocalTime.of(14, 30),  null,                  4));

        // Route 4: London → Oxford → Birmingham
        Route r4 = new Route("R4", "Midlands Connector");
        r4.addStop(new RouteStop(london,     null,                  LocalTime.of(9, 0),   1));
        r4.addStop(new RouteStop(oxford,     LocalTime.of(10, 0),   LocalTime.of(10, 10), 2));
        r4.addStop(new RouteStop(birmingham, LocalTime.of(11, 30),  null,                  3));

        // Route 5: London → Cambridge
        Route r5 = new Route("R5", "Cambridge Shuttle");
        r5.addStop(new RouteStop(london,    null,                  LocalTime.of(8, 0),  1));
        r5.addStop(new RouteStop(cambridge, LocalTime.of(9, 15),   null,                2));

        // Route 6: London → Birmingham (afternoon)
        Route r6 = new Route("R6", "Afternoon Midlands");
        r6.addStop(new RouteStop(london,     null,                  LocalTime.of(14, 0),  1));
        r6.addStop(new RouteStop(oxford,     LocalTime.of(15, 0),   LocalTime.of(15, 10), 2));
        r6.addStop(new RouteStop(birmingham, LocalTime.of(16, 30),  LocalTime.of(16, 40), 3));
        r6.addStop(new RouteStop(manchester, LocalTime.of(18, 0),   null,                  4));

        for (Route r : new Route[]{r1, r2, r3, r4, r5, r6}) {
            routeRepo.add(r);
        }

        // --- TRAINS ------------------------------------------------------------
        trainRepo.add(new Train("T101", "Coastal Express",        r1, 150));
        trainRepo.add(new Train("T102", "Southern Arrow",         r1, 120));
        trainRepo.add(new Train("T201", "Intercity Falcon",       r2, 200));
        trainRepo.add(new Train("T202", "Midlands Flyer",         r2, 180));
        trainRepo.add(new Train("T301", "Northern Star",          r3, 160));
        trainRepo.add(new Train("T401", "Oxford Connector",       r4, 100));
        trainRepo.add(new Train("T501", "Cambridge Scholar",      r5, 80));
        trainRepo.add(new Train("T601", "Afternoon Rattler",      r6, 170));

        System.out.println("  Data seeded: " +
            stationRepo.findAll().size() + " stations, " +
            routeRepo.findAll().size() + " routes, " +
            trainRepo.findAll().size() + " trains.");
    }
}
