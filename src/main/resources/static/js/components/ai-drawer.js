/**
 * AI Drawer Component Controller
 * Provides an intelligent, responsive slide-over AI chat assistant bound to AiSession.
 */
class AiDrawer {
  static drawerOverlay = null;

  static init() {
    AiDrawer.drawerOverlay = document.getElementById('aiDrawerOverlay');
    if (!AiDrawer.drawerOverlay) return;

    AiDrawer.bindEvents();
    AiDrawer.renderHistory();

    window.addEventListener('aiSessionUpdated', () => {
      AiDrawer.renderHistory();
    });
  }

  static toggle() {
    if (!AiDrawer.drawerOverlay) AiDrawer.init();
    if (AiDrawer.drawerOverlay) {
      AiDrawer.drawerOverlay.classList.toggle('active');
    }
  }

  static open() {
    if (!AiDrawer.drawerOverlay) AiDrawer.init();
    if (AiDrawer.drawerOverlay) {
      AiDrawer.drawerOverlay.classList.add('active');
    }
  }

  static close() {
    if (AiDrawer.drawerOverlay) {
      AiDrawer.drawerOverlay.classList.remove('active');
    }
  }

  static renderHistory() {
    const chatContainer = document.getElementById('aiChatMessages');
    if (!chatContainer) return;

    const session = AiSession.getSession();
    const history = session.history || [];

    if (history.length === 0) {
      chatContainer.innerHTML = `
        <div class="text-center py-4 text-muted">
          <i class="bi bi-robot fs-1 text-primary mb-2 d-block"></i>
          <p class="fw-semibold mb-1">Xin chào! Tôi là Trợ lý AI Du lịch AITravelPlanner.</p>
          <p class="small">Hãy hỏi tôi về điểm đến, thời tiết, tư vấn lịch trình hoặc kinh nghiệm du lịch!</p>
        </div>
      `;
      return;
    }

    chatContainer.innerHTML = history.map(msg => {
      if (msg.sender === 'assistant') {
        try {
          const cleanText = msg.text.trim();
          if (cleanText.startsWith('{') && cleanText.endsWith('}')) {
            const data = JSON.parse(cleanText);
            
            let html = '';
            if (data.greeting) {
              html += `<p class="mb-2 fw-semibold text-primary"><i class="bi bi-robot me-1"></i>${data.greeting}</p>`;
            }
            if (data.message || data.reply) {
              html += `<p class="mb-2">${data.message || data.reply}</p>`;
            } else if (data.text) {
              html += `<p class="mb-2">${data.text}</p>`;
            } else if (!data.greeting) {
              html += `<pre class="mb-0 bg-transparent text-wrap" style="font-family: inherit;">${Object.values(data).join('\n')}</pre>`;
            }

            if (data.suggestions && Array.isArray(data.suggestions) && data.suggestions.length > 0) {
              html += `<div class="mt-2 pt-2 border-top d-flex flex-wrap gap-1">`;
              data.suggestions.forEach(sug => {
                html += `<button type="button" class="btn btn-sm btn-outline-primary rounded-pill py-1 px-2 text-start small chat-suggestion-btn" onclick="AiDrawer.sendSuggestion('${sug.replace(/'/g, "\\'")}')">${sug}</button>`;
              });
              html += `</div>`;
            }
            
            return `
              <div class="chat-bubble ${msg.sender}">
                ${html}
              </div>
            `;
          }
        } catch (e) {
          // If JSON parsing fails, it falls back to standard text rendering
        }
      }

      return `
        <div class="chat-bubble ${msg.sender}">
          ${msg.text}
        </div>
      `;
    }).join('');

    chatContainer.scrollTop = chatContainer.scrollHeight;
  }

  static sendSuggestion(text) {
    const inputEl = document.getElementById('aiDrawerInput');
    if (inputEl) {
      inputEl.value = text;
      const sendBtn = document.getElementById('btnSendAiMessage');
      if (sendBtn) {
        sendBtn.click();
      }
    }
  }

