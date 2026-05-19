package bg.sofia.uni.fmi.mjt.frauddetector.analyzer;

import bg.sofia.uni.fmi.mjt.frauddetector.rule.Rule;
import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Channel;
import bg.sofia.uni.fmi.mjt.frauddetector.transaction.Transaction;

import java.io.BufferedReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

public class TransactionAnalyzerImpl implements TransactionAnalyzer {
    private final List<Transaction> transactions;
    private final List<Rule> rules;

    public TransactionAnalyzerImpl(Reader reader, List<Rule> rules) {
        if (reader == null) {
            throw new IllegalArgumentException("Reader should not be null");
        }
        var bufferedReader = new BufferedReader(reader);
        double weightsSum = 0;
        this.transactions = bufferedReader.lines().skip(1).map(Transaction::of).toList();
        for (Rule rule: rules) {
            if (rule == null || rule.weight() < 0 || rule.weight() > 1) {
                throw new IllegalArgumentException("Rule should be valid");
            }
            weightsSum += rule.weight();
        }
        if (weightsSum != 1) {
            throw new IllegalArgumentException("Weights sum should equal to one");
        }
        this.rules = rules;
    }

    @Override
    public List<Transaction> allTransactions() {
        return List.copyOf(this.transactions);
    }

    @Override
    public List<String> allAccountIDs() {
        return transactions.stream().map(Transaction::accountID).distinct().toList();
    }

    @Override
    public Map<Channel, Integer> transactionCountByChannel() {
        long atmCount = transactions.stream()
            .filter(transaction -> transaction.channel().equals(Channel.ATM)).count();
        long branchCount = transactions.stream()
            .filter(transaction -> transaction.channel().equals(Channel.BRANCH)).count();
        long onlineCount = transactions.stream()
            .filter(transaction -> transaction.channel().equals(Channel.ONLINE)).count();
        Map<Channel, Integer> channelsCountMap = new HashMap<>();
        if (atmCount > 0) {
            channelsCountMap.put(Channel.ATM, (int)atmCount);
        }
        if (branchCount > 0) {
            channelsCountMap.put(Channel.BRANCH, (int)branchCount);
        }
        if (onlineCount > 0) {
            channelsCountMap.put(Channel.ONLINE, (int)onlineCount);
        }

        return channelsCountMap;
    }

    @Override
    public double amountSpentByUser(String accountID) {
        if (accountID == null || accountID.isBlank()) {
            throw new IllegalArgumentException("Account ID should not be null or empty");
        }

        return transactions.stream()
            .filter(transaction -> transaction.accountID().equals(accountID))
            .map(Transaction::transactionAmount).reduce(0.0, Double::sum);
    }

    @Override
    public List<Transaction> allTransactionsByUser(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Account ID should not be null or empty");
        }

        return transactions.stream()
            .filter(transaction -> transaction.accountID().equals(accountId)).toList();
    }

    @Override
    public double accountRating(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Account ID should not be null or empty");
        }
        List<Transaction> accountTransactions = this.transactions.stream()
            .filter(transaction -> transaction.accountID().equals(accountId)).toList();

        double risk = 0;

        for (Rule rule: this.rules) {
            if (rule.applicable(accountTransactions)) {
                risk += rule.weight();
            }
        }

        return risk;
    }

    @Override
    public SortedMap<String, Double> accountsRisk() {
        List<String> accountIDs = this.transactions.stream()
            .map(Transaction::accountID).distinct().toList();
        SortedMap<String, Double> accountsRisk = new TreeMap<>(
            (a1, a2) -> Double.compare(accountRating(a2), accountRating(a1)));
        for (String accountID: accountIDs) {
            accountsRisk.put(accountID, accountRating(accountID));
        }

        return accountsRisk;
    }
}
