package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public String showCart(HttpSession session, @NotNull Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItems(id);
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session, @PathVariable Long id, @PathVariable int quantity) {
        var cart = cartService.getCart(session);
        cart.updateItems(id, quantity);
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("checkoutRequest", new nhom5.manhhaikieu.dto.CheckoutRequest());
        return "book/checkout";
    }

    @PostMapping("/checkout")
    public String handleCheckout(HttpSession session,
            @jakarta.validation.Valid @org.springframework.web.bind.annotation.ModelAttribute("checkoutRequest") nhom5.manhhaikieu.dto.CheckoutRequest request,
            org.springframework.validation.BindingResult bindingResult,
            Model model,
            java.security.Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cartService.getCart(session));
            model.addAttribute("totalPrice", cartService.getSumPrice(session));
            return "book/checkout";
        }
        String username = (principal != null) ? principal.getName() : null;
        cartService.saveCart(session, request.getRecipientName(), request.getShippingAddress(),
                request.getPhoneNumber(), username);
        return "redirect:/cart/success";
    }

    @GetMapping("/success")
    public String orderSuccess() {
        return "book/order-success";
    }
}
