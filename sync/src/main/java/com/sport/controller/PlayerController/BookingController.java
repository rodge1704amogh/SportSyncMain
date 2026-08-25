package com.sport.controller.PlayerController;

import com.sport.dao.PlayerDao.BookingDao;
import com.sport.model.PlayerModel.BookingModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class BookingController {

    public static ArrayList<BookingModel> getAllBookings() {
        return BookingDao.getAll();
    }

    public static BookingModel getBookingById(String bookingId) {
        return BookingDao.getById(bookingId);
    }

    // Old method kept for compatibility
    public static BookingModel createBooking(String playerName, String venueName, String sport,
                                             String bookingDate, String timeSlot, int durationHours,
                                             int playerCount, int amount) {
        return createBooking(playerName, "", venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
    }

    // New method with player email
    public static BookingModel createBooking(String playerName, String playerEmail, String venueName, String sport,
                                             String bookingDate, String timeSlot, int durationHours,
                                             int playerCount, int amount) {
        String bookingId = generateBookingId();
        String bookedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        BookingModel booking = new BookingModel(
                bookingId,
                playerName,
                playerEmail,
                venueName,
                sport,
                bookingDate,
                timeSlot,
                durationHours,
                playerCount,
                amount,
                "CONFIRMED",
                "PAID",
                bookedAt
        );

        BookingDao.add(booking);
        return booking;
    }

    public static BookingModel markBookingPaid(String bookingId) {
        BookingModel booking = BookingDao.getById(bookingId);

        if (booking == null) {
            return null;
        }

        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");

        BookingDao.update(booking);
        return booking;
    }

    private static String generateBookingId() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("SS-");

        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }

        return sb.toString();
    }
}
