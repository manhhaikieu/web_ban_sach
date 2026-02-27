package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.service.BookService;
import nhom5.manhhaikieu.service.UserService;
import nhom5.manhhaikieu.repository.InvoiceRepository;
import nhom5.manhhaikieu.repository.ItemInvoiceRepository;
import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final BookService bookService;
    private final UserService userService;
    private final InvoiceRepository invoiceRepository;
    private final ItemInvoiceRepository itemInvoiceRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalBooks", bookService.countBooks());
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalOrders", invoiceRepository.count());

        // Count today's orders
        java.util.Date today = new java.util.Date();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(today);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        java.util.Date startOfDay = cal.getTime();
        long todayOrders = invoiceRepository.countByInvoiceDateAfter(startOfDay);
        model.addAttribute("todayOrders", todayOrders);

        // Best selling book
        var bestSellers = itemInvoiceRepository.findBestSellingBooks();
        if (!bestSellers.isEmpty()) {
            Object[] top = bestSellers.get(0);
            model.addAttribute("bestSellingBook", (Book) top[0]);
            model.addAttribute("bestSellingQty", top[1]);
        }

        // Top customer
        var topCustomers = invoiceRepository.findTopCustomers();
        if (!topCustomers.isEmpty()) {
            Object[] top = topCustomers.get(0);
            model.addAttribute("topCustomer", (User) top[0]);
            model.addAttribute("topCustomerOrders", top[1]);
        }

        // Top 5 selling books for chart
        model.addAttribute("topBooks", bestSellers.size() > 5 ? bestSellers.subList(0, 5) : bestSellers);
        model.addAttribute("activePage", "dashboard");

        return "admin/dashboard";
    }

    @GetMapping("/chat")
    public String chat(Model model) {
        model.addAttribute("activePage", "chat");
        return "admin/chat";
    }
}
