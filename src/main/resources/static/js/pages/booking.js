/**
 * Booking Page Logic Controller
 * Manages the multi-step AI travel planning wizard & communicates with POST /api/v1/trips.
 * Integrates an interactive itinerary budget manager with dynamic progress indicators.
 */
document.addEventListener('DOMContentLoaded', () => {
  BookingPage.init();
});

class BookingPage {
  static wizardData = {
    destinationId: null,
    destination: '',
    startDate: '',
    days: 3,
    budget: null,
    preferences: [],
    variantIndex: 0,
    tripId: null
  };

  static currentItinerary = null;
  static budgetExpenses = []; // Holds items for interactive budget manager

  static async init() {
    BookingPage.prefillFromSession();
    BookingPage.bindEvents();
    
    const urlParams = new URLSearchParams(window.location.search);
    const destId = urlParams.get('destinationId');
    const tripId = urlParams.get('id');

    if (tripId) {
      // Load saved trip
      await BookingPage.loadSavedTrip(tripId);
    } else if (destId) {
      try {
        BookingPage.wizardData.destinationId = Number(destId);
        const dest = await FetchClient.get(`/api/v1/destinations/${destId}`, { suppressToast: true });
        if (dest) {
          const title = dest.title || dest.name;
          BookingPage.wizardData.destination = title;
          
          // Prefill date to tomorrow
          const tomorrow = new Date();
          tomorrow.setDate(tomorrow.getDate() + 1);
          BookingPage.wizardData.startDate = tomorrow.toISOString().split('T')[0];
          BookingPage.wizardData.days = 3;
          
          // Align budget conversion
          const rawPrice = dest.averagePrice || dest.price;
          const parsedBudget = rawPrice && Number(rawPrice) > 0
            ? (Number(rawPrice) < 10000 ? Number(rawPrice) * 25000 : Number(rawPrice))
            : 5000000;
          
          BookingPage.wizardData.budget = parsedBudget;
          
          // Populate fields
          const destInput = document.getElementById('bookingDestinationInput');
          if (destInput) destInput.value = title;
          const budgetInput = document.getElementById('bookingBudgetInput');
          if (budgetInput) budgetInput.value = parsedBudget;

          // Directly generate itinerary to skip extra step clicks
          BookingPage.generateAiItinerary();
        }
      } catch (e) {
        console.warn('Failed to pre-load destination on booking init:', e);
      }
    }
  }

  static async loadSavedTrip(tripId) {
    try {
      const data = await FetchClient.get(`/api/v1/trips/${tripId}`);
      if (!data) throw new Error('Không tìm thấy chuyến đi');

      BookingPage.wizardData.tripId = data.id;
      BookingPage.wizardData.destination = data.title ? data.title.replace('Chuyến đi ', '') : 'Việt Nam';
      BookingPage.wizardData.days = data.totalDays || 3;
      BookingPage.wizardData.budget = data.budget?.totalBudget || data.totalBudget || 5000000;

      // Show step 3
      BookingPage.showStep(3);

      const titleEl = document.getElementById('previewTripTitle');
      if (titleEl) {
        titleEl.textContent = data.title || `Lịch trình du lịch ${BookingPage.wizardData.destination}`;
      }

      // Hide save/regenerate buttons since this is a saved view
      const saveBtn = document.getElementById('btnConfirmBookingFinal');
      if (saveBtn) {
        saveBtn.textContent = 'Trở lại Dashboard';
        saveBtn.classList.replace('btn-primary', 'btn-secondary');
        saveBtn.replaceWith(saveBtn.cloneNode(true));
        const newSaveBtn = document.getElementById('btnConfirmBookingFinal');
        if (newSaveBtn) {
          newSaveBtn.onclick = (e) => {
            e.preventDefault();
            window.location.href = '/dashboard';
          };
        }
      }
      const regenBtn = document.getElementById('btnRegenerateAi');
      if (regenBtn) regenBtn.classList.add('d-none');
      const backToStep2Btn = document.getElementById('btnBackToStep2');
      if (backToStep2Btn) backToStep2Btn.classList.add('d-none');

      // Render days & activities
      const container = document.getElementById('itineraryDaysContainer');
      if (!container) return;

      let daysHtml = '';
      const days = data.tripDays || [];
      
      // Sort days by dayIndex
      days.sort((a, b) => (a.dayIndex || 0) - (b.dayIndex || 0));

      if (days.length === 0 || days.every(d => !d.activities || d.activities.length === 0)) {
        BookingPage.renderCuratedItinerary(BookingPage.wizardData.destination, BookingPage.wizardData.days, 0, container);
      } else {
        days.forEach(day => {
          const acts = day.activities || [];
          acts.sort((a, b) => (a.sequenceOrder || 0) - (b.sequenceOrder || 0));

          const renderedActs = acts.map(act => {
            const timeStr = act.startTime ? `${act.startTime.substring(0, 5)}${act.endTime ? ' - ' + act.endTime.substring(0, 5) : ''}` : '09:00';
            const name = act.destination?.title || act.customTitle || 'Khám phá địa điểm';
            const loc = act.destination?.cityName || act.notes || BookingPage.wizardData.destination;
            return {
              timeOfDay: timeStr,
              activityName: name,
              location: loc
            };
          });

          daysHtml += TimelineCardBuilder.render({
            dayNumber: day.dayIndex || 1,
            title: day.title || `Ngày ${day.dayIndex || 1}`,
            activities: renderedActs
          });
        });
        container.innerHTML = daysHtml;
      }

      // Cache loaded itinerary to sync budget tracker
      BookingPage.currentItinerary = {
        days: days.map(day => ({
          dayIndex: day.dayIndex,
          title: day.title,
          activities: (day.activities || []).map(act => ({
            title: act.destination?.title || act.customTitle || 'Khám phá địa điểm',
            startTime: act.startTime || '09:00',
            endTime: act.endTime || '10:30',
            notes: act.notes || ''
          }))
        }))
      };

      BookingPage.initBudgetTracker();
    } catch (e) {
      console.warn('Failed to load saved trip:', e);
      ToastManager.show('Không thể tải lịch trình chuyến đi.', 'error');
    }
  }

