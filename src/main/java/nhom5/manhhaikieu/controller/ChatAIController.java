package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.service.gemini.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ChatAIController {

    private final GeminiService geminiService;

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> payload) {
        String userMessage = payload.get("message");
        String response = geminiService.getChatResponse(userMessage);
        return ResponseEntity.ok(Map.of("response", response));
    }
}
