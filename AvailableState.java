import java.time.LocalDate;

public class AvailableState implements ItemState {
    
    private LibraryItem item;

    public AvailableState(LibraryItem item) {
        this.item = item;
    }

    @Override
    public void borrow(Member member, LocalDate dueDate) {
        item.setLoan(member, dueDate);
        item.setState(new OnLoanState(item));
    }

    @Override
    public void returnItem(){
        throw new IllegalStateException(item.getTitle() + " is not on loan");
    }

    @Override
    public void reserve(Member m){
        throw new IllegalStateException(item.getTitle() + " is available; borrow it instead");
    }

    @Override
    public void cancelReservation(Member m){
        throw new IllegalStateException(m.getName() + " has no reservation for " + item.getTitle());
    }

    @Override
    public Member getHeldFor(){
        return null;
    }

    @Override
    public String getStatus() {
        return "Available";
    }
}