  static prefillFromSession() {
    const urlParams = new URLSearchParams(window.location.search);
    const hasParams = urlParams.has('prompt') || urlParams.has('destinationId') || urlParams.has('destination') || urlParams.has('id');

    if (!hasParams) {
      if (window.AiSession) {
        AiSession.clearSession();
      }
      return;
    }

    const session = AiSession.getSession();
    const prompt = urlParams.get('prompt') || session.prompt;
    const dest = urlParams.get('destination') || session.destination || prompt || '';

    const destInput = document.getElementById('bookingDestinationInput');
    if (destInput && dest) destInput.value = dest;

    const daysInput = document.getElementById('bookingNumDays');
    if (daysInput && session.days) daysInput.value = session.days;

    const budgetInput = document.getElementById('bookingBudgetInput');
    if (budgetInput) {
      if (session.budget) {
        budgetInput.value = session.budget;
      } else if (AuthManager.isLoggedIn()) {
        const user = AuthManager.getUser();
        const localPrefs = JSON.parse(localStorage.getItem(`aitp_user_preferences_${user.id}`) || '{}');
        if (localPrefs.defaultBudget) {
          budgetInput.value = localPrefs.defaultBudget;
        }
      }
    }

    if (AuthManager.isLoggedIn()) {
      const user = AuthManager.getUser();
      const localPrefs = JSON.parse(localStorage.getItem(`aitp_user_preferences_${user.id}`) || '{}');
      if (localPrefs.beach) {
        const cb = document.getElementById('pref1');
        if (cb) cb.checked = true;
      }
      if (localPrefs.culinary) {
        const cb = document.getElementById('pref2');
        if (cb) cb.checked = true;
      }
      if (localPrefs.culture) {
        const cb = document.getElementById('pref3');
        if (cb) cb.checked = true;
      }
    }

    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const startDateInput = document.getElementById('bookingStartDate');
    if (startDateInput) startDateInput.value = tomorrow.toISOString().split('T')[0];
  }

