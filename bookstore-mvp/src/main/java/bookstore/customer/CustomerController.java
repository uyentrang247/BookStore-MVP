package bookstore.customer;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class CustomerController {

    private final CustomerManagement customerManagement;

    CustomerController(CustomerManagement customerManagement) {
        this.customerManagement = customerManagement;
    }

    @GetMapping("/register")
    String register(RegistrationForm form, Model model) {
        model.addAttribute("form", form);
        return "register";
    }

    @PostMapping("/register")
    String registerNew(@Valid RegistrationForm form, Errors errors, Model model) {
        if (form.getUsername() != null && customerManagement.usernameExists(form.getUsername())) {
            errors.rejectValue("username", "exists", "Tên đăng nhập đã tồn tại");
        }

        if (errors.hasErrors()) {
            model.addAttribute("form", form);
            return "register";
        }

        customerManagement.createCustomer(form);
        return "redirect:/login?registered";
    }

    @GetMapping("/customers")
    @PreAuthorize("hasRole('ADMIN')")
    String customers(Model model) {
        model.addAttribute("customers", customerManagement.findAll());
        return "customers";
    }
}
