import java.time.LocalDate;
import java.util.LinkedList;

public class LibraryItem {

    public enum Type { BOOK, REFERENCE }

    private final String id;
    private final String title;
    private final Type type;

    private ItemState state;        
    private Member borrower;       
    private LocalDate dueDate;     
    private LinkedList<Member> waitingList = new LinkedList<>();

    public LibraryItem(String id, String title, Type type) {
        this.id = id;
        this.title = title;
        this.type = type;
        state = new AvailableState(this);
    }


    public void borrow(Member member, LocalDate dueDate) {
        state.borrow(member, dueDate);
    }

    public void returnItem() {
        state.returnItem();
    }

    public void reserve(Member member) {
        state.reserve(member);
    }

    public void cancelReservation(Member member) {
        state.cancelReservation(member);
    }

    public Member getHeldFor() {
        return state.getHeldFor();
    }

    public String getStatus() {
        return state.getStatus();
    }

    void setState(ItemState state) { this.state = state; }
    // ---------- Used by the ItemState interface & its implementations ----------

    // Used by all 3 states, merely ties the borrower and date to the library item
    void setLoan(Member borrower, LocalDate dueDate) {
        this.borrower = borrower;
        this.dueDate = dueDate;
    }

    LocalDate getDueDate()             { return dueDate; } // Used by OnLoanState to
    LinkedList<Member> getWaitingList() { return waitingList; } // Used by OnLoanState and OnHoldState to

    // ---------- Used by the view in the MVC pattern ----------
    @Override
    public String toString() {
        return String.format("%-4s %-28s %-10s %s", id, title, type, getStatus());
    }

    // ---------- Questions LibraryModel (Person 3) will ask ----------

    public boolean matches(String keyword) {
        String k = keyword.toLowerCase();
        return title.toLowerCase().contains(k) || type.name().toLowerCase().contains(k);
    }

    public boolean isOnLoanTo(String memberId) {
        return borrower != null && (memberId.isEmpty() || borrower.getId().equals(memberId));
    }

    // ---------- Getters ----------
    public String getId()       { return id; }
    public String getTitle()    { return title; }
    public Type getType()       { return type; }
    public Member getBorrower() { return borrower; }

}
