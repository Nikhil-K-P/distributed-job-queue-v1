import java.util.Optional;

public interface JobQueue {

    int size();

    boolean isEmpty();

    long enqueue(JobType type, String payload);

    Optional<Job> dequeue();

    Optional<Job> getJob(long id);
}
