import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class TestBroker {

    private JobQueue broker;

    @BeforeEach
    void setBroker() {
        broker = new Broker();
    }

    /**
     * Test: Enqueue several jobs then dequeue them
     * Expected Result: Enqueue-ed jobs should be dequeued in FIFO order
     */
    @Test
    public void enqueueDequeue() {
        int n = 100;
        long[] enqueueOrder = new long[n];
        long[] dequeueOrder = new long[n];

        for(int i = 0; i < n; i++) {
            enqueueOrder[i] = broker.enqueue(JobType.TEST, "testPayload");
        }

        for(int i = 0; i < n; i++) {
            Optional<Job> job = broker.dequeue();
            dequeueOrder[i] = job.map(Job::getId)
                    .orElse((long) -1);
        }

        assertArrayEquals(enqueueOrder, dequeueOrder);
    }

    /**
     * Test: dequeue() an empty queue
     * Expected Result: Return null
     */
    @Test
    public void dequeueEmptyQueue() {
        assertEquals(Optional.empty(), broker.dequeue());
    }

    /**
     * Test: Enqueue jobs
     * Expected Result: Each job should have a unique id
     */
    @Test
    public void uniqueIds() {
        int n = 100;
        HashSet<Long> jobIds = new HashSet<>();

        for(int i = 0; i < n; i++) {
            jobIds.add(broker.enqueue(JobType.TEST, "testPayload"));
        }

        assertEquals(n, jobIds.size());
    }

    /**
     * Test: pass empty queue to isEmpty() method
     * Expected Result: Should return true when job queue is empty
     */
    @Test
    public void isEmpty() {
        assertTrue(broker.isEmpty());
    }

    /**
     * Test: pass non-empty queue into isEmpty()
     * Expected Result: Should return false when queue is not empty
     */
    @Test
    public void isNotEmpty() {
        broker.enqueue(JobType.TEST, "testPayload");
        assertFalse(broker.isEmpty());
    }

    /**
     * Test: size()
     * Expected Condition: Should return size of queue
     */
    @Test
    public void queueSize() {
        int n = 100;

        assertEquals(0, broker.size());

        for(int i = 0; i < n; i++){
            broker.enqueue(JobType.TEST, "testPayload");
            assertEquals(i + 1, broker.size());
        }

    }
}
