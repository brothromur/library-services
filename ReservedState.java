import java.time.LocalDate;

public class ReservedState implements ItemState {
    private LibraryItem item;

    public ReservedState(LibraryItem item) {this.item = item;}

    @Override
    public void borrow(Member member, LocalDate dueDate){
        if (member != getHeldFor()){
            throw new IllegalStateException(item.getTitle() + " is on hold for " + getHeldFor().getName());
        }
        item.getWaitingList().removeFirst();
        item.setLoan(member, dueDate);
        item.setState(new OnLoanState(item));
    }

    @Override
    public void returnItem(){
        throw new IllegalStateException(item.getTitle() + " is not on loan");
    }

    // Could be reserving it for someone else so take that into account
    public void reserve(Member member){
        if (item.getWaitingList().contains(member)) {
            throw new IllegalStateException(member.getName() + " already reserved " + item.getTitle());
        }
        item.getWaitingList().add(member);
    }

    @Override
    public void cancelReservation(Member member){
        if (!item.getWaitingList().remove(member)) {
            throw new IllegalStateException(member.getName() + " has no reservation for " + item.getTitle());
        }
        if (item.getWaitingList().isEmpty()) {
            item.setState(new AvailableState(item));
        }
    }

    @Override
    public Member getHeldFor() {
        return item.getWaitingList().getFirst();
    }

    @Override
    public String getStatus() {
        return "On hold for " + getHeldFor().getName();
    }
}
