# Library Services: UML Class Diagram

Every class shows all of its fields, constructors and methods exactly as they appear in the code.
Classes are grouped by MVC layer (Model, View, Controller) plus the observer services (Notifications).
Only the relationships that define each pattern are drawn; every other link can be read from the field types.

A rendered copy is in `uml.svg` (open it in any browser).

```mermaid
classDiagram
    direction TB

    %% =========================== MODEL ===========================
    namespace Model {
        class Subject {
            <<interface>>
            +registerObserver(LibraryObserver o) void
            +removeObserver(LibraryObserver o) void
            +notifyObservers(LibraryEvent event) void
        }

        class LibraryModel {
            -catalog : Map~String, LibraryItem~
            -members : Map~String, Member~
            -observers : List~LibraryObserver~
            +registerObserver(LibraryObserver o) void
            +removeObserver(LibraryObserver o) void
            +notifyObservers(LibraryEvent event) void
            +addItem(LibraryItem item) void
            +registerMember(Member m) void
            +changePolicy(String memberId, BorrowingPolicy p) void
            +borrowItem(String memberId, String itemId) void
            +returnItem(String itemId) void
            +reserveItem(String memberId, String itemId) void
            +cancelReservation(String memberId, String itemId) void
            -announceHold(LibraryItem item, Member heldBefore) void
            +searchCatalog(String keyword) List~LibraryItem~
            +currentLoans(String memberId) List~LibraryItem~
            -findMember(String id) Member
            -findItem(String id) LibraryItem
        }

        class LibraryObserver {
            <<interface>>
            +update(LibraryEvent event) void
        }

        class LibraryEvent {
            -type : Type
            -item : LibraryItem
            -member : Member
            +LibraryEvent(Type type, LibraryItem item, Member member)
            +getType() Type
            +getItem() LibraryItem
            +getMember() Member
            +toString() String
        }

        class EventType["LibraryEvent.Type"] {
            <<enumeration>>
            BORROWED
            RETURNED
            RESERVED
            RESERVATION_CANCELLED
            READY_FOR_PICKUP
        }

        class LibraryItem {
            -id : String
            -title : String
            -type : Type
            -state : ItemState
            -borrower : Member
            -dueDate : LocalDate
            -waitingList : LinkedList~Member~
            +LibraryItem(String id, String title, Type type)
            +borrow(Member member, LocalDate dueDate) void
            +returnItem() void
            +reserve(Member member) void
            +cancelReservation(Member member) void
            +getHeldFor() Member
            +getStatus() String
            ~setState(ItemState state) void
            ~setLoan(Member borrower, LocalDate dueDate) void
            ~getDueDate() LocalDate
            ~getWaitingList() LinkedList~Member~
            +toString() String
            +matches(String keyword) boolean
            +isOnLoanTo(String memberId) boolean
            +getId() String
            +getTitle() String
            +getType() Type
            +getBorrower() Member
        }

        class ItemType["LibraryItem.Type"] {
            <<enumeration>>
            BOOK
            REFERENCE
        }

        class Member {
            -id : String
            -name : String
            -policy : BorrowingPolicy
            +Member(String id, String name, BorrowingPolicy policy)
            +getId() String
            +getName() String
            +setPolicy(BorrowingPolicy policy) void
            +canBorrow(LibraryItem item, int activeLoans) boolean
            +dueDate(LibraryItem item, LocalDate from) LocalDate
            +getPolicyName() String
        }

        class ItemState {
            <<interface>>
            +borrow(Member m, LocalDate due) void
            +returnItem() void
            +reserve(Member m) void
            +cancelReservation(Member m) void
            +getHeldFor() Member
            +getStatus() String
        }

        class AvailableState {
            -item : LibraryItem
            +AvailableState(LibraryItem item)
            +borrow(Member member, LocalDate dueDate) void
            +returnItem() void
            +reserve(Member m) void
            +cancelReservation(Member m) void
            +getHeldFor() Member
            +getStatus() String
        }

        class OnLoanState {
            -item : LibraryItem
            +OnLoanState(LibraryItem item)
            +borrow(Member member, LocalDate dueDate) void
            +returnItem() void
            +reserve(Member member) void
            +cancelReservation(Member member) void
            +getHeldFor() Member
            +getStatus() String
        }

        class ReservedState {
            -item : LibraryItem
            +ReservedState(LibraryItem item)
            +borrow(Member member, LocalDate dueDate) void
            +returnItem() void
            +reserve(Member member) void
            +cancelReservation(Member member) void
            +getHeldFor() Member
            +getStatus() String
        }

        class BorrowingPolicy {
            <<interface>>
            +canBorrow(LibraryItem item, int activeLoans) boolean
            +dueDate(LibraryItem item, LocalDate from) LocalDate
            +getName() String
        }

        class StudentPolicy {
            -MAX_LOANS : int = 3$
            -LOAN_DAYS : int = 14$
            +canBorrow(LibraryItem item, int activeLoans) boolean
            +dueDate(LibraryItem item, LocalDate from) LocalDate
            +getName() String
        }

        class StaffPolicy {
            -MAX_LOANS : int = 10$
            -BOOK_LOAN_DAYS : int = 30$
            -REFERENCE_LOAN_DAYS : int = 7$
            +canBorrow(LibraryItem item, int activeLoans) boolean
            +dueDate(LibraryItem item, LocalDate from) LocalDate
            +getName() String
        }
    }

    %% ============================ VIEW ===========================
    namespace View {
        class ConsoleView {
            -DOUBLE_LINE : String$
            -SINGLE_LINE : String$
            -INDENT : String$
            -ITEM_HEADINGS : String$
            -input : Scanner
            -controller : LibraryController
            +setController(LibraryController controller) void
            +runMenu() void
            +showMessage(String text) void
            +showError(String text) void
            +showAll(String heading, List~?~ rows) void
            +update(LibraryEvent event) void
            -ask(String prompt) String
        }
    }

    %% ========================= CONTROLLER ========================
    namespace Controller {
        class LibraryController {
            -model : LibraryModel
            -view : ConsoleView
            -invoker : CommandInvoker
            -auditLog : AuditLog
            -policies : Map~String, BorrowingPolicy~
            +LibraryController(LibraryModel model, ConsoleView view, CommandInvoker invoker, AuditLog auditLog)
            +addItem(String id, String title, String type) void
            +registerMember(String id, String name, String category) void
            +changePolicy(String memberId, String category) void
            +borrowItem(String memberId, String itemId) void
            +returnItem(String itemId) void
            +reserveItem(String memberId, String itemId) void
            +cancelReservation(String memberId, String itemId) void
            +searchCatalog(String keyword) void
            +showLoans(String memberId) void
            +showAuditLog() void
            -run(Command command) void
            -processPending() void
            -isMissing(String text) boolean
            -inputError(String detail) void
            -itemTypes() String
            -categories() String
            -toItemType(String text) LibraryItem.Type
            -toPolicy(String text) BorrowingPolicy
            +runDemo() void
            -step(String title) void
        }

        class CommandInvoker {
            -queue : Queue~Command~
            +submit(Command command) void
            +hasPending() boolean
            +nextDescription() String
            +runNext() void
        }

        class Command {
            <<interface>>
            +execute() void
            +getDescription() String
        }

        class AddItemCommand {
            -model : LibraryModel
            -item : LibraryItem
            +AddItemCommand(LibraryModel model, LibraryItem item)
            +execute() void
            +getDescription() String
        }

        class RegisterMemberCommand {
            -model : LibraryModel
            -member : Member
            +RegisterMemberCommand(LibraryModel model, Member member)
            +execute() void
            +getDescription() String
        }

        class ChangePolicyCommand {
            -model : LibraryModel
            -memberId : String
            -policy : BorrowingPolicy
            +ChangePolicyCommand(LibraryModel model, String memberId, BorrowingPolicy policy)
            +execute() void
            +getDescription() String
        }

        class BorrowCommand {
            -model : LibraryModel
            -memberId : String
            -itemId : String
            +BorrowCommand(LibraryModel model, String memberId, String itemId)
            +execute() void
            +getDescription() String
        }

        class ReturnCommand {
            -model : LibraryModel
            -itemId : String
            +ReturnCommand(LibraryModel model, String itemId)
            +execute() void
            +getDescription() String
        }

        class ReserveCommand {
            -model : LibraryModel
            -memberId : String
            -itemId : String
            +ReserveCommand(LibraryModel model, String memberId, String itemId)
            +execute() void
            +getDescription() String
        }

        class CancelReservationCommand {
            -model : LibraryModel
            -memberId : String
            -itemId : String
            +CancelReservationCommand(LibraryModel model, String memberId, String itemId)
            +execute() void
            +getDescription() String
        }
    }

    %% ===================== OBSERVER SERVICES =====================
    namespace Notifications {
        class AuditLog {
            -entries : List~String~
            +update(LibraryEvent event) void
            +getEntries() List~String~
        }

        class MessengerAdapter {
            -messenger : CampusMessenger
            +MessengerAdapter(CampusMessenger messenger)
            +update(LibraryEvent event) void
            -toAddress(LibraryEvent event) String
            -toPriority(LibraryEvent event) int
            -toText(LibraryEvent event) String
        }

        class CampusMessenger {
            +NORMAL : int = 1$
            +URGENT : int = 2$
            +send(String address, int priority, String text) void
        }
    }

    class Main {
        +main(String[] args)$ void
    }

    %% ===================== KEY RELATIONSHIPS =====================
    %% Only "implements" links and the one link that defines each pattern.

    Subject <|.. LibraryModel
    LibraryObserver <|.. ConsoleView
    LibraryObserver <|.. AuditLog
    LibraryObserver <|.. MessengerAdapter
    LibraryModel o-- LibraryObserver : observers

    LibraryItem *-- ItemType
    LibraryEvent *-- EventType

    LibraryItem *-- ItemState : state
    ItemState <|.. AvailableState
    ItemState <|.. OnLoanState
    ItemState <|.. ReservedState

    Member o-- BorrowingPolicy : policy
    BorrowingPolicy <|.. StudentPolicy
    BorrowingPolicy <|.. StaffPolicy

    CommandInvoker o-- Command : queue
    Command <|.. AddItemCommand
    Command <|.. RegisterMemberCommand
    Command <|.. ChangePolicyCommand
    Command <|.. BorrowCommand
    Command <|.. ReturnCommand
    Command <|.. ReserveCommand
    Command <|.. CancelReservationCommand

    MessengerAdapter --> CampusMessenger : adaptee

    LibraryController --> LibraryModel : model
    LibraryController --> CommandInvoker : invoker
```

