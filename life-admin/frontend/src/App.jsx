import { useEffect, useState, useCallback } from 'react'
import { api } from './api.js'

const CATS = ['Appliances', 'Electronics', 'Furniture', 'Kitchen', 'Tools', 'Other']
const COL = { BLUE: ['#365CFF', '#fff'], PURPLE: ['#7B42F6', '#fff'], YELLOW: ['#FFE45C', '#282044'], RED: ['#FF5A65', '#282044'], GREY: ['#E4E3E8', '#282044'] }
const GLYPH = { BLUE: '00000 00001 10010 01100 00000', PURPLE: '00100 01010 10001 01010 00100', YELLOW: '00100 00100 00100 00000 00100', RED: '10001 01010 00100 01010 10001', GREY: '11111 10001 10001 10001 11111' }
const fmt = (d) => d ? new Date(d).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'
const when = (s) => s.daysLeft == null ? s.label : s.daysLeft < 0 ? `${s.deadlineType} passed ${-s.daysLeft}d ago` : s.daysLeft === 0 ? `${s.deadlineType} is today` : `${s.deadlineType} in ${s.daysLeft}d`

const Pixel = ({ code }) => <svg width="14" height="14" viewBox="0 0 5 5" shapeRendering="crispEdges">{GLYPH[code].split(' ').flatMap((r, y) => [...r].map((c, x) => c === '1' && <rect key={x + '' + y} x={x} y={y} width="1" height="1" fill="currentColor" />))}</svg>
const Chip = ({ s }) => <span className="chip" style={{ background: COL[s.code][0], color: COL[s.code][1] }}><Pixel code={s.code} />{s.label}</span>
const Cube = ({ color = '#365CFF', size = 40 }) => <svg width={size} height={size} viewBox="0 0 40 40" shapeRendering="crispEdges"><path d="M20 4l14 8v16l-14 8-14-8V12z" fill={color} stroke="#282044" strokeWidth="2" /><path d="M6 12l14 8 14-8M20 20v16" fill="none" stroke="#282044" strokeWidth="2" /><rect x="22" y="9" width="4" height="4" fill="#fff" opacity=".5" /></svg>

export default function App() {
  const [view, setView] = useState({ name: 'dash' })
  const go = (name, id) => { setView({ name, id }); window.scrollTo(0, 0) }
  return <div className="wrap">
    <header className="mast"><a className="logo" onClick={() => go('dash')}><Cube size={28} />LIFE / ADMIN</a>
      <nav><a onClick={() => go('dash')}>Inventory</a><button className="btn yellow" onClick={() => go('form')}>+ Add item</button></nav></header>
    {view.name === 'dash' && <Dashboard go={go} />}
    {view.name === 'form' && <ItemForm id={view.id} go={go} />}
    {view.name === 'detail' && <Detail id={view.id} go={go} />}
  </div>
}

