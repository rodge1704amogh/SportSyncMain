package com.sport.dao.PlayerDao;

import com.sport.model.PlayerModel.BookingModel;
import java.util.ArrayList;

public class BookingDao {
    private static final ArrayList<BookingModel> bookingList = new ArrayList<>();

    static {
        bookingList.add(new BookingModel(
                "SS-8241KD",
                "Aarav Sharma",
                "Turf Arena Baner",
                "Football",
                "Sat, 29 Aug 2026",
                "7:00 PM - 8:00 PM",
                1,
                10,
                1125,
                "CONFIRMED",
                "PAID",
                "24 Aug 2026, 10:00 AM"
        ));

        bookingList.add(new BookingModel(
                "SS-8107PB",
                "Aarav Sharma",
                "Smash Point Kothrud",
                "Badminton",
                "Sun, 30 Aug 2026",
                "6:00 AM - 7:00 AM",
                1,
                2,
                400,
                "PENDING PAYMENT",
                "UNPAID",
                "24 Aug 2026, 10:05 AM"
        ));
    }

    public static ArrayList<BookingModel> getAll() {
        if (BookingFirestoreDao.isAvailable()) {
            ArrayList<BookingModel> firestoreBookings = BookingFirestoreDao.getAll();

            if (!firestoreBookings.isEmpty()) {
                return firestoreBookings;
            }
        }

        return new ArrayList<>(bookingList);
    }

    public static void add(BookingModel booking) {
        if (booking == null) {
            return;
        }

        if (BookingFirestoreDao.isAvailable()) {
            BookingFirestoreDao.add(booking);
        }

        if (getLocalById(booking.getBookingId()) == null) {
            bookingList.add(0, booking);
        }
    }

    public static BookingModel getById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return null;
        }

        if (BookingFirestoreDao.isAvailable()) {
            BookingModel firestoreBooking = BookingFirestoreDao.getById(bookingId);

            if (firestoreBooking != null) {
                return firestoreBooking;
            }
        }

        return getLocalById(bookingId);
    }

    public static void update(BookingModel updatedBooking) {
        if (updatedBooking == null) {
            return;
        }

        if (BookingFirestoreDao.isAvailable()) {
            BookingFirestoreDao.update(updatedBooking);
        }

        for (int i = 0; i < bookingList.size(); i++) {
            if (bookingList.get(i).getBookingId().equalsIgnoreCase(updatedBooking.getBookingId())) {
                bookingList.set(i, updatedBooking);
                return;
            }
        }

        bookingList.add(0, updatedBooking);
    }

    public static ArrayList<BookingModel> getByPlayerName(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            return new ArrayList<>();
        }

        if (BookingFirestoreDao.isAvailable()) {
            ArrayList<BookingModel> firestoreBookings = BookingFirestoreDao.getByPlayerName(playerName);

            if (!firestoreBookings.isEmpty()) {
                return firestoreBookings;
            }
        }

        ArrayList<BookingModel> result = new ArrayList<>();

        for (BookingModel booking : bookingList) {
            if (booking.getPlayerName().equalsIgnoreCase(playerName)) {
                result.add(booking);
            }
        }

        return result;
    }

    private static BookingModel getLocalById(String bookingId) {
        for (BookingModel booking : bookingList) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId)) {
                return booking;
            }
        }

        return null;
    }
}
