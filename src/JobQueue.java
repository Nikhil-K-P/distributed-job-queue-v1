import java.util.Optional;

public interface JobQueue {

    long enqueue(String type, String payload);

    Optional<Job> dequeue();

    int size();

    boolean isEmpty();

}
