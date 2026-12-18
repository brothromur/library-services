import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// MVC Model + OBSERVER (ConcreteSubject) + Command Receiver - Person 3
// Every successful change ends with notifyObservers(...). A rejected operation throws
// BEFORE anything changes, so observers never hear about failed requests.
public class LibraryModel implements Subject {

    private final Map<String, LibraryItem> catalog = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<LibraryObserver> observers = new ArrayList<>();

    // ---------------- Subject (Observer pattern) ----------------

    @Override
    public void registerObserver(LibraryObserver o) {
        if (o != null && !observers.contains(o)) observers.add(o);
    }

    @Override
    public void removeObserver(LibraryObserver o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers(LibraryEvent event) {
        // Loop over a copy: an observer may unregister itself while being notified.
        for (LibraryObserver o : new ArrayList<>(observers)) {
            try {
                o.update(event);
            } catch (RuntimeException ex) {
                // One broken observer must not stop the others from hearing the event.
                System.err.println(o.getClass().getSimpleName() + " failed: " + ex.getMessage());
            }
        }
    }

    // ---------------- Setup ----------------

    public void addItem(LibraryItem item) {
        if (catalog.containsKey(item.getId()))
            throw new IllegalStateException("Item " + item.getId() + " already exists");
        catalog.put(item.getId(), item);
    }

    public void registerMember(Member m) {
        if (members.containsKey(m.getId()))
            throw new IllegalStateException("Member " + m.getId() + " is already registered");
        members.put(m.getId(), m);
    }

    public void changePolicy(String memberId, BorrowingPolicy p) {
        findMember(memberId).setPolicy(p);
    }

    // ---------------- Operations that fire events ----------------

    public void borrowItem(String memberId, String itemId) {
        Member m = findMember(memberId);
        LibraryItem item = findItem(itemId);
        int activeLoans = currentLoans(memberId).size();

        if (!m.canBorrow(item, activeLoans))
            throw new IllegalStateException(m.getName() + " is not allowed to borrow " + item.getTitle()
                    + " (" + m.getPolicyName() + " policy)");

        LocalDate due = m.dueDate(item, LocalDate.now());
        item.borrow(m, due);                       // State pattern may reject (throws)
        notifyObservers(new LibraryEvent(LibraryEvent.Type.BORROWED, item, m));
    }

    public void returnItem(String itemId) {
        LibraryItem item = findItem(itemId);
        Member borrower = item.getBorrower();
        if (borrower == null)
            throw new IllegalStateException(item.getTitle() + " is not on loan");

        Member heldBefore = item.getHeldFor();
        item.returnItem();
        notifyObservers(new LibraryEvent(LibraryEvent.Type.RETURNED, item, borrower));
        announceHold(item, heldBefore);
    }

    public void reserveItem(String memberId, String itemId) {
        Member m = findMember(memberId);
        LibraryItem item = findItem(itemId);
        
        if (!m.canBorrow(item, 0)) {
           throw new IllegalArgumentException( "Member is not allowed to reserve this item" );
        }
        item.reserve(m);                           // State pattern may reject (throws)
        notifyObservers(new LibraryEvent(LibraryEvent.Type.RESERVED, item, m));
    }

    public void cancelReservation(String memberId, String itemId) {
        Member m = findMember(memberId);
        LibraryItem item = findItem(itemId);
        Member heldBefore = item.getHeldFor();
        item.cancelReservation(m);
        notifyObservers(new LibraryEvent(LibraryEvent.Type.RESERVATION_CANCELLED, item, m));
        announceHold(item, heldBefore);            // the next person in line may now be holding it
    }

    // If the item is now held for someone new, tell observers they can pick it up.
    private void announceHold(LibraryItem item, Member heldBefore) {
        Member heldNow = item.getHeldFor();
        if (heldNow != null && heldNow != heldBefore)
            notifyObservers(new LibraryEvent(LibraryEvent.Type.READY_FOR_PICKUP, item, heldNow));
    }

    // ---------------- Queries (used by the Controller / View) ----------------

    public List<LibraryItem> searchCatalog(String keyword) {
        return catalog.values().stream().filter(i -> i.matches(keyword)).collect(Collectors.toList());
    }

    public List<LibraryItem> currentLoans(String memberId) {
        return catalog.values().stream().filter(i -> i.isOnLoanTo(memberId)).collect(Collectors.toList());
    }

    private Member findMember(String id) {
        Member m = members.get(id);
        if (m == null) throw new IllegalArgumentException("Unknown member: " + id);
        return m;
    }

    private LibraryItem findItem(String id) {
        LibraryItem i = catalog.get(id);
        if (i == null) throw new IllegalArgumentException("Unknown item: " + id);
        return i;
    }
}