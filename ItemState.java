import java.time.LocalDate;

public interface ItemState {
    void borrow(Member m, LocalDate due);
    void returnItem();
    void reserve(Member m);
    void cancelReservation(Member m);
    Member getHeldFor();
    String getStatus();
}
