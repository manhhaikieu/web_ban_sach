package nhom5.manhhaikieu.service;

import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Objects;
import jakarta.validation.constraints.NotNull;

@Service
@RequiredArgsConstructor
@org.springframework.transaction.annotation.Transactional
public class BookService {
    private final BookRepository bookRepository;

    public List<Book> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return bookRepository.findAllBooks(pageNo, pageSize, sortBy);
    }

    public org.springframework.data.domain.Page<Book> getVisibleBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return getVisibleBooks(null, pageNo, pageSize, sortBy);
    }

    public org.springframework.data.domain.Page<Book> getVisibleBooks(Long categoryId, Integer pageNo, Integer pageSize,
            String sortBy) {
        var pageable = org.springframework.data.domain.PageRequest.of(pageNo, pageSize,
                org.springframework.data.domain.Sort.by(sortBy));

        if (categoryId != null) {
            return bookRepository.findVisibleBooksByCategoryId(categoryId, pageable);
        }

        return bookRepository.findAllVisibleBooks(pageable);
    }

    public List<Book> searchBook(String keyword) {
        return bookRepository.searchBook(keyword);
    }

    public List<Book> searchVisibleBook(String keyword) {
        return bookRepository.searchVisibleBook(keyword);
    }

    public Optional<Book> getBookById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bookRepository.findById(id);
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public void updateBook(@NotNull Book book) {
        Book existingBook = bookRepository.findById(book.getId())
                .orElse(null);
        Objects.requireNonNull(existingBook).setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPrice(book.getPrice());
        existingBook.setCategory(book.getCategory());
        if (book.getImage() != null) {
            existingBook.setImage(book.getImage());
        }
        bookRepository.save(existingBook);
    }

    public void deleteBookById(Long id) {
        var book = bookRepository.findById(id).orElse(null);
        if (book != null) {
            bookRepository.delete(book);
        }
    }

    public long countBooks() {
        return bookRepository.count();
    }

    public void hideBook(Long id) {
        var book = bookRepository.findById(id).orElse(null);
        if (book != null) {
            book.setHidden(true);
            bookRepository.save(book);
        }
    }

    public void showBook(Long id) {
        var book = bookRepository.findById(id).orElse(null);
        if (book != null) {
            book.setHidden(false);
            bookRepository.save(book);
        }
    }

    public Optional<Book> getVisibleBookById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bookRepository.findById(id)
                .filter(book -> book.getHidden() == null || !book.getHidden());
    }
}
