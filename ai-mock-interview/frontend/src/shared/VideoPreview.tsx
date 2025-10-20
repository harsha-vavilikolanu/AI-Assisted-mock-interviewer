import { useEffect, useRef } from 'react'

export default function VideoPreview() {
  const videoRef = useRef<HTMLVideoElement | null>(null)
  useEffect(() => {
    (async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false })
        if (videoRef.current) videoRef.current.srcObject = stream
      } catch (e) {
        // ignore
      }
    })()
    return () => {
      const tracks = (videoRef.current?.srcObject as MediaStream | undefined)?.getTracks() || []
      tracks.forEach(t => t.stop())
    }
  }, [])

  return (
    <video ref={videoRef} autoPlay playsInline style={{ width: '100%', background: '#000', borderRadius: 8 }} />
  )
}
