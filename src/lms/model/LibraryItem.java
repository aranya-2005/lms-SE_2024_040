package lms.model;

import lms.exception.ItemNotAvailableException;

public abstract class LibraryItem implements Loanable {

    private String id;
    private String title;
    private Member borrower;

    public LibraryItem(String id, String title) {
        setId(id);
        setTitle(title);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isBorrowed() {
        return borrower != null;
    }

    public Member getBorrower() {
        return borrower;
    }

    public String getType() {
        return getClass().getSimpleName();
    }

    public String getDetail() {
        return "";
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be blank");
        }
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = title;
    }

    public double calculateLateFee(int daysLate) {
        return daysLate * 10.0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id='" + id + "', title='" + title
                + "', borrowed=" + isBorrowed() + "}";
    }

    @Override
    public void loan(Member member) throws ItemNotAvailableException {
        if (isBorrowed()) {
            throw new ItemNotAvailableException(title + " is already on loan.");
        }
        if (member.getBorrowedCount() >= member.getMaxBorrowLimit()) {
            throw new ItemNotAvailableException(
                    member.getName() + " has reached the borrowing limit.");
        }
        borrower = member;
        member.incrementBorrowedCount();
    }

    @Override
    public void returnItem() throws ItemNotAvailableException {
        if (!isBorrowed()) {
            throw new ItemNotAvailableException(title + " is not on loan.");
        }
        borrower.decrementBorrowedCount();
        borrower = null;
    }
}