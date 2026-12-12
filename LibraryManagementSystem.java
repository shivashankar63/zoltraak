import java.time.LocalDate;
import java.util.*;

/**
 * LLD Question 1: Library Management System
 * Java 17+
 *
 * Features:
 * - Add book titles and physical copies
 * - Register members
 * - Search by title or author
 * - Issue and return physical copies
 * - Enforce a maximum number of active loans per member
 * - List available copies and a member's active loans
 *
 * Compile: javac LibraryManagementSystem.java
 * Run:     java LibraryManagementSystem
 */
public class LibraryManagementSystem {

    enum CopyStatus { AVAILABLE, LOANED, LOST }
    enum LoanStatus { ACTIVE, RETURNED }

    // A catalogue entry. One title can have many physical copies.
    static final class Book {
        private final String isbn;
        private final String title;
        private final String author;

        Book(String isbn, String title, String author) {
            this.isbn = requireText(isbn, "ISBN");
            this.title = requireText(title, "Title");
            this.author = requireText(author, "Author");
        }

        String getIsbn() { return isbn; }
        String getTitle() { return title; }
        String getAuthor() { return author; }

        private static String requireText(String value, String field) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(field + " cannot be blank");
            }
            return value.trim();
        }

        @Override
        public String toString() {
            return title + " by " + author + " [ISBN: " + isbn + "]";
        }
    }

    // A physical item that can be issued. Availability belongs to the copy,
    // not the Book title, because multiple copies may have different states.
    static final class BookCopy {
        private final String barcode;
        private final Book book;
        private CopyStatus status = CopyStatus.AVAILABLE;

        BookCopy(String barcode, Book book) {
            if (barcode == null || barcode.isBlank()) {
                throw new IllegalArgumentException("Barcode cannot be blank");
            }
            this.barcode = barcode.trim();
            this.book = Objects.requireNonNull(book, "Book is required");
        }

        String getBarcode() { return barcode; }
        Book getBook() { return book; }
        CopyStatus getStatus() { return status; }

        void markLoaned() {
            if (status != CopyStatus.AVAILABLE) {
                throw new IllegalStateException("Copy is not available: " + barcode);
            }
            status = CopyStatus.LOANED;
        }

        void markAvailable() {
            if (status != CopyStatus.LOANED) {
                throw new IllegalStateException("Copy is not currently loaned: " + barcode);
            }
            status = CopyStatus.AVAILABLE;
        }

        @Override
        public String toString() {
            return barcode + " - " + book.getTitle() + " - " + status;
        }
    }

    static final class Member {
        private final String memberId;
        private final String name;
        private final String email;

        Member(String memberId, String name, String email) {
            this.memberId = requireText(memberId, "Member ID");
            this.name = requireText(name, "Name");
            this.email = requireText(email, "Email");
        }

        String getMemberId() { return memberId; }
        String getName() { return name; }

        private static String requireText(String value, String field) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(field + " cannot be blank");
            }
            return value.trim();
        }

        @Override
        public String toString() {
            return name + " [" + memberId + ", " + email + "]";
        }
    }

    // A Loan is a transaction linking one member to one physical copy.
    static final class Loan {
        private final String loanId;
        private final Member member;
        private final BookCopy copy;
        private final LocalDate issueDate;
        private final LocalDate dueDate;
        private LocalDate returnDate;
        private LoanStatus status = LoanStatus.ACTIVE;

        Loan(Member member, BookCopy copy, int loanDays) {
            this.loanId = UUID.randomUUID().toString();
            this.member = member;
            this.copy = copy;
            this.issueDate = LocalDate.now();
            this.dueDate = issueDate.plusDays(loanDays);
        }

        String getLoanId() { return loanId; }
        Member getMember() { return member; }
        BookCopy getCopy() { return copy; }
        LocalDate getIssueDate() { return issueDate; }
        LocalDate getDueDate() { return dueDate; }
        LocalDate getReturnDate() { return returnDate; }
        LoanStatus getStatus() { return status; }

        void close() {
            if (status != LoanStatus.ACTIVE) {
                throw new IllegalStateException("Loan is already closed");
            }
            returnDate = LocalDate.now();
            status = LoanStatus.RETURNED;
        }

        @Override
        public String toString() {
            return "Loan{" + loanId + ", member=" + member.getName()
                    + ", book=" + copy.getBook().getTitle()
                    + ", due=" + dueDate + ", status=" + status + "}";
        }
    }

    // Service layer: application use cases and business rules live here.
    static final class LibraryService {
        private final Map<String, Book> booksByIsbn = new HashMap<>();
        private final Map<String, BookCopy> copiesByBarcode = new HashMap<>();
        private final Map<String, Member> membersById = new HashMap<>();
        private final Map<String, Loan> loansById = new HashMap<>();
        private final int maxActiveLoansPerMember;

        LibraryService(int maxActiveLoansPerMember) {
            if (maxActiveLoansPerMember <= 0) {
                throw new IllegalArgumentException("Loan limit must be positive");
            }
            this.maxActiveLoansPerMember = maxActiveLoansPerMember;
        }

        void addBook(Book book) {
            Objects.requireNonNull(book, "Book is required");
            if (booksByIsbn.putIfAbsent(book.getIsbn(), book) != null) {
                throw new IllegalArgumentException("ISBN already registered: " + book.getIsbn());
            }
        }

        void addBookCopy(BookCopy copy) {
            Objects.requireNonNull(copy, "Copy is required");
            if (!booksByIsbn.containsKey(copy.getBook().getIsbn())) {
                throw new IllegalArgumentException("Register the book before adding copies");
            }
            if (copiesByBarcode.putIfAbsent(copy.getBarcode(), copy) != null) {
                throw new IllegalArgumentException("Barcode already exists: " + copy.getBarcode());
            }
        }

        void registerMember(Member member) {
            Objects.requireNonNull(member, "Member is required");
            if (membersById.putIfAbsent(member.getMemberId(), member) != null) {
                throw new IllegalArgumentException("Member already exists: " + member.getMemberId());
            }
        }

        List<Book> searchByTitle(String query) {
            String normalized = requireQuery(query);
            return booksByIsbn.values().stream()
                    .filter(book -> book.getTitle().toLowerCase(Locale.ROOT).contains(normalized))
                    .toList();
        }

        List<Book> searchByAuthor(String query) {
            String normalized = requireQuery(query);
            return booksByIsbn.values().stream()
                    .filter(book -> book.getAuthor().toLowerCase(Locale.ROOT).contains(normalized))
                    .toList();
        }

        // This protects the in-memory demo from simultaneous local issue calls.
        // A real database implementation needs a transaction and row lock or
        // conditional UPDATE to enforce the same rule across app instances.
        synchronized Loan issueBook(String memberId, String barcode, int loanDays) {
            if (loanDays <= 0) throw new IllegalArgumentException("Loan days must be positive");

            Member member = getRequired(membersById, memberId, "Member not found");
            BookCopy copy = getRequired(copiesByBarcode, barcode, "Copy not found");

            long activeLoans = loansById.values().stream()
                    .filter(loan -> loan.getMember().getMemberId().equals(memberId))
                    .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                    .count();

            if (activeLoans >= maxActiveLoansPerMember) {
                throw new IllegalStateException("Member has reached the loan limit");
            }

            copy.markLoaned();
            Loan loan = new Loan(member, copy, loanDays);
            loansById.put(loan.getLoanId(), loan);
            return loan;
        }

        synchronized void returnBook(String loanId) {
            Loan loan = getRequired(loansById, loanId, "Loan not found");
            loan.close();
            loan.getCopy().markAvailable();
        }

        List<BookCopy> findAvailableCopies(String isbn) {
            if (!booksByIsbn.containsKey(isbn)) {
                throw new NoSuchElementException("Book ISBN not found: " + isbn);
            }
            return copiesByBarcode.values().stream()
                    .filter(copy -> copy.getBook().getIsbn().equals(isbn))
                    .filter(copy -> copy.getStatus() == CopyStatus.AVAILABLE)
                    .toList();
        }

        List<Loan> getActiveLoans(String memberId) {
            if (!membersById.containsKey(memberId)) {
                throw new NoSuchElementException("Member not found: " + memberId);
            }
            return loansById.values().stream()
                    .filter(loan -> loan.getMember().getMemberId().equals(memberId))
                    .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                    .toList();
        }

        private static String requireQuery(String query) {
            if (query == null || query.isBlank()) {
                throw new IllegalArgumentException("Search query cannot be blank");
            }
            return query.trim().toLowerCase(Locale.ROOT);
        }

        private static <K, V> V getRequired(Map<K, V> map, K key, String message) {
            V value = map.get(key);
            if (value == null) throw new NoSuchElementException(message + ": " + key);
            return value;
        }
    }

    public static void main(String[] args) {
        LibraryService library = new LibraryService(2); // each member may borrow 2 books

        Book effectiveJava = new Book("978-0134685991", "Effective Java", "Joshua Bloch");
        Book cleanCode = new Book("978-0132350884", "Clean Code", "Robert C. Martin");

        library.addBook(effectiveJava);
        library.addBook(cleanCode);

        library.addBookCopy(new BookCopy("EJ-001", effectiveJava));
        library.addBookCopy(new BookCopy("EJ-002", effectiveJava));
        library.addBookCopy(new BookCopy("CC-001", cleanCode));

        Member member = new Member("MEM-001", "Asha", "asha@example.com");
        library.registerMember(member);

        System.out.println("Search result: " + library.searchByTitle("effective"));
        System.out.println("Available Effective Java copies: "
                + library.findAvailableCopies(effectiveJava.getIsbn()).size());

        Loan loan = library.issueBook("MEM-001", "EJ-001", 14);
        System.out.println("Issued: " + loan);
        System.out.println("Active loans: " + library.getActiveLoans("MEM-001"));
        System.out.println("Available Effective Java copies after issue: "
                + library.findAvailableCopies(effectiveJava.getIsbn()).size());

        library.returnBook(loan.getLoanId());
        System.out.println("Returned loan. Status: " + loan.getStatus());
        System.out.println("Available Effective Java copies after return: "
                + library.findAvailableCopies(effectiveJava.getIsbn()).size());
    }
}
