# PresScan

Upload a photo of a prescription and get its key details as text.

**Live app:** https://pres-scan.vercel.app/

> **Demo only.** Use made-up prescriptions. Images are sent to Google's Gemini API, and on the free tier Google may use them to improve its products, with possible human review. Results can be wrong, so always check them against the original. This is not a medical device.

The backend runs on a free Render instance that sleeps when idle, so the first request can take a minute or more.

## Features

- Upload a JPG or PNG up to 10 MB, by file picker or drag and drop
- Reads printed or handwritten prescriptions using Gemini
- Shows patient name, medication, dosage and frequency beside the uploaded image
- Works on phones and laptops
- Health check endpoint and request time logging

## Tech stack

| Part | Technology | Hosting |
|---|---|---|
| Frontend | React 18, Vite | Vercel |
| Backend | Java 17, Spring Boot 3.5, Docker | Render |
| AI | Google Gemini (`gemini-3.5-flash-lite`) | Google AI Studio |

## How it works

```
React app -> POST /upload -> Spring Boot -> Gemini -> JSON -> React app
```

## Project structure

```
prescription-scanner/
  backend/
    Dockerfile
    src/main/java/com/prescription/backend/
      controller/PrescriptionController.java
      service/GeminiService.java
  frontend/
    src/App.jsx
    src/api.js
```

## Run locally

You need Java 17, Maven, Node.js and a Gemini API key from https://aistudio.google.com.

```bash
git clone https://github.com/traybug23/pres-scan
cd pres-scan/prescription-scanner/backend
export GEMINI_API_KEY="your-key"
mvn spring-boot:run
```

The backend runs on `http://localhost:8081`. In a second terminal, from the repository root:

```bash
cd prescription-scanner/frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## API

### `POST /upload`

`multipart/form-data` with the image in the `image` field.

Example response:

```json
{
  "patient_name": "Sample Patient",
  "medication": "Paracetamol; Azithromycin",
  "dosage": "500mg; 250mg",
  "frequency": "twice daily; once daily"
}
```

Values can be `null` or `"not stated"`. Failures return HTTP 500 with `{"error": "Internal server error"}`.

### `GET /health`

Returns `Welcome to DocWriting Scan!`

## Deployment

**Backend (Render):** Docker web service with root directory `prescription-scanner/backend`, health check path `/health`, and these variables:

- `GEMINI_API_KEY`
- `SERVER_PORT=10000`

**Frontend (Vercel):** Vite project with root directory `prescription-scanner/frontend` and this variable:

- `VITE_API_URL`: the Render backend address, without a trailing slash

## Limitations and future work

- No login or rate limiting
- No stored patient history
- Return medicines as a list instead of joined text
- Editable results, and camera-first capture on phones