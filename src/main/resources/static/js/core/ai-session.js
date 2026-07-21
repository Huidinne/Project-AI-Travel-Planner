/**
 * AiSession Manager for AITravelPlanner
 * Manages purely UI/UX state for seamless AI interaction across pages.
 * Namespaces chat history per user account to prevent cross-account chat leakage.
 */
class AiSession {
  /**
   * Generates user-specific storage key so User and Admin accounts have isolated AI sessions.
   */
  static getStorageKey() {
    try {
      const rawUser = localStorage.getItem('aitp_user');
      if (rawUser) {
        const user = JSON.parse(rawUser);
        const identifier = user.id || user.email;
        if (identifier) return `aitp_ai_session_${identifier}`;
      }
    } catch (e) {}
    return 'aitp_ai_session_guest';
  }

  /**
   * Default AiSession Initial State
   */
  static defaultState() {
    return {
      prompt: '',
      destination: '',
      budget: null,
      days: 3,
      preferences: [],
      history: []
    };
  }

  /**
   * Retrieves current user's AiSession state from sessionStorage.
   */
  static getSession() {
    try {
      const key = AiSession.getStorageKey();
      const raw = sessionStorage.getItem(key);
      return raw ? { ...AiSession.defaultState(), ...JSON.parse(raw) } : AiSession.defaultState();
    } catch (e) {
      console.warn('Failed to parse AiSession:', e);
      return AiSession.defaultState();
    }
  }

  /**
   * Updates AiSession state for the active user account.
   * @param {Object} partialState 
   */
  static updateSession(partialState) {
    const key = AiSession.getStorageKey();
    const current = AiSession.getSession();
    const updated = { ...current, ...partialState };
    sessionStorage.setItem(key, JSON.stringify(updated));

    // Dispatch custom event for real-time UI components sync (e.g. AI Drawer)
    window.dispatchEvent(new CustomEvent('aiSessionUpdated', { detail: updated }));
    return updated;
  }

  /**
   * Append a chat message to history in active user's AiSession.
   * @param {'user'|'assistant'} sender 
   * @param {string} text 
   */
  static addMessage(sender, text) {
    const session = AiSession.getSession();
    const newHistory = [...session.history, { sender, text, timestamp: new Date().toISOString() }];
    AiSession.updateSession({ history: newHistory });
  }

  /**
   * Resets active user's AiSession state.
   */
  static clearSession() {
    const key = AiSession.getStorageKey();
    sessionStorage.removeItem(key);
    sessionStorage.removeItem('aitp_ai_session_guest');
    window.dispatchEvent(new CustomEvent('aiSessionCleared'));
  }
}

window.AiSession = AiSession;
