export default function HomePage({ config, onStartChat }) {
  const primaryColor = config?.theme?.primaryColor || '#4f46e5';
  const suggestions = [
    'What is machine learning?',
    'How do I learn Java programming?',
    'Explain photosynthesis in simple terms',
    'Give me tips for a job interview',
    'What is cloud computing?',
  ];

  return (
    <div className="home-shell" style={{ '--primary': primaryColor }}>
      <div className="home-card">
        <header className="home-header">
          <div>
            <p className="home-eyebrow">Welcome to</p>
            <h1>{config?.appName || 'AI Chat Application'}</h1>
            <p className="home-description">
              {config?.description || 'Ask me anything — from programming and science to career advice and daily life.'}
            </p>
          </div>
          <span className="status-badge">{config?.status || 'online'}</span>
        </header>

        <section className="home-features">
          <h2>What you can ask</h2>
          <ul>
            {(config?.features || ['Project setup', 'Docker', 'Debugging', 'API help']).map((feature) => (
              <li key={feature}>{feature}</li>
            ))}
          </ul>
        </section>

        <section className="home-suggestions">
          <h2>Popular questions</h2>
          <div className="suggestion-grid">
            {suggestions.map((question) => (
              <button
                key={question}
                type="button"
                className="suggestion-btn"
                onClick={() => onStartChat(question)}
              >
                {question}
              </button>
            ))}
          </div>
        </section>

        <footer className="home-actions">
          <button type="button" className="primary-btn" onClick={() => onStartChat()}>
            Start Chat
          </button>
          <p className="home-version">Version {config?.version || '1.0.0'}</p>
        </footer>
      </div>
    </div>
  );
}
