package bookstore.catalog;

import bookstore.catalog.Book.BookCategory;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/**
 * Ke thua org.salespointframework.catalog.Catalog<Book>.
 * Tu dong co san CRUD, findByName, findByCategory; chi bo sung truy van dac thu cho Book.
 */
public interface BookCatalog extends Catalog<Book> {

    Streamable<Book> findByBookCategory(BookCategory bookCategory);

    Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(String name, String author);
}
