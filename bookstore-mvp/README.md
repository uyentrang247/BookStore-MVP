# BookStore MVP (Salespoint Framework 11)

Phiên bản MVP cho ứng dụng quản lý và bán sách **BookStore**, xây dựng trên nền **Salespoint Framework 11** (`de.tudresden.inf.st.lab:st-lab-parent:6.1.0`), tận dụng tối đa các module và cơ chế mở rộng có sẵn của framework.

## Các thành phần Salespoint được kế thừa & tận dụng
- `@EnableSalespoint` – kích hoạt tự động toàn bộ Salespoint modules & Entity Binding.
- **Catalog**: `Book extends Product`, `BookCatalog extends Catalog<Book>`.
- **UserAccount & Security**: `UserAccountManagement`, `Role`, `@LoggedIn`, `@PreAuthorize`, `Customer` bọc `@OneToOne UserAccount`.
- **Order & Cart**: `Cart`, `Order`, `OrderManagement<Order>`, `Cash.CASH`, `OrderStatus`.
- **Inventory**: `UniqueInventory<UniqueInventoryItem>` (tự động trừ kho khi `OrderCompleted`), Event Hook `@EventListener` cho `InventoryEvents.StockShort` (ngưỡng `salespoint.inventory.restock-threshold=3`).
- **Accountancy**: `Accountancy` tự động ghi nhận `OrderPaymentEntry` khi `OrderPaid`.
- **SPI & Utility**: `DataInitializer` (`@Order(5/10/20)`), `BusinessTime`, `Currencies.EURO`, `Quantity`.

## Cách chạy ứng dụng
Yêu cầu: **JDK 25** và **Maven 3.9+**.

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot"
mvn spring-boot:run
```

Truy cập: `http://localhost:8080`

## Tài khoản mẫu
- **Admin:** `admin` / `123` (truy cập `/stock`, `/orders`, `/accountancy`, `/customers`)
- **Customer:** `tuan` / `123` hoặc `trang` / `123` (mua sách, giỏ hàng `/cart`, `/orders/my`)
