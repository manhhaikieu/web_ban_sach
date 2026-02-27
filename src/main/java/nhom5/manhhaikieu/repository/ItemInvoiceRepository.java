package nhom5.manhhaikieu.repository;

import nhom5.manhhaikieu.model.ItemInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemInvoiceRepository extends JpaRepository<ItemInvoice, Long> {

    @Query("SELECT ii.book, SUM(ii.quantity) as totalQty FROM ItemInvoice ii GROUP BY ii.book ORDER BY totalQty DESC")
    List<Object[]> findBestSellingBooks();
}
