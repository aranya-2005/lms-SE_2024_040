package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {

    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public synchronized void addItem(LibraryItem item) {
        items.add(item);
    }

    public synchronized void addMember(Member member) {
        members.add(member);
    }

    public synchronized boolean hasItem(String itemId) {
        return items.exists(itemId);
    }

    public synchronized boolean hasMember(String memberId) {
        return members.exists(memberId);
    }

    public synchronized Member findMember(String memberId) throws MemberNotFoundException {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public synchronized LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        return items.findById(itemId)
                .orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public synchronized void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.loan(member);
    }

    public synchronized void returnItem(String itemId) throws ItemNotAvailableException {
        findItem(itemId).returnItem();
    }

    public synchronized List<LibraryItem> getItems() {
        return items.findAll();
    }

    public synchronized List<Member> getMembers() {
        return members.findAll();
    }

    public synchronized List<LibraryItem> search(String text) {
        String q = text.trim().toLowerCase();
        return items.search(i -> i.getTitle().toLowerCase().contains(q)
                || i.getId().toLowerCase().contains(q)
                || (i instanceof Book b && b.getAuthor().toLowerCase().contains(q)));
    }

    public synchronized Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(i -> i.getBorrower().getName(),
                        TreeMap::new, Collectors.counting()));
    }

    public synchronized List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(i -> !i.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public synchronized List<String> borrowedBookTitles() {
        return items.findAll().stream()
                .filter(i -> i instanceof Book && i.isBorrowed())
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}