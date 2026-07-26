package com.ecompilot.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AutopilotScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutopilotScheduler.class);

    /**
     * Polls Facebook and TikTok leads every 5 minutes.
     */
    @Scheduled(fixedRate = 300000) // 5 min
    public void pollLeadSources() {
        log.info("[AUTOPILOT] Polling Facebook & TikTok for new leads...");
        // TODO: Implement FacebookLeadsClient and TikTokLeadsClient polling
    }

    /**
     * Polls delivery partners for tracking updates every 15 minutes.
     */
    @Scheduled(fixedRate = 900000) // 15 min
    public void pollDeliveryTracking() {
        log.info("[AUTOPILOT] Polling delivery partners for tracking updates...");
        // TODO: Implement Yalidine/Noest/ZRExpress tracking status polling
    }
}
