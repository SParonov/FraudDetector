package bg.sofia.uni.fmi.mjt.frauddetector.rule;

import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ZScoreRuleTest {
    private static final String[] transactionLines = {
        "TX000001,AC00128,14.09,2023-04-11 16:29:14,San Diego,ATM",
        "TX000004,AC00070,184.5,2023-05-05 16:32:11,Raleigh,Online",
        "TX000005,AC00411,13.45,2023-10-16 17:51:24,Atlanta,Online",
        "TX000006,AC00393,92.15,2023-04-03 17:15:01,Oklahoma City,ATM"
    };
    List<Transaction> transactions;
    Rule zsRule;

    @BeforeEach
    void setUp() {
        transactions = new ArrayList<>();
        transactions.add(Transaction.of(transactionLines[0]));
        transactions.add(Transaction.of(transactionLines[1]));
        transactions.add(Transaction.of(transactionLines[2]));
        transactions.add(Transaction.of(transactionLines[3]));

        zsRule = new ZScoreRule(1, 0.25);
    }

    @Test
    void testWeightAndApplicable() {
        assertEquals(0.25, zsRule.weight());
        assertTrue(zsRule.applicable(transactions));
        assertFalse(new ZScoreRule(2, 0.25).applicable(transactions));
        assertFalse(zsRule.applicable(new ArrayList<>()));
    }
}
