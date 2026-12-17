import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Queue;

/** Single-threaded FIFO invoker shared by the menu and scripted demo. */
public class CommandInvoker {
    private final Queue<Command> queue = new ArrayDeque<>();

    /** Queues a request without executing it. */
    public void submit(Command command) {
        queue.add(Objects.requireNonNull(command, "command"));
    }

    public boolean hasPending() {
        return !queue.isEmpty();
    }

    /** Returns null when no request is pending; does not remove the head. */
    public String nextDescription() {
        Command next = queue.peek();
        return next == null ? null : next.getDescription();
    }

    /**
     * Removes and executes the oldest request; an empty queue is a no-op.
     * Removal precedes execution so a rejected request is not retried and
     * subsequent requests remain queued. Receiver exceptions propagate.
     */
    public void runNext() {
        Command next = queue.poll();
        if (next != null) next.execute();
    }
}
