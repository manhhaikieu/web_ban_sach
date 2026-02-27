document.addEventListener('DOMContentLoaded', function () {
    const chatWidgetBtn = document.getElementById('chatWidgetBtn');
    const chatWindow = document.getElementById('chatWindow');
    const closeChatBtn = document.getElementById('closeChatBtn');
    const sendBtn = document.getElementById('chatSendBtn');
    const chatInput = document.getElementById('chatInput');
    const messagesContainer = document.getElementById('chatMessages');
    const typingIndicator = document.getElementById('typingIndicator');

    // Toggle Chat Window
    if (chatWidgetBtn) {
        chatWidgetBtn.addEventListener('click', () => {
            if (chatWindow.style.display === 'none' || chatWindow.style.display === '') {
                chatWindow.style.display = 'flex';
                chatInput.focus();
                // Scroll to bottom
                messagesContainer.scrollTop = messagesContainer.scrollHeight;
            } else {
                chatWindow.style.display = 'none';
            }
        });
    }

    if (closeChatBtn) {
        closeChatBtn.addEventListener('click', () => {
            chatWindow.style.display = 'none';
        });
    }

    // --- Context Logic ---
    let currentDroppedBook = null;
    const chatPreview = document.getElementById('chatPreview');

    // Make removeAttachment global so the button onclick works
    window.removeAttachment = function () {
        currentDroppedBook = null;
        if (chatPreview) {
            chatPreview.style.display = 'none';
            chatPreview.innerHTML = '';
        }
    };

    // Send Message
    function sendMessage() {
        const message = chatInput.value.trim();
        if (message || currentDroppedBook) {

            let finalMessage = message;
            // Prepend context if book is attached
            if (currentDroppedBook) {
                finalMessage = `[Context: User is asking about book ID ${currentDroppedBook.id} - ${currentDroppedBook.title}] ${message}`;
            }

            // Add User Message
            const displayMessage = message || `(Đã gửi thông tin sách: ${currentDroppedBook.title})`;
            appendMessage(displayMessage, 'user', currentDroppedBook);

            chatInput.value = '';

            // Clear Attachment after sending
            window.removeAttachment();

            // Show Loading
            typingIndicator.style.display = 'block';
            messagesContainer.scrollTop = messagesContainer.scrollHeight;

            // Call API
            fetch('/api/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ message: finalMessage })
            })
                .then(response => response.json())
                .then(data => {
                    typingIndicator.style.display = 'none';
                    appendMessage(data.response, 'bot');
                })
                .catch(error => {
                    console.error('Error:', error);
                    typingIndicator.style.display = 'none';
                    appendMessage("Xin lỗi, mình đang gặp chút trục trặc kết nối. Bạn thử lại sau nhé! 😓", 'bot');
                });
        }
    }

    if (sendBtn) sendBtn.addEventListener('click', sendMessage);

    if (chatInput) {
        chatInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                sendMessage();
            }
        });
    }

    function appendMessage(text, sender, attachmentBook = null) {
        const messageDiv = document.createElement('div');
        messageDiv.classList.add('message', sender);

        // 1. Render Attachment (User side)
        if (attachmentBook) {
            const attachDiv = document.createElement('div');
            attachDiv.style.display = 'flex';
            attachDiv.style.alignItems = 'center';
            attachDiv.style.marginBottom = '8px';
            attachDiv.style.padding = '5px';
            attachDiv.style.background = 'rgba(255,255,255,0.2)';
            attachDiv.style.borderRadius = '8px';
            attachDiv.style.gap = '8px';

            attachDiv.innerHTML = `
                <img src="${attachmentBook.image || '/images/no-image.png'}" style="width: 30px; height: 40px; object-fit: cover; border-radius: 4px;">
                <div style="overflow: hidden;">
                    <div class="fw-bold text-truncate" style="font-size: 0.85rem;">${attachmentBook.title}</div>
                </div>
            `;
            messageDiv.appendChild(attachDiv);
        }

        // Check for BOOK_CARD tag (Bot side)
        let bookCardData = null;
        if (sender === 'bot' && text && text.includes(':::BOOK_CARD::')) {
            const parts = text.split(':::BOOK_CARD::');
            text = parts[0]; // The normal text part
            try {
                // Extract JSON part (remove trailing :::)
                const jsonStr = parts[1].split(':::')[0];
                bookCardData = JSON.parse(jsonStr);
            } catch (e) {
                console.error('Error parsing book card JSON', e);
            }
        }

        // Convert URLs to clickable links
        if (text) messageDiv.appendChild(document.createTextNode(text));

        // Insert before typing indicator
        if (messagesContainer && typingIndicator) {
            messagesContainer.insertBefore(messageDiv, typingIndicator);
        }


        // If there is book card data (Bot), render it below the text
        if (bookCardData && messagesContainer && typingIndicator) {
            const cardDiv = document.createElement('div');
            cardDiv.classList.add('book-card-recommendation');

            cardDiv.innerHTML = `
                <img src="${bookCardData.image}" alt="${bookCardData.title}" onerror="this.src='/images/no-image.png'">
                <div class="book-card-info">
                    <h4>${bookCardData.title}</h4>
                    <p class="price text-danger">${new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(bookCardData.price)}</p>
                    <a href="/books/detail/${bookCardData.id}" class="btn btn-sm btn-primary mt-1">Xem chi tiết</a>
                </div>
            `;
            messagesContainer.insertBefore(cardDiv, typingIndicator);

            // Scroll again when image loads to prevent layout shift/cut-off
            const img = cardDiv.querySelector('img');
            if (img) {
                img.onload = () => {
                    messagesContainer.scrollTop = messagesContainer.scrollHeight;
                };
            }
        }

        if (messagesContainer) {
            setTimeout(() => {
                messagesContainer.scrollTop = messagesContainer.scrollHeight;
            }, 50);
        }
    }

    // --- Drag and Drop Logic ---

    // 1. Handle Drag Start on Book Cards
    document.addEventListener('dragstart', (e) => {
        const card = e.target.closest('.book-card');
        if (card) {
            const bookData = {
                title: card.getAttribute('data-title'),
                id: card.getAttribute('data-id'),
                image: card.getAttribute('data-image')
            };
            e.dataTransfer.setData('application/json', JSON.stringify(bookData));
            e.dataTransfer.effectAllowed = 'copy';
        }
    });

    // 2. Handle Drag Over on Chat Widget & Window
    function allowDrop(e) {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'copy';
        if (chatWidgetBtn) chatWidgetBtn.classList.add('drag-over'); // Optional: Add visual cue
    }

    if (chatWidgetBtn) chatWidgetBtn.addEventListener('dragover', allowDrop);
    if (chatWindow) chatWindow.addEventListener('dragover', allowDrop);

    if (chatWidgetBtn) chatWidgetBtn.addEventListener('dragleave', () => chatWidgetBtn.classList.remove('drag-over'));


    // 3. Handle Drop
    function handleDrop(e) {
        e.preventDefault();
        if (chatWidgetBtn) chatWidgetBtn.classList.remove('drag-over');

        const data = e.dataTransfer.getData('application/json');
        if (data) {
            try {
                const book = JSON.parse(data);
                currentDroppedBook = book;

                // Open chat if closed
                if (chatWindow && (chatWindow.style.display === 'none' || chatWindow.style.display === '')) {
                    chatWindow.style.display = 'flex';
                }

                // Show Visual Preview
                if (chatPreview) {
                    chatPreview.style.display = 'flex';
                    chatPreview.innerHTML = `
                        <img src="${book.image || '/images/no-image.png'}" style="width: 40px; height: 50px; object-fit: cover; border-radius: 4px;">
                        <div style="flex: 1; overflow: hidden;">
                            <small class="text-secondary d-block" style="font-size: 0.75rem;">Đang hỏi về:</small>
                            <div class="fw-bold text-dark text-truncate" style="font-size: 0.9rem;">${book.title}</div>
                        </div>
                        <button type="button" class="btn-close btn-sm" aria-label="Close" onclick="window.removeAttachment()"></button>
                    `;
                }

                // Focus input but don't pre-fill text (User wants to ask their own question)
                if (chatInput) chatInput.focus();

            } catch (err) {
                console.error('Error parsing dropped book data', err);
            }
        }
    }

    if (chatWidgetBtn) chatWidgetBtn.addEventListener('drop', handleDrop);
    if (chatWindow) chatWindow.addEventListener('drop', handleDrop);
});
