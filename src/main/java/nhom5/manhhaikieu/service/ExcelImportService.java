package nhom5.manhhaikieu.service;

import nhom5.manhhaikieu.model.Book;
import nhom5.manhhaikieu.model.Category;
import nhom5.manhhaikieu.repository.BookRepository;
import nhom5.manhhaikieu.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelImportService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public List<Book> importBooksFromExcel(MultipartFile file) throws IOException {
        List<Book> importedBooks = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row (row 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                // Column A: Tựa sách (Title)
                String title = getCellStringValue(row.getCell(0));
                if (title == null || title.isBlank())
                    continue;

                // Column B: Tác giả (Author)
                String author = getCellStringValue(row.getCell(1));

                // Column C: Giá tiền (Price)
                Double price = getCellNumericValue(row.getCell(2));

                // Column D: Danh mục (Category name)
                String categoryName = getCellStringValue(row.getCell(3));
                Category category = null;
                if (categoryName != null && !categoryName.isBlank()) {
                    category = categoryRepository.findByName(categoryName).orElse(null);
                }

                // Column E: Ảnh bìa (Image path) - optional
                String imagePath = getCellStringValue(row.getCell(4));
                String finalImagePath = processImagePath(imagePath);

                Book book = Book.builder()
                        .title(title)
                        .author(author != null ? author : "Unknown")
                        .price(price != null ? price : 0.0)
                        .category(category)
                        .image(finalImagePath)
                        .hidden(false)
                        .build();

                bookRepository.save(book);
                importedBooks.add(book);
            }
        }

        return importedBooks;
    }

    /**
     * Process image path - if it's a local file path, copy to /images/ folder
     */
    private String processImagePath(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }

        // Check if it's a local file path (starts with drive letter like C:\ or D:\)
        if (imagePath.matches("^[A-Za-z]:\\\\.*")) {
            try {
                java.nio.file.Path sourcePath = java.nio.file.Paths.get(imagePath);
                if (java.nio.file.Files.exists(sourcePath)) {
                    // Generate unique filename
                    String originalFileName = sourcePath.getFileName().toString();
                    String fileName = java.util.UUID.randomUUID().toString() + "_" + originalFileName;

                    // Copy to target/classes/static/images/ (runtime)
                    java.nio.file.Path targetPath = java.nio.file.Paths.get("target/classes/static/images/" + fileName);
                    java.nio.file.Files.createDirectories(targetPath.getParent());
                    java.nio.file.Files.copy(sourcePath, targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                    // Copy to src/main/resources/static/images/ (persistence)
                    java.nio.file.Path srcPath = java.nio.file.Paths
                            .get("src/main/resources/static/images/" + fileName);
                    java.nio.file.Files.createDirectories(srcPath.getParent());
                    java.nio.file.Files.copy(sourcePath, srcPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                    return "/images/" + fileName;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // If it's already a URL or /images/ path, return as-is
        return imagePath;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null)
            return null;

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    private Double getCellNumericValue(Cell cell) {
        if (cell == null)
            return null;

        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return null;
                }
            default:
                return null;
        }
    }
}
