import { startTransition, useEffect, useState } from 'react';

type DemoMetric = {
  label: string;
  value: string;
};

type DemoHighlight = {
  title: string;
  description: string;
  accent: string;
};

type DemoOverview = {
  productName: string;
  headline: string;
  summary: string;
  status: string;
  metrics: DemoMetric[];
  highlights: DemoHighlight[];
};

type LoadState = 'loading' | 'ready' | 'error';

const endpoint = `${import.meta.env.VITE_API_BASE_URL ?? ''}/api/demo/overview`;

export function App() {
  const [state, setState] = useState<LoadState>('loading');
  const [overview, setOverview] = useState<DemoOverview | null>(null);
  const [errorMessage, setErrorMessage] = useState<string>('');

  useEffect(() => {
    const controller = new AbortController();

    async function loadOverview() {
      try {
        const response = await fetch(endpoint, {
          signal: controller.signal,
          headers: {
            Accept: 'application/json',
          },
        });

        if (!response.ok) {
          throw new Error(`Backend responded with ${response.status}`);
        }

        const payload = (await response.json()) as DemoOverview;

        startTransition(() => {
          setOverview(payload);
          setState('ready');
        });
      } catch (error) {
        if (controller.signal.aborted) {
          return;
        }

        startTransition(() => {
          setErrorMessage(
            error instanceof Error ? error.message : 'Unknown frontend error'
          );
          setState('error');
        });
      }
    }

    void loadOverview();

    return () => controller.abort();
  }, []);

  const isLoading = state === 'loading';
  const isError = state === 'error';

  return (
    <main className="shell">
      <div className="ambient ambient-left" aria-hidden="true" />
      <div className="ambient ambient-right" aria-hidden="true" />

      <section className="hero-panel">
        <div className="eyebrow-row">
          <span className="eyebrow">Nx Demo Workspace</span>
          <span className={`status-pill status-${state}`}>
            {isLoading
              ? 'Syncing backend'
              : isError
                ? 'Backend unavailable'
                : overview?.status}
          </span>
        </div>

        <div className="hero-copy">
          <p className="kicker">React + TypeScript consuming Spring Boot + Kotlin</p>
          <h1>
            {overview?.productName ?? 'Frontend bootstrapping a richer view of the monorepo'}
          </h1>
          <p className="summary">
            {isLoading &&
              'The frontend is waiting for the backend payload and will swap the placeholder copy once the API responds.'}
            {isError &&
              'The visual shell is available, but the backend endpoint could not be reached. Start the backend and refresh to see live data.'}
            {overview?.summary}
          </p>
        </div>

        <div className="hero-actions">
          <a className="primary-action" href="/api/demo/overview">
            Open JSON payload
          </a>
          <div className="meta-card">
            <span className="meta-label">Dev flow</span>
            <strong>Frontend proxies `/api` to `localhost:8080`</strong>
          </div>
        </div>
      </section>

      <section className="content-grid">
        <article className="headline-panel card">
          <p className="section-label">Narrative</p>
          <h2>{overview?.headline ?? 'Shared workspace, separate runtimes, one demo story.'}</h2>
          <p>
            This page is intentionally more visual than a default scaffold: layered background,
            oversized typography, asymmetric cards, and room for the backend payload to shape the
            layout.
          </p>
        </article>

        <article className="metrics-panel card">
          <p className="section-label">Metrics</p>
          <div className="metrics-grid">
            {(overview?.metrics ?? []).map((metric) => (
              <div className="metric-tile" key={metric.label}>
                <span>{metric.label}</span>
                <strong>{metric.value}</strong>
              </div>
            ))}
            {isLoading && <div className="metric-tile metric-skeleton">Waiting for API</div>}
            {isError && (
              <div className="metric-tile metric-skeleton">No metrics while backend is offline</div>
            )}
          </div>
        </article>

        <article className="highlights-panel card">
          <p className="section-label">Highlights</p>
          <div className="highlight-list">
            {(overview?.highlights ?? []).map((highlight) => (
              <section className="highlight-card" key={highlight.title}>
                <span className="accent-chip">{highlight.accent}</span>
                <h3>{highlight.title}</h3>
                <p>{highlight.description}</p>
              </section>
            ))}
            {isLoading && (
              <section className="highlight-card highlight-placeholder">
                <span className="accent-chip">loading</span>
                <h3>Preparing highlight cards</h3>
                <p>The backend response will populate this section with structured content.</p>
              </section>
            )}
          </div>
        </article>

        <article className="operations-panel card">
          <p className="section-label">Integration notes</p>
          <ul className="ops-list">
            <li>Frontend has an implicit Nx dependency on `backend`.</li>
            <li>The backend itself depends on `backend-lib` for its payload.</li>
            <li>Local dev uses Vite proxying so the browser talks to one origin.</li>
          </ul>
          {isError && (
            <div className="error-callout" role="alert">
              <strong>Request failed.</strong>
              <span>{errorMessage}</span>
            </div>
          )}
        </article>
      </section>
    </main>
  );
}

export default App;
