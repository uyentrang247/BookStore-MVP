package bookstore.catalog;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

/**
 * Ke thua truc tiep org.salespointframework.catalog.Product.
 * Khong can dinh nghia lai id, name, price, categories vi Salespoint Product da cung cap san.
 */
@Entity
public class Book extends Product {

    public enum BookCategory {
        PROGRAMMING("Lập trình & CNTT"),
        BUSINESS("Kinh tế & Quản trị"),
        LITERATURE("Văn học"),
        SELF_HELP("Kỹ năng sống");

        private final String displayName;

        BookCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private String author;
    private String isbn;
    private String publisher;
    private String summary;

    @Enumerated(EnumType.STRING)
    private BookCategory bookCategory;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

    @SuppressWarnings({"unused", "deprecation"})
    private Book() {}

    public Book(String title, Money price, String author, String isbn, String publisher,
                BookCategory bookCategory, String summary) {
        super(title, price);
        this.author = author;
        this.isbn = isbn;
        this.publisher = publisher;
        this.bookCategory = bookCategory;
        this.summary = summary;
        addCategory(bookCategory.name());
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    public BookCategory getBookCategory() {
        return bookCategory;
    }

    public String getSummary() {
        return summary;
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    public Iterable<Comment> getComments() {
        return comments;
    }
}