  static bindEvents() {
    // Step 1 Submit
    document.getElementById('bookingStep1Form')?.addEventListener('submit', (e) => {
      e.preventDefault();
      BookingPage.wizardData.destination = document.getElementById('bookingDestinationInput')?.value?.trim() || 'Đà Nẵng';
      BookingPage.wizardData.startDate = document.getElementById('bookingStartDate')?.value;
      BookingPage.wizardData.days = Number(document.getElementById('bookingNumDays')?.value || 3);

      BookingPage.showStep(2);
    });

    // Step 2 Back
    document.getElementById('btnBackToStep1')?.addEventListener('click', () => {
      BookingPage.showStep(1);
    });

    // Step 2 Submit
    document.getElementById('bookingStep2Form')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      BookingPage.wizardData.budget = Number(document.getElementById('bookingBudgetInput')?.value || 5000000);

      const prefs = [];
      document.querySelectorAll('#bookingStep2Form input[type="checkbox"]:checked').forEach(cb => {
        prefs.push(cb.value);
      });
      BookingPage.wizardData.preferences = prefs;

      AiSession.updateSession({
        destination: BookingPage.wizardData.destination,
        days: BookingPage.wizardData.days,
        budget: BookingPage.wizardData.budget,
        preferences: BookingPage.wizardData.preferences
      });

      await BookingPage.generateAiItinerary();
    });

    // Step 3 Back
    document.getElementById('btnBackToStep2')?.addEventListener('click', () => {
      BookingPage.showStep(2);
    });

    // Step 3 Regenerate
    document.getElementById('btnRegenerateAi')?.addEventListener('click', async () => {
      BookingPage.wizardData.variantIndex = (BookingPage.wizardData.variantIndex + 1) % 3;

      const btn = document.getElementById('btnRegenerateAi');
      if (btn) {
        btn.disabled = true;
        btn.innerHTML = '<i class="bi bi-arrow-clockwise spinner-border spinner-border-sm me-1"></i> Đang đổi phương án...';
      }

      await BookingPage.generateAiItinerary();

      if (btn) {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-arrow-clockwise me-1"></i> Đổi phương án';
      }
      ToastManager.show(`Đã tạo phương án lịch trình mới (Phương án ${String.fromCharCode(65 + BookingPage.wizardData.variantIndex)})!`, 'info');
    });

    // Add Manual Expense Item Action
    document.getElementById('btnAddExpenseAction')?.addEventListener('click', () => {
      BookingPage.addExpense();
    });

    // Save Expense Edit Action
    document.getElementById('btnSaveExpenseEdit')?.addEventListener('click', () => {
      const idx = Number(document.getElementById('editExpenseIndex').value);
      const name = document.getElementById('editExpenseNameInput').value.trim();
      const category = document.getElementById('editExpenseCategorySelect').value;
      const amount = Number(document.getElementById('editExpenseAmountInput').value || 0);

      if (!name || amount <= 0) {
        ToastManager.show('Vui lòng nhập đầy đủ tên chi phí và số tiền lớn hơn 0.', 'warning');
        return;
      }

      if (BookingPage.budgetExpenses[idx]) {
        BookingPage.budgetExpenses[idx] = { name, category, amount };
        BookingPage.renderBudgetWidget();
        ModalManager.close('editExpenseModal');
        ToastManager.show('Đã cập nhật chi phí thành công!', 'success');
      }
    });

    // Final Booking Confirm
    document.getElementById('btnConfirmBookingFinal')?.addEventListener('click', async () => {
      if (!AuthManager.isLoggedIn()) {
        ToastManager.show('Vui lòng đăng nhập để hoàn tất lưu chuyến đi.', 'warning');
        setTimeout(() => window.location.href = '/login', 1000);
        return;
      }

      const saveBtn = document.getElementById('btnConfirmBookingFinal');
      const originalText = saveBtn ? saveBtn.innerHTML : 'Xác Nhận Lưu Chuyến Đi';
      if (saveBtn) {
        saveBtn.disabled = true;
        saveBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status"></span> Đang tạo chuyến đi & hoạt động...';
      }

      try {
        const start = BookingPage.wizardData.startDate || new Date().toISOString().split('T')[0];
        const endDate = BookingPage.computeEndDate(start, BookingPage.wizardData.days);

        const payload = {
          title: `Chuyến đi ${BookingPage.wizardData.destination}`,
          description: `Chuyến đi tới ${BookingPage.wizardData.destination} do AI gợi ý.`,
          startDate: start,
          endDate: endDate,
          totalBudget: BookingPage.wizardData.budget,
          currency: 'VND'
        };

        const created = await FetchClient.post('/api/v1/trips', payload);
        const tripData = created?.data || created;
        BookingPage.wizardData.tripId = tripData?.id ?? null;

        // Persist activities with updated costs from our budget tracking widget!
        if (tripData && tripData.tripDays && tripData.tripDays.length > 0 && BookingPage.currentItinerary) {
          const dbDays = [...tripData.tripDays];
          dbDays.sort((a, b) => (a.dayIndex || 0) - (b.dayIndex || 0));

          const aiDays = BookingPage.currentItinerary.days || [];
          
          for (let i = 0; i < dbDays.length; i++) {
            const dbDay = dbDays[i];
            const aiDay = aiDays[i] || aiDays[aiDays.length - 1];
            if (!aiDay) continue;

            const activities = aiDay.activities || [];
            for (let idx = 0; idx < activities.length; idx++) {
              const act = activities[idx];
              
              // Find matching cost from the budgetExpenses tracker by name
              const matchedExpense = BookingPage.budgetExpenses.find(exp => exp.name === act.title);
              const actualCost = matchedExpense ? matchedExpense.amount : 150000;

              const cleanTime = (t) => {
                if (!t) return "09:00:00";
                const clean = t.trim().substring(0, 5);
                return clean.length === 5 ? `${clean}:00` : "09:00:00";
              };

              const startT = cleanTime(act.startTime || "09:00");
              const endT = cleanTime(act.endTime || "10:30");

              const actPayload = {
                tripDayId: dbDay.id,
                destinationId: BookingPage.wizardData.destinationId || null,
                customTitle: act.title || "Khám phá địa điểm",
                startTime: startT,
                endTime: endT,
                estimatedCost: actualCost,
                notes: act.notes || "",
                sequenceOrder: idx + 1
              };

              await FetchClient.post('/api/v1/activities', actPayload, { suppressToast: true });
            }
          }
        }

        ToastManager.show('Đã lưu lịch trình chuyến đi thành công!', 'success');
        setTimeout(() => {
          window.location.href = '/dashboard';
        }, 600);
      } catch (err) {
        console.error('Trip confirmation failed:', err);
        ToastManager.show('Không thể lưu chuyến đi lúc này, vui lòng thử lại.', 'error');
        if (saveBtn) {
          saveBtn.disabled = false;
          saveBtn.innerHTML = originalText;
        }
      }
    });
  }

  static showStep(stepNum) {
    document.getElementById('step1Card')?.classList.toggle('d-none', stepNum !== 1);
    document.getElementById('step2Card')?.classList.toggle('d-none', stepNum !== 2);
    document.getElementById('step3Card')?.classList.toggle('d-none', stepNum !== 3);

    [1, 2, 3].forEach(n => {
      const header = document.getElementById(`step${n}Header`);
      if (header) {
        header.classList.toggle('active', n === stepNum);
        header.classList.toggle('completed', n < stepNum);
      }
    });
  }

  static computeEndDate(startDateStr, days) {
    const start = startDateStr ? new Date(startDateStr) : new Date();
    const end = new Date(start);
    end.setDate(end.getDate() + Math.max(1, Number(days) || 1) - 1);
    return end.toISOString().split('T')[0];
  }

  static async generateAiItinerary() {
    BookingPage.showStep(3);

    const dest = BookingPage.wizardData.destination || 'Đà Nẵng';
    const days = BookingPage.wizardData.days || 3;
    const variant = BookingPage.wizardData.variantIndex || 0;

    const titleEl = document.getElementById('previewTripTitle');
    if (titleEl) {
      titleEl.textContent = `Lịch trình du lịch ${dest} (${days} Ngày - Phương án ${String.fromCharCode(65 + variant)})`;
    }

    const container = document.getElementById('itineraryDaysContainer');
    if (!container) return;

    container.innerHTML = `
      <div class="text-center py-5">
        <div class="spinner-border text-primary" role="status"></div>
        <p class="mt-3 text-muted">AI đang phân tích và tạo lịch trình trực tuyến cho bạn...</p>
      </div>
    `;

    try {
      const payload = {
        destination: dest,
        startDate: BookingPage.wizardData.startDate || new Date().toISOString().split('T')[0],
        days: days,
        budget: BookingPage.wizardData.budget || 5000000,
        preferences: BookingPage.wizardData.preferences
      };

      const response = await FetchClient.post('/api/v1/ai/generate-itinerary', payload, { suppressToast: true });
      const aiData = response?.data || response;

      if (aiData && aiData.days && aiData.days.length > 0) {
        BookingPage.currentItinerary = aiData;

        let liveHtml = '';
        aiData.days.forEach(day => {
          const acts = day.activities || [];
          const renderedActs = acts.map(act => {
            const timeStr = act.startTime ? `${act.startTime}${act.endTime ? ' - ' + act.endTime : ''}` : '09:00';
            return {
              timeOfDay: timeStr,
              activityName: act.title || 'Khám phá địa điểm',
              location: act.notes || dest
            };
          });

          liveHtml += TimelineCardBuilder.render({
            dayNumber: day.dayIndex || 1,
            title: day.title || `Ngày ${day.dayIndex || 1}`,
            activities: renderedActs
          });
        });
        container.innerHTML = liveHtml;
        BookingPage.initBudgetTracker();
        return;
      }
      throw new Error('Empty AI response');
    } catch (err) {
      console.warn('Live AI itinerary draft failed, falling back to curated local data:', err);
      BookingPage.renderCuratedItinerary(dest, days, variant, container);
    }
  }

  static renderCuratedItinerary(dest, days, variant, container) {
    const itineraryOptions = {
      'Đà Nẵng': [
        [
          { title: 'Khởi hành & Check-in', activities: [
              { timeOfDay: '08:30', activityName: 'Đón bình minh & Thưởng thức Bún chả cá Ông Chợ', location: 'Đà Nẵng' },
              { timeOfDay: '10:00', activityName: 'Tham quan Bán đảo Sơn Trà & Chùa Linh Ứng', location: 'Sơn Trà' },
              { timeOfDay: '14:30', activityName: 'Tắm biển Mỹ Khê & Thư giãn tại Beach Club', location: 'Biển Mỹ Khê' },
              { timeOfDay: '19:00', activityName: 'Ngắm Cầu Rồng phun lửa & Ăn tiệc Hải sản', location: 'Cầu Rồng' }
            ]},
          { title: 'Khám phá cảnh quan Bà Nà Hills', activities: [
              { timeOfDay: '08:30', activityName: 'Khởi hành đi Sun World Bà Nà Hills', location: 'Bà Nà Hills' },
              { timeOfDay: '10:30', activityName: 'Check-in Cầu Vàng (Hands Golden Bridge)', location: 'Bà Nà Hills' },
              { timeOfDay: '15:00', activityName: 'Tham quan Làng Pháp & Khu vui chơi Fantasy Park', location: 'Bà Nà Hills' },
              { timeOfDay: '19:30', activityName: 'Dạo phố cổ Hội An & Thả đèn hoa đăng', location: 'Phố cổ Hội An' }
            ]},
          { title: 'Mua sắm & Kết thúc hành trình', activities: [
              { timeOfDay: '08:30', activityName: 'Tham quan Danh thắng Ngũ Hành Sơn & Làng đá mỹ nghệ', location: 'Ngũ Hành Sơn' },
              { timeOfDay: '11:30', activityName: 'Thưởng thức Bánh tráng thịt heo Trần', location: 'Đà Nẵng' },
              { timeOfDay: '15:00', activityName: 'Mua sắm đặc sản tại Chợ Hàn & Chợ Cồn', location: 'Chợ Hàn' },
              { timeOfDay: '18:00', activityName: 'Check-out & Kết thúc chuyến đi tuyệt vời', location: 'Sân bay' }
            ]}
        ],
        [
          { title: 'Dạo phố & Thưởng thức ẩm thực', activities: [
              { timeOfDay: '09:00', activityName: 'Check-in khách sạn & Thưởng thức cà phê cốt dừa', location: 'Đà Nẵng' },
              { timeOfDay: '11:00', activityName: 'Ăn trưa Mỳ Quảng ếch bếp Trang', location: 'Đà Nẵng' },
              { timeOfDay: '14:30', activityName: 'Tham quan Cầu Tình Yêu & Tượng Cá Chép Hóa Rồng', location: 'Sông Hàn' },
              { timeOfDay: '18:30', activityName: 'Du thuyền ngắm phố đêm Sông Hàn', location: 'Sông Hàn' }
            ]},
          { title: 'Trải nghiệm thiên nhiên Hoang sơ', activities: [
              { timeOfDay: '08:00', activityName: 'Khám phá Rừng dừa Bảy Mẫu & Trải nghiệm Thuyền thúng', location: 'Hội An' },
              { timeOfDay: '12:00', activityName: 'Thưởng thức cơm gà Hội An trứ danh', location: 'Hội An' },
              { timeOfDay: '15:00', activityName: 'Tắm suối khoáng nóng núi Thần Tài', location: 'Núi Thần Tài' },
              { timeOfDay: '19:30', activityName: 'Ăn tối thịt nướng & Dạo chợ đêm Sơn Trà', location: 'Chợ đêm Sơn Trà' }
            ]},
          { title: 'Thư giãn & Quay trở về', activities: [
              { timeOfDay: '09:00', activityName: 'Thưởng thức điểm tâm sáng & Cafe ngắm biển', location: 'Biển Mỹ Khê' },
              { timeOfDay: '11:30', activityName: 'Mua sắm quà cá mắm, mực rim tại Chợ Hàn', location: 'Chợ Hàn' },
              { timeOfDay: '14:00', activityName: 'Check-out & Di chuyển ra sân bay', location: 'Sân bay' }
            ]}
        ],
        [
          { title: 'Khởi động nhẹ nhàng', activities: [
              { timeOfDay: '09:00', activityName: 'Ăn sáng phở khô Gia Lai tại Đà Nẵng', location: 'Đà Nẵng' },
              { timeOfDay: '10:30', activityName: 'Check-in Cung văn hóa thiếu nhi & Cầu Nguyễn Văn Trỗi', location: 'Đà Nẵng' },
              { timeOfDay: '15:00', activityName: 'Thăm bảo tàng Chăm Pa cổ xưa', location: 'Đà Nẵng' },
              { timeOfDay: '18:30', activityName: 'Thưởng thức lẩu nướng ven sông', location: 'Đà Nẵng' }
            ]},
          { title: 'Chinh phục Đèo Hải Vân & Vịnh Lăng Cô', activities: [
              { timeOfDay: '08:00', activityName: 'Thuê xe máy chinh phục Đèo Hải Vân hùng vĩ', location: 'Đèo Hải Vân' },
              { timeOfDay: '11:00', activityName: 'Ăn hải sản tại đầm Lập An, Vịnh Lăng Cô', location: 'Lăng Cô' },
              { timeOfDay: '15:00', activityName: 'Chụp hình tại Hải Vân Quan cổ kính', location: 'Đèo Hải Vân' },
              { timeOfDay: '19:00', activityName: 'Ăn tối bánh xèo nem lụi bà Dưỡng', location: 'Đà Nẵng' }
            ]},
          { title: 'Nghỉ ngơi & Check-out', activities: [
              { timeOfDay: '08:30', activityName: 'Ăn sáng tại khách sạn & Tắm hồ bơi vô cực', location: 'Khách sạn' },
              { timeOfDay: '11:30', activityName: 'Ăn trưa cơm niêu Đà Nẵng', location: 'Đà Nẵng' },
              { timeOfDay: '14:00', activityName: 'Check-out & Kết thúc hành trình', location: 'Sân bay' }
            ]}
        ]
      ],
      'Paris': [
        [
          { title: 'Welcome to Paris & River Cruise', activities: [
              { timeOfDay: '09:00', activityName: 'Arrive in Paris, check-in to boutique hotel', location: 'Paris' },
              { timeOfDay: '11:30', activityName: 'French bistro lunch at Saint-Germain-des-Prés', location: 'Saint-Germain' },
              { timeOfDay: '14:00', activityName: 'Walk through Latin Quarter & Luxembourg Gardens', location: 'Latin Quarter' },
              { timeOfDay: '18:00', activityName: 'Sunset cruise along the Seine River', location: 'Seine River' }
            ]},
          { title: 'Landmarks & Fine Arts', activities: [
              { timeOfDay: '09:00', activityName: 'Guided tour of the Louvre Museum (Mona Lisa)', location: 'Louvre Museum' },
              { timeOfDay: '12:30', activityName: 'Café lunch at Palais Royal gardens', location: 'Palais Royal' },
              { timeOfDay: '14:30', activityName: 'Walk up the Champs-Élysées to Arc de Triomphe', location: 'Champs-Élysées' },
              { timeOfDay: '19:00', activityName: 'Summit experience of the Eiffel Tower & Dinner', location: 'Eiffel Tower' }
            ]},
          { title: 'Montmartre & Farewell', activities: [
              { timeOfDay: '09:30', activityName: 'Explore bohemian Montmartre & Sacré-Cœur Basilica', location: 'Montmartre' },
              { timeOfDay: '12:00', activityName: 'French crêpe lunch in Place du Tertre', location: 'Montmartre' },
              { timeOfDay: '14:30', activityName: 'Souvenir shopping at Galeries Lafayette', location: 'Galeries Lafayette' },
              { timeOfDay: '17:00', activityName: 'Check-out & Airport transfer', location: 'CDG Airport' }
            ]}
        ]
      ]
    };

    const getGenericItinerary = (destName, numDays, optIndex) => {
      const generated = [];
      for (let d = 1; d <= numDays; d++) {
        let title = '';
        let acts = [];
        if (d === 1) {
          title = 'Khởi hành, Check-in & Làm quen điểm đến';
          acts = [
            { timeOfDay: '09:00', activityName: `Di chuyển đến ${destName} & Nhận phòng khách sạn`, location: destName },
            { timeOfDay: '12:00', activityName: 'Thưởng thức bữa trưa với món ăn bản địa đầu tiên', location: destName },
            { timeOfDay: '15:00', activityName: 'Dạo quanh khu phố trung tâm & Chụp ảnh check-in tự do', location: destName },
            { timeOfDay: '19:00', activityName: 'Thư giãn ăn tối nhẹ & Khám phá nét đẹp điểm đến về đêm', location: destName }
          ];
        } else if (d === numDays) {
          title = 'Trải nghiệm văn hóa, Mua sắm & Trở về';
          acts = [
            { timeOfDay: '09:00', activityName: 'Ăn sáng nhâm nhi cà phê ngắm cảnh phố phường', location: destName },
            { timeOfDay: '10:30', activityName: 'Ghé thăm chợ truyền thống, mua đặc sản địa phương làm quà', location: destName },
            { timeOfDay: '12:30', activityName: 'Bữa trưa chia tay hành trình du lịch', location: destName },
            { timeOfDay: '14:30', activityName: 'Check-out khách sạn & Lên xe/máy bay trở về nhà', location: destName }
          ];
        } else {
          title = `Khám phá Danh lam thắng cảnh & Trải nghiệm AI (Ngày ${d})`;
          if (optIndex === 0) {
            acts = [
              { timeOfDay: '08:30', activityName: `Tour tham quan danh lam thắng cảnh chính của ${destName}`, location: destName },
              { timeOfDay: '12:00', activityName: 'Ăn trưa set menu ẩm thực địa phương đặc sắc', location: destName },
              { timeOfDay: '14:30', activityName: 'Khám phá các bảo tàng, làng nghề truyền thống lâu đời', location: destName },
              { timeOfDay: '19:00', activityName: 'Trải nghiệm ẩm thực đêm đường phố sầm uất', location: destName }
            ];
          } else if (optIndex === 1) {
            acts = [
              { timeOfDay: '08:00', activityName: 'Tham gia tour sinh thái thiên nhiên, rừng/biển dã ngoại', location: destName },
              { timeOfDay: '12:00', activityName: 'Thưởng thức dã tiệc/nướng BBQ ngoài trời cực chill', location: destName },
              { timeOfDay: '15:30', activityName: 'Chụp hình sống ảo tại các góc phong cảnh thơ mộng', location: destName },
              { timeOfDay: '18:30', activityName: 'Nghe nhạc/Thư giãn nhẹ nhàng tại các quán ven đường', location: destName }
            ];
          } else {
            acts = [
              { timeOfDay: '08:30', activityName: 'Tham quan các khu di tích lịch sử & Tìm hiểu kiến trúc cổ', location: destName },
              { timeOfDay: '12:00', activityName: 'Trải nghiệm tự học làm các món ăn truyền thống địa phương', location: destName },
              { timeOfDay: '15:00', activityName: 'Tự do dạo bộ hoặc đạp xe quanh các thắng cảnh tự nhiên', location: destName },
              { timeOfDay: '19:30', activityName: 'Tiệc tối lãng mạn ngắm cảnh hoàng hôn buông xuống', location: destName }
            ];
          }
        }
        generated.push({ title, activities: acts });
      }
      return generated;
    };

    let chosenItinerary = [];
    const normalizedDest = dest.replace('Eiffel Tower & Seine Cruise', 'Paris');

    if (itineraryOptions[normalizedDest]) {
      const allVariants = itineraryOptions[normalizedDest];
      chosenItinerary = allVariants[variant % allVariants.length];
    } else {
      chosenItinerary = getGenericItinerary(dest, days, variant);
    }

    BookingPage.currentItinerary = {
      days: chosenItinerary.map((dayData, idx) => ({
        dayIndex: idx + 1,
        title: dayData.title,
        activities: dayData.activities.map(act => ({
          title: act.activityName,
          startTime: act.timeOfDay.split(' - ')[0] || "09:00",
          endTime: act.timeOfDay.split(' - ')[1] || "10:30",
          notes: act.location
        }))
      }))
    };

    let daysHtml = '';
    for (let day = 1; day <= days; day++) {
      const dayData = chosenItinerary[day - 1] || chosenItinerary[chosenItinerary.length - 1];
      const mockDayData = {
        dayNumber: day,
        title: dayData.title,
        activities: dayData.activities
      };
      daysHtml += TimelineCardBuilder.render(mockDayData);
    }

    container.innerHTML = daysHtml;
    BookingPage.initBudgetTracker();
  }

  // Budget Tracker Core Logic
  static initBudgetTracker() {
    const budgetLimit = BookingPage.wizardData.budget || 5000000;
    const badge = document.getElementById('budgetLimitBadge');
    if (badge) badge.textContent = Number(budgetLimit).toLocaleString('vi-VN') + 'đ';

    const parsedExpenses = [];
    if (BookingPage.currentItinerary && BookingPage.currentItinerary.days) {
      BookingPage.currentItinerary.days.forEach(day => {
        const acts = day.activities || [];
        acts.forEach(act => {
          const title = act.title || act.activityName || 'Hoạt động du lịch';
          const titleLower = title.toLowerCase();
          
          let category = 'Vui chơi';
          let amount = 150000; 

          if (titleLower.includes('khách sạn') || titleLower.includes('resort') || titleLower.includes('homestay') || titleLower.includes('nhận phòng') || titleLower.includes('check-in')) {
            category = 'Lưu trú';
            amount = 950000;
          } else if (titleLower.includes('ăn') || titleLower.includes('thưởng thức') || titleLower.includes('cà phê') || titleLower.includes('tiệc') || titleLower.includes('bún') || titleLower.includes('lẩu') || titleLower.includes('mỳ')) {
            category = 'Ăn uống';
            amount = 120000;
          } else if (titleLower.includes('taxi') || titleLower.includes('thuê') || titleLower.includes('xe') || titleLower.includes('đón') || titleLower.includes('khởi hành') || titleLower.includes('chuyến bay')) {
            category = 'Di chuyển';
            amount = 200000;
          }

          parsedExpenses.push({
            name: title,
            category: category,
            amount: amount
          });
        });
      });
    }

    BookingPage.budgetExpenses = parsedExpenses;
    BookingPage.renderBudgetWidget();
  }

  static renderBudgetWidget() {
    const tbody = document.querySelector('#budgetExpenseTable tbody');
    if (!tbody) return;

    const budgetLimit = BookingPage.wizardData.budget || 5000000;
    let totalSpent = 0;

    tbody.innerHTML = BookingPage.budgetExpenses.map((exp, idx) => {
      totalSpent += exp.amount;
      return `
        <tr>
          <td class="fw-semibold small text-dark">${exp.name}</td>
          <td><span class="badge bg-secondary-subtle text-secondary small">${exp.category}</span></td>
          <td class="text-end fw-bold text-primary small">${Number(exp.amount).toLocaleString('vi-VN')}đ</td>
          <td class="text-end">
            <button type="button" class="btn btn-link text-primary p-0 border-0 me-2" onclick="BookingPage.openEditExpenseModal(${idx})" title="Sửa chi phí">
              <i class="bi bi-pencil-square"></i>
            </button>
            <button type="button" class="btn btn-link text-danger p-0 border-0" onclick="BookingPage.deleteExpense(${idx})" title="Xóa chi phí">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      `;
    }).join('');

    const progressPercent = Math.min(100, Math.round((totalSpent / budgetLimit) * 100));
    const progressBar = document.getElementById('budgetProgressBar');
    if (progressBar) {
      progressBar.style.width = `${progressPercent}%`;
      progressBar.textContent = `${progressPercent}%`;
      progressBar.setAttribute('aria-valuenow', progressPercent);

      progressBar.className = 'progress-bar progress-bar-striped progress-bar-animated';
      if (totalSpent > budgetLimit) {
        progressBar.classList.add('bg-danger');
      } else if (totalSpent >= budgetLimit * 0.8) {
        progressBar.classList.add('bg-warning');
      } else {
        progressBar.classList.add('bg-success');
      }
    }

    const spentLabel = document.getElementById('budgetSpentLabel');
    if (spentLabel) spentLabel.innerHTML = `Chi tiêu: <span class="fw-bold ${totalSpent > budgetLimit ? 'text-danger' : 'text-success'}">${Number(totalSpent).toLocaleString('vi-VN')}đ</span>`;

    const remainingLabel = document.getElementById('budgetRemainingLabel');
    if (remainingLabel) {
      const remaining = budgetLimit - totalSpent;
      if (remaining >= 0) {
        remainingLabel.textContent = `Còn lại: ${Number(remaining).toLocaleString('vi-VN')}đ`;
        remainingLabel.className = 'text-success small fw-semibold';
      } else {
        remainingLabel.textContent = `Vượt hạn mức: ${Number(Math.abs(remaining)).toLocaleString('vi-VN')}đ ⚠️`;
        remainingLabel.className = 'text-danger small fw-bold';
      }
    }
  }

  static addExpense() {
    const nameInput = document.getElementById('expenseNameInput');
    const catInput = document.getElementById('expenseCategorySelect');
    const amountInput = document.getElementById('expenseAmountInput');

    const name = nameInput?.value?.trim();
    const category = catInput?.value;
    const amount = Number(amountInput?.value || 0);

    if (!name || amount <= 0) {
      ToastManager.show('Vui lòng nhập đầy đủ tên chi phí và số tiền lớn hơn 0.', 'warning');
      return;
    }

    BookingPage.budgetExpenses.push({ name, category, amount });
    BookingPage.renderBudgetWidget();

    if (nameInput) nameInput.value = '';
    if (amountInput) amountInput.value = '';
    ToastManager.show('Đã thêm chi phí thành công!', 'success');
  }

  static deleteExpense(idx) {
    BookingPage.budgetExpenses.splice(idx, 1);
    BookingPage.renderBudgetWidget();
    ToastManager.show('Đã xóa chi phí thành công.', 'info');
  }

  static openEditExpenseModal(idx) {
    const exp = BookingPage.budgetExpenses[idx];
    if (!exp) return;

    document.getElementById('editExpenseIndex').value = idx;
    document.getElementById('editExpenseNameInput').value = exp.name;
    document.getElementById('editExpenseCategorySelect').value = exp.category;
    document.getElementById('editExpenseAmountInput').value = exp.amount;

    ModalManager.open('editExpenseModal');
  }
}

window.BookingPage = BookingPage;