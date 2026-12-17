// OBSERVER - Person 3
// Observer role: anything that wants to react to a library event implements this.
// Implemented by ConsoleView (Person 5), MessengerAdapter (Person 2) and AuditLog.
public interface LibraryObserver {
    void update(LibraryEvent event);
}