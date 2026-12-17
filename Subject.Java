// OBSERVER - Person 3
// Subject role: keeps a list of observers and notifies them when something happens.
public interface Subject {
    void registerObserver(LibraryObserver o);
    void removeObserver(LibraryObserver o);
    void notifyObservers(LibraryEvent event);
}