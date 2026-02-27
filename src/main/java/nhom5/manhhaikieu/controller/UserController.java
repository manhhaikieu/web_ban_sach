package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.model.User;
import nhom5.manhhaikieu.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final nhom5.manhhaikieu.repository.InvoiceRepository invoiceRepository;

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @GetMapping("/register")
    public String register(@NotNull Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
            @NotNull BindingResult bindingResult,
            Model model) {
        if (userService.isUsernameTaken(user.getUsername())) {
            bindingResult.rejectValue("username", "error.user", "Username already exists");
        }
        if (userService.isEmailTaken(user.getEmail())) {
            bindingResult.rejectValue("email", "error.user", "Email already exists");
        }
        if (userService.isPhoneTaken(user.getPhone())) {
            bindingResult.rejectValue("phone", "error.user", "Phone number already exists");
        }

        // Check if password contains parts of full name
        if (user.getFullName() != null && user.getPassword() != null) {
            String[] nameParts = user.getFullName().split("\\s+");
            for (String part : nameParts) {
                if (user.getPassword().toLowerCase().contains(part.toLowerCase())) {
                    bindingResult.rejectValue("password", "error.user",
                            "Password cannot contain parts of your name: " + part);
                    break;
                }
            }
        }

        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            return "user/register";
        }
        userService.save(user);
        userService.setDefaultRole(user.getUsername());
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(Model model, java.security.Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        User user = userService.getUserByUsername(principal.getName());
        model.addAttribute("user", user);
        return "user/profile";
    }

    @GetMapping("/history")
    public String history(Model model, java.security.Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        User user = userService.getUserByUsername(principal.getName());
        var invoices = invoiceRepository.findByUserOrderByInvoiceDateDesc(user);
        model.addAttribute("invoices", invoices);
        return "user/history";
    }
}
