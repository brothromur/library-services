import java.time.LocalDate;

public interface BorrowingPolicy {

    // activeLoans = how many items the member has on loan right now
    boolean canBorrow(LibraryItem item, int activeLoans);
    LocalDate dueDate(LibraryItem item, LocalDate from);
    String getName();
}
