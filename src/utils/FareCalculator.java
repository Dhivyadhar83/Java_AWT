package utils;

public class FareCalculator {
    private static final double BASE_FARE = 50.0;
    private static final double PER_KM_RATE = 10.0;
    
    public static double calculateFare(double distance) {
        return BASE_FARE + (distance * PER_KM_RATE);
    }
}