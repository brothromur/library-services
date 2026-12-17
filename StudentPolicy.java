import java.time.LocalDate;

// Students borrow books only, up to 3 at a time, for 14 days.
public class StudentPolicy implements BorrowingPolicy {

    private static final int MAX_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    @Override
    public boolean canBorrow(LibraryItem item, int activeLoans) {
        return item.getType() != LibraryItem.Type.REFERENCE && activeLoans < MAX_LOANS;
    }

    @Override
    public LocalDate dueDate(LibraryItem item, LocalDate from) {
        return from.plusDays(LOAN_DAYS);
    }

    @Override
    public String getName() {
        return "Student";
    }
}
