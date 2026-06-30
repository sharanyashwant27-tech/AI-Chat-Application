import { useEffect, useState } from 'react';

export default function ChatDashboard() {
  const [config, setConfig] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch('/api/config')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Failed to load configuration');
        }
        return response.json();
      })
      .then((data) => {
        setConfig(data);
        setLoading(false);
      })
      .catch((err) => {
        setError(err.message);
        setLoading(false);
      });
  }, []);

  if (loading) {
    return <div className="card loading">Loading configuration...</div>;
  }

  if (error) {
    return <div className="card error">Error: {error}</div>;
  }

  return (
    <div className="card" style={{ borderTopColor: config.theme.primaryColor }}>
      <header>
        <h1>{config.appName}</h1>
        <span className="badge" style={{ backgroundColor: config.theme.primaryColor }}>
          {config.status}
        </span>
      </header>

      <p className="description">{config.description}</p>
      <p className="version">Version {config.version}</p>

      <section>
        <h2>Features</h2>
        <ul>
          {config.features.map((feature) => (
            <li key={feature}>{feature}</li>
          ))}
        </ul>
      </section>
    </div>
  );
}
