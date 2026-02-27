package nhom5.manhhaikieu.model;

import lombok.*;
import jakarta.persistence.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MessageType type;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String sender;
    private String recipient;

    private java.time.LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = java.time.LocalDateTime.now();
    }

    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE
    }
}
