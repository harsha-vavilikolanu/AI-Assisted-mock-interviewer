import { useEffect, useRef, useState } from 'react'
import VideoPreview from '../shared/VideoPreview'
import useSpeech from '../shared/useSpeech'

const backend = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080'

export default function Interview() {
  const sessionId = sessionStorage.getItem('sessionId') || ''
  const firstQuestion = sessionStorage.getItem('firstQuestion') || 'Introduce yourself'
  const [question, setQuestion] = useState(firstQuestion)
  const [transcript, setTranscript] = useState<string[]>([])
  const timerRef = useRef<number | null>(null)
  const [remaining, setRemaining] = useState(5 * 60)

  const { speaking, recognizing, startRecognition, stopRecognition, ttsSpeak } = useSpeech()

  useEffect(() => {
    if (!sessionId) window.location.href = '/'
  }, [sessionId])

  useEffect(() => {
    ttsSpeak(question)
  }, [question])

  useEffect(() => {
    timerRef.current = window.setInterval(() => setRemaining(r => Math.max(0, r - 1)), 1000)
    return () => { if (timerRef.current) window.clearInterval(timerRef.current) }
  }, [])

  const sendAnswer = async (answer: string) => {
    const res = await fetch(`${backend}/api/interview/next-question`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sessionId, answer, question })
    })
    const data = await res.json()
    setQuestion(data.question)
  }

  const onAnswer = async (speech: string) => {
    setTranscript(t => [...t, speech])
    await sendAnswer(speech)
  }

  const finish = () => {
    const params = new URLSearchParams({ sessionId })
    fetch(`${backend}/api/interview/finish?${params.toString()}`, { method: 'POST' })
      .finally(() => { window.location.href = '/report' })
  }

  return (
    <div style={{ maxWidth: 900, margin: '20px auto', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
      <div>
        <VideoPreview />
        <div style={{ marginTop: 12 }}>
          <div>Time remaining: {Math.floor(remaining/60)}:{String(remaining%60).padStart(2,'0')}</div>
          <button onClick={() => recognizing ? stopRecognition() : startRecognition(onAnswer)}>
            {recognizing ? 'Stop Answer' : 'Answer'}
          </button>
          <button onClick={finish} style={{ marginLeft: 8 }}>Finish</button>
        </div>
      </div>
      <div>
        <h2>Question</h2>
        <p>{question}</p>
        <h3>Transcript</h3>
        <ol>
          {transcript.map((t, i) => (<li key={i}>{t}</li>))}
        </ol>
      </div>
    </div>
  )
}
