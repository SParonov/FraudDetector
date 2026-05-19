package bg.sofia.uni.fmi.mjt.frauddetector.analyzer;

import bg.sofia.uni.fmi.mjt.frauddetector.rule.FrequencyRule;
import bg.sofia.uni.fmi.mjt.frauddetector.rule.LocationsRule;
import bg.sofia.uni.fmi.mjt.frauddetector.rule.Rule;
import bg.sofia.uni.fmi.mjt.frauddetector.rule.SmallTransactionsRule;
import bg.sofia.uni.fmi.mjt.frauddetector.rule.ZScoreRule;
import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Channel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.io.StringReader;
import java.time.Period;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransactionAnalyzerTest {
    private TransactionAnalyzer analyzer;

    @BeforeEach
    void setUp(){
        String transactions =
            "TransactionID,AccountID,TransactionAmount,TransactionDate,Location,Channel\n" +
            "TX000001,AC00128,1000000,2023-04-11 16:29:14,San Diego,ATM\n" +
            "TX000004,AC00070,184.5,2023-05-05 16:32:11,Raleigh,Online\n" +
            "TX000005,AC00411,13.45,2023-10-16 17:51:24,Atlanta,Online\n" +
            "TX000006,AC00393,92.15,2023-04-03 17:15:01,Oklahoma City,ATM\n" +
            "TX000402,AC00128,137.35,2023-03-29 18:12:17,Sacramento,Online\n" +
            "TX000556,AC00433,1282.86,2023-05-15 16:52:40,Austin,Branch\n";

        Reader reader = new StringReader(transactions);
        assertNotNull(reader, "Reader should not be null");
        List<Rule> rules = List.of(
            new ZScoreRule(0.5, 0.3),
            new LocationsRule(3, 0.4),
            new FrequencyRule(4, Period.ofWeeks(4), 0.25),
            new SmallTransactionsRule(1, 10.20, 0.05)
        );
        analyzer = new TransactionAnalyzerImpl(reader, rules);
        assertNotNull(analyzer, "Analyzer should not be null");
    }

    @Test
    void testAllTransactions() {
        assertEquals(6, analyzer.allTransactions().size());
        assertNotNull(analyzer.allTransactions().getFirst());
    }

    @Test
    void testAllAccountIDs() {
        assertEquals(5, analyzer.allAccountIDs().size());
    }

    @Test
    void testTransactionCountByChannel() {
        assertEquals(3, analyzer.transactionCountByChannel().size());
        assertEquals(2, analyzer.transactionCountByChannel().get(Channel.ATM));
    }

    @Test
    void testAmountSpentByUser() {
        assertEquals(184.5, analyzer.amountSpentByUser("AC00070"));
        assertThrows(IllegalArgumentException.class, ()->analyzer.amountSpentByUser(null));
    }

    @Test
    void testAllTransactionsByUser() {
        assertEquals(1, analyzer.allTransactionsByUser("AC00070").size());
        assertThrows(IllegalArgumentException.class, ()->analyzer.allTransactionsByUser(null));
    }

    @Test
    void testAccountRating() {
        assertEquals(0.3, analyzer.accountRating("AC00128"));
    }

    @Test
    void testAccountsRisk() {
        assertEquals(0.3, analyzer.accountsRisk().firstEntry().getValue());
    }
}
