import java.util.Optional;

public interface JobQueue {

    int size();

    boolean isEmpty();

    long enqueue(String type, String payload);

    Optional<Job> dequeue();

    Optional<Job> getJob(long id);
}
