import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// OBSERVER (ConcreteObserver) - Person 3
// Records every library event as a time-stamped line. The Controller reads it for "show audit log".
public class AuditLog implements LibraryObserver {

    private final List<String> entries = new ArrayList<>();

    @Override
    public void update(LibraryEvent event) {
        entries.add("[" + LocalDateTime.now().withNano(0) + "] " + event);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}