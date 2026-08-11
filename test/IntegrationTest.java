import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class IntegrationTest {

    JobQueue queue;
    Worker worker;

    @BeforeEach
    void set() {
        queue = new Broker();

        worker = new Worker(queue);
        worker.register(JobType.ANALYTICS_PIPELINE, new AnalyticsPipelineHandler());
        worker.register(JobType.VIDEO_PROCESSING, new VideoProcessingHandler());

    }

    /**
     * Test:
     * Expected Results:
     */
    @Test
    public void testWorker() {

        long[] jobIds = new long[3];

        // Enqueue valid Job
        jobIds[0] = queue.enqueue(JobType.ANALYTICS_PIPELINE, "{}");

        // Enqueue invalid Job
        jobIds[1] = queue.enqueue(JobType.VIDEO_PROCESSING, "InvalidFormat");

        // Enqueue valid job
        jobIds[2] = queue.enqueue(JobType.VIDEO_PROCESSING, "{}");

        assertDoesNotThrow(() -> worker.consumeAll());

        Job[] jobs = Arrays.stream(jobIds)
                .mapToObj(id -> queue.getJob(id).orElseThrow())
                .toArray(Job[]::new);

        assertEquals(Status.COMPLETED, jobs[0].getStatus());
        assertEquals(Status.FAILED, jobs[1].getStatus());
        assertEquals(Status.COMPLETED, jobs[2].getStatus());

        assertTrue(queue.isEmpty());
    }

}
