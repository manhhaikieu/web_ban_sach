package nhom5.manhhaikieu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@lombok.RequiredArgsConstructor
public class HomeController {
    private final nhom5.manhhaikieu.service.BookService bookService;
    private final nhom5.manhhaikieu.service.CategoryService categoryService;

    @GetMapping
    public String home(org.springframework.ui.Model model,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") Integer pageNo,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "8") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "id") String sortBy,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Long categoryId) {
        var bookPage = bookService.getVisibleBooks(categoryId, pageNo, pageSize, sortBy);
        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("currentCategoryId", categoryId);
        return "home/index";
    }
}
