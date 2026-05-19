package bg.sofia.uni.fmi.mjt.frauddetector.rule;

import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Transaction;

import java.util.List;

import static java.lang.Math.sqrt;

public class ZScoreRule implements Rule {
    private final double zScoreThreshold;
    private final double weight;

    public ZScoreRule(double zScoreThreshold, double weight) {
        this.zScoreThreshold = zScoreThreshold;
        this.weight = weight;
    }

    @Override
    public boolean applicable(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            return false;
        }
        int n = transactions.size();
        double avg = transactions.stream()
            .map(Transaction::transactionAmount).reduce(0.0, Double::sum)
            / n;

        double stDevSum = transactions.stream()
            .map(Transaction::transactionAmount)
            .reduce(0.0, (prev, curr) -> prev + (curr - avg) * (curr - avg));

        double stDev = sqrt(stDevSum / n);

        for (Transaction transaction: transactions) {
            double zScore = (transaction.transactionAmount() - avg) / stDev;
            if (zScore > zScoreThreshold) {
                return true;
            }
        }

        return false;
    }

    @Override
    public double weight() {
        return this.weight;
    }
}
