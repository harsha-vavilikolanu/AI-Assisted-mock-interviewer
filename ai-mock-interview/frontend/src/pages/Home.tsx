import { useState } from 'react'

const backend = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080'

export default function Home() {
  const [role, setRole] = useState('Java Developer')
  const [candidateName, setCandidateName] = useState('')
  const [file, setFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)

  const uploadResume = async (): Promise<string | undefined> => {
    if (!file) return undefined
    setUploading(true)
    const fd = new FormData()
    fd.append('file', file)
    const res = await fetch(`${backend}/api/upload/resume`, { method: 'POST', body: fd })
    const data = await res.json()
    setUploading(false)
    return data.id || data.filename
  }

  const startInterview = async () => {
    const resumeId = await uploadResume()
    const params = new URLSearchParams({ role, candidateName })
    if (resumeId) params.set('resumeId', String(resumeId))
    const res = await fetch(`${backend}/api/interview/start?${params.toString()}`, { method: 'POST' })
    const data = await res.json()
    const sessionId = data.sessionId
    const firstQuestion = data.firstQuestion
    sessionStorage.setItem('sessionId', sessionId)
    sessionStorage.setItem('firstQuestion', firstQuestion)
    window.location.href = '/interview'
  }

  return (
    <div style={{ maxWidth: 640, margin: '40px auto', display: 'flex', flexDirection: 'column', gap: 12 }}>
      <h1>AI Mock Interview</h1>
      <label>
        Candidate Name
        <input value={candidateName} onChange={e => setCandidateName(e.target.value)} placeholder="Your name" />
      </label>
      <label>
        Select Role
        <select value={role} onChange={e => setRole(e.target.value)}>
          <option>Java Developer</option>
          <option>Data Scientist</option>
          <option>Frontend Engineer</option>
          <option>Backend Engineer</option>
          <option>DevOps Engineer</option>
        </select>
      </label>
      <label>
        Upload Resume (PDF/DOC)
        <input type="file" accept=".pdf,.doc,.docx" onChange={e => setFile(e.target.files?.[0] || null)} />
      </label>
      <button onClick={startInterview} disabled={!candidateName || uploading}>
        {uploading ? 'Uploading…' : 'Start Interview'}
      </button>
    </div>
  )
}
