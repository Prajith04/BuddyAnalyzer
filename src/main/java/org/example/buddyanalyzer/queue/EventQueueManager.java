package org.example.buddyanalyzer.queue;

import org.example.buddyanalyzer.Model.RequestEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class EventQueueManager {

    private final LinkedBlockingQueue<RequestEvent> queue = new LinkedBlockingQueue<>();

    public void enqueue(RequestEvent event) {
        queue.offer(event);
    }

    public List<RequestEvent> drainBatch() {
        List<RequestEvent> batch = new ArrayList<>();
        queue.drainTo(batch);
        return batch;
    }
}

