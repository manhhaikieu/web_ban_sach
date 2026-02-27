document.addEventListener('DOMContentLoaded', function () {
    const supportWidgetBtn = document.getElementById('supportWidgetBtn');
    const supportWindow = document.getElementById('supportWindow');
    const closeSupportBtn = document.getElementById('closeSupportBtn');
    const supportSendBtn = document.getElementById('supportSendBtn');
    const supportInput = document.getElementById('supportInput');
    const supportMessages = document.getElementById('supportMessages');
    const supportTypingIndicator = document.getElementById('supportTypingIndicator');

    let stompClient = null;
    let username = null;

    if (supportWidgetBtn) {
        supportWidgetBtn.addEventListener('click', () => {
            if (supportWindow.style.display === 'none' || supportWindow.style.display === '') {
                supportWindow.style.display = 'flex';
                supportInput.focus();
                supportMessages.scrollTop = supportMessages.scrollHeight;
                if (!stompClient) {
                    connect();
                }
            } else {
                supportWindow.style.display = 'none';
            }
        });
    }

    if (closeSupportBtn) {
        closeSupportBtn.addEventListener('click', () => {
            supportWindow.style.display = 'none';
        });
    }

    function connect() {
        // Use actual username if logged in
        if (typeof currentUserEmail !== 'undefined' && currentUserEmail !== 'anonymousUser' && currentUserEmail !== '') {
            username = currentUserEmail;
        } else {
            username = "Guest_" + Math.floor(Math.random() * 10000);
        }

        const socket = new SockJS('/ws');
        stompClient = Stomp.over(socket);

        stompClient.connect({}, onConnected, onError);
    }

    function onConnected() {
        // Subscribe to private queue for replies from Admin
        stompClient.subscribe('/user/queue/reply', onMessageReceived);

        // Load History from Backend
        fetch('/api/chat/history?user=' + username)
            .then(response => response.json())
            .then(messages => {
                messages.forEach(msg => {
                    let isMe = (msg.sender === username);
                    appendMessage(msg.content, isMe ? 'user' : 'bot', msg.sender);
                });
            })
            .catch(err => console.error("Could not load history", err));

        // Notify admin about presence
        stompClient.send("/app/chat.sendToAdmin", {}, JSON.stringify({
            sender: username,
            type: 'JOIN',
            content: 'Joined'
        }));
    }

    function onError(error) {
        appendMessage('Không thể kết nối đến máy chủ Chat. Vui lòng tải lại trang.', 'bot');
        if (supportTypingIndicator) supportTypingIndicator.style.display = 'none';
        console.error("WebSocket Error:", error);
    }

    function sendMessage(event) {
        const messageContent = supportInput.value.trim();
        if (messageContent && stompClient) {
            const chatMessage = {
                sender: username,
                content: messageContent,
                type: 'CHAT'
            };
            // Send to Admin specifically
            stompClient.send("/app/chat.sendToAdmin", {}, JSON.stringify(chatMessage));

            // Display own message immediately
            appendMessage(messageContent, 'user', username);

            supportInput.value = '';
        }
        if (event) event.preventDefault();
    }

    function onMessageReceived(payload) {
        const message = JSON.parse(payload.body);

        if (message.type === 'JOIN') {
            // Optional handling
        } else if (message.type === 'LEAVE') {
            // Optional handling
        } else {
            const senderType = (message.sender === username) ? 'user' : 'bot';
            appendMessage(message.content, senderType, message.sender);
        }
    }

    function appendMessage(text, sender, senderName = null) {
        const messageDiv = document.createElement('div');
        messageDiv.classList.add('message', sender);

        if (sender === 'bot' && senderName && !senderName.startsWith("User_")) {
            const nameDiv = document.createElement('div');
            nameDiv.style.fontSize = '0.75rem';
            nameDiv.style.fontWeight = 'bold';
            nameDiv.style.marginBottom = '2px';
            nameDiv.style.color = '#555';
            nameDiv.innerText = senderName; // Usually 'ADMIN'
            messageDiv.appendChild(nameDiv);
        }

        messageDiv.appendChild(document.createTextNode(text));

        if (supportMessages) {
            if (supportTypingIndicator) {
                supportMessages.insertBefore(messageDiv, supportTypingIndicator);
            } else {
                supportMessages.appendChild(messageDiv);
            }
            supportMessages.scrollTop = supportMessages.scrollHeight;
        }
    }

    if (supportSendBtn) supportSendBtn.addEventListener('click', sendMessage);
    if (supportInput) {
        supportInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                sendMessage();
            }
        });
    }
});