## Pattern roles

| Pattern | Role → Class |
|---|---|
| **MVC** | Model → `LibraryModel` · View → `ConsoleView` · Controller → `LibraryController` |
| **Strategy** | Context → `Member` · Strategy → `BorrowingPolicy` · Concrete strategies → `StudentPolicy`, `StaffPolicy` |
| **Observer** | Subject → `Subject` / `LibraryModel` · Observer → `LibraryObserver` · Concrete observers → `ConsoleView`, `AuditLog`, `MessengerAdapter` |
| **State** | Context → `LibraryItem` · State → `ItemState` · Concrete states → `AvailableState`, `OnLoanState`, `ReservedState` |
| **Command** | Client → `LibraryController` · Invoker → `CommandInvoker` · Command → `Command` · Concrete commands → the 7 `*Command` classes · Receiver → `LibraryModel` |
| **Adapter** | Target → `LibraryObserver` · Adapter → `MessengerAdapter` · Adaptee → `CampusMessenger` · Client → `LibraryModel` |

## Notation

- `+` public · `-` private · `~` package-private · underlined = `static`.
- `LibraryItem.Type` and `LibraryEvent.Type` are enums nested inside those classes (`Type` in their fields).
- The seven concrete command classes are package-private classes declared in `Command.java`.
- Classes with no constructor in the code (`LibraryModel`, `ConsoleView`, `AuditLog`, `CommandInvoker`, `CampusMessenger`, the two policies) use Java's default constructor, so none is listed.
