package library.dao;

import library.model.Book;
import library.model.Member;
import library.model.BorrowRecord;
import library.model.BorrowRecord.BorrowStatus;
import library.model.Member.MembershipType;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class LibraryDAO {

    private static LibraryDAO instance;
    private List<Book> books = new ArrayList<>();
    private List<Member> members = new ArrayList<>();
    private List<BorrowRecord> borrowRecords = new ArrayList<>();
    private int bookIdCounter = 1;
    private int memberIdCounter = 1;
    private int recordIdCounter = 1;

    private LibraryDAO() {
        loadSampleData();
    }

    public static LibraryDAO getInstance() {
        if (instance == null) instance = new LibraryDAO();
        return instance;
    }

    private void loadSampleData() {
        // Sample Books
        addBook(new Book(0, "The Great Gatsby", "F. Scott Fitzgerald", "978-0-7432-7356-5", "Classic", 1925, 3));
        addBook(new Book(0, "To Kill a Mockingbird", "Harper Lee", "978-0-06-112008-4", "Fiction", 1960, 2));
        addBook(new Book(0, "1984", "George Orwell", "978-0-452-28423-4", "Dystopian", 1949, 4));
        addBook(new Book(0, "Pride and Prejudice", "Jane Austen", "978-0-14-143951-8", "Romance", 1813, 2));
        addBook(new Book(0, "The Hobbit", "J.R.R. Tolkien", "978-0-547-92822-7", "Fantasy", 1937, 5));
        addBook(new Book(0, "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", "978-0-439-70818-8", "Fantasy", 1997, 6));
        addBook(new Book(0, "The Catcher in the Rye", "J.D. Salinger", "978-0-316-76948-0", "Fiction", 1951, 2));
        addBook(new Book(0, "Brave New World", "Aldous Huxley", "978-0-06-085052-4", "Dystopian", 1932, 3));
        addBook(new Book(0, "The Lord of the Rings", "J.R.R. Tolkien", "978-0-618-64015-7", "Fantasy", 1954, 4));
        addBook(new Book(0, "Clean Code", "Robert C. Martin", "978-0-13-235088-4", "Technology", 2008, 3));
        addBook(new Book(0, "Design Patterns", "Gang of Four", "978-0-20-163361-5", "Technology", 1994, 2));
        addBook(new Book(0, "The Pragmatic Programmer", "Andrew Hunt", "978-0-13-595705-9", "Technology", 1999, 3));

        // Sample Members
        addMember(new Member(0, "Maria Santos", "maria@email.com", "09171234567", MembershipType.PREMIUM));
        addMember(new Member(0, "Juan dela Cruz", "juan@email.com", "09181234567", MembershipType.STANDARD));
        addMember(new Member(0, "Ana Reyes", "ana@email.com", "09191234567", MembershipType.STUDENT));
        addMember(new Member(0, "Carlos Garcia", "carlos@email.com", "09201234567", MembershipType.SENIOR));
        addMember(new Member(0, "Luz Mendoza", "luz@email.com", "09211234567", MembershipType.STANDARD));

        // Sample Borrow Records
        BorrowRecord r1 = new BorrowRecord(0, 1, 1, "The Great Gatsby", "Maria Santos");
        r1.setDueDate(LocalDate.now().plusDays(7));
        addBorrowRecord(r1);
        books.get(0).setAvailableCopies(books.get(0).getAvailableCopies() - 1);

        BorrowRecord r2 = new BorrowRecord(0, 3, 2, "1984", "Juan dela Cruz");
        r2.setBorrowDate(LocalDate.now().minusDays(20));
        r2.setDueDate(LocalDate.now().minusDays(6));
        r2.calculateFine();
        addBorrowRecord(r2);
        books.get(2).setAvailableCopies(books.get(2).getAvailableCopies() - 1);
    }

    // ===== BOOK OPERATIONS =====
    public void addBook(Book book) {
        book.setId(bookIdCounter++);
        books.add(book);
    }

    public void updateBook(Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == book.getId()) {
                books.set(i, book);
                return;
            }
        }
    }

    public void deleteBook(int id) {
        books.removeIf(b -> b.getId() == id);
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public Book getBookById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst().orElse(null);
    }

    public List<Book> searchBooks(String query) {
        String q = query.toLowerCase();
        return books.stream().filter(b ->
            b.getTitle().toLowerCase().contains(q) ||
            b.getAuthor().toLowerCase().contains(q) ||
            b.getIsbn().toLowerCase().contains(q) ||
            b.getGenre().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    // ===== MEMBER OPERATIONS =====
    public void addMember(Member member) {
        member.setId(memberIdCounter++);
        members.add(member);
    }

    public void updateMember(Member member) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId() == member.getId()) {
                members.set(i, member);
                return;
            }
        }
    }

    public void deleteMember(int id) {
        members.removeIf(m -> m.getId() == id);
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(members);
    }

    public Member getMemberById(int id) {
        return members.stream().filter(m -> m.getId() == id).findFirst().orElse(null);
    }

    public List<Member> searchMembers(String query) {
        String q = query.toLowerCase();
        return members.stream().filter(m ->
            m.getName().toLowerCase().contains(q) ||
            m.getEmail().toLowerCase().contains(q) ||
            m.getPhone().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    // ===== BORROW RECORD OPERATIONS =====
    public BorrowRecord borrowBook(int bookId, int memberId) {
        Book book = getBookById(bookId);
        Member member = getMemberById(memberId);
        if (book == null || member == null || !book.isAvailable()) return null;

        BorrowRecord record = new BorrowRecord(0, bookId, memberId, book.getTitle(), member.getName());
        addBorrowRecord(record);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return record;
    }

    public boolean returnBook(int recordId) {
        for (BorrowRecord r : borrowRecords) {
            if (r.getId() == recordId && r.getStatus() != BorrowStatus.RETURNED) {
                r.setReturnDate(LocalDate.now());
                r.setStatus(BorrowStatus.RETURNED);
                r.calculateFine();
                Book book = getBookById(r.getBookId());
                if (book != null) book.setAvailableCopies(book.getAvailableCopies() + 1);
                return true;
            }
        }
        return false;
    }

    public void addBorrowRecord(BorrowRecord record) {
        record.setId(recordIdCounter++);
        borrowRecords.add(record);
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        borrowRecords.forEach(BorrowRecord::calculateFine);
        return new ArrayList<>(borrowRecords);
    }

    public List<BorrowRecord> getActiveBorrowRecords() {
        return borrowRecords.stream()
            .filter(r -> r.getStatus() != BorrowStatus.RETURNED)
            .collect(Collectors.toList());
    }

    public List<BorrowRecord> getBorrowRecordsByMember(int memberId) {
        return borrowRecords.stream()
            .filter(r -> r.getMemberId() == memberId)
            .collect(Collectors.toList());
    }

    // ===== STATISTICS =====
    public int getTotalBooks() { return books.size(); }
    public int getTotalMembers() { return members.size(); }
    public long getActiveBorrows() { return borrowRecords.stream().filter(r -> r.getStatus() != BorrowStatus.RETURNED).count(); }
    public long getOverdueCount() { return borrowRecords.stream().filter(r -> r.getStatus() == BorrowStatus.OVERDUE).count(); }
    public long getAvailableBooks() { return books.stream().filter(Book::isAvailable).count(); }
}
