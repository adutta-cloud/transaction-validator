package com.griddynamics.consumer;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Transaction Validator Application...");

        Vertx vertx = Vertx.vertx();

        logger.info("Deploying TransactionInitiationVerticle...");
        DeploymentOptions deploymentOptions = new DeploymentOptions().setInstances(5);
        vertx.deployVerticle(TransactionInitiationVerticle.class.getName(), deploymentOptions);

        logger.info("Deploying ValidationVerticle...");
        vertx.deployVerticle(new ValidationVerticle());

        logger.info("Application started successfully");
    }
}




