# Library Services — CSE336s Course Project (Fall 2026)

A console Java application for managing the circulation of library items: a catalog of books and
reference items, member registration, borrowing and returning, and reservations with a waiting list.
It is built around six design patterns: **MVC, Strategy, Observer, State, Command and Adapter**.

## Team

| | |
|---|---|
| **Assigned scenario** | **A — Library Services** |

| Member | Student ID |
|---|---|
| `<Mona Walid>` | `<2300446>` |
| `<Sohila Samir>` | `<2300117>` |
| `<Seid Eldin Hossam>` | `<2300373>` |
| `<Omar Wael Abdallah>` | `<2300152>` |
| `<Mina Emad Ibrahim>` | `<2300470>` |

## Java version

- **Java 11 or newer** .
- Tested with **JDK 25**.
- No external libraries, database or network access are needed.

## How to run

### NetBeans

1. **File → New Project → Java with Ant → Java Project with Existing Sources → Next.**
2. Name the project `LibraryServices` → **Next**.
3. Under **Source Package Folders**, click **Add Folder…** and choose this `library-services` folder → **Finish**.
4. Right-click the project → **Run** (choose `Main` as the main class if asked).
 
All classes are in the default package, so no package setup is needed.

### Command line

From this folder:

```
javac -d out *.java
java -cp out Main
```

The program opens a numbered menu. Type a number and press Enter; type `0` to exit.

```
  ITEMS                    MEMBERS                  LOANS
   1  Add item              2  Register member        4  Borrow
   3  Search catalog        9  Change category        5  Return
                                                      8  Current loans

  RESERVATIONS             OTHER
   6  Reserve              10  Audit log
   7  Cancel reservation   11  Run demo
                            0  Exit
```

## Demonstration sequence

The program starts with an empty library. **Option 11 (Run demo)** loads the sample data and runs the
full demonstration below, using the same commands as the menu.

> **Run the demo once, right after starting the program.** Running it a second time, or after adding
> data by hand, re-adds the same items and members, which are then rejected as duplicates.
> To repeat the demo, exit (`0`) and start the program again.

Run it with: start the program → type `11` → press Enter.

| Step | What happens | Expected result | Patterns shown |
|---|---|---|---|
| 1 | Add items B1 *Head First Design Patterns* (book), B2 *Clean Code* (book), R1 *Oxford Dictionary* (reference); register members M1 Sara (student), M2 Omar (staff), M3 Nour (student) | Six requests are queued first, then run in order | **Command** (queued in `CommandInvoker`), **MVC** |
| 2 | List the whole catalog, then search for "design" | 3 items listed; the search finds B1 | **MVC** (view shows model data) |
| 3 | Sara (student) borrows B1 | Due in **14 days**; screen update + member message + audit entry | **Strategy** (`StudentPolicy`), **State** (Available → OnLoan), **Observer**, **Adapter** |
| 4 | Omar borrows B1 | **Rejected:** already on loan | **State** (`OnLoanState` refuses) |
| 5 | Omar reserves B1, tries to reserve it again, then Nour reserves B1 | Two reservations recorded; the repeat is **rejected** | **State**, **Observer** |
| 6 | Sara returns B1 | B1 goes **on hold for Omar**; Omar gets an **URGENT** ready-for-pickup message | **State** (OnLoan → Reserved), **Observer**, **Adapter** (priority mapping) |
| 7 | Nour borrows B1 | **Rejected:** on hold for Omar | **State** (`ReservedState` refuses) |
| 8 | Omar (staff) borrows B1 | Due in **30 days** | **Strategy** (`StaffPolicy`), **State** (Reserved → OnLoan) |
| 9 | Nour cancels her reservation | Cancellation recorded and announced | **Observer**, **Adapter** |
| 10 | Return B2 | **Rejected:** not on loan | **State** (`AvailableState` refuses) |
| 11 | Sara borrows R1 as a student, is changed to staff, then borrows R1 again | First attempt **rejected** (students cannot borrow reference items); second succeeds, due in **7 days** | **Strategy** (policy swapped at runtime) |
| 12 | Show the final catalog, all current loans and the audit log | B1 on loan to Omar, R1 on loan to Sara; 8 audit entries | **MVC**, **Observer** (`AuditLog`) |

Every change is reported by three independent observers: the screen (`[UPDATED]`), the campus messenger
(`[CampusMessenger] ...`) and the audit log (option 10). Rejected requests are shown as `[REJECTED]`
with the reason, and nothing changes.

### Policies

| Policy | Who | Loan limit | Loan period | Reference items |
|---|---|---|---|---|
| `StudentPolicy` | student | 3 items | 14 days | not allowed |
| `StaffPolicy` | staff | 10 items | books 30 days, reference 7 days | allowed |

A member can reserve only an item they would be allowed to borrow, so a hold never gets stuck.

## Design patterns

| Pattern | Problem it solves | Classes |
|---|---|---|
| **MVC** | Keep library rules, console input/output and request handling separate | Model `LibraryModel` · View `ConsoleView` · Controller `LibraryController` |
| **Strategy** | Different borrowing rules per membership category, swappable at runtime | `BorrowingPolicy` → `StudentPolicy`, `StaffPolicy`; context `Member` |
| **Observer** | Several independent components must react when a loan or reservation changes | `Subject`, `LibraryObserver`; subject `LibraryModel`; observers `ConsoleView`, `AuditLog`, `MessengerAdapter` |
| **State** | What borrow/return/reserve may do depends on the item's current status | `ItemState` → `AvailableState`, `OnLoanState`, `ReservedState`; context `LibraryItem` |
| **Command** | Turn each change request into an object that can be queued and run in one place, with one place for error reporting | `Command` → 7 concrete commands (`Command.java`); invoker `CommandInvoker`; client `LibraryController`; receiver `LibraryModel` |
| **Adapter** | Plug an existing messaging service with a different interface into the observer list | Target `LibraryObserver` · Adapter `MessengerAdapter` · Adaptee `CampusMessenger` |

The full UML class diagram is in [`uml.md`](uml.md) (Mermaid source) and [`uml.svg`](uml.svg) (open in a browser).

## Project files

| Area | Files |
|---|---|
| Entry point | `Main.java` |
| Model | `LibraryModel.java`, `LibraryItem.java`, `Member.java`, `LibraryEvent.java`, `Subject.java`, `LibraryObserver.java` |
| State | `ItemState.java`, `AvailableState.java`, `OnLoanState.java`, `ReservedState.java` |
| Strategy | `BorrowingPolicy.java`, `StudentPolicy.java`, `StaffPolicy.java` |
| View | `ConsoleView.java` |
| Controller and Command | `LibraryController.java`, `Command.java`, `CommandInvoker.java` |
| Notifications | `AuditLog.java`, `MessengerAdapter.java`, `CampusMessenger.java` |
| Documentation | `README.md`, `uml.md`, `uml.svg` |
