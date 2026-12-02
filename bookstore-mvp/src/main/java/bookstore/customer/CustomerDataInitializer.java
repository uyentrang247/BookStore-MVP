package bookstore.customer;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(5)
class CustomerDataInitializer implements DataInitializer {

    private final UserAccountManagement userAccountManagement;
    private final CustomerManagement customerManagement;

    CustomerDataInitializer(UserAccountManagement userAccountManagement,
                            CustomerManagement customerManagement) {
        this.userAccountManagement = userAccountManagement;
        this.customerManagement = customerManagement;
    }

    @Override
    public void initialize() {
        if (userAccountManagement.findByUsername("admin").isPresent()) {
            return;
        }

        userAccountManagement.create("admin", UnencryptedPassword.of("123"), Role.of("ADMIN"));

        List.of(
                new RegistrationForm("tuan", "123", "Quy Nhơn, Bình Định", "0905123456"),
                new RegistrationForm("trang", "123", "Đà Nẵng", "0912345678")
        ).forEach(customerManagement::createCustomer);
    }
}
