package com.griddynamics.consumer;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multiset;
import com.griddynamics.consumer.models.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

import static com.google.common.base.Preconditions.checkArgument;

public class TransactionValidadtor {

    private static final Logger logger = LoggerFactory.getLogger(TransactionValidadtor.class);

    private static final ImmutableSet<UUID> transactionCounts = ImmutableSet.of(
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.fromString("22222222-2222-2222-2222-222222222222"),
            UUID.fromString("33333333-3333-3333-3333-333333333333")
    );

    private final Multiset<UUID> transactionIdCounts = HashMultiset.create();

    private static final Map<String, Double> CURRENCY_LIMITS = Map.of(
            "USD", 10000.0,
            "EUR", 9000.0,
            "GBP", 8000.0,
            "INR", 50000.0
    );

    public void validateTransaction(Transaction transaction){
        String code = transaction.currency().getCurrencyCode();
        checkArgument(CURRENCY_LIMITS.containsKey(code), "Unsupported currency: %s", code);

        double limit = CURRENCY_LIMITS.get(code);
        checkArgument(transaction.amount() > 0, "Amount must be positive");
        checkArgument(transaction.amount() <= limit,
                "Amount exceeds limit for %s. Max: %s Found: %s", code, limit, transaction.amount());

        logger.debug("Validating transaction: {}", transaction);
    }
}
