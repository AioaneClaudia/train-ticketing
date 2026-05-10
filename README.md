# Train Ticketing Application

A Java command-line train ticketing system supporting passenger bookings, journey search with connections, and full administrator management of routes, trains, stations, and delays.

---

## Table of Contents

1. [Project Structure](#project-structure)
2. [Architecture](#architecture)
3. [How to Build and Run](#how-to-build-and-run)
4. [Predefined Data](#predefined-data)
5. [Functionality & Examples](#functionality--examples)
   - [a) Booking Tickets](#a-booking-tickets)
   - [b) Journey Search](#b-journey-search)
   - [c) Admin Operations](#c-admin-operations)
6. [Email Notifications](#email-notifications)
7. [Design Decisions](#design-decisions)

---

## Project Structure

```
train-ticketing/
├── src/
│   └── main/java/com/trainticket/
│       ├── TrainTicketingApp.java        # Entry point / main menu
│       ├── model/
│       │   ├── Station.java              # A train station
│       │   ├── RouteStop.java            # A station within a route (with times)
│       │   ├── Route.java                # An ordered sequence of stops
│       │   ├── Train.java                # A train operating a route
│       │   ├── Passenger.java            # A person booking a ticket
│       │   ├── Ticket.java               # A booked ticket
│       │   └── JourneyOption.java        # A search result (one or more legs)
│       ├── repository/
│       │   ├── StationRepository.java
│       │   ├── RouteRepository.java
│       │   ├── TrainRepository.java
│       │   └── TicketRepository.java
│       ├── service/
│       │   ├── BookingService.java       # Book tickets, prevent overbooking
│       │   ├── JourneySearchService.java # Direct & connecting journey search
│       │   └── AdminService.java         # Admin CRUD + delay management
│       ├── email/
│       │   └── EmailService.java         # Simulated email (console output)
│       ├── cli/
│       │   ├── CustomerCLI.java          # Customer-facing menus
│       │   └── AdminCLI.java             # Admin menus (password-protected)
│       └── util/
│           ├── DataSeeder.java           # Predefined stations/routes/trains
│           └── ConsoleInput.java         # Scanner helper
├── dist/
│   └── train-ticketing.jar              # Compiled, runnable JAR
└── README.md
```

---

## Architecture

The application follows a layered architecture:

```
CLI layer (CustomerCLI, AdminCLI)
        |
Service layer (BookingService, JourneySearchService, AdminService)
        |
Repository layer (StationRepository, RouteRepository, TrainRepository, TicketRepository)
        |
Model layer (Station, Route, RouteStop, Train, Ticket, Passenger, JourneyOption)
```

- **Models** are plain Java objects with no dependencies.
- **Repositories** are simple in-memory `LinkedHashMap`-backed stores (no database required).
- **Services** contain all business logic and call repositories and the email service.
- **CLI** classes handle user input and call services. They contain no business logic.
- **EmailService** simulates email sending by printing formatted messages to the console. In a real deployment, this class would be replaced with a Jakarta Mail / SMTP implementation.

---

## How to Build and Run

### Requirements

- Java 21+ (`javac`, `java`)

### Compile from source

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

### Run from compiled classes

```bash
java -cp out com.trainticket.TrainTicketingApp
```

### Run from the pre-built JAR

```bash
java -jar dist/train-ticketing.jar
```

---

## Predefined Data

The application seeds the following data on startup:

### Stations (10)

| ID  | Name                     | City         |
|-----|--------------------------|--------------|
| LON | London Victoria          | London       |
| GTW | Gatwick Airport          | Gatwick      |
| BTN | Brighton Central         | Brighton     |
| MAN | Manchester Piccadilly    | Manchester   |
| BHM | Birmingham New Street    | Birmingham   |
| LDS | Leeds City               | Leeds        |
| EDI | Edinburgh Waverley       | Edinburgh    |
| YRK | York                     | York         |
| CBG | Cambridge                | Cambridge    |
| OXF | Oxford                   | Oxford       |

### Routes (6)

| ID | Name                      | Stops                                      |
|----|---------------------------|--------------------------------------------|
| R1 | London–Brighton Express   | LON 06:00 → GTW 06:30/06:35 → BTN 07:10   |
| R2 | London–Manchester Intercity | LON 07:00 → BHM 08:30/08:40 → MAN 10:00 |
| R3 | North Express             | MAN 11:00 → LDS 11:45/11:55 → YRK 12:30/12:40 → EDI 14:30 |
| R4 | Midlands Connector        | LON 09:00 → OXF 10:00/10:10 → BHM 11:30   |
| R5 | Cambridge Shuttle         | LON 08:00 → CBG 09:15                      |
| R6 | Afternoon Midlands        | LON 14:00 → OXF 15:00/15:10 → BHM 16:30/16:40 → MAN 18:00 |

### Trains (8)

| ID   | Name               | Route | Seats |
|------|--------------------|-------|-------|
| T101 | Coastal Express    | R1    | 150   |
| T102 | Southern Arrow     | R1    | 120   |
| T201 | Intercity Falcon   | R2    | 200   |
| T202 | Midlands Flyer     | R2    | 180   |
| T301 | Northern Star      | R3    | 160   |
| T401 | Oxford Connector   | R4    | 100   |
| T501 | Cambridge Scholar  | R5    | 80    |
| T601 | Afternoon Rattler  | R6    | 170   |

---

## Functionality & Examples

### a) Booking Tickets

#### Book a single ticket

Select: **Main Menu → 1 (Customer portal) → 2 (Book a ticket)**

```
--- Book a Single Ticket ----------------------------------
Enter Train ID: T101
Enter FROM station ID: LON
Enter TO   station ID: BTN
Your name: Alice Smith
Your email: alice@example.com

  SUCCESS: Ticket 97B21B14 booked (Seat 1).

------------------------------------------------------------
[EMAIL] EMAIL SENT -> alice@example.com
------------------------------------------------------------
Subject: Booking Confirmation - Ticket 97B21B14

Dear Alice Smith,

Your ticket has been successfully booked. Here are your details:

=== TICKET [97B21B14] ===
  Passenger   : Alice Smith <alice@example.com>
  Train       : Coastal Express (T101)
  From        : London Victoria  ->  To: Brighton Central
  Seat        : 1
  Booked on   : 2026-05-09 11:37

Train departure from : London Victoria
Scheduled departure  : 06:00
Scheduled arrival    : 07:10

Thank you for travelling with us!
TrainTicket System
------------------------------------------------------------
```

#### Book multiple tickets

Select: **Customer portal → 3 (Book multiple tickets)**

```
--- Book Multiple Tickets ---------------------------------
Enter Train ID: T201
Enter FROM station ID: LON
Enter TO   station ID: MAN
Number of tickets: 2
  Passenger 1:
    Name: Bob Jones
    Email: bob@example.com
  Passenger 2:
    Name: Carol White
    Email: carol@example.com

  Booking 2 ticket(s) on train Intercity Falcon...
  SUCCESS: Ticket A4F21B88 booked (Seat 1).

  [EMAIL] EMAIL SENT -> bob@example.com
  ...

  SUCCESS: Ticket C3D90F11 booked (Seat 2).

  [EMAIL] EMAIL SENT -> carol@example.com
  ...

  2 of 2 tickets booked successfully.
```

#### Overbooking prevention

If a train has no remaining seats, the booking is rejected:

```
Enter Train ID: T501          <- Cambridge Scholar has 80 seats, all full
Enter FROM station ID: LON
Enter TO   station ID: CBG
Your name: Dave Brown
Your email: dave@example.com

  ERROR: No seats available on train Cambridge Scholar. All 80 seats are booked.
```

#### Invalid route direction

```
Enter Train ID: T101
Enter FROM station ID: BTN
Enter TO   station ID: LON
...
  ERROR: Train Coastal Express does not connect those stations in that direction.
```

---

### b) Journey Search

Select: **Customer portal → 1 (Search journeys)**

#### Direct connection

```
Enter FROM station ID: LON
Enter TO   station ID: BTN

Searching journeys from London Victoria to Brighton Central...

Found 4 journey option(s):

Option 1:
Direct journey:
  Train Coastal Express (T101) | London Victoria      06:00 --> Brighton Central     07:10

Option 2:
Direct journey:
  Train Southern Arrow (T102) | London Victoria      06:00 --> Brighton Central     07:10

Option 3:
Journey with 1 connection(s):
  Train Coastal Express (T101) | London Victoria      06:00 --> Gatwick Airport      06:30
  --- CONNECTION ---
  Train Southern Arrow (T102) | Gatwick Airport      06:35 --> Brighton Central     07:10

Option 4:
Journey with 1 connection(s):
  Train Southern Arrow (T102) | London Victoria      06:00 --> Gatwick Airport      06:30
  --- CONNECTION ---
  Train Coastal Express (T101) | Gatwick Airport      06:35 --> Brighton Central     07:10
```

#### Requiring a changeover

```
Enter FROM station ID: LON
Enter TO   station ID: EDI

Searching journeys from London Victoria to Edinburgh Waverley...

Found 2 journey option(s):

Option 1:
Journey with 1 connection(s):
  Train Intercity Falcon (T201) | London Victoria      07:00 --> Manchester Piccadilly 10:00
  --- CONNECTION ---
  Train Northern Star (T301)    | Manchester Piccadilly 11:00 --> Edinburgh Waverley   14:30

Option 2:
Journey with 1 connection(s):
  Train Midlands Flyer (T202)   | London Victoria      07:00 --> Manchester Piccadilly 10:00
  --- CONNECTION ---
  Train Northern Star (T301)    | Manchester Piccadilly 11:00 --> Edinburgh Waverley   14:30
```

#### No route found

```
Enter FROM station ID: BTN
Enter TO   station ID: EDI

Searching journeys from Brighton Central to Edinburgh Waverley...

  No journeys found between Brighton Central and Edinburgh Waverley.
  There may be no direct or connecting train service between these stations.
```

---

### c) Admin Operations

All admin operations require the password: **`admin123`**

Select: **Main Menu → 2 (Admin portal)**

---

#### Add a new station

Admin menu option **1**:
```
--- Add Station ------------------------------------------
Station ID (e.g. LIV): LIV
Station name: Liverpool Lime Street
City: Liverpool

  Station added: Liverpool Lime Street (Liverpool) [ID: LIV]
```

#### Remove a station

Admin menu option **2**:
```
--- Remove Station ----------------------------------------
Station ID to remove: LIV

  Station removed: LIV
```

#### Modify a station

Admin menu option **3**:
```
--- Modify Station ----------------------------------------
Station ID: CBG
New name (leave blank to keep): Cambridge North
New city (leave blank to keep):

  Station updated: Cambridge North (Cambridge) [ID: CBG]
```

---

#### Add a new route

Admin menu option **5**:
```
--- Add Route -------------------------------------------
Route ID (e.g. R7): R7
Route name: Liverpool Express

  Route created. Use 'Add stop to route' to add stations.
```

#### Add a stop to a route

Admin menu option **8**:
```
--- Add Stop to Route ------------------------------------
Route ID: R7
Station ID: LON
Stop order number: 1
Arrival time (HH:MM, blank for first stop):
Departure time (HH:MM, blank for last stop): 10:00

  Stop added to route: London Victoria
```

#### Remove a stop from a route

Admin menu option **9**:
```
--- Remove Stop from Route --------------------------------
Route ID: R7
Station ID to remove: LON

  Stop removed from route: LON
```

#### Remove a route (in-use guard)

```
--- Remove Route -----------------------------------------
Route ID to remove: R1

  ERROR: Cannot remove route R1 - it is used by one or more trains.
```

---

#### Add a new train

Admin menu option **11**:
```
--- Add Train -------------------------------------------
Train ID (e.g. T901): T901
Train name: Morning Sprinter
Route ID: R5
Total seats: 60

  Train added: Train: Morning Sprinter [ID: T901] | Route: Cambridge Shuttle | Seats: 60 [ON TIME]
```

#### Modify a train

Admin menu option **13**:
```
--- Modify Train ----------------------------------------
Train ID: T901
New name (blank to keep): Cambridge Sprinter
New seat count (blank to keep): 75
New route ID (blank to keep):

  Train updated: Train: Cambridge Sprinter [ID: T901] | Route: Cambridge Shuttle | Seats: 75 [ON TIME]
```

#### Remove a train

Admin menu option **12**:
```
--- Remove Train ----------------------------------------
Train ID to remove: T901

  Train removed: T901
```

---

#### View bookings for a specific train

Admin menu option **15**:
```
--- Bookings for Train ------------------------------------
Train ID: T101

  Train: Coastal Express | Total seats: 150 | Booked: 2 | Available: 148

=== TICKET [97B21B14] ===
  Passenger   : Alice Smith <alice@example.com>
  Train       : Coastal Express (T101)
  From        : London Victoria  ->  To: Brighton Central
  Seat        : 1
  Booked on   : 2026-05-09 11:37

=== TICKET [F0045C21] ===
  Passenger   : Bob Jones <bob@example.com>
  Train       : Coastal Express (T101)
  From        : London Victoria  ->  To: Brighton Central
  Seat        : 2
  Booked on   : 2026-05-09 11:40
```

#### View all bookings

Admin menu option **16**:
```
--- All Bookings -----------------------------------------
Total bookings: 3

=== TICKET [97B21B14] ===
  ...
=== TICKET [F0045C21] ===
  ...
=== TICKET [A1B23C45] ===
  ...
```

---

#### Set a train delay

Admin menu option **17** (notifies all passengers via email):

```
--- Set Train Delay --------------------------------------
Train ID: T101
Delay in minutes (0 to clear delay): 30

  Train Coastal Express (T101) is delayed by 30 minutes.
  Notifying 2 passenger(s)...

------------------------------------------------------------
[EMAIL] EMAIL SENT -> alice@example.com
------------------------------------------------------------
Subject: [WARNING] Delay Notice - Train Coastal Express (T101)

Dear Alice Smith,

We regret to inform you that train Coastal Express (T101) is delayed by 30 minute(s).

Your affected booking:
  Ticket ID : 97B21B14
  From      : London Victoria
  To        : Brighton Central

  New estimated departure : 06:30
  New estimated arrival   : 07:40

We apologise for any inconvenience caused.
TrainTicket System
------------------------------------------------------------

[EMAIL] EMAIL SENT -> bob@example.com
  ... (same format for Bob Jones)
```

#### Clear a delay

```
--- Set Train Delay --------------------------------------
Train ID: T101
Delay in minutes (0 to clear delay): 0

  Train Coastal Express (T101) is now marked as ON TIME.
```

---

## Email Notifications

The `EmailService` class simulates sending emails by printing formatted messages to the console. This design isolates the email logic so that a real implementation (e.g. using Jakarta Mail) only requires changes to that one class, with no changes to any service or model.

Emails are sent automatically in two situations:
1. **Booking confirmation** — immediately after a successful ticket booking.
2. **Delay notification** — when an administrator sets a delay, every passenger with a booking on that train is notified with updated departure/arrival times.

---

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| **In-memory repositories** | Keeps the application self-contained with zero dependencies. Repositories implement a consistent interface so they can be swapped for JPA/database implementations. |
| **Single-changeover search** | Covers the most common real-world case (one connection). The `JourneySearchService` can be extended to support BFS/Dijkstra for arbitrary depth. |
| **Connection time validation** | A connecting journey is only shown if the second train departs *after* the first train arrives at the changeover station. |
| **Delay affects all times** | `Train.getEffectiveDepartureTime()` and `getEffectiveArrivalTime()` add the delay to every stop, so all downstream passengers get correct updated times. |
| **Admin password** | Simple string comparison (`admin123`) for demonstration. In production this would use hashed credentials or an auth provider. |
| **UUID-based ticket IDs** | Short 8-character uppercase hex prefix of a UUID — human-readable but collision-resistant enough for a demo. |
