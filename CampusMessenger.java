
public class CampusMessenger {

    public static final int NORMAL = 1;
    public static final int URGENT = 2;

    public void send(String address, int priority, String text) {

        String label;

        if (priority == URGENT) {
            label = "URGENT";
        } else {
            label = "NORMAL";
        }

        System.out.println("[CampusMessenger] " + label + " to " + address + ": " + text);
    }
}
