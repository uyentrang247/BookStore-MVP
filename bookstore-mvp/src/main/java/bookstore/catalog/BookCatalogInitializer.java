package bookstore.catalog;

import bookstore.catalog.Book.BookCategory;
import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import static org.salespointframework.core.Currencies.EURO;

/**
 * Su dung SPI DataInitializer cua Salespoint de nap du lieu sach mau khi khoi dong ung dung.
 */
@Component
@Order(10)
class BookCatalogInitializer implements DataInitializer {

    private final BookCatalog bookCatalog;

    BookCatalogInitializer(BookCatalog bookCatalog) {
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void initialize() {
        if (bookCatalog.findAll().iterator().hasNext()) {
            return;
        }

        bookCatalog.save(new Book(
                "Clean Code",
                Money.of(12.99, EURO),
                "Robert C. Martin",
                "978-0132350884",
                "Prentice Hall",
                BookCategory.PROGRAMMING,
                "Cẩm nang viết mã nguồn sạch, dễ đọc và dễ bảo trì cho lập trình viên chuyên nghiệp."));

        bookCatalog.save(new Book(
                "Design Patterns: Elements of Reusable Object-Oriented Software",
                Money.of(14.50, EURO),
                "Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides",
                "978-0201633610",
                "Addison-Wesley",
                BookCategory.PROGRAMMING,
                "23 mẫu thiết kế hướng đối tượng kinh điển của nhóm Gang of Four (GoF)."));

        bookCatalog.save(new Book(
                "Domain-Driven Design",
                Money.of(16.00, EURO),
                "Eric Evans",
                "978-0321125215",
                "Addison-Wesley",
                BookCategory.PROGRAMMING,
                "Thiết kế phần mềm hướng miền nghiệp vụ – nền tảng kiến trúc của Salespoint Framework."));

        bookCatalog.save(new Book(
                "Nhà Giả Kim",
                Money.of(4.99, EURO),
                "Paulo Coelho",
                "978-6043651234",
                "NXB Hội Nhà Văn",
                BookCategory.LITERATURE,
                "Hành trình theo đuổi vận mệnh và lắng nghe trái tim của chàng chăn cừu Santiago."));

        bookCatalog.save(new Book(
                "Đắc Nhân Tâm",
                Money.of(5.50, EURO),
                "Dale Carnegie",
                "978-6043659876",
                "NXB Tổng Hợp TP.HCM",
                BookCategory.SELF_HELP,
                "Nghệ thuật giao tiếp, thấu hiểu và thu phục lòng người kinh điển mọi thời đại."));

        bookCatalog.save(new Book(
                "Khởi Nghiệp Tinh Gọn (The Lean Startup)",
                Money.of(8.99, EURO),
                "Eric Ries",
                "978-0307887894",
                "NXB Trẻ",
                BookCategory.BUSINESS,
                "Phương pháp xây dựng sản phẩm MVP và phát triển doanh nghiệp linh hoạt, giảm thiểu rủi ro."));
    }
}
