package nhom5.manhhaikieu;

import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.model.Category;
import nhom5.manhhaikieu.repository.BookRepository;
import nhom5.manhhaikieu.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DatabaseLoader {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    @Bean
    public CommandLineRunner initializeDatabase() {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category cntt = new Category();
                cntt.setName("Công nghệ thông tin");

                Category kinhTe = new Category();
                kinhTe.setName("Kinh tế");

                Category vanHoc = new Category();
                vanHoc.setName("Văn học");

                categoryRepository.saveAll(List.of(cntt, kinhTe, vanHoc));

                Book book1 = new Book();
                book1.setTitle("Lập trình Web Spring Framework");
                book1.setAuthor("Ánh Nguyễn");
                book1.setPrice(29.99);
                book1.setCategory(cntt);

                Book book2 = new Book();
                book2.setTitle("Lập trình ứng dụng Java");
                book2.setAuthor("Huy Cường");
                book2.setPrice(45.63);
                book2.setCategory(cntt);

                Book book3 = new Book();
                book3.setTitle("Lập trình Web Spring Boot");
                book3.setAuthor("Xuân Nhân");
                book3.setPrice(12.0);
                book3.setCategory(cntt);

                bookRepository.saveAll(List.of(book1, book2, book3));
            }
        };
    }
}
