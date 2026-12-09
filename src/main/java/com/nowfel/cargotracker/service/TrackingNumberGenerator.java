package com.nowfel.cargotracker.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Generates tracking numbers like CJ12345675.
 * The last digit is a mod-7 check digit (the scheme used on airline air waybills),
 * so a mistyped number can usually be caught before hitting the database.
 */
@Component
public class TrackingNumberGenerator {

    private static final String PREFIX = "CJ";
    private final SecureRandom random = new SecureRandom();

    public String next() {
        int serial = 1_000_000 + random.nextInt(9_000_000); // 7 digits
        return PREFIX + serial + (serial % 7);
    }

    public static boolean isValid(String trackingNumber) {
        if (trackingNumber == null || !trackingNumber.matches("^CJ\\d{8}$")) {
            return false;
        }
        int serial = Integer.parseInt(trackingNumber.substring(2, 9));
        int check = trackingNumber.charAt(9) - '0';
        return serial % 7 == check;
    }
}
