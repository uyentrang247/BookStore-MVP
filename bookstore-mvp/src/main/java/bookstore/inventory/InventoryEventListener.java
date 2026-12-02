package bookstore.inventory;

import org.salespointframework.inventory.InventoryEvents.StockShort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Event Hook cua Salespoint: lang nghe su kien StockShort do Inventory tu dong phat ra
 * khi ton kho cua mot cuon sach giam xuong duoi nguong salespoint.inventory.restock-threshold.
 */
@Component
public class InventoryEventListener {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryEventListener.class);
    private final List<String> alerts = new CopyOnWriteArrayList<>();

    @EventListener
    void on(StockShort event) {
        String message = String.format(
                "Cảnh báo sắp hết hàng: [%s] hiện chỉ còn %s cuốn!",
                event.getProductId(),
                event.getCurrentQuantity());
        LOG.warn(message);
        alerts.add(0, message);
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
