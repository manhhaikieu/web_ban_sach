package nhom5.manhhaikieu.service.gemini;

import nhom5.manhhaikieu.dto.gemini.GeminiRequest;
import nhom5.manhhaikieu.dto.gemini.GeminiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;
import java.util.List;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";
    private final RestTemplate restTemplate;
    private final nhom5.manhhaikieu.service.BookService bookService;

    public GeminiService(RestTemplate restTemplate, nhom5.manhhaikieu.service.BookService bookService) {
        this.restTemplate = restTemplate;
        this.bookService = bookService;
    }

    public String getChatResponse(String userMessage) {
        String url = API_URL + apiKey.trim();

        // Log the URL (masking part of the key for security) to verify it's correct
        System.out.println("Calling Gemini API: " + url.substring(0, url.length() - 5) + "*****");

        // 1. Get list of available books for context (RAG - Retrieval Augmented
        // Generation)
        List<nhom5.manhhaikieu.model.Book> books = bookService.searchVisibleBook("");
        StringBuilder bookContext = new StringBuilder();
        bookContext.append("\n\n📚 DANH SÁCH SÁCH HIỆN CÓ TẠI CỬA HÀNG:\n");
        if (books.isEmpty()) {
            bookContext.append("(Hiện chưa có sách nào trong kho)");
        } else {
            for (nhom5.manhhaikieu.model.Book b : books) {
                // Determine image URL
                String imgUrl = b.getImage() != null ? b.getImage() : "/images/no-image.png";
                // Add to context string
                bookContext.append(String.format("- [ID: %d] %s (Tác giả: %s, Giá: %.0f VNĐ, Hình: %s)\n",
                        b.getId(), b.getTitle(), b.getAuthor(), b.getPrice(), imgUrl));
            }
        }

        // 2. Prepare context/system prompt
        String systemPrompt = "Bạn là Bookstore Genius, một trợ lý ảo thông minh và thân thiện của cửa hàng sách Hutech Bookstore. "
                +
                "Nhiệm vụ của bạn là giúp khách hàng tìm sách, giải đáp thắc mắc về lập trình và gợi ý sách hay. " +
                "Hãy trả lời ngắn gọn, hài hước và sử dụng emoji. " +
                "QUAN TRỌNG: Chỉ gợi ý các cuốn sách có trong danh sách dưới đây. " +
                "NẾU BẠN GỢI Ý MỘT CUỐN SÁCH CỤ THỂ, HÃY KẾT THÚC CÂU TRẢ LỜI BẰNG ĐOẠN MÃ SAU (thay thế thông tin tương ứng): "
                +
                "\n:::BOOK_CARD::{\"id\": ID_SACH, \"title\": \"TÊN_SACH\", \"price\": GIA_SACH, \"image\": \"LINK_HINH\"}:::\n"
                +
                "Ví dụ: ...bạn xem thử nhé! :::BOOK_CARD::{\"id\": 1, \"title\": \"Java Book\", \"price\": 50000, \"image\": \"/img/java.jpg\"}:::"
                +
                bookContext.toString() +
                "\n\nCâu hỏi của khách: " + userMessage;

        GeminiRequest request = new GeminiRequest();
        GeminiRequest.Part part = new GeminiRequest.Part(systemPrompt);
        GeminiRequest.Content content = new GeminiRequest.Content(Collections.singletonList(part));
        request.setContents(Collections.singletonList(content));

        try {
            GeminiResponse response = restTemplate.postForObject(url, request, GeminiResponse.class);
            if (response != null && response.getCandidates() != null && !response.getCandidates().isEmpty()) {
                return response.getCandidates().get(0).getContent().getParts().get(0).getText();
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("GEMINI CLIENT ERROR: " + errorBody);
            return "Lỗi từ Google: " + errorBody;
        } catch (Exception e) {
            System.err.println("GEMINI API ERROR: " + e.getMessage());
            e.printStackTrace();
            return "Xin lỗi, hiện tại mình đang bị quá tải (hoặc hết tiền API rồi 😅). Bạn thử lại sau nhé!";
        }
        return "Xin lỗi, mình không hiểu ý bạn.";
    }
}
