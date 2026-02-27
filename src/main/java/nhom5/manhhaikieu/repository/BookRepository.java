package nhom5.manhhaikieu.repository;

import nhom5.manhhaikieu.model.Book;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends PagingAndSortingRepository<Book, Long>, JpaRepository<Book, Long> {
    default List<Book> findAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return findAll(PageRequest.of(pageNo, pageSize, Sort.by(sortBy))).getContent();
    }

    @Query("SELECT b FROM Book b WHERE b.title LIKE %?1% OR b.author LIKE %?1% OR b.category.name LIKE %?1%")
    List<Book> searchBook(String keyword);

    @Query("SELECT b FROM Book b WHERE b.hidden = false OR b.hidden IS NULL")
    org.springframework.data.domain.Page<Book> findAllVisibleBooks(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT b FROM Book b WHERE (b.hidden = false OR b.hidden IS NULL) AND b.category.id = ?1")
    org.springframework.data.domain.Page<Book> findVisibleBooksByCategoryId(Long categoryId,
            org.springframework.data.domain.Pageable pageable);

    @Query("SELECT b FROM Book b WHERE (b.hidden = false OR b.hidden IS NULL) AND (b.title LIKE %?1% OR b.author LIKE %?1% OR b.category.name LIKE %?1%)")
    List<Book> searchVisibleBook(String keyword);
}
