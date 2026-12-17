import java.util.Objects;

/**
 * A library request that can be queued independently of its caller
 * Receiver exceptions propagate to the caller for centralized error reporting.
 */
public interface Command {
    void execute();
    String getDescription();
}

/**Concrete command delegating addItem to the library receiver. */
class AddItemCommand implements Command {
    private final LibraryModel model;
    private final LibraryItem item;

    public AddItemCommand(LibraryModel model, LibraryItem item) {
        this.model = Objects.requireNonNull(model, "model");
        this.item = Objects.requireNonNull(item, "item");
    }

    @Override
    public void execute() {
        model.addItem(item);
    }

    @Override
    public String getDescription() {
        return "Add item " + item.getId();
    }
}

/**Concrete command delegating registerMember to the library receiver. */
class RegisterMemberCommand implements Command {
    private final LibraryModel model;
    private final Member member;

    public RegisterMemberCommand(LibraryModel model, Member member) {
        this.model = Objects.requireNonNull(model, "model");
        this.member = Objects.requireNonNull(member, "member");
    }

    @Override
    public void execute() {
        model.registerMember(member);
    }

    @Override
    public String getDescription() {
        return "Register member " + member.getId();
    }
}

/**Concrete command delegating changePolicy to the library receiver. */
class ChangePolicyCommand implements Command {
    private final LibraryModel model;
    private final String memberId;
    private final BorrowingPolicy policy;

    public ChangePolicyCommand(LibraryModel model, String memberId, BorrowingPolicy policy) {
        this.model = Objects.requireNonNull(model, "model");
        this.memberId = Objects.requireNonNull(memberId, "memberId");
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    @Override
    public void execute() {
        model.changePolicy(memberId, policy);
    }

    @Override
    public String getDescription() {
        return "Change policy for member " + memberId;
    }
}

/**Concrete command delegating borrowItem to the library receiver. */
class BorrowCommand implements Command {
    private final LibraryModel model;
    private final String memberId;
    private final String itemId;

    public BorrowCommand(LibraryModel model, String memberId, String itemId) {
        this.model = Objects.requireNonNull(model, "model");
        this.memberId = Objects.requireNonNull(memberId, "memberId");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
    }

    @Override
    public void execute() {
        model.borrowItem(memberId, itemId);
    }

    @Override
    public String getDescription() {
        return "Borrow item " + itemId + " for member " + memberId;
    }
}

/**Concrete command delegating returnItem to the library receiver. */
class ReturnCommand implements Command {
    private final LibraryModel model;
    private final String itemId;

    public ReturnCommand(LibraryModel model, String itemId) {
        this.model = Objects.requireNonNull(model, "model");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
    }

    @Override
    public void execute() {
        model.returnItem(itemId);
    }

    @Override
    public String getDescription() {
        return "Return item " + itemId;
    }
}

/**Concrete command delegating reserveItem to the library receiver. */
class ReserveCommand implements Command {
    private final LibraryModel model;
    private final String memberId;
    private final String itemId;

    public ReserveCommand(LibraryModel model, String memberId, String itemId) {
        this.model = Objects.requireNonNull(model, "model");
        this.memberId = Objects.requireNonNull(memberId, "memberId");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
    }

    @Override
    public void execute() {
        model.reserveItem(memberId, itemId);
    }

    @Override
    public String getDescription() {
        return "Reserve item " + itemId + " for member " + memberId;
    }
}

/**Concrete command delegating cancelReservation to the library receiver. */
class CancelReservationCommand implements Command {
    private final LibraryModel model;
    private final String memberId;
    private final String itemId;

    public CancelReservationCommand(LibraryModel model, String memberId, String itemId) {
        this.model = Objects.requireNonNull(model, "model");
        this.memberId = Objects.requireNonNull(memberId, "memberId");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
    }

    @Override
    public void execute() {
        model.cancelReservation(memberId, itemId);
    }

    @Override
    public String getDescription() {
        return "Cancel reservation for item " + itemId + " by member " + memberId;
    }
}
