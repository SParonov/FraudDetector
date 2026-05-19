package bg.sofia.uni.fmi.mjt.frauddetector.transaction;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Transaction(String transactionID, String accountID,
                          double transactionAmount, LocalDateTime transactionDate,
                          String location, Channel channel) {
    static final int THIRD = 3;
    static final int FOURTH = 4;
    static final int FIFTH = 5;

    public Transaction {
        if (transactionID == null || transactionID.isBlank()) {
            throw new IllegalArgumentException("Transaction ID should not be null or empty");
        }

        if (accountID == null || accountID.isBlank()) {
            throw new IllegalArgumentException("Account ID should not be null or empty");
        }

        if (transactionAmount <= 0) {
            throw new IllegalArgumentException("Transaction amount should ");
        }

        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date should not be null");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location should not be null or empty");
        }

        if (channel != Channel.ATM && channel != Channel.BRANCH && channel != Channel.ONLINE) {
            throw new IllegalArgumentException("Channel should not be null");
        }
    }

    private static Channel getChannel(String channelStr) {
        return switch (channelStr) {
            case "ATM" -> Channel.ATM;
            case "Branch" -> Channel.BRANCH;
            case "Online" -> Channel.ONLINE;
            default -> throw new IllegalArgumentException("Channel provided should be valid");
        };
    }

    public static Transaction of(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Line should not be null or empty");
        }
        String[] parts = line.split(",");

        if (parts.length != FIFTH + 1) {
            throw new IllegalArgumentException("Field number should be 6");
        }

        return new Transaction(parts[0], parts[1], Double.parseDouble(parts[2]),
            LocalDateTime.parse(parts[THIRD], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            parts[FOURTH], getChannel(parts[FIFTH]));
    }
}
