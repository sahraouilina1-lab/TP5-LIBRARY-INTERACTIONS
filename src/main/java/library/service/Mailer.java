package library.service;
import library.model.Book;
import library.model.Member;
import library.model.Reservation;
public interface Mailer {
    void sendConfirmation(Member member, Book book);
    void notifyAvailable(Reservation reservation);
}