function Dashboard({ go }) {
  const [items, setItems] = useState([]); const [sum, setSum] = useState(null); const [err, setErr] = useState('')
  const [f, setF] = useState({ search: '', category: '', status: '' })
  const load = useCallback(() => { api.list(f).then(setItems).catch((e) => setErr(e.message)); api.dashboard().then(setSum).catch(() => {}) }, [f])
  useEffect(() => { const t = setTimeout(load, 200); return () => clearTimeout(t) }, [load])
  const focus = items.find((i) => i.status.code !== 'GREY')
  const next = focus?.actions.find((a) => !a.completed)
  const stats = sum ? [['Saved items', sum.total], ['Upcoming (30 days)', sum.upcoming], ['Needs attention', sum.attention], ['Overdue', sum.overdue]] : []
  return <main>
    <section className="hero"><h1>Know what<br />comes next.</h1>
      <p>{sum ? `${sum.attention + sum.overdue} thing${sum.attention + sum.overdue === 1 ? '' : 's'} need you soon. ${sum.overdue} ${sum.overdue === 1 ? 'is' : 'are'} overdue.` : 'Loading…'}</p></section>
    {err && <p className="error">Cannot reach the backend: {err}</p>}
    <section className="stats">{stats.map(([l, n], i) => <div key={l}><span className="label purple">0{i + 1}</span><b>{n}</b><span className="label">{l}</span></div>)}</section>
    {focus && <section><h2><span className="num">01 —</span> Do this first</h2>
      <div className="card feature" style={{ boxShadow: `8px 8px 0 ${COL[focus.status.code][0]}` }}><Cube color={COL[focus.status.code][0]} size={72} />
        <div><Chip s={focus.status} /><h3>{focus.name}</h3><p>{next ? `Next step: ${next.title}.` : 'All steps done. Record the outcome.'} {when(focus.status)}.</p>
          <button className="btn yellow" onClick={() => go('detail', focus.id)}>{next ? 'Open checklist' : 'Record outcome'}</button></div></div></section>}
    <section><h2><span className="num">02 —</span> Inventory</h2>
      <div className="filters"><input placeholder="Search name, notes, receipt…" value={f.search} onChange={(e) => setF({ ...f, search: e.target.value })} />
        <select value={f.category} onChange={(e) => setF({ ...f, category: e.target.value })}><option value="">All categories</option>{CATS.map((c) => <option key={c}>{c}</option>)}</select>
        <select value={f.status} onChange={(e) => setF({ ...f, status: e.target.value })}><option value="">All statuses</option><option value="BLUE">All good</option><option value="PURPLE">Plan ahead</option><option value="YELLOW">Take action</option><option value="RED">Urgent / overdue</option><option value="GREY">Resolved / none</option></select></div>
      {!items.length && <p className="muted">No items match. Add your first item to start tracking.</p>}
      <div className="grid">{items.map((i) => <article key={i.id} className="card clickable" style={{ boxShadow: `4px 4px 0 ${COL[i.status.code][0]}` }} onClick={() => go('detail', i.id)}>
        <div className="row"><span className="label">{i.category}</span><Chip s={i.status} /></div><h3>{i.name}</h3>
        <p className="muted">{when(i.status)}{i.status.deadlineDate ? ` · ${fmt(i.status.deadlineDate)}` : ''}</p>
        <p className="label">{i.actions.filter((a) => !a.completed).length} pending · {i.actions.filter((a) => a.completed).length} done</p></article>)}</div></section>
  </main>
}

const blank = { name: '', category: 'Appliances', purchaseDate: '', warrantyEnd: '', returnDeadline: '', receiptRef: '', notes: '' }
function ItemForm({ id, go }) {
  const [v, setV] = useState(blank); const [err, setErr] = useState('')
  useEffect(() => { if (id) api.get(id).then((i) => setV({ ...blank, ...Object.fromEntries(Object.entries(i).map(([k, x]) => [k, x ?? ''])) })) }, [id])
  const set = (k) => (e) => setV({ ...v, [k]: e.target.value })
  const submit = async (e) => { e.preventDefault(); setErr('')
    const body = { ...v, warrantyEnd: v.warrantyEnd || null, returnDeadline: v.returnDeadline || null }
    try { const saved = id ? await api.update(id, body) : await api.create(body); go('detail', saved.id) } catch (x) { setErr(x.message) } }
  return <main><h1 className="small">{id ? 'Edit item' : 'Add an item'}</h1>
    <form className="card form" onSubmit={submit} style={{ boxShadow: '6px 6px 0 #365CFF' }}>
      <label>Name<input required value={v.name} onChange={set('name')} /></label>
      <label>Category<select value={v.category} onChange={set('category')}>{CATS.map((c) => <option key={c}>{c}</option>)}</select></label>
      <label>Purchase date<input type="date" required value={v.purchaseDate} onChange={set('purchaseDate')} /></label>
      <label>Warranty ends<input type="date" value={v.warrantyEnd} onChange={set('warrantyEnd')} /></label>
      <label>Return deadline<input type="date" value={v.returnDeadline} onChange={set('returnDeadline')} /></label>
      <label>Receipt reference<input value={v.receiptRef} onChange={set('receiptRef')} placeholder="e.g. Order #4471, drawer 2" /></label>
      <label className="full">Notes<textarea rows="3" value={v.notes} onChange={set('notes')} /></label>
      {err && <p className="error full">{err}</p>}
      <div className="full row"><button className="btn yellow">{id ? 'Save changes' : 'Save item'}</button><button type="button" className="btn" onClick={() => go(id ? 'detail' : 'dash', id)}>Cancel</button></div></form></main>
}

