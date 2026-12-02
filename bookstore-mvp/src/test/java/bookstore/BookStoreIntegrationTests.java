package bookstore;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.inventory.InventoryEventListener;
import org.junit.jupiter.api.Test;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class BookStoreIntegrationTests {

    @Autowired BookCatalog bookCatalog;
    @Autowired UniqueInventory<UniqueInventoryItem> inventory;
    @Autowired UserAccountManagement userAccounts;
    @Autowired OrderManagement<Order> orderManagement;
    @Autowired Accountancy accountancy;
    @Autowired InventoryEventListener stockAlertListener;

    @Test
    void dataInitializersSeedBooksInventoryAndUsers() {
        assertThat(bookCatalog.findAll()).hasSize(6);
        assertThat(inventory.findAll()).hasSize(6);
        assertThat(userAccounts.findByUsername("admin")).isPresent();
        assertThat(userAccounts.findByUsername("tuan")).isPresent();
    }

    @Test
    void checkoutDeductsInventoryRecordsAccountancyAndTriggersStockShortEvent() {
        Book cleanCode = bookCatalog.findByName("Clean Code").stream().findFirst().orElseThrow();
        var tuan = userAccounts.findByUsername("tuan").orElseThrow();

        Cart cart = new Cart();
        cart.addOrUpdateItem(cleanCode, Quantity.of(8));

        Order order = new Order(tuan.getId(), Cash.CASH);
        cart.addItemsTo(order);
        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);

        // Salespoint UniqueInventory tu dong tru ton kho tu 10 xuong 2
        var item = inventory.findByProduct(cleanCode).orElseThrow();
        assertThat(item.getQuantity()).isEqualTo(Quantity.of(2));

        // Salespoint Accountancy tu dong tao OrderPaymentEntry khi OrderPaid
        assertThat(accountancy.findAll()).isNotEmpty();

        // Event Hook @EventListener(StockShort) da nhan canh bao (2 <= 3)
        assertThat(stockAlertListener.getAlerts()).isNotEmpty();
    }
}
