# 📄 ProfResumeBuilder

A full-stack professional resume builder with user accounts, multiple templates, PDF & Word export, and ATS scoring.

**Stack:** Spring Boot 3.2 · MongoDB Atlas · React 18 + Vite · Docker (single container)

---

## ✨ Features

### Phase 1 — Design
- 5 resume templates: Modern, Executive, Creative, Minimal, ATS Safe
- 12 colour presets + custom colour picker
- 6 font pairs · Font size scale · Page size (A4 / Letter / Legal)
- Compact / Standard / Comfortable margin presets
- Live preview panel — updates in real-time as you type

### Phase 2 — User Accounts
- Email + password registration and login
- Google OAuth sign-in
- JWT authentication (24-hour sessions)
- Dashboard with all your resumes — completeness bars, edit, delete
- Every resume is linked to your account

### Phase 3 — Advanced Export
- PDF export — uses your chosen template, colours, fonts and page size
- Word (.docx) export — ATS-friendly, editable in Microsoft Word
- ATS compatibility score — 10-point checklist with live feedback

---

## 🚀 Quick Start (Local Development)

### 1. Clone and configure
```bash
git clone https://github.com/YOUR_USERNAME/ProfResumeBuilder.git
cd ProfResumeBuilder
cp .env.example .env
# Edit .env with your MongoDB URI and JWT secret
```

### 2. Start the backend
```bash
cd backend
# Windows PowerShell:
$env:MONGODB_URI="your-connection-string"
$env:JWT_SECRET="your-secret-key"
mvn spring-boot:run

# Mac/Linux:
MONGODB_URI="your-connection-string" JWT_SECRET="your-secret" ./mvnw spring-boot:run
```

### 3. Start the frontend
```bash
cd frontend
cp .env.example .env.local
# Add VITE_GOOGLE_CLIENT_ID if using Google Sign-In
npm install
npm run dev
# → http://localhost:3000
```

---

## 🐳 Docker (Single Container)
```bash
docker build -t prof-resume-builder .

docker run -p 8080:8080 \
  -e MONGODB_URI="mongodb+srv://..." \
  -e JWT_SECRET="your-secret-key" \
  -e GOOGLE_CLIENT_ID="optional" \
  prof-resume-builder
```
Open → **http://localhost:8080**

---

## 🌐 Deploy to Render.com

1. Push code to GitHub
2. Render → New Web Service → Connect GitHub repo
3. Set **Runtime: Docker**, **Dockerfile Path: ./backend/Dockerfile**
4. Add environment variables:

| Key | Value |
|-----|-------|
| `MONGODB_URI` | Your Atlas connection string |
| `JWT_SECRET` | A strong random string (32+ chars) |
| `GOOGLE_CLIENT_ID` | Your Google OAuth client ID (optional) |

5. Click **Create Web Service** — deploys in ~5 minutes

---

## 📡 API Endpoints

```
POST   /api/auth/register           Register with email + password
POST   /api/auth/login              Login with email + password
POST   /api/auth/google             Login with Google credential
GET    /api/auth/me                 Get logged-in user profile

POST   /api/resumes                 Create resume
GET    /api/resumes                 Get all resumes (for current user)
GET    /api/resumes/{id}            Get one resume
DELETE /api/resumes/{id}            Delete resume

PUT    /api/resumes/{id}/personal-info
PUT    /api/resumes/{id}/experiences
PUT    /api/resumes/{id}/educations
PUT    /api/resumes/{id}/skills
PUT    /api/resumes/{id}/signature
PUT    /api/resumes/{id}/settings   Template, colours, fonts, page size

GET    /api/resumes/{id}/pdf        Download as PDF
GET    /api/resumes/{id}/docx       Download as Word document
```

---

## 🔐 Security Notes

- Passwords are hashed with BCrypt (strength 12)
- JWT tokens expire after 24 hours
- Each user can only access their own resumes
- Never commit `.env` — it is gitignored
- Change `JWT_SECRET` to a strong random value in production

---

## 📁 Project Structure

```
ProfResumeBuilder/
├── .env                    ← secrets (gitignored)
├── .env.example            ← template
├── .gitignore
├── README.md
├── .github/workflows/ci.yml
├── backend/
│   ├── Dockerfile          ← single container build
│   ├── pom.xml
│   └── src/main/java/com/profresumebuilder/
│       ├── config/         CorsConfig, MongoConfig, SecurityConfig, WebConfig
│       ├── controller/     AuthController, ResumeController, PdfController, FrontendController
│       ├── dto/            AuthDto
│       ├── exception/      GlobalExceptionHandler, ResourceNotFoundException, ValidationException
│       ├── model/          User, Resume, PersonalInfo, Experience, Education, Skill, Signature, ResumeSettings
│       ├── repository/     UserRepository, ResumeRepository
│       ├── security/       JwtUtils, JwtAuthFilter
│       └── service/        AuthService, ResumeService, PdfService, DocxService
└── frontend/
    ├── index.html
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.jsx        ← page router (Auth → Dashboard → Builder)
        ├── auth.js         ← token storage + authFetch
        ├── AuthPage.jsx    ← login / register / Google Sign-In
        ├── Dashboard.jsx   ← resume list, create, edit, delete
        └── App.jsx         ← 7-step resume builder
```
