import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Worker {

    private final JobQueue queue;
    private final Map<JobType, JobHandler> registry = new HashMap<>();

    public Worker(JobQueue queue) {
        this.queue = queue;
    }

    public void register(JobType type, JobHandler handler) {

        // Validating inputs before adding it to registry
        Objects.requireNonNull(type, "Type cannot be null");
        Objects.requireNonNull(handler, "Handler cannot be null");

        registry.put(type, handler);

    }

    private void submitJob(Job job) {
        JobType jobType = job.getType();
        String payload = job.getPayload();

        if (!registry.containsKey(jobType)) {
            String error = "Unregistered Job Type: " + jobType;
            job.markFailed(error);
            return;
        }

        JobHandler jobHandler = registry.get(jobType);

        job.markRunning();
        try {
            String result = jobHandler.process(payload);
            job.markCompleted(result);
        } catch (Exception e) {
            String error = e.getMessage();
            job.markFailed(error);
        }
    }

    public boolean pollAndProcess() {
        Optional<Job> job = this.queue.dequeue();
        job.ifPresent(this::submitJob);
        return job.isPresent();
    }

    public void consumeAll() {
        while(pollAndProcess());
    }

}
