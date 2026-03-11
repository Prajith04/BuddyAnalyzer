package org.example.buddyanalyzer.Service;

import org.example.buddyanalyzer.Model.RequestEvent;
import org.example.buddyanalyzer.Repository.RequestEventRepository;
import org.example.buddyanalyzer.queue.EventQueueManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventWriterService {

    private static final Logger log = LoggerFactory.getLogger(EventWriterService.class);

    private final EventQueueManager eventQueueManager;
    private final RequestEventRepository requestEventRepository;

    public EventWriterService(EventQueueManager eventQueueManager,
                              RequestEventRepository requestEventRepository) {
        this.eventQueueManager = eventQueueManager;
        this.requestEventRepository = requestEventRepository;
    }

    public void flushEvents() {
        List<RequestEvent> batch = eventQueueManager.drainBatch();
        if (!batch.isEmpty()) {
            requestEventRepository.saveAll(batch);
            log.info("Persisted {} request events to database", batch.size());
        }
    }
}

