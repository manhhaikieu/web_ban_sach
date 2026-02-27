package nhom5.manhhaikieu.repository;

import nhom5.manhhaikieu.model.Invoice;
import nhom5.manhhaikieu.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByUserOrderByInvoiceDateDesc(User user);

    List<Invoice> findAllByOrderByInvoiceDateDesc();

    long countByInvoiceDateAfter(java.util.Date date);

    @Query("SELECT i.user, COUNT(i) as orderCount FROM Invoice i GROUP BY i.user ORDER BY orderCount DESC")
    List<Object[]> findTopCustomers();
}
