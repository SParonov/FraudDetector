package bg.sofia.uni.fmi.mjt.frauddetector.rule;

import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Transaction;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAmount;
import java.util.List;

public class FrequencyRule implements Rule {
    private final int transactionThreshold;
    private final TemporalAmount timeWindow ;
    private final double weight;

    public FrequencyRule(int transactionCountThreshold, TemporalAmount timeWindow, double weight) {
        this.transactionThreshold = transactionCountThreshold;
        this.timeWindow = timeWindow;
        this.weight = weight;
    }

    @Override
    public boolean applicable(List<Transaction> transactions) {
        int count = 0;
        for (Transaction transaction: transactions) {
            for (Transaction other: transactions) {
                if (transaction.equals(other)) {
                    continue;
                }
                LocalDateTime bigger = null;
                LocalDateTime smaller = null;
                if (transaction.transactionDate().isAfter(other.transactionDate())) {
                    bigger = transaction.transactionDate();
                    smaller = other.transactionDate();
                } else {
                    smaller = transaction.transactionDate();
                    bigger = other.transactionDate();
                }

                if (bigger.minus(timeWindow).isBefore(smaller)) {
                    count++;
                }
            }
        }
        return count / 2 >= transactionThreshold;
    }

    @Override
    public double weight() {
        return this.weight;
    }
}
