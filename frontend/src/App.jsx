import { useEffect, useState } from 'react';
import ChatApp from './components/ChatApp';
import HomePage from './components/HomePage';

export default function App() {
  const [view, setView] = useState('home');
  const [config, setConfig] = useState(null);
  const [loading, setLoading] = useState(true);
  const [pendingQuestion, setPendingQuestion] = useState(null);

  useEffect(() => {
    fetch('/api/config')
      .then((response) => response.json())
      .then(setConfig)
      .catch(() => setConfig(null))
      .finally(() => setLoading(false));
  }, []);

  const openChat = (question = null) => {
    setPendingQuestion(question);
    setView('chat');
  };

  const goHome = () => {
    setView('home');
    setPendingQuestion(null);
  };

  if (loading) {
    return (
      <main className="app">
        <div className="chat-shell loading">Loading application...</div>
      </main>
    );
  }

  return (
    <main className="app">
      {view === 'home' ? (
        <HomePage config={config} onStartChat={openChat} />
      ) : (
        <ChatApp
          config={config}
          onGoHome={goHome}
          initialQuestion={pendingQuestion}
        />
      )}
    </main>
  );
}
