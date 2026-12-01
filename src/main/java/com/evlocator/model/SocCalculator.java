package com.evlocator.model;

/**
 * Implements the Coulomb Counting Method for State of Charge (SOC) estimation (Report §1.3)
 * and the Mathematical Model constraints for slot booking (PPT Slides 12-14).
 */
public final class SocCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private SocCalculator() {}

    /**
     * Estimates updated SOC (%) using the Coulomb Counting Method:
     * SOC_new = SOC_initial - ((currentAmps * durationSeconds) / (capacityMah * 3.6)) * 100
     *
     * @param initialSocPercent initial SOC in % (0-100)
     * @param currentAmps       discharge current in Amperes (positive = discharging)
     * @param durationSeconds   elapsed time in seconds
     * @param capacityMah       battery capacity in mAh
     * @return updated SOC clamped between 0 and 100
     */
    public static double calculateSocCoulombCounting(double initialSocPercent, double currentAmps,
                                                     double durationSeconds, double capacityMah) {
        if (capacityMah <= 0) {
            throw new IllegalArgumentException("Battery capacity must be positive.");
        }
        // Charge consumed in mAh = (I * 1000) * (t / 3600) = (I * t) / 3.6
        double consumedMah = (currentAmps * durationSeconds) / 3.6;
        double deltaSoc = (consumedMah / capacityMah) * 100.0;
        double updated = initialSocPercent - deltaSoc;
        return Math.max(0.0, Math.min(100.0, Math.round(updated * 100.0) / 100.0));
    }

    /**
     * Calculates Haversine distance in kilometers between two GPS coordinates.
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(EARTH_RADIUS_KM * c * 100.0) / 100.0;
    }

    /**
     * Mathematical Model (PPT Slide 14):
     * Book Slot = 1 if (Slot is available) AND (SOC < 30%) AND (Distance <= 5 km), else 0.
     */
    public static boolean isEligibleForPriorityBooking(boolean slotAvailable, double socPercent, double distanceKm) {
        return slotAvailable && socPercent < 30.0 && distanceKm <= 5.0;
    }
}
