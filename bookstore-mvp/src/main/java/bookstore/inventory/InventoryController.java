package bookstore.inventory;

import bookstore.catalog.Book;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('ADMIN')")
class InventoryController {

    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final InventoryEventListener alertListener;

    InventoryController(UniqueInventory<UniqueInventoryItem> inventory,
                        InventoryEventListener alertListener) {
        this.inventory = inventory;
        this.alertListener = alertListener;
    }

    @GetMapping("/stock")
    String stock(Model model) {
        model.addAttribute("stock", inventory.findAll());
        model.addAttribute("alerts", alertListener.getAlerts());
        return "stock";
    }

    @PostMapping("/stock/restock")
    String restock(@RequestParam("bookId") Book book, @RequestParam("amount") int amount) {
        if (book != null && amount > 0) {
            inventory.findByProduct(book).ifPresent(item -> {
                item.increaseQuantity(Quantity.of(amount));
                inventory.save(item);
            });
        }
        return "redirect:/stock";
    }
}
