package bg.sofia.uni.fmi.mjt.frauddetector.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransactionTest {
    private static Transaction dummyTransaction;

    @BeforeEach
    void setUp() {
        dummyTransaction = new Transaction("TX000001", "AC00128",14.09,
            LocalDateTime.of(2023, 4, 11, 16, 29, 14),
            "San Diego" ,Channel.ATM);
    }

    @Test
    void testTransactionOf() {
        Transaction transaction = Transaction.of("TX000001,AC00128,14.09,2023-04-11 16:29:14,San Diego,ATM");
        assertEquals("TX000001", transaction.transactionID(),
            "Transaction id should not be different than the expected value");
        assertEquals("AC00128", transaction.accountID(),
            "Account id should not be different than the expected value");
        assertEquals(14.09, transaction.transactionAmount(),
            "Transaction amount should not be different than the expected value");
        assertEquals(LocalDateTime.of(2023, 4, 11, 16, 29, 14),
            transaction.transactionDate(),
            "Transaction date should not be different than the expected value");
        assertEquals("San Diego", transaction.location(),
            "Transaction location should not be different than the expected value");
        assertEquals(Channel.ATM, transaction.channel(),
            "Transaction channel should not be different than the expected value");
    }

    @Test
    void testTransactionBlankTransactionID() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction("",
            dummyTransaction.accountID(), dummyTransaction.transactionAmount(),
            dummyTransaction.transactionDate(), dummyTransaction.location(),
            dummyTransaction.channel()), "Transaction with blank transaction id should throw");
    }

    @Test
    void testTransactionBlankAccountID() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(dummyTransaction.transactionID(),
            " ", dummyTransaction.transactionAmount(),
            dummyTransaction.transactionDate(), dummyTransaction.location(),
            dummyTransaction.channel()), "Transaction with blank account id should throw");
    }

    @Test
    void testTransactionAmountBelowZero() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(dummyTransaction.transactionID(),
            dummyTransaction.accountID(), -1,
            dummyTransaction.transactionDate(), dummyTransaction.location(),
            dummyTransaction.channel()), "Transaction with amount below zero should throw");
    }

    @Test
    void testTransactionLocationBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(dummyTransaction.transactionID(),
            dummyTransaction.accountID(), dummyTransaction.transactionAmount(),
            dummyTransaction.transactionDate(), " ",
            dummyTransaction.channel()), "Transaction with null id should throw");
    }

    @Test
    void testTransactionChannelInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(dummyTransaction.transactionID(),
            dummyTransaction.accountID(), dummyTransaction.transactionAmount(),
            dummyTransaction.transactionDate(), dummyTransaction.location(),
            Channel.INVALID), "Transaction with invalid channel should throw");
    }
}