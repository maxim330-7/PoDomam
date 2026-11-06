package io.github.maxim.service;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RetentionJob {

    private final SoftDeleteService service;
    private final Logger logger;

    @Autowired
    public RetentionJob(SoftDeleteService service, Logger logger) {
        this.service = service;
        this.logger = logger;
    }

    @Scheduled(cron = "${retention.purge-cron:0 0 3 * * *}")
    public void run() {
        try {
            service.purgeExpired();
        } catch (Exception e) {
            logger.error("Retention purge failed", e);
        }
    }
}