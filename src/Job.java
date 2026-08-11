import java.time.Instant;
import java.util.Objects;

public class Job {

    private final long id;
    private final JobType type;
    private final String payload;
    private Status status;
    private int attempts;
    private String result;
    private String error;
    private final Instant createdAt;
    private Instant startedAt;
    //Time when the job finished execution, whether successfully or with a failure.
    private Instant finishedAt;

    public Job(long id, JobType type, String payload) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "Task type cannot be null");
        this.payload = Objects.requireNonNull(payload, "Payload cannot be null");
        this.status = Status.PENDING;
        this.attempts = 0;
        this.createdAt = Instant.now();
    }

    public long getId() {
        return this.id;
    }

    public JobType getType() {
        return this.type;
    }

    public String getPayload() {
        return this.payload;
    }

    public Status getStatus() {
        return this.status;
    }

    private void transitionTo(Status target) {
        if(this.status == Status.PENDING && target == Status.RUNNING) {
            this.status = target;
        } else if(this.status == Status.RUNNING && target == Status.COMPLETED) {
            this.status = target;
        } else if(this.status == Status.RUNNING && target == Status.FAILED) {
            this.status = target;
        } else if (this.status == Status.PENDING && target == Status.FAILED) {
            this.status = target;
        } else {
            throw new IllegalStateException(
                    "A Job cannot move from " + this.status + " to " + target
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
        this.finishedAt = Instant.now();
    }

    public void markFailed(String error) {
        transitionTo(Status.FAILED);
        this.error = error;
        this.finishedAt = Instant.now();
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

    public Instant getFinishedAt() {
        return this.finishedAt;
    }

}
