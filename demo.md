run app: .\mvnw spring-boot:run
chạy trên localhost: http://localhost:8080/
link api : http://localhost:8080/api/v1/books/id/

POST MAN

Base URL
http://localhost:8080/api/v1/books

Danh sách Endpoints

1. Lấy danh sách sách (Get All Books) GET
http://localhost:8080/api/v1/books

2. Lấy chi tiết sách theo ID (Get Book By ID) GET

http://localhost:8080/api/v1/books/id/1

3. Tìm kiếm sách (Search Books) GET


http://localhost:8080/api/v1/books/search?keyword=Java

4. Thêm sách mới (Create Book) POST
http://localhost:8080/api/v1/books
{
    "title": "Phát triển phần mềm mã nguồn mở",
    "author": "Nguyễn Đình Ánh",
    "price": 29.99,
    "categoryId": 1
}
5. Cập nhật sách (Update Book) PUT

http://localhost:8080/api/v1/books/1

{
    "title": "Lập trình Java Nâng Cao (Tái bản)",
    "author": "Nguyễn Văn A",
    "price": 28.0,
    "categoryId": 1
}
6. Xóa sách (Delete Book) DELETE


http://localhost:8080/api/v1/books/1

