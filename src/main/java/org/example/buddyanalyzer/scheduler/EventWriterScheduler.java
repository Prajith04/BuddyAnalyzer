package org.example.buddyanalyzer.scheduler;

import org.example.buddyanalyzer.Service.EventWriterService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EventWriterScheduler {

    private final EventWriterService eventWriterService;

    public EventWriterScheduler(EventWriterService eventWriterService) {
        this.eventWriterService = eventWriterService;
    }

    @Scheduled(fixedRate = 2000)
    public void writeEvents() {
        eventWriterService.flushEvents();
    }
}

