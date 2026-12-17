// Target = LibraryObserver, Adaptee = CampusMessenger.
// Translates each library event into a send(address, priority, text) call, so the model
// can notify the messenger like any other observer

public class MessengerAdapter implements LibraryObserver {

    private CampusMessenger messenger;

    public MessengerAdapter(CampusMessenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public void update(LibraryEvent event) {
        String address = toAddress(event);
        int priority = toPriority(event);
        String text = toText(event);

        messenger.send(address, priority, text);
    }

    private String toAddress(LibraryEvent event) {
        String id = event.getMember().getId().toLowerCase();
        return id + "@campus";
    }

    private int toPriority(LibraryEvent event) {

        if (event.getType() == LibraryEvent.Type.READY_FOR_PICKUP) {
            return CampusMessenger.URGENT;
        } else {
            return CampusMessenger.NORMAL;
        }
    }

    private String toText(LibraryEvent event) {

        LibraryItem item = event.getItem();
        String title = item.getTitle();
        String name = event.getMember().getName();

        switch (event.getType()) {

            case BORROWED:
                return "Hi " + name + ", you borrowed " + title
                        + ". It is due on " + item.getDueDate() + ".";

            case RETURNED:
                return "Hi " + name + ", you returned " + title
                        + ". Thank you.";

            case RESERVED:
                return "Hi " + name + ", you reserved " + title
                        + ". We will tell you when it is ready.";

            case RESERVATION_CANCELLED:
                return "Hi " + name + ", your reservation for "
                        + title + " was cancelled.";

            case READY_FOR_PICKUP:
                return "Hi " + name + ", " + title
                        + " is ready for you to pick up.";

            default:
                return "Unknown event";
        }
    }
}
