package nhom5.manhhaikieu.service;

import nhom5.manhhaikieu.model.ChatMessage;
import nhom5.manhhaikieu.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatMessage save(ChatMessage chatMessage) {
        return chatMessageRepository.save(chatMessage);
    }

    public List<ChatMessage> getHistory(String user1, String user2) {
        // Fetch all messages involving user1 (which includes messages with user2)
        // Ideally we want specifically conversation between user1 AND user2
        // But for this simple support system:
        // Any message where (Sender=User1 AND Recipient=User2) OR (Sender=User2 AND
        // Recipient=User1)

        // Since findAll is easy, let's filter in memory if the dataset is small,
        // OR better, writing a Query in Repository.
        // Let's stick to the repository method we defined: findBySenderOrRecipient...
        // Wait, that gets ALL messages for a user.

        // Let's implement filtering here for simplicity until we refine the query
        return chatMessageRepository.findAll().stream()
                .filter(m -> (m.getSender().equals(user1) && m.getRecipient().equals(user2)) ||
                        (m.getSender().equals(user2) && m.getRecipient().equals(user1)))
                .sorted((m1, m2) -> m1.getTimestamp().compareTo(m2.getTimestamp()))
                .collect(Collectors.toList());
    }

    public List<ChatMessage> getUserHistory(String username) {
        // For the user side, they just want to see their chat with ADMIN
        return getHistory(username, "ADMIN");
    }

    public List<String> getActiveUsers() {
        return chatMessageRepository.findDistinctSenders();
    }
}
