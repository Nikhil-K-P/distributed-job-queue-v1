import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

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

    public void submitJob(Job job) {
        JobType jobType = job.getType();
        String payload = job.getPayload();

        // First start the job processing i.e. set status to RUNNING
        job.markRunning();

        if (!registry.containsKey(jobType)) {
            String error = "Unregistered Job Type: " + jobType;
            job.markFailed(error);
            return;
        }

        JobHandler jobHandler = registry.get(jobType);
        try {
            String result = jobHandler.process(payload);
            job.markCompleted(result);
        } catch (Exception e) {
            String error = e.getMessage();
            job.markFailed(error);
        }
    }

    public void pollAndProcess() {
        this.queue.dequeue()
                .ifPresent(this::submitJob);

    }

    public void consumeAll() {
        while(!this.queue.isEmpty()) {
            pollAndProcess();
        }
    }

}
