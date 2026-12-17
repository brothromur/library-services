// OBSERVER - Person 3
// Event data sent from the Subject (LibraryModel) to every observer. Immutable.
public class LibraryEvent {

    public enum Type { BORROWED, RETURNED, RESERVED, RESERVATION_CANCELLED, READY_FOR_PICKUP }

    private final Type type;
    private final LibraryItem item;
    private final Member member;

    public LibraryEvent(Type type, LibraryItem item, Member member) {
        this.type = type;
        this.item = item;
        this.member = member;
    }

    

    public Type getType()        { return type; }
    public LibraryItem getItem() { return item; }
    public Member getMember()    { return member; }

    @Override
    public String toString() {
        return type + " | " + item.getId() + " \"" + item.getTitle() + "\" | " + member.getName() + " (" + member.getId() + ")";
    }
}