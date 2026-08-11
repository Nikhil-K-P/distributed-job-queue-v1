import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestStateMachine {

    private Job job;

    @BeforeEach
    void setJob() {
        job = new Job(1, JobType.TEST, "Test");
    }

    /**
     * Test: Create a new Job
     * Expected Result: The initial status should always be pending
     */
    @Test
    public void testInitialStatus() {
        assertEquals(Status.PENDING, job.getStatus());
    }

    @Test
    public void testCompleteCycle() {

        assertEquals(Status.PENDING, job.getStatus());

        // Mark Job as running
        job.markRunning();

        assertEquals(Status.RUNNING, job.getStatus());

        // Mark Job as complete
        job.markCompleted("Success!");

        assertEquals(Status.COMPLETED, job.getStatus());
    }

    @Test
    public void testFailedCycle() {

        assertEquals(Status.PENDING, job.getStatus());

        // Mark Job as running
        job.markRunning();

        assertEquals(Status.RUNNING, job.getStatus());

        // Mark Job as failed
        job.markFailed("Error!");

        assertEquals(Status.FAILED, job.getStatus());
    }

    @Test
    public void testPendingToFailed() {

        job.markFailed("Error!");

        assertEquals(Status.FAILED, job.getStatus());

        assertEquals(0, job.getAttempts());

    }

    @Test
    public void testPendingToComplete() {

        assertThrowsExactly(IllegalStateException.class , () ->job.markCompleted("Success!"));

    }

    @Test
    public void testCompletedToRunning() {

        job.markRunning();
        job.markCompleted("Success!");

        assertThrowsExactly(IllegalStateException.class, () -> job.markRunning());

    }

    @Test
    public void testCompletedToFailed() {

        job.markRunning();
        job.markCompleted("Success!");

        assertThrowsExactly(IllegalStateException.class, () -> job.markFailed("Error!"));

    }

    @Test
    public void testFailedToRunning() {

        job.markFailed("Error");

        assertThrowsExactly(IllegalStateException.class, () -> job.markRunning());

    }

    @Test
    public void testFailedToComplete() {

        job.markFailed("Error");

        assertThrowsExactly(IllegalStateException.class, () -> job.markCompleted("Success"));

    }

    @Test
    public void testAttempts() {

        // A job should have attempts initialised to 0
        assertEquals(0, job.getAttempts());

        job.markRunning();

        // attempts should increase by one everytime a job enters running state
        assertEquals(1, job.getAttempts());
    }
}
