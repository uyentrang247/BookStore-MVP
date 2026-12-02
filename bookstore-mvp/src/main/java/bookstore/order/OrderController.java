package bookstore.order;

import bookstore.catalog.Book;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Tan dung truc tiep Cart, Order, OrderManagement, Cash va @LoggedIn cua Salespoint.
 * Khi payOrder() & completeOrder() duoc goi:
 * - Accountancy module tu dong nghe OrderPaid va ghi nhan doanh thu (OrderPaymentEntry).
 * - Inventory module tu dong nghe OrderCompleted va tru so luong ton kho.
 */
@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
class OrderController {

    private final OrderManagement<Order> orderManagement;

    OrderController(OrderManagement<Order> orderManagement) {
        this.orderManagement = orderManagement;
    }

    @ModelAttribute("cart")
    Cart initializeCart() {
        return new Cart();
    }

    @PostMapping("/cart")
    String addBook(@RequestParam("pid") Book book,
                   @RequestParam("number") int number,
                   @ModelAttribute Cart cart,
                   RedirectAttributes redirectAttributes) {
        if (book == null) {
            return "redirect:/books";
        }
        int amount = (number <= 0 || number > 10) ? 1 : number;
        cart.addOrUpdateItem(book, Quantity.of(amount));
        redirectAttributes.addFlashAttribute("message",
                "Đã thêm " + amount + " cuốn \"" + book.getName() + "\" vào giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    String removeItem(@RequestParam("itemId") String itemId, @ModelAttribute Cart cart) {
        cart.removeItem(itemId);
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    String basket() {
        return "cart";
    }

    @PostMapping("/checkout")
    String checkout(@ModelAttribute Cart cart,
                    @LoggedIn Optional<UserAccount> userAccount,
                    RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống!");
            return "redirect:/cart";
        }

        return userAccount.map(account -> {
            var order = new Order(account.getId(), Cash.CASH);
            cart.addItemsTo(order);

            try {
                orderManagement.payOrder(order);
                orderManagement.completeOrder(order);
                cart.clear();
                redirectAttributes.addFlashAttribute("message",
                        "Thanh toán thành công! Kho hàng và sổ doanh thu đã được Salespoint tự động cập nhật.");
                return "redirect:/orders/my";
            } catch (OrderCompletionFailure ex) {
                redirectAttributes.addFlashAttribute("error",
                        "Không đủ tồn kho cho một số đầu sách trong giỏ hàng. Vui lòng giảm số lượng.");
                return "redirect:/cart";
            }
        }).orElse("redirect:/login");
    }

    @GetMapping("/orders/my")
    String myOrders(@LoggedIn UserAccount userAccount, Model model) {
        model.addAttribute("orders", orderManagement.findBy(userAccount));
        return "my-orders";
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    String allOrders(Model model) {
        model.addAttribute("ordersCompleted", orderManagement.findBy(OrderStatus.COMPLETED));
        return "orders";
    }
}
