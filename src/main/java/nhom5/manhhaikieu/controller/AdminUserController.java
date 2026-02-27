package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.service.UserService;
import nhom5.manhhaikieu.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", userService.getAllRoles());
        return "admin/users/list";
    }

    @PostMapping("/set-role")
    public String setUserRole(@RequestParam Long userId,
            @RequestParam Long roleId,
            Principal principal,
            jakarta.servlet.http.HttpServletRequest request) {

        // Get user being modified
        var targetUser = userRepository.findById(userId).orElse(null);
        if (targetUser == null) {
            return "redirect:/admin/users";
        }

        // Check if changing own role OR changing another user's role from ADMIN to USER
        boolean isChangingOwnRole = targetUser.getUsername().equals(principal.getName());
        boolean hadAdminRole = targetUser.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ADMIN"));
        boolean newRoleIsUser = roleId == 2L; // USER role ID = 2

        // Apply role change
        userService.setUserRole(userId, roleId);

        // If changing from ADMIN to USER for current logged-in user, logout
        if (isChangingOwnRole && hadAdminRole && newRoleIsUser) {
            request.getSession().invalidate();
            return "redirect:/login?roleChanged";
        }

        return "redirect:/admin/users";
    }
}
