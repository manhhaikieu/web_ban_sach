// Lấy dữ liệu từ API
document.addEventListener('DOMContentLoaded', function () {
    // Check if user is ADMIN
    const isAdmin = document.getElementById('user-role') !== null;

    fetch('http://localhost:8080/api/v1/books')
        .then(response => response.json())
        .then(data => {
            let tableBody = document.getElementById('book-table-body');
            tableBody.innerHTML = ''; // Clear existing content

            data.forEach(function (item) {
                let row = '<tr>' +
                    '<td>' + item.id + '</td>' +
                    '<td><a href="/books/detail/' + item.id + '" class="text-decoration-none">' + item.title + '</a></td>' +
                    '<td>' + item.author + '</td>' +
                    '<td>' + item.price + '</td>' +
                    '<td>' + item.category + '</td>' +
                    '<td>';

                // Add Edit and Delete buttons for ADMIN only
                if (isAdmin) {
                    row += '<a class="btn btn-primary" href="/books/edit/' + item.id + '">Edit</a> ';
                    row += '<a class="btn btn-danger delete-btn" data-id="' + item.id + '" href="#">Delete</a> ';
                }

                // Add "Add to Cart" button for all users
                row += '<button class="btn btn-success add-to-cart-btn" data-id="' + item.id +
                    '" data-title="' + item.title + '" data-price="' + item.price + '">' +
                    'Add to cart</button>';

                row += '</td></tr>';
                tableBody.innerHTML += row;
            });

            // Add event listeners for delete buttons
            document.querySelectorAll('.delete-btn').forEach(function (btn) {
                btn.addEventListener('click', function (e) {
                    e.preventDefault();
                    let bookId = this.getAttribute('data-id');
                    deleteBook(bookId);
                });
            });

            // Add event listeners for add to cart buttons
            document.querySelectorAll('.add-to-cart-btn').forEach(function (btn) {
                btn.addEventListener('click', function (e) {
                    let bookId = this.getAttribute('data-id');
                    let bookTitle = this.getAttribute('data-title');
                    let bookPrice = this.getAttribute('data-price');
                    addToCart(bookId, bookTitle, bookPrice);
                });
            });
        })
        .catch(error => console.error('Error:', error));
});

// Xóa bằng API
function deleteBook(id) {
    if (confirm('Are you sure you want to delete this book?')) {
        const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

        fetch('http://localhost:8080/api/v1/books/' + id, {
            method: 'DELETE',
            headers: {
                [csrfHeader]: csrfToken
            }
        })
            .then(response => {
                if (response.ok) {
                    alert('Book deleted successfully!');
                    location.reload();
                } else {
                    alert('Failed to delete book');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                alert('Error deleting book');
            });
    }
}

// Add to cart using form submission (existing endpoint)
function addToCart(id, title, price) {
    if (confirm('Are you sure you want to add this book to cart?')) {
        // Create a hidden form and submit
        const form = document.createElement('form');
        form.method = 'POST';
        form.action = '/books/add-to-cart';

        const idInput = document.createElement('input');
        idInput.type = 'hidden';
        idInput.name = 'id';
        idInput.value = id;

        const nameInput = document.createElement('input');
        nameInput.type = 'hidden';
        nameInput.name = 'name';
        nameInput.value = title;

        const priceInput = document.createElement('input');
        priceInput.type = 'hidden';
        priceInput.name = 'price';
        priceInput.value = price;

        // Add CSRF token for Spring Security
        const csrfToken = document.querySelector('meta[name="_csrf"]');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]');

        if (csrfToken && csrfHeader) {
            const csrfInput = document.createElement('input');
            csrfInput.type = 'hidden';
            csrfInput.name = csrfToken.getAttribute('content') ? '_csrf' : csrfHeader.getAttribute('content');
            csrfInput.value = csrfToken.getAttribute('content');
            form.appendChild(csrfInput);
        }

        form.appendChild(idInput);
        form.appendChild(nameInput);
        form.appendChild(priceInput);

        document.body.appendChild(form);
        form.submit();
    }
}
