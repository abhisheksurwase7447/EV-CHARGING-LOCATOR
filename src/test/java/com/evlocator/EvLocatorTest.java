package com.evlocator;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.Booking;
import com.evlocator.model.ChargingStation;
import com.evlocator.model.SocCalculator;
import com.evlocator.model.User;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EvLocatorTest {

    @Test
    void testCoulombCountingSoc() {
        double updated = SocCalculator.calculateSocCoulombCounting(80.0, 0.17, 20.0, 100.0);
        assertTrue(updated < 80.0 && updated > 78.5, "SOC should decrease from 80% after 20s at 0.17A");
    }

    @Test
    void testDistanceAndPriorityEligibility() {
        double dist = SocCalculator.distanceKm(18.5204, 73.8567, 18.5204, 73.8567);
        assertEquals(0.0, dist);
        assertTrue(SocCalculator.isEligibleForPriorityBooking(true, 25.0, 3.0));
        assertFalse(SocCalculator.isEligibleForPriorityBooking(true, 50.0, 3.0));
        assertFalse(SocCalculator.isEligibleForPriorityBooking(true, 25.0, 8.0));
    }

    @Test
    void testAuthenticationAndRegistration() {
        String uname = "testuser_" + UUID.randomUUID().toString().substring(0, 6);
        assertTrue(DataService.registerUser(uname, "pass123", User.Role.EV_USER));
        assertFalse(DataService.registerUser(uname, "pass123", User.Role.EV_USER));

        Optional<User> ok = DataService.authenticate(uname, "pass123");
        assertTrue(ok.isPresent());
        assertTrue(DataService.authenticate(uname, "wrong").isEmpty());
    }

    @Test
    void testBookingConstraintsAndPayment() {
        String uname = "driver_" + UUID.randomUUID().toString().substring(0, 6);
        DataService.registerUser(uname, "pass123", User.Role.EV_USER);
        User user = DataService.authenticate(uname, "pass123").orElseThrow();
        ChargingStation station = DataService.getAllStations().get(0);

        Booking booking = DataService.bookSlot(user, station, "10:00-11:00", 10.0);
        assertNotNull(booking.getBookingId());
        assertEquals(Booking.Status.BOOKED, booking.getStatus());

        // One active slot per user constraint
        assertThrows(IllegalStateException.class,
                () -> DataService.bookSlot(user, station, "11:00-12:00", 5.0));

        DataService.markBookingPaid(booking.getBookingId());
        Booking updated = DataService.getBookingsForUser(uname).get(0);
        assertEquals(Booking.PaymentStatus.PAID, updated.getPaymentStatus());
        assertEquals(Booking.Status.COMPLETED, updated.getStatus());
    }
}
