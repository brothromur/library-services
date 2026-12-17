import java.time.LocalDate;

public class Member {

    private final String id;
    private final String name;
    private BorrowingPolicy policy;

    public Member(String id, String name, BorrowingPolicy policy) {
        this.id = id;
        this.name = name;
        if (policy != null) {
            this.policy = policy;
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setPolicy(BorrowingPolicy policy) {
        if (policy != null) {
            this.policy = policy;
        }
    }

    public boolean canBorrow(LibraryItem item, int activeLoans) {
        return policy.canBorrow(item, activeLoans);
    }

    public LocalDate dueDate(LibraryItem item, LocalDate from) {
        return policy.dueDate(item, from);
    }

    public String getPolicyName() {
        return policy.getName();
    }
}
