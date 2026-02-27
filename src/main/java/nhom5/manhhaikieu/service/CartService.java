package nhom5.manhhaikieu.service;

import nhom5.manhhaikieu.daos.Cart;
import nhom5.manhhaikieu.daos.Item;
import nhom5.manhhaikieu.model.Invoice;
import nhom5.manhhaikieu.model.ItemInvoice;
import nhom5.manhhaikieu.repository.BookRepository;
import nhom5.manhhaikieu.repository.InvoiceRepository;
import nhom5.manhhaikieu.repository.ItemInvoiceRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class CartService {
    private static final String CART_SESSION_KEY = "cart";

    private final InvoiceRepository invoiceRepository;
    private final ItemInvoiceRepository itemInvoiceRepository;
    private final BookRepository bookRepository;
    private final nhom5.manhhaikieu.repository.UserRepository userRepository;

    public Cart getCart(@NotNull HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    session.setAttribute(CART_SESSION_KEY, cart);
                    return cart;
                });
    }

    public void updateCart(@NotNull HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(@NotNull HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    public double getSumPrice(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public void saveCart(@NotNull HttpSession session, String recipientName, String shippingAddress,
            String phoneNumber, String username) {
        var cart = getCart(session);
        if (cart.getCartItems().isEmpty())
            return;

        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date(new Date().getTime()));
        invoice.setPrice(getSumPrice(session));
        invoice.setRecipientName(recipientName);
        invoice.setShippingAddress(shippingAddress);
        invoice.setPhoneNumber(phoneNumber);
        if (username != null) {
            invoice.setUser(userRepository.findByUsername(username));
        }
        invoiceRepository.save(invoice);

        cart.getCartItems().forEach(item -> {
            var items = new ItemInvoice();
            items.setInvoice(invoice);
            items.setQuantity(item.getQuantity());
            var book = bookRepository.findById(item.getBookId())
                    .orElseThrow();
            items.setBook(book);
            items.setPrice(book.getPrice()); // Save price at time of purchase
            itemInvoiceRepository.save(items);
        });

        removeCart(session);
    }
}
