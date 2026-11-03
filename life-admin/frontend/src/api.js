async function call(method, url, body) {
  const r = await fetch('/api' + url, { method, headers: { 'Content-Type': 'application/json' }, body: body ? JSON.stringify(body) : undefined })
  if (!r.ok) { let m = r.statusText; try { m = (await r.json()).message } catch {} throw new Error(m) }
  return r.status === 204 ? null : r.json()
}
export const api = {
  list: (p) => call('GET', '/items?' + new URLSearchParams(Object.fromEntries(Object.entries(p).filter(([, v]) => v)))),
  get: (id) => call('GET', `/items/${id}`), dashboard: () => call('GET', '/dashboard'),
  create: (i) => call('POST', '/items', i), update: (id, i) => call('PUT', `/items/${id}`, i), remove: (id) => call('DELETE', `/items/${id}`),
  resolve: (id) => call('POST', `/items/${id}/resolve`), addAction: (id, title) => call('POST', `/items/${id}/actions`, { title }),
  toggle: (aid, completed) => call('PATCH', `/actions/${aid}`, { completed }), removeAction: (aid) => call('DELETE', `/actions/${aid}`),
}
