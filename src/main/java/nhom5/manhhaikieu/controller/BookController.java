package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.service.BookService;
import nhom5.manhhaikieu.service.CategoryService;
import nhom5.manhhaikieu.service.CartService;
import nhom5.manhhaikieu.daos.Item;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.context.support.DefaultMessageSourceResolvable;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final CartService cartService;

    @GetMapping
    public String showAllBooks(
            @NotNull Model model,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.getAllBooks(pageNo, pageSize, sortBy));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", bookService.getAllBooks(pageNo, pageSize, sortBy).size() / pageSize);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/list";
    }

    @GetMapping("/search")
    public String searchBook(
            @NotNull Model model,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.searchBook(keyword));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages",
                bookService
                        .getAllBooks(pageNo, pageSize, sortBy)
                        .size() / pageSize);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/list";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(
            @Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            @RequestParam("imageFile") org.springframework.web.multipart.MultipartFile imageFile,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }
        if (!imageFile.isEmpty()) {
            try {
                String fileName = java.util.UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();

                // Save to target (runtime)
                java.nio.file.Path targetPath = java.nio.file.Paths.get("target/classes/static/images/" + fileName);
                java.nio.file.Files.createDirectories(targetPath.getParent());
                java.nio.file.Files.copy(imageFile.getInputStream(), targetPath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Save to src (persistence)
                java.nio.file.Path srcPath = java.nio.file.Paths.get("src/main/resources/static/images/" + fileName);
                java.nio.file.Files.createDirectories(srcPath.getParent());
                java.nio.file.Files.copy(imageFile.getInputStream(), srcPath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                book.setImage("/images/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        bookService.addBook(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(@NotNull Model model, @PathVariable long id) {
        var book = bookService.getBookById(id);
        model.addAttribute("book", book.orElseThrow(() -> new IllegalArgumentException("Book not found")));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    @PostMapping("/edit")
    public String editBook(@Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            @RequestParam("imageFile") org.springframework.web.multipart.MultipartFile imageFile,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }
        if (!imageFile.isEmpty()) {
            try {
                String fileName = java.util.UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();

                // Save to target (runtime)
                java.nio.file.Path targetPath = java.nio.file.Paths.get("target/classes/static/images/" + fileName);
                java.nio.file.Files.createDirectories(targetPath.getParent());
                java.nio.file.Files.copy(imageFile.getInputStream(), targetPath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Save to src (persistence)
                java.nio.file.Path srcPath = java.nio.file.Paths.get("src/main/resources/static/images/" + fileName);
                java.nio.file.Files.createDirectories(srcPath.getParent());
                java.nio.file.Files.copy(imageFile.getInputStream(), srcPath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                book.setImage("/images/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        bookService.updateBook(book);
        return "redirect:/books";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(HttpSession session,
            @RequestParam long id,
            @RequestParam String name,
            @RequestParam double price,
            @RequestParam(defaultValue = "1") int quantity,
            jakarta.servlet.http.HttpServletRequest request,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        var cart = cartService.getCart(session);
        cart.addItems(new Item(id, name, price, quantity));
        cartService.updateCart(session, cart);

        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm '" + name + "' vào giỏ hàng thành công!");

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            return "redirect:" + referer;
        }
        return "redirect:/books";
    }

    @GetMapping("/detail/{id}")
    public String getBookDetail(@PathVariable Long id, Model model) {
        var book = bookService.getBookById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        model.addAttribute("book", book);

        // Fetch related books (same category, exclude current book)
        if (book.getCategory() != null) {
            var allBooksInCategory = bookService.getVisibleBooks(book.getCategory().getId(), 0, 10, "id").getContent();
            var relatedBooks = allBooksInCategory.stream()
                    .filter(b -> !b.getId().equals(book.getId()))
                    .collect(java.util.stream.Collectors.toList());

            // Randomize the list
            java.util.Collections.shuffle(relatedBooks);

            // Take first 4
            model.addAttribute("relatedBooks", relatedBooks.stream().limit(4).toList());
        } else {
            model.addAttribute("relatedBooks", java.util.Collections.emptyList());
        }

        return "book/detail";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable long id) {
        bookService.getBookById(id)
                .ifPresentOrElse(
                        book -> bookService.deleteBookById(id),
                        () -> {
                            throw new IllegalArgumentException("Book not found");
                        });
        return "redirect:/books";
    }
}
