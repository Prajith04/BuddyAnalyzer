package org.example.buddyanalyzer.Service;

import org.example.buddyanalyzer.Model.RequestEvent;
import org.example.buddyanalyzer.queue.EventQueueManager;
import org.springframework.stereotype.Service;

@Service
public class EventProducerService {

    private final EventQueueManager eventQueueManager;

    public EventProducerService(EventQueueManager eventQueueManager) {
        this.eventQueueManager = eventQueueManager;
    }

    public void produce(RequestEvent event) {
        eventQueueManager.enqueue(event);
    }
}

