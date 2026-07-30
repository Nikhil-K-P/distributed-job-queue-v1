import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class TestWorker {

    private Worker worker;
    private JobQueue queue;

    @BeforeEach
    void setWorker() {
        queue = new Broker();
        worker = new Worker(queue);
    }

    /**
     * Test: Enqueue a Job with a working handler and call the worker to process it.
     * Expected Results: A job with a working handler ends 'COMPLETED' with 'result' set
     */
    @Test
    public void testPollAndProcess() {
        long id = queue.enqueue("ETLPipeline", "ValidPayload");
        worker.consumeAll();
        Optional<Job> job = queue.getJob(id);

        assertEquals(
                Status.COMPLETED,
                queue.getJob(id)
                        .orElseThrow()
                        .getStatus()
        );

        assertNotNull(
                queue.getJob(id)
                        .orElseThrow()
                        .getResult()
        );

        assertNull(
                queue.getJob(id)
                        .orElseThrow()
                        .getError()
        );
    }


    /**
     * Test: Enqueue job that raises and a job that does not
     * Expected Result: A handler that raises ends the job 'FAILED' with 'error' captured
     * and 'run()' still processes the next job.
     */
    @Test
    public void testInvalidAndValidJobs() {
        long invalidJobId, validJobId;

        invalidJobId = queue.enqueue("VideoProcessing", "InvalidFormat");
        validJobId = queue.enqueue("VideoProcessing", "Video");

        worker.consumeAll();

        assertEquals(
                Status.FAILED,
                queue.getJob(invalidJobId)
                        .orElseThrow()
                        .getStatus()
                );

        assertEquals(
                Status.COMPLETED,
                queue.getJob(validJobId)
                        .orElseThrow()
                        .getStatus()
        );

        assertNull(
                queue.getJob(invalidJobId)
                        .orElseThrow()
                        .getResult()
        );

        assertNull(
                queue.getJob(validJobId)
                        .orElseThrow()
                        .getError()
        );

        assertNotNull(
                queue.getJob(invalidJobId)
                        .orElseThrow()
                        .getError()
        );
        assertNotNull(
                queue.getJob(validJobId)
                        .orElseThrow()
                        .getResult()
        );
    }


    /**
     * Test: Enqueue a Job with invalid type and call the worker to process it.
     * Expected Results: A job with unregistered 'type' ends 'FAILED' and the worker continues.
     */
    @Test
    public void testInvalidJobType() {
        String invalidType = "InvalidType";
        Exception exception = new IllegalArgumentException("Input type " + invalidType + "is not supported");
        String expectedError = String.valueOf(exception);
        long id = queue.enqueue(invalidType, "invalidPayload");

        assertDoesNotThrow(() -> worker.consumeAll());

        assertEquals(
                Status.FAILED,
                queue.getJob(id)
                        .orElseThrow()
                        .getStatus()
        );

        assertEquals(
                expectedError,
                queue.getJob(id)
                        .orElseThrow()
                        .getError()
        );
    }

    /**
     * Test: Call worker on an empty queue
     * Expected Results: 'consumeAll()' on empty queue exits cleanly
     */
    @Test
    public void testEmptyQueue() {
        assertDoesNotThrow(() -> worker.consumeAll());
    }

}
