import java.time.LocalDate;

// Staff borrow any item, up to 10 at a time: books for 30 days, reference items for 7.
public class StaffPolicy implements BorrowingPolicy {

    private static final int MAX_LOANS = 10;
    private static final int BOOK_LOAN_DAYS = 30;
    private static final int REFERENCE_LOAN_DAYS = 7;

    @Override
    public boolean canBorrow(LibraryItem item, int activeLoans) {
        return activeLoans < MAX_LOANS;
    }

    @Override
    public LocalDate dueDate(LibraryItem item, LocalDate from) {
        boolean reference = item.getType() == LibraryItem.Type.REFERENCE;
        return from.plusDays(reference ? REFERENCE_LOAN_DAYS : BOOK_LOAN_DAYS);
    }

    @Override
    public String getName() {
        return "Staff";
    }
}
