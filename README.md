# Jarvis AI

Voice assistant powered by **LiveKit Agents** and **Google Gemini Realtime**, paired with the **Jarvis AI** Android app (`Jarvis-AI/`).

## Backend Setup

1. Create and activate a virtual environment:
   ```powershell
   python -m venv venv
   .\venv\Scripts\Activate.ps1
   ```
2. Install dependencies:
   ```powershell
   pip install -r requirements.txt
   ```
3. Configure `.env`:
   ```env
   GOOGLE_API_KEY=your_google_api_key
   LIVEKIT_URL=wss://your-project.livekit.cloud
   LIVEKIT_API_KEY=your_livekit_api_key
   LIVEKIT_API_SECRET=your_livekit_api_secret
   ```
4. Run locally:
   ```powershell
   python agent.py dev
   ```
   Or for production / Render:
   ```bash
   python agent.py start
   ```
