package bookstore.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Comment {

    @Id
    @GeneratedValue
    private long id;

    private String authorName;
    private String text;
    private int rating;
    private LocalDateTime createdAt;

    @SuppressWarnings("unused")
    private Comment() {}

    public Comment(String authorName, String text, int rating, LocalDateTime createdAt) {
        this.authorName = authorName;
        this.text = text;
        this.rating = rating;
        this.createdAt = createdAt;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getText() {
        return text;
    }

    public int getRating() {
        return rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
