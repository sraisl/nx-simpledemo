import { render, screen } from '@testing-library/react';
import { vi } from 'vitest';

import App from './app';

describe('App', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('renders the backend payload after loading', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => ({
          productName: 'Nx Simple Demo',
          headline: 'Shared workspace, separate runtimes',
          summary: 'Frontend integration test payload',
          status: 'READY_FOR_INTEGRATION',
          metrics: [{ label: 'Workspace', value: 'Nx 20' }],
          highlights: [
            {
              title: 'Shared source of truth',
              description: 'The frontend renders backend-provided structure.',
              accent: 'ui',
            },
          ],
        }),
      })
    );

    render(<App />);

    expect(await screen.findByText('Nx Simple Demo')).toBeTruthy();
    expect(screen.getByText('Shared workspace, separate runtimes')).toBeTruthy();
    expect(screen.getByText('READY_FOR_INTEGRATION')).toBeTruthy();
    expect(screen.getByText('Workspace')).toBeTruthy();
  });

  it('shows an error callout when the backend request fails', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: false,
        status: 503,
      })
    );

    render(<App />);

    expect(await screen.findByText('Request failed.')).toBeTruthy();
    expect(screen.getByText('Backend responded with 503')).toBeTruthy();
  });
});
