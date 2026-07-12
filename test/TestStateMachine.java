import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestStateMachine {

    private Job job;

    @BeforeEach
    void setJob() {
        job = new Job(1, "Test", "Test");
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
    public void testMarkRunning() {

    }
}
