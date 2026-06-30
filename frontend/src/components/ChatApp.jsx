import { useEffect, useRef, useState } from 'react';

const SESSION_KEY = 'ai-chat-session-id';

function getSessionId() {
  let sessionId = localStorage.getItem(SESSION_KEY);
  if (!sessionId) {
    sessionId = crypto.randomUUID();
    localStorage.setItem(SESSION_KEY, sessionId);
  }
  return sessionId;
}

export default function ChatApp({ config, onGoHome, initialQuestion }) {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState(null);
  const messagesEndRef = useRef(null);
  const sessionId = useRef(getSessionId());
  const initialQuestionSent = useRef(false);

  useEffect(() => {
    fetch(`/api/chat/history?sessionId=${sessionId.current}`)
      .then((r) => r.json())
      .then((history) => {
        setMessages(Array.isArray(history) ? history : []);
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to connect to the chat server.');
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, sending]);

  const sendMessage = async (textOverride) => {
    const text = (textOverride ?? input).trim();
    if (!text || sending) return;

    setInput('');
    setSending(true);
    setError(null);

    try {
      const response = await fetch('/api/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: text, sessionId: sessionId.current }),
      });

      if (!response.ok) {
        const body = await response.json().catch(() => ({}));
        throw new Error(body.error || 'Failed to send message');
      }

      const data = await response.json();
      sessionId.current = data.sessionId;
      localStorage.setItem(SESSION_KEY, data.sessionId);
      setMessages((prev) => [...prev, data.userMessage, data.assistantMessage]);
    } catch (err) {
      setError(err.message);
    } finally {
      setSending(false);
    }
  };

  useEffect(() => {
    if (!loading && initialQuestion && !initialQuestionSent.current) {
      initialQuestionSent.current = true;
      sendMessage(initialQuestion);
    }
  }, [loading, initialQuestion]);

  const handleKeyDown = (event) => {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      sendMessage();
    }
  };

  const startNewConversation = () => {
    const newSessionId = crypto.randomUUID();
    sessionId.current = newSessionId;
    localStorage.setItem(SESSION_KEY, newSessionId);
    setMessages([]);
    setInput('');
    setError(null);
    initialQuestionSent.current = false;
  };

  const hasResults = messages.some((message) => message.role === 'ASSISTANT');
  const lastAssistantMessage = [...messages].reverse().find((m) => m.role === 'ASSISTANT');

  if (loading) {
    return <div className="chat-shell loading">Connecting to AI Chat...</div>;
  }

  const primaryColor = config?.theme?.primaryColor || '#4f46e5';

  return (
    <div className="chat-shell" style={{ '--primary': primaryColor }}>
      <nav className="back-nav" aria-label="Page navigation">
        <button type="button" className="back-button" onClick={onGoHome}>
          <span className="back-arrow" aria-hidden="true">←</span>
          Back
        </button>
        <button type="button" className="back-link" onClick={onGoHome}>
          Previous: Home page
        </button>
      </nav>

      <header className="chat-header">
        <div className="chat-header-left">
          <div>
            <h1>{config?.appName || 'AI Chat Application'}</h1>
            <p>Ask me anything — programming, science, career, history, and more</p>
          </div>
        </div>
        <span className="status-badge">{config?.status || 'online'}</span>
      </header>

      <div className="chat-messages">
        {messages.length === 0 && !sending && (
          <div className="welcome-message">
            <p>Type your question below, or return to the home page.</p>
            <button type="button" className="inline-back-link" onClick={onGoHome}>
              ← Back to Home page
            </button>
          </div>
        )}

        {messages.map((message) => (
          <div
            key={message.id}
            className={`message ${message.role === 'USER' ? 'message-user' : 'message-assistant'}`}
          >
            <span className="message-role">
              {message.role === 'USER' ? 'You' : 'AI'}
            </span>
            <p>{message.content}</p>
          </div>
        ))}

        {sending && (
          <div className="message message-assistant">
            <span className="message-role">AI</span>
            <p className="typing">Thinking...</p>
          </div>
        )}

        {hasResults && !sending && lastAssistantMessage && (
          <div className="result-actions">
            <p className="result-label">Got your answer</p>
            <div className="result-buttons">
              <button type="button" className="back-button back-button-light" onClick={onGoHome}>
                <span className="back-arrow" aria-hidden="true">←</span>
                Back to Home
              </button>
              <button type="button" className="back-link back-link-inline" onClick={onGoHome}>
                Previous: Home page
              </button>
              <button type="button" className="secondary-btn" onClick={startNewConversation}>
                New Question
              </button>
            </div>
          </div>
        )}

        <div ref={messagesEndRef} />
      </div>

      {error && <div className="chat-error">{error}</div>}

      <footer className="chat-input-area">
        <textarea
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="Ask me anything..."
          rows={2}
          disabled={sending}
        />
        <button type="button" onClick={() => sendMessage()} disabled={sending || !input.trim()}>
          Send
        </button>
      </footer>
    </div>
  );
}
