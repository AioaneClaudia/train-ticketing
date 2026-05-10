package com.trainticket.email;

import com.trainticket.model.Ticket;
import com.trainticket.model.Train;

import java.util.List;

/**
 * Email service that simulates sending emails by printing to the console.
 *
 * In a production system, this would be replaced with a real SMTP integration
 * (e.g., using JavaMail API / Jakarta Mail with SMTP configuration).
 */
public class EmailService {

    private static final String SEPARATOR = "-".repeat(60);

    /**
     * Sends a booking confirmation email for a single ticket.
     */
    public void sendBookingConfirmation(Ticket ticket) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("[EMAIL] EMAIL SENT → " + ticket.getPassenger().getEmail());
        System.out.println(SEPARATOR);
        System.out.println("Subject: Booking Confirmation – Ticket " + ticket.getTicketId());
        System.out.println();
        System.out.println("Dear " + ticket.getPassenger().getName() + ",");
        System.out.println();
        System.out.println("Your ticket has been successfully booked. Here are your details:");
        System.out.println();
        System.out.println(ticket);
        System.out.println("Train departure from : " + ticket.getFromStation().getName());
        Train t = ticket.getTrain();
        String dep = t.getEffectiveDepartureTime(ticket.getFromStation().getId()) != null
                ? t.getEffectiveDepartureTime(ticket.getFromStation().getId()).toString()
                : "N/A";
        String arr = t.getEffectiveArrivalTime(ticket.getToStation().getId()) != null
                ? t.getEffectiveArrivalTime(ticket.getToStation().getId()).toString()
                : "N/A";
        System.out.println("Scheduled departure  : " + dep);
        System.out.println("Scheduled arrival    : " + arr);
        System.out.println();
        System.out.println("Thank you for travelling with us!");
        System.out.println("TrainTicket System");
        System.out.println(SEPARATOR);
    }

    /**
     * Sends booking confirmations for multiple tickets (bulk booking).
     */
    public void sendBulkBookingConfirmation(List<Ticket> tickets) {
        for (Ticket ticket : tickets) {
            sendBookingConfirmation(ticket);
        }
    }

    /**
     * Sends a delay notification to all passengers on a given train.
     */
    public void sendDelayNotification(Train train, List<Ticket> affectedTickets, int delayMinutes) {
        if (affectedTickets.isEmpty()) {
            System.out.println("  (No passengers to notify for train " + train.getId() + ")");
            return;
        }
        for (Ticket ticket : affectedTickets) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("[EMAIL] EMAIL SENT → " + ticket.getPassenger().getEmail());
            System.out.println(SEPARATOR);
            System.out.println("Subject: [WARNING]  Delay Notice – Train " + train.getName() + " (" + train.getId() + ")");
            System.out.println();
            System.out.println("Dear " + ticket.getPassenger().getName() + ",");
            System.out.println();
            System.out.println("We regret to inform you that train " + train.getName() +
                    " (" + train.getId() + ") is delayed by " + delayMinutes + " minute(s).");
            System.out.println();
            System.out.println("Your affected booking:");
            System.out.println("  Ticket ID : " + ticket.getTicketId());
            System.out.println("  From      : " + ticket.getFromStation().getName());
            System.out.println("  To        : " + ticket.getToStation().getName());
            System.out.println();

            String newDep = train.getEffectiveDepartureTime(ticket.getFromStation().getId()) != null
                    ? train.getEffectiveDepartureTime(ticket.getFromStation().getId()).toString()
                    : "N/A";
            String newArr = train.getEffectiveArrivalTime(ticket.getToStation().getId()) != null
                    ? train.getEffectiveArrivalTime(ticket.getToStation().getId()).toString()
                    : "N/A";
            System.out.println("  New estimated departure : " + newDep);
            System.out.println("  New estimated arrival   : " + newArr);
            System.out.println();
            System.out.println("We apologise for any inconvenience caused.");
            System.out.println("TrainTicket System");
            System.out.println(SEPARATOR);
        }
    }
}
