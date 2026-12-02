package bookstore.inventory;

import bookstore.catalog.BookCatalog;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Khoi tao ton kho ban dau (10 cuon/dau sach) su dung UniqueInventory cua Salespoint.
 */
@Component
@Order(20)
class InventoryInitializer implements DataInitializer {

    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BookCatalog bookCatalog;

    InventoryInitializer(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog bookCatalog) {
        this.inventory = inventory;
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void initialize() {
        bookCatalog.findAll().forEach(book -> {
            if (inventory.findByProduct(book).isEmpty()) {
                inventory.save(new UniqueInventoryItem(book, Quantity.of(10)));
            }
        });
    }
}
