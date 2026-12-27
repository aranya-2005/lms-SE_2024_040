package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.Student;

import java.io.File;

public class DaoDemo {

    public static void main(String[] args) {
        new File("demo.db").delete();
        System.setProperty("lms.db.url", "jdbc:sqlite:demo.db");

        Database.init();
        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        System.out.println("--- insert and read back ---");
        itemDAO.insert(new Book("B100", "Head First Java", "Kathy Sierra"));
        memberDAO.insert(new Student("M100", "Amal Fernando"));
        itemDAO.findAll().forEach(System.out::println);
        memberDAO.findAll().forEach(System.out::println);

        System.out.println("--- loan and return ---");
        loanDAO.recordLoan("B100", "M100");
        System.out.println("open loans after borrow: " + loanDAO.findOpenLoans().size());
        loanDAO.recordReturn("B100");

        System.out.println("--- open loans after return: " + loanDAO.findOpenLoans().size());

        System.out.println("--- history (JOIN) ---");
        for (String[] row : loanDAO.history()) {
            System.out.println(String.join(" | ", row));
        }

        System.out.println("--- foreign key check: loan for a member that does not exist ---");
        try {
            loanDAO.recordLoan("B100", "M999");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}