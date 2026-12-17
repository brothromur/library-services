import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// MVC: the CONTROLLER. Also the client of the Command pattern.
//
// It turns each request from the view into an action:
//   - a request that CHANGES something becomes a command, run by the invoker;
//   - a request that only LOOKS (search, current loans, audit log) asks the
//     model directly, because nothing can go wrong and nothing needs undoing.
//
// It decides nothing about library rules. If the model rejects a request,
// the controller only passes the reason to the view.
//
// It does check that the INPUT makes sense (nothing empty, a known type or
// category), because turning typed text into objects is its job. The model
// only ever receives real objects.
public class LibraryController {

    private final LibraryModel model;
    private final ConsoleView view;
    private final CommandInvoker invoker;
    private final AuditLog auditLog;

    // Translates what the user types into a policy object.
    // A new member category is one new class plus one line here.
    // Linked, so the categories are listed in a fixed order in error messages.
    private final Map<String, BorrowingPolicy> policies = new LinkedHashMap<>();

    public LibraryController(LibraryModel model, ConsoleView view,
                             CommandInvoker invoker, AuditLog auditLog) {
        this.model = model;
        this.view = view;
        this.invoker = invoker;
        this.auditLog = auditLog;
        policies.put("student", new StudentPolicy());
        policies.put("staff", new StaffPolicy());
    }

    // ---------- Requests that change something: each becomes a command ----------

    public void addItem(String id, String title, String type) {
        if (isMissing(id) || isMissing(title) || isMissing(type)) {
            inputError("the item ID, title and type are all required.");
            return;
        }
        LibraryItem.Type itemType = toItemType(type);
        if (itemType == null) {
            inputError("\"" + type + "\" is not an item type. Enter " + itemTypes() + ".");
            return;
        }
        run(new AddItemCommand(model, new LibraryItem(id, title, itemType)));
    }

    public void registerMember(String id, String name, String category) {
        if (isMissing(id) || isMissing(name) || isMissing(category)) {
            inputError("the member ID, name and category are all required.");
            return;
        }
        BorrowingPolicy policy = toPolicy(category);
        if (policy == null) {
            inputError("\"" + category + "\" is not a category. Enter " + categories() + ".");
            return;
        }
        run(new RegisterMemberCommand(model, new Member(id, name, policy)));
    }

    public void changePolicy(String memberId, String category) {
        if (isMissing(memberId) || isMissing(category)) {
            inputError("the member ID and the new category are both required.");
            return;
        }
        BorrowingPolicy policy = toPolicy(category);
        if (policy == null) {
            inputError("\"" + category + "\" is not a category. Enter " + categories() + ".");
            return;
        }
        run(new ChangePolicyCommand(model, memberId, policy));
    }

    public void borrowItem(String memberId, String itemId) {
        if (isMissing(memberId) || isMissing(itemId)) {
            inputError("the member ID and item ID are both required.");
            return;
        }
        run(new BorrowCommand(model, memberId, itemId));
    }

    public void returnItem(String itemId) {
        if (isMissing(itemId)) {
            inputError("the item ID is required.");
            return;
        }
        run(new ReturnCommand(model, itemId));
    }

    public void reserveItem(String memberId, String itemId) {
        if (isMissing(memberId) || isMissing(itemId)) {
            inputError("the member ID and item ID are both required.");
            return;
        }
        run(new ReserveCommand(model, memberId, itemId));
    }

    public void cancelReservation(String memberId, String itemId) {
        if (isMissing(memberId) || isMissing(itemId)) {
            inputError("the member ID and item ID are both required.");
            return;
        }
        run(new CancelReservationCommand(model, memberId, itemId));
    }

    // ---------- Requests that only look: ask the model, give the view the result ----------

    // An empty keyword or member ID is allowed here: it means "show everything".
    public void searchCatalog(String keyword) {
        keyword = (keyword == null) ? "" : keyword.trim();
        List<LibraryItem> found = model.searchCatalog(keyword);
        view.showAll(keyword.isEmpty() ? "Catalog" : "Catalog matching \"" + keyword + "\"", found);
    }

