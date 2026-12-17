import java.util.List;
import java.util.Scanner;

// MVC: the VIEW. Also an Observer of the model.
//
// Its two jobs:
//   1. Read what the user types and tell the controller what they asked for.
//   2. Print whatever it is given.
//
// It holds no library rules. It never checks whether a book is available or
// whether a member may borrow. It reports the request, and the model decides.
public class ConsoleView implements LibraryObserver {

    // Plain ASCII on purpose: it looks the same in NetBeans, cmd and any terminal.
    private static final String DOUBLE_LINE = "=".repeat(66);
    private static final String SINGLE_LINE = "-".repeat(66);
    private static final String INDENT = "  ";

    // Column headings for lists of items. The widths must match the format
    // in LibraryItem.toString(): "%-4s %-28s %-10s %s".
    private static final String ITEM_HEADINGS =
            String.format("%-4s %-28s %-10s %s", "ID", "TITLE", "TYPE", "STATUS");

    private final Scanner input = new Scanner(System.in);
    private LibraryController controller;

    // Set by Main after both objects exist, because each needs the other.
    public void setController(LibraryController controller) {
        this.controller = controller;
    }

    // ---------- Input: report the user's request to the controller ----------

    public void runMenu() {
        while (true) {
            System.out.println();
            System.out.println(DOUBLE_LINE);
            System.out.println("                         LIBRARY SERVICES");
            System.out.println(DOUBLE_LINE);
            System.out.println("  ITEMS                    MEMBERS                  LOANS");
            System.out.println("   1  Add item              2  Register member        4  Borrow");
            System.out.println("   3  Search catalog        9  Change category        5  Return");
            System.out.println("                                                      8  Current loans");
            System.out.println();
            System.out.println("  RESERVATIONS             OTHER");
            System.out.println("   6  Reserve              10  Audit log");
            System.out.println("   7  Cancel reservation   11  Run demo");
            System.out.println("                            0  Exit");
            System.out.println(SINGLE_LINE);

            String choice = ask("Choose an option");
            if (choice == null) {
                return;                                   // input has ended
            }
            System.out.println();

            // Each case is the console version of a button: it only says what
            // the user wants. Java evaluates the arguments left to right, so
            // the prompts appear in the order written.
            switch (choice) {
                case "1":
                    controller.addItem(ask("Item ID"), ask("Title"), ask("Type (book/reference)"));
                    break;
                case "2":
                    controller.registerMember(ask("Member ID"), ask("Name"), ask("Category (student/staff)"));
                    break;
                case "3":
                    controller.searchCatalog(ask("Keyword (leave empty for all)"));
                    break;
                case "4":
                    controller.borrowItem(ask("Member ID"), ask("Item ID"));
                    break;
                case "5":
                    controller.returnItem(ask("Item ID"));
                    break;
                case "6":
                    controller.reserveItem(ask("Member ID"), ask("Item ID"));
                    break;
                case "7":
                    controller.cancelReservation(ask("Member ID"), ask("Item ID"));
                    break;
                case "8":
                    controller.showLoans(ask("Member ID (leave empty for all)"));
                    break;
                case "9":
                    controller.changePolicy(ask("Member ID"), ask("New category (student/staff)"));
                    break;
                case "10":
                    controller.showAuditLog();
                    break;
                case "11":
                    controller.runDemo();
                    break;
                case "0":
                    System.out.println(INDENT + "Goodbye.");
                    return;
                default:
                    showError("\"" + choice + "\" is not an option. Enter a number from the menu.");
            }
        }
    }

    // ---------- Output: print what it is given ----------

    public void showMessage(String text) {
        System.out.println(INDENT + text);
    }

    public void showError(String text) {
        System.out.println(INDENT + "  [REJECTED] " + text);
    }

    // Prints any list as a small table: catalog items, loans or audit entries.
    public void showAll(String heading, List<?> rows) {
        System.out.println();
        System.out.println(INDENT + heading.toUpperCase() + "  (" + rows.size() + ")");
        System.out.println(INDENT + SINGLE_LINE.substring(INDENT.length()));
        if (rows.isEmpty()) {
            System.out.println(INDENT + "  Nothing to show.");
        } else if (rows.get(0) instanceof LibraryItem) {
            // Only item lists get column headings; audit entries are plain text.
            System.out.println(INDENT + "  " + ITEM_HEADINGS);
            System.out.println(INDENT + "  " + "-".repeat(ITEM_HEADINGS.length()));
        }
        for (Object row : rows) {
            System.out.println(INDENT + "  " + row);
        }
        System.out.println(INDENT + SINGLE_LINE.substring(INDENT.length()));
    }

    // Observer: the model calls this after every successful change,
    // so the screen always shows an item's new status.
    @Override
    public void update(LibraryEvent event) {
        System.out.println(INDENT + "  [UPDATED]  " + event.getItem());
    }

    // Returns null when there is no more input, so the menu can stop.
    private String ask(String prompt) {
        System.out.print(INDENT + prompt + " > ");
        if (!input.hasNextLine()) {
            System.out.println();
            return null;
        }
        return input.nextLine().trim();
    }
}