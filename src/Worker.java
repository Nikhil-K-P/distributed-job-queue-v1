import java.util.Objects;

public class Worker {

    JobQueue queue;

    public Worker(JobQueue queue) {
        this.queue = queue;
    }

    public JobHandler registry(String type) {
        JobHandler jobHandler;
        if(Objects.equals(type, "ETLPipeline")) {
            jobHandler = new ETLHandler();
        } else if (Objects.equals(type, "VideoProcessing")) {
            jobHandler = new VideoProcessingHandler();
        } else {
            throw new IllegalArgumentException("Input type " + type + "is not supported");
        }
        return jobHandler;
    }

    public void submitJob(Job job) {
        String type = job.getType();
        String payload = job.getPayload();

        // First start the job processing i.e. set status to RUNNING
        job.markRunning();

        try {
            JobHandler jobHandler = registry(type);
            String result = jobHandler.process(payload);
            job.markCompleted(result);
        } catch (Exception e) {
            String error = String.valueOf(e);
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
