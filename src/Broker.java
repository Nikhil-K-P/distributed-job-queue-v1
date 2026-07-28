import java.util.*;

public class Broker implements JobQueue {

    private static long nextId = 0;
    private final Queue<Job> jobQueue;
    private final Map<Long, Job> jobMap = new HashMap<>();

    public Broker() {
        jobQueue = new LinkedList<>();
    }

    @Override
    public long enqueue(String type, String payload) {

        long jobId = ++nextId;

        Job job = new Job(jobId, type, payload);
        jobQueue.add(job);
        jobMap.put(jobId, job);

        return jobId;
    }

    @Override
    public Optional<Job> dequeue() {
        return Optional.ofNullable(jobQueue.poll());
    }

    @Override
    public int size() {
        return this.jobQueue.size();
    }

    @Override
    public boolean isEmpty() {
        return this.jobQueue.isEmpty();
    }

    public Job getJob(long id) {
        return this.jobMap.get(id);
    }
}
