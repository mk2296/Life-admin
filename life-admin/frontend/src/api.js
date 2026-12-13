
const API_BASE = (import.meta.env.VITE_API_URL || '').replace(/\/+$/, '');

async function call(method, url, body) {
  const response = await fetch(`${API_BASE}/api${url}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
    },
    body: body ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    let message = response.statusText;

    try {
      const error = await response.json();
      message = error.message || message;
    } catch {
      // Keep the original status text if the response isn't JSON.
    }

    throw new Error(message);
  }

  return response.status === 204 ? null : response.json();
}

export const api = {
  list: (p = {}) =>
    call(
      'GET',
      '/items?' +
        new URLSearchParams(
          Object.fromEntries(
            Object.entries(p).filter(([, value]) => value)
          )
        )
    ),

  get: (id) => call('GET', `/items/${id}`),

  dashboard: () => call('GET', '/dashboard'),

  create: (item) => call('POST', '/items', item),

  update: (id, item) => call('PUT', `/items/${id}`, item),

  remove: (id) => call('DELETE', `/items/${id}`),

  resolve: (id) => call('POST', `/items/${id}/resolve`),

  addAction: (id, title) =>
    call('POST', `/items/${id}/actions`, { title }),

  toggle: (actionId, completed) =>
    call('PATCH', `/actions/${actionId}`, { completed }),

  removeAction: (actionId) =>
    call('DELETE', `/actions/${actionId}`),
};

