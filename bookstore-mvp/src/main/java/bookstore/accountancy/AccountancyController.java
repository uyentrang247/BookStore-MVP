package bookstore.accountancy;

import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.core.Currencies;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.money.MonetaryAmount;

/**
 * Tan dung module Accountancy co san cua Salespoint.
 * Moi don hang khi payOrder() se tu dong sinh ra mot OrderPaymentEntry trong Accountancy.
 */
@Controller
@PreAuthorize("hasRole('ADMIN')")
class AccountancyController {

    private final Accountancy accountancy;

    AccountancyController(Accountancy accountancy) {
        this.accountancy = accountancy;
    }

    @GetMapping("/accountancy")
    String accountancyOverview(Model model) {
        var entries = accountancy.findAll();
        MonetaryAmount totalRevenue = Currencies.ZERO_EURO;
        for (AccountancyEntry entry : entries) {
            totalRevenue = totalRevenue.add(entry.getValue());
        }

        model.addAttribute("entries", entries);
        model.addAttribute("totalRevenue", totalRevenue);
        return "accountancy";
    }
}
