# AI Mock Interview

A full-stack mock interview web app with AI interviewer, resume-aware questions, real-time voice interaction, webcam preview, and a post-interview performance report.

## Tech Stack

- Backend: Spring Boot (Java 17)
- Frontend: React + Vite + TypeScript
- Database: MySQL (default)
- AI: Pluggable provider (OpenAI or local simulator)

## Quick Start

1. Prerequisites
- Java 17+
- Node.js 18+
- Docker Desktop

2. Clone and prepare
- Create `.env` from `.env.example` and set values.
- Start DB: `docker compose up -d`

3. Backend
- In `backend/` run: `./mvnw spring-boot:run` (or `mvn spring-boot:run` on Windows)

4. Frontend
- In `frontend/` run: `npm install` then `npm run dev`

5. Open
- Frontend dev server: http://localhost:5173
- Backend: http://localhost:8080/actuator/health

## Environment

See `.env.example`. Backend reads via Spring `application.yml` placeholders.

## Notes

- Voice uses browser Web Speech API with fallback hooks for cloud STT/TTS.
- Webcam preview uses `getUserMedia`.
- After interview, the backend stores transcript, metrics, and feedback in SQL.
