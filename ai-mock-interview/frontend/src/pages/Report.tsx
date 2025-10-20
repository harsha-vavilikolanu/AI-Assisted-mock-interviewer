import { useEffect, useState } from 'react'

const backend = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080'

export default function Report() {
  const sessionId = sessionStorage.getItem('sessionId') || ''
  const [report, setReport] = useState<any>(null)

  useEffect(() => {
    (async () => {
      const params = new URLSearchParams({ sessionId })
      const res = await fetch(`${backend}/api/report?${params.toString()}`)
      setReport(await res.json())
    })()
  }, [sessionId])

  if (!report) return <div style={{ padding: 24 }}>Loading…</div>

  return (
    <div style={{ maxWidth: 720, margin: '24px auto' }}>
      <h1>Performance Report</h1>
      <div>Session: {report.sessionId}</div>
      <div>Score: {report.score}</div>
      <h3>Strengths</h3>
      <ul>
        {report.strengths?.map((s: string, i: number) => <li key={i}>{s}</li>)}
      </ul>
      <h3>Improvements</h3>
      <ul>
        {report.improvements?.map((s: string, i: number) => <li key={i}>{s}</li>)}
      </ul>
    </div>
  )
}