  static bindEvents() {
    const closeBtn = document.getElementById('btnCloseAiDrawer');
    if (closeBtn) {
      closeBtn.addEventListener('click', () => AiDrawer.close());
    }

    const sendBtn = document.getElementById('btnSendAiMessage');
    const inputEl = document.getElementById('aiDrawerInput');

    const handleSend = async () => {
      const text = inputEl?.value?.trim();
      if (!text) return;

      // Add user message to session
      AiSession.addMessage('user', text);
      if (inputEl) inputEl.value = '';

      // Set temporary typing indicator
      const chatContainer = document.getElementById('aiChatMessages');
      let typingBubble = null;
      if (chatContainer) {
        typingBubble = document.createElement('div');
        typingBubble.className = 'chat-bubble assistant typing-indicator-bubble';
        typingBubble.innerHTML = '<span class="spinner-grow spinner-grow-sm me-1" role="status"></span> Trợ lý đang suy nghĩ...';
        chatContainer.appendChild(typingBubble);
        chatContainer.scrollTop = chatContainer.scrollHeight;
      }

      try {
        // Post message to backend live Gemini AI API
        const response = await FetchClient.post('/api/v1/ai/chat', { message: text }, { suppressToast: true });
        
        // Remove typing indicator
        document.querySelector('.typing-indicator-bubble')?.remove();

        const reply = response?.data?.reply || response?.reply;
        if (reply) {
          AiSession.addMessage('assistant', reply);
        } else {
          throw new Error('Empty response');
        }
      } catch (err) {
        console.warn('Backend live AI chat failed, falling back to local simulation:', err);
        
        // Remove typing indicator
        document.querySelector('.typing-indicator-bubble')?.remove();

        // Fallback response generator
        const reply = AiDrawer.generateAiResponse(text);
        AiSession.addMessage('assistant', reply);
      }
    };

    sendBtn?.addEventListener('click', handleSend);
    inputEl?.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        e.preventDefault();
        handleSend();
      }
    });
  }

  /**
   * Generates intelligent, context-aware answers to user travel questions as local fallback.
   */
  static generateAiResponse(input) {
    const lower = input.toLowerCase();

    // 1. Date / Time query
    if (lower.includes('ngày bao nhiêu') || lower.includes('hôm nay') || lower.includes('mấy giờ') || lower.includes('ngày mấy')) {
      const now = new Date();
      const options = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
      const dateStr = now.toLocaleDateString('vi-VN', options);
      const timeStr = now.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
      return `📅 Hôm nay là **${dateStr}** (${timeStr}). Bạn đã có kế hoạch du lịch cho tuần này chưa?`;
    }

    // 2. Greetings
    if (lower.includes('chào') || lower.includes('hello') || lower.includes('hi') || lower.includes('xin chào')) {
      return `👋 Chào bạn! Tôi là Trợ lý AI du lịch thông minh. Hôm nay tôi có thể giúp gì cho bạn? Bạn đang muốn đi du lịch ở đâu?`;
    }

    // 3. Specific destination recommendations
    if (lower.includes('đà nẵng')) {
      AiSession.updateSession({ destination: 'Đà Nẵng' });
      return `🌴 **Đà Nẵng** là điểm đến tuyệt vời! 
• **Điểm nổi tiếng**: Bán đảo Sơn Trà, Cầu Rồng, Bà Nà Hills, Bãi biển Mỹ Khê.
• **Gợi ý**: Lịch trình 3 ngày 2 đêm là lý tưởng nhất.
👉 <a href="/booking?prompt=Đà Nẵng" class="btn btn-sm btn-primary rounded-pill mt-2">Lên lịch trình Đà Nẵng ngay</a>`;
    }

    if (lower.includes('phú quốc')) {
      AiSession.updateSession({ destination: 'Phú Quốc' });
      return `🏖️ **Phú Quốc - Đảo Ngọc**:
• **Điểm nổi tiếng**: Bãi Sao, Grand World, Cáp treo Hòn Thơm, Thị trấn Hoàng Hôn.
• **Đặc sản**: Bún quậy, gỏi cá trích, hải sản tươi sống.
👉 <a href="/booking?prompt=Phú Quốc" class="btn btn-sm btn-primary rounded-pill mt-2">Lên lịch trình Phú Quốc ngay</a>`;
    }

    if (lower.includes('hà nội') || lower.includes('ha noi')) {
      AiSession.updateSession({ destination: 'Hà Nội' });
      return `🏛️ **Hà Nội - Nghìn Năm Văn Hiến**:
• **Điểm nổi tiếng**: Hồ Hoàn Kiếm, Văn Miếu, Phố cổ 36 phố phường, Chùa Một Cột.
• **Ẩm thực**: Phở Thìn, bún chả Cửa Đông, cà phê trứng Giảng.
👉 <a href="/booking?prompt=Hà Nội" class="btn btn-sm btn-primary rounded-pill mt-2">Lên lịch trình Hà Nội ngay</a>`;
    }

    if (lower.includes('hạ long') || lower.includes('ha long')) {
      AiSession.updateSession({ destination: 'Hạ Long' });
      return `🛳️ **Vịnh Hạ Long - Di Sản Thế Giới**:
• **Trải nghiệm**: Du thuyền ngắm vịnh, chèo thuyền Kayak hang Luồn, thăm hang Sửng Sốt.
👉 <a href="/booking?prompt=Hạ Long" class="btn btn-sm btn-primary rounded-pill mt-2">Lên lịch trình Hạ Long ngay</a>`;
    }

    if (lower.includes('sapa') || lower.includes('sa pa')) {
      AiSession.updateSession({ destination: 'Sapa' });
      return `🏔️ **Sapa - Thành Phố Trong Sương**:
• **Điểm nổi tiếng**: Đỉnh Fansipan, Bản Cát Cát, Thung lũng Mường Hoa, Cổng Trời.
👉 <a href="/booking?prompt=Sapa" class="btn btn-sm btn-primary rounded-pill mt-2">Lên lịch trình Sapa ngay</a>`;
    }

    // 4. Budget / Price query
    if (lower.includes('giá') || lower.includes('ngân sách') || lower.includes('tiền') || lower.includes('budget')) {
      return `💰 Bạn có thể linh hoạt chọn ngân sách từ dưới 3 triệu đến các tour cao cấp 20+ triệu. AI của chúng tôi sẽ tối ưu hóa chi phí vé máy bay, khách sạn và ăn uống phù hợp nhất!`;
    }

    // 5. Default intelligent fallback for any other topic
    return `💡 Tôi đã hiểu câu hỏi của bạn: "${input}". 
Tôi sẵn sàng tư vấn địa điểm, ẩm thực và lên lịch trình chi tiết theo số ngày bạn mong muốn. 
Bạn có muốn tôi tạo tự động chuyến đi này không? 👉 <a href="/booking?prompt=${encodeURIComponent(input)}" class="btn btn-sm btn-primary rounded-pill mt-2 ms-1">Tạo lịch trình ngay</a>`;
  }
}

document.addEventListener('DOMContentLoaded', () => {
  AiDrawer.init();
});

window.AiDrawer = AiDrawer;
