import java.time.Instant;

public class Job {

    private final long id;
    private final String type;
    private final String payload;
    private Status status;
    private int attempts;
    private String result;
    private String error;
    private final Instant createdAt;
    private Instant startedAt;
    private Instant completedAt;

    public Job(long id, String type, String payload) {
        this.id = id;
        this.type = type;
        this.payload = payload;
        this.status = Status.PENDING;
        this.attempts = 0;
        this.createdAt = Instant.now();

        this.result = null;
        this.error = null;
    }

    public long getId() {
        return this.id;
    }

    public String getType() {
        return this.type;
    }

    public String getPayload() {
        return this.payload;
    }

    public Status getStatus() {
        return this.status;
    }

    private void transitionTo(Status status) {
        if(this.status == Status.PENDING && status == Status.RUNNING) {
            this.status = status;
        } else if(this.status == Status.RUNNING && status == Status.COMPLETED) {
            this.status = status;
        } else if(this.status == Status.RUNNING && status == Status.FAILED) {
            this.status = status;
        } else {
            throw new IllegalStateException(
                    "A Job cannot move from " + this.status + " to " + status
            );
        }
    }

    public void markRunning() {
        transitionTo(Status.RUNNING);
        this.attempts++;
        this.startedAt = Instant.now();
    }

    public void markCompleted(String result) {
        transitionTo(Status.COMPLETED);
        this.result = result;
        this.completedAt = Instant.now();
    }

    public void markFailed(String error) {
        transitionTo(Status.FAILED);
        // Should I set completedAt here too ?
        this.error = error;
    }

    public int getAttempts() {
        return this.attempts;
    }

    public String getResult() {
        return this.result;
    }

    public String getError() {
        return this.error;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Instant getStartedAt() {
        return this.startedAt;
    }

    public Instant getCompletedAt() {
        return this.completedAt;
    }

}