    public void showLoans(String memberId) {
        memberId = (memberId == null) ? "" : memberId.trim();
        List<LibraryItem> loans = model.currentLoans(memberId);
        view.showAll(memberId.isEmpty() ? "All current loans" : "Current loans of " + memberId, loans);
    }

    public void showAuditLog() {
        view.showAll("Audit log", auditLog.getEntries());
    }

    // ---------- Running commands: the one place rejections are handled ----------

    private void run(Command command) {
        invoker.submit(command);
        processPending();
    }

    private void processPending() {
        while (invoker.hasPending()) {
            view.showMessage("> " + invoker.nextDescription());
            try {
                invoker.runNext();
            } catch (IllegalStateException | IllegalArgumentException rejection) {
                view.showError(rejection.getMessage());
            }
        }
    }

    // ---------- Checking input and turning typed text into objects ----------

    // True when nothing was typed (null means the input ended).
    private boolean isMissing(String text) {
        return text == null || text.trim().isEmpty();
    }

    private void inputError(String detail) {
        view.showError("Incorrect input: " + detail);
    }

    private String itemTypes() {
        StringBuilder names = new StringBuilder();
        for (LibraryItem.Type type : LibraryItem.Type.values()) {
            if (names.length() > 0) {
                names.append(" or ");
            }
            names.append(type.name().toLowerCase());
        }
        return names.toString();
    }

    private String categories() {
        return String.join(" or ", policies.keySet());
    }

    private LibraryItem.Type toItemType(String text) {
        for (LibraryItem.Type type : LibraryItem.Type.values()) {
            if (type.name().equalsIgnoreCase(text.trim())) {
                return type;
            }
        }
        return null;
    }

    private BorrowingPolicy toPolicy(String text) {
        return policies.get(text.trim().toLowerCase());
    }

    // ---------- The scripted demonstration ----------
    // Uses the same commands as the menu, so it tests the real code paths.
    // Run it on a fresh start: running it twice re-adds the same items.

    public void runDemo() {
        step("1  Add items and members (six commands queued, then run in order)");
        invoker.submit(new AddItemCommand(model, new LibraryItem("B1", "Head First Design Patterns", LibraryItem.Type.BOOK)));
        invoker.submit(new AddItemCommand(model, new LibraryItem("B2", "Clean Code", LibraryItem.Type.BOOK)));
        invoker.submit(new AddItemCommand(model, new LibraryItem("R1", "Oxford Dictionary", LibraryItem.Type.REFERENCE)));
        invoker.submit(new RegisterMemberCommand(model, new Member("M1", "Sara", toPolicy("student"))));
        invoker.submit(new RegisterMemberCommand(model, new Member("M2", "Omar", toPolicy("staff"))));
        invoker.submit(new RegisterMemberCommand(model, new Member("M3", "Nour", toPolicy("student"))));
        processPending();

        step("2  List the catalog, then search");
        searchCatalog("");
        searchCatalog("design");

        step("3  Sara (student) borrows B1: due in 14 days");
        borrowItem("M1", "B1");

        step("4  Omar borrows B1: invalid, it is already on loan");
        borrowItem("M2", "B1");

        step("5  Omar reserves B1, tries again, then Nour reserves B1");
        reserveItem("M2", "B1");
        reserveItem("M2", "B1");
        reserveItem("M3", "B1");

        step("6  Sara returns B1: it is reserved for Omar, who gets an urgent message");
        returnItem("B1");

        step("7  Nour borrows B1: invalid, it is reserved for Omar");
        borrowItem("M3", "B1");

        step("8  Omar (staff) borrows B1: due in 30 days");
        borrowItem("M2", "B1");

        step("9  Nour cancels her reservation");
        cancelReservation("M3", "B1");

        step("10 Return B2: invalid, nobody borrowed it");
        returnItem("B2");

        step("11 Sara borrows R1 as a student, then as staff");
        borrowItem("M1", "R1");
        changePolicy("M1", "staff");
        borrowItem("M1", "R1");

        step("12 Final catalog, loans and audit log");
        searchCatalog("");
        showLoans("");
        showAuditLog();
    }

    private void step(String title) {
        view.showMessage("");
        view.showMessage("== Step " + title + " ==");
    }
}