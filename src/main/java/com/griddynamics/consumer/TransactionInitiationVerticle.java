package com.griddynamics.consumer;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransactionInitiationVerticle extends AbstractVerticle {
    private final Logger logger = LoggerFactory.getLogger(TransactionInitiationVerticle.class);

    @Override
    public void start(Promise<Void> startPromise) {
        logger.info("Starting Transaction Initiation Verticle");
        JsonObject jsonTransaction = new JsonObject()
                .put("id", "123e4567-e89b-12d3-a456-426614174000")
                .put("senderId", "11111111-1111-1111-1111-111111111111")
                .put("receiverId", "22222222-2222-2222-2222-222222222222")
                .put("amount", 5000.0)
                .put("currency", "USD")
                .put("timestamp", "2024-06-01T12:00:00");
        logger.info("Sending transaction: {}", jsonTransaction.encode());
        vertx.eventBus().send("transaction.initiate", jsonTransaction);
        startPromise.complete();
    }
}
