package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final InvoiceRepository invoiceRepository;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", invoiceRepository.findAllByOrderByInvoiceDateDesc());
        return "admin/orders/list";
    }

    @GetMapping("/{id}")
    public String viewOrderDetail(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        var order = invoiceRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/admin/orders";
        }
        model.addAttribute("order", order);
        return "admin/orders/detail";
    }

    @GetMapping("/edit/{id}")
    public String editOrderForm(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        var order = invoiceRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/admin/orders";
        }
        model.addAttribute("order", order);
        return "admin/orders/edit";
    }

    @org.springframework.web.bind.annotation.PostMapping("/edit")
    public String updateOrder(
            @org.springframework.web.bind.annotation.ModelAttribute("order") nhom5.manhhaikieu.model.Invoice invoice) {
        var existingOrder = invoiceRepository.findById(invoice.getId()).orElse(null);
        if (existingOrder != null) {
            existingOrder.setRecipientName(invoice.getRecipientName());
            existingOrder.setShippingAddress(invoice.getShippingAddress());
            existingOrder.setPhoneNumber(invoice.getPhoneNumber());
            invoiceRepository.save(existingOrder);
        }
        return "redirect:/admin/orders";
    }
}
