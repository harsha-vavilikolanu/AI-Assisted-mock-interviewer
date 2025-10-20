type OnResult = (text: string) => void

export default function useSpeech() {
  const synth = window.speechSynthesis
  const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition
  let recognition: any = null

  const ttsSpeak = (text: string) => {
    if (!synth) return
    const u = new SpeechSynthesisUtterance(text)
    u.lang = 'en-US'
    synth.speak(u)
  }

  const startRecognition = (onResult: OnResult) => {
    if (!SpeechRecognition) return
    recognition = new SpeechRecognition()
    recognition.lang = 'en-US'
    recognition.continuous = false
    recognition.interimResults = false
    recognition.onresult = (e: any) => {
      const text = e.results?.[0]?.[0]?.transcript || ''
      if (text) onResult(text)
    }
    recognition.start()
    setRecognizing(true)
  }

  const stopRecognition = () => {
    if (recognition) recognition.stop()
    setRecognizing(false)
  }

  let recognizing = false
  const setRecognizing = (v: boolean) => { recognizing = v }

  return {
    speaking: false,
    recognizing,
    startRecognition,
    stopRecognition,
    ttsSpeak
  }
}