function Detail({ id, go }) {
  const [i, setI] = useState(null); const [t, setT] = useState(''); const [err, setErr] = useState('')
  const run = (p) => p.then((x) => { if (x) setI(x); setErr('') }).catch((e) => setErr(e.message))
  useEffect(() => { run(api.get(id)) }, [id])
  if (!i) return <main>{err ? <p className="error">{err}</p> : <p className="muted">Loading…</p>}</main>
  const pending = i.actions.filter((a) => !a.completed), done = i.actions.filter((a) => a.completed)
  const events = [{ d: i.purchaseDate, t: 'Purchased' }, ...done.map((a) => ({ d: a.completedAt, t: `Completed: ${a.title}` })),
    ...(i.returnDeadline ? [{ d: i.returnDeadline, t: 'Return deadline' }] : []), ...(i.warrantyEnd ? [{ d: i.warrantyEnd, t: 'Warranty ends' }] : [])].sort((a, b) => new Date(a.d) - new Date(b.d))
  const del = async () => { if (confirm(`Delete “${i.name}”?`)) { await api.remove(i.id); go('dash') } }
  return <main>
    <a className="label back" onClick={() => go('dash')}>← Inventory</a>
    <div className="row top"><div><span className="label">{i.category}</span><h1 className="small">{i.name}</h1></div><Chip s={i.status} /></div>
    {err && <p className="error">{err}</p>}
    <div className="two">
      <section><h2><span className="num">01 —</span> Dates</h2><dl>
        <dt>Purchased</dt><dd>{fmt(i.purchaseDate)}</dd><dt>Return deadline</dt><dd>{fmt(i.returnDeadline)}</dd><dt>Warranty ends</dt><dd>{fmt(i.warrantyEnd)}</dd>
        <dt>Receipt</dt><dd>{i.receiptRef || '—'}</dd><dt>Notes</dt><dd>{i.notes || '—'}</dd></dl>
        <p className="muted">{when(i.status)}.</p>
        <div className="row"><button className="btn" onClick={() => go('form', i.id)}>Edit</button>
          <button className="btn yellow" onClick={() => run(api.resolve(i.id))}>{i.resolved ? 'Reopen' : 'Record outcome: resolve'}</button>
          <button className="btn danger" onClick={del}>Delete</button></div></section>
      <section><h2><span className="num">02 —</span> Next steps</h2>
        {!pending.length && <p className="muted">Nothing pending.</p>}
        <ul className="checks">{pending.map((a) => <li key={a.id}><input type="checkbox" onChange={() => run(api.toggle(a.id, true))} /><span>{a.title}</span><button className="x" onClick={() => run(api.removeAction(a.id))}>×</button></li>)}</ul>
        <form className="row" onSubmit={(e) => { e.preventDefault(); if (t.trim()) { run(api.addAction(i.id, t)); setT('') } }}>
          <input placeholder="Add action: contact seller, arrange repair…" value={t} onChange={(e) => setT(e.target.value)} /><button className="btn">Add</button></form>
        <h2 className="mt"><span className="num">03 —</span> Completed</h2>
        <ul className="checks done">{done.map((a) => <li key={a.id}><input type="checkbox" checked onChange={() => run(api.toggle(a.id, false))} /><span>{a.title}</span><em>{fmt(a.completedAt)}</em></li>)}</ul></section></div>
    <section><h2><span className="num">04 —</span> History</h2><ol className="timeline">{events.map((e, k) => <li key={k}><span className="label">{fmt(e.d)}</span>{e.t}</li>)}</ol></section></main>
}
