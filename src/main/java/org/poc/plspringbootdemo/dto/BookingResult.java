package org.poc.plspringbootdemo.dto;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BookingResult {
    public final boolean success;
    public final String message;

    public static BookingResult successBooked(String seat) {
        return new BookingResult(true, "Booked:" +seat);
    }

    public static BookingResult alreadyBooked(String owner) {
        return new BookingResult(false, "Already Booked by :" +owner);
    }

    public static BookingResult notFound() {
        return new BookingResult(false, "Seat not found");
    }
}
