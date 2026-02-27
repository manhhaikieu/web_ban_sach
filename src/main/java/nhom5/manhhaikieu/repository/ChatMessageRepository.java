package nhom5.manhhaikieu.repository;

import nhom5.manhhaikieu.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // Find messages between two users (or involving a user and admin)
    // Actually, simple logic: find by sender OR recipient
    // For specific conversation: (sender=A and recipient=B) OR (sender=B and
    // recipient=A)

    // Using a custom query or strict naming convention might be complex for "OR"
    // Let's use @Query for clarity or
    // findBySenderAndRecipientOrSenderAndRecipientOrderByTimestampAsc

    List<ChatMessage> findBySenderOrRecipientOrderByTimestampAsc(String sender, String recipient);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT m.sender FROM ChatMessage m WHERE m.sender != 'ADMIN'")
    List<String> findDistinctSenders();
}
