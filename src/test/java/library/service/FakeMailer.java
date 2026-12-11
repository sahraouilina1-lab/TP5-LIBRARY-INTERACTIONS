package library.service;
import java.util.ArrayList;
import java.util.List;
import library.model.Book;
import library.model.Member;
import library.model.Reservation;
class FakeMailer implements Mailer {
    final List<String> messages = new ArrayList<>();
    @Override public void sendConfirmation(Member member, Book book) {
        messages.add("confirmation:" + member.getMemberNumber() + ":" + book.getIsbn());
    }
    @Override public void notifyAvailable(Reservation reservation) {
        messages.add("available:" + reservation.getMember().getMemberNumber());
    }
}
