import java.time.LocalDate;

public class OnLoanState implements ItemState {

    private LibraryItem item;

    public OnLoanState(LibraryItem item) {
        this.item = item;
    }

    @Override
    public void borrow(Member member, LocalDate dueDate) {
       throw new IllegalStateException(item.getTitle() + " is already on loan");
    }

    @Override
    public void returnItem(){
        item.setLoan(null, null);
        if (item.getWaitingList().isEmpty()) {
            item.setState(new AvailableState(item));
        } else {
            item.setState(new ReservedState(item));
        }
    }

    @Override
    public void reserve(Member member){
        if (member == item.getBorrower()) {
            throw new IllegalStateException(member.getName() + " already has " + item.getTitle());
        }
        if (item.getWaitingList().contains(member)) {
            throw new IllegalStateException(member.getName() + " already reserved " + item.getTitle());
        }
        item.getWaitingList().add(member);
    }

    @Override
    public void cancelReservation(Member member){
        // Tries to remove the memeber from the waiting list, if it doesn't succeed, throw an error
         if (!item.getWaitingList().remove(member)) {
            throw new IllegalStateException(member.getName() + " has no reservation for " + item.getTitle());
        }
    }

    @Override
    public Member getHeldFor(){
        return null;
    }

    @Override
    public String getStatus() {
        return "On loan to " + item.getBorrower().getName() + ", due " + item.getDueDate();
    }
}
