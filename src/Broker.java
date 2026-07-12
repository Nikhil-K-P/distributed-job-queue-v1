import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;

public class Broker implements JobQueue {

    private static long nextId = 0;
    Queue<Job> jobQueue;

    public Broker() {
        jobQueue = new LinkedList<>();
    }

    @Override
    public long enqueue(String type, String payload) {

        long jobId = ++nextId;

        Job job = new Job(jobId, type, payload);
        jobQueue.add(job);

        return jobId;
    }

    @Override
    public Optional<Job> dequeue() {
        return Optional.ofNullable(jobQueue.poll());
    }

    @Override
    public int size() {
        return jobQueue.size();
    }

    @Override
    public boolean isEmpty() {
        return jobQueue.isEmpty();
    }
}
