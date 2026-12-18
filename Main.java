
// MVC: the wiring. Creates every object and connects them. No logic.
public class Main {

    public static void main(String[] args) {
        LibraryModel model = new LibraryModel();
        ConsoleView view = new ConsoleView();
        AuditLog auditLog = new AuditLog();

        // Observer: everything that reacts when the model changes.
        model.registerObserver(view);
        model.registerObserver(auditLog);

        // Adapter: the campus messenger joins as an observer through its adapter.
        model.registerObserver(new MessengerAdapter(new CampusMessenger()));

        LibraryController controller =
                new LibraryController(model, view, new CommandInvoker(), auditLog);
        view.setController(controller);

        view.runMenu();
    }
}