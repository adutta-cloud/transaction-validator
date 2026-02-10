package com.griddynamics.consumer;

import com.griddynamics.consumer.models.Transaction;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValidationVerticle extends AbstractVerticle {
    private static final Logger log = LoggerFactory.getLogger(ValidationVerticle.class);
    private final TransactionValidadtor validadtor = new TransactionValidadtor();

    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Starting Validation Verticle");
        vertx.eventBus().consumer("transaction.initiate", message -> {
            try {
                JsonObject jsonObject = (JsonObject) message.body();
                Transaction transaction = jsonObject.mapTo(Transaction.class);

                log.debug("Received transaction for validation: {}", transaction);
                validadtor.validateTransaction(transaction);
                log.info("Transaction is valid: {}", transaction);
            } catch (IllegalArgumentException e) {
                log.error("Validation failed: {}", e.getMessage());
            }
        });
    }
}
