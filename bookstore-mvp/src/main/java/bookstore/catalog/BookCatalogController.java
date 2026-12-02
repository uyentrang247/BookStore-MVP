package bookstore.catalog;

import bookstore.catalog.Book.BookCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Range;
import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
class BookCatalogController {

    private static final Quantity NONE = Quantity.of(0);

    private final BookCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BusinessTime businessTime;

    BookCatalogController(BookCatalog catalog,
                          UniqueInventory<UniqueInventoryItem> inventory,
                          BusinessTime businessTime) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.businessTime = businessTime;
    }

    @GetMapping({"/", "/books"})
    String listBooks(@RequestParam(name = "category", required = false) BookCategory category,
                     @RequestParam(name = "q", required = false) String query,
                     Model model) {

        Iterable<Book> books;
        if (query != null && !query.isBlank()) {
            books = catalog.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(query.trim(), query.trim());
        } else if (category != null) {
            books = catalog.findByBookCategory(category);
        } else {
            books = catalog.findAll();
        }

        model.addAttribute("books", books);
        model.addAttribute("categories", BookCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("query", query == null ? "" : query);
        return "books";
    }

    /**
     * Tan dung tinh nang WebMVC Entity Binding cua Salespoint:
     * tu dong chuyen ID tren URL thanh doi tuong Book.
     */
    @GetMapping("/books/{book}")
    String detail(@PathVariable Book book, Model model, CommentForm form) {
        var quantity = inventory.findByProductIdentifier(book.getId())
                .map(InventoryItem::getQuantity)
                .orElse(NONE);

        model.addAttribute("book", book);
        model.addAttribute("quantity", quantity);
        model.addAttribute("orderable", quantity.isGreaterThan(NONE));
        return "book-detail";
    }

    @PostMapping("/books/{book}/comments")
    String addComment(@PathVariable Book book,
                      @Valid CommentForm form,
                      Errors errors,
                      @LoggedIn Optional<UserAccount> userAccount,
                      Model model) {
        if (errors.hasErrors()) {
            var quantity = inventory.findByProductIdentifier(book.getId())
                    .map(InventoryItem::getQuantity)
                    .orElse(NONE);
            model.addAttribute("book", book);
            model.addAttribute("quantity", quantity);
            model.addAttribute("orderable", quantity.isGreaterThan(NONE));
            return "book-detail";
        }

        String authorName = userAccount.map(UserAccount::getUsername).orElse("Khách");
        book.addComment(new Comment(authorName, form.text(), form.rating(), businessTime.getTime()));
        catalog.save(book);

        return "redirect:/books/" + book.getId();
    }

    record CommentForm(@NotBlank String text, @Range(min = 1, max = 5) Integer rating) {}
}
