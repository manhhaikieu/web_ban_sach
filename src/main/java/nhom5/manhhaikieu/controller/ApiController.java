package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.service.BookService;
import nhom5.manhhaikieu.service.CategoryService;
import nhom5.manhhaikieu.viewmodels.BookGetVm;
import nhom5.manhhaikieu.viewmodels.BookPostVm;
import nhom5.manhhaikieu.model.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ApiController {

    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<BookGetVm>> getAllBooks(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy) {

        return ResponseEntity.ok(bookService.getVisibleBooks(pageNo, pageSize, sortBy)
                .stream()
                .map(BookGetVm::from)
                .toList());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<BookGetVm> getBookById(@PathVariable Long id) {
        return bookService.getVisibleBookById(id)
                .map(BookGetVm::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/hide")
    public ResponseEntity<Void> hideBookById(@PathVariable Long id) {
        bookService.hideBook(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/show")
    public ResponseEntity<Void> showBookById(@PathVariable Long id) {
        bookService.showBook(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookById(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookGetVm>> searchBooks(@RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchVisibleBook(keyword)
                .stream()
                .map(BookGetVm::from)
                .toList());
    }

    @PostMapping
    public ResponseEntity<BookGetVm> createBook(@RequestBody BookPostVm bookPostVm) {
        Book book = Book.builder()
                .title(bookPostVm.title())
                .author(bookPostVm.author())
                .price(bookPostVm.price())
                .category(categoryService.getCategoryById(bookPostVm.categoryId()).orElse(null))
                .image(bookPostVm.image())
                .build();
        bookService.addBook(book);
        return ResponseEntity.ok(BookGetVm.from(book));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookGetVm> updateBook(@PathVariable Long id, @RequestBody BookPostVm bookPostVm) {
        Book book = bookService.getBookById(id).orElse(null);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        book.setTitle(bookPostVm.title());
        book.setAuthor(bookPostVm.author());
        book.setPrice(bookPostVm.price());
        book.setCategory(categoryService.getCategoryById(bookPostVm.categoryId()).orElse(null));
        book.setImage(bookPostVm.image());
        bookService.updateBook(book);
        return ResponseEntity.ok(BookGetVm.from(book));
    }
}
