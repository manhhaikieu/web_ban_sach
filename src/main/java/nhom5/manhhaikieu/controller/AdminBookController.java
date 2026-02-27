package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.service.BookService;
import nhom5.manhhaikieu.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin/books")
@RequiredArgsConstructor
public class AdminBookController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final nhom5.manhhaikieu.service.ExcelImportService excelImportService;

    @GetMapping
    public String listBooks(Model model,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.getAllBooks(pageNo, pageSize, sortBy));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", bookService.countBooks() / pageSize);
        return "admin/books/list";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/books/add";
    }

    @PostMapping("/add")
    public String addBook(
            @Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/books/add";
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
        return "redirect:/admin/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(@NotNull Model model, @PathVariable long id) {
        var book = bookService.getBookById(id);
        model.addAttribute("book", book.orElseThrow(() -> new IllegalArgumentException("Book not found")));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/books/edit";
    }

    @PostMapping("/edit")
    public String editBook(@Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/books/edit";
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
        return "redirect:/admin/books";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable long id) {
        bookService.getBookById(id)
                .ifPresentOrElse(
                        book -> bookService.deleteBookById(id),
                        () -> {
                            throw new IllegalArgumentException("Book not found");
                        });
        return "redirect:/admin/books";
    }

    @GetMapping("/hide/{id}")
    public String hideBook(@PathVariable long id) {
        bookService.hideBook(id);
        return "redirect:/admin/books";
    }

    @GetMapping("/show/{id}")
    public String showBook(@PathVariable long id) {
        bookService.showBook(id);
        return "redirect:/admin/books";
    }

    @GetMapping("/import")
    public String importForm() {
        return "admin/books/import";
    }

    @PostMapping("/import")
    public String importBooks(@RequestParam("excelFile") MultipartFile excelFile,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (excelFile.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn file Excel");
            return "redirect:/admin/books/import";
        }

        try {
            var importedBooks = excelImportService.importBooksFromExcel(excelFile);
            redirectAttributes.addFlashAttribute("success", "Đã thêm " + importedBooks.size() + " sách từ file Excel!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi đọc file: " + e.getMessage());
            return "redirect:/admin/books/import";
        }

        return "redirect:/admin/books";
    }
}
