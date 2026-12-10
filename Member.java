// STRATEGY (Context) - Person 2 owns this file.
// Only the parts the State classes need are written.
public class Member {

    private final String id;
    private final String name;
    private BorrowingPolicy policy;

    public Member(String id, String name, BorrowingPolicy policy) {
        this.id = id;
        this.name = name;
        this.policy = policy;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // TODO (Person 2): void setPolicy(BorrowingPolicy policy)
    // TODO (Person 2): boolean canBorrow(LibraryItem item, int activeLoans)
    // TODO (Person 2): LocalDate dueDate(LibraryItem item, LocalDate from)
    // TODO (Person 2): String getPolicyName()
}
