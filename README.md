# 🌷 FocusMitra — Your Day. Your Goals. Your Progress.

<p align="center">
&#x20; <strong>Your AI-Powered Study, Career & Life Companion</strong>
</p>

<p align="center">
&#x20; Plan smarter • Learn consistently • Track progress • Grow every day
</p>

---

## 📌 About FocusMitra

**FocusMitra** is an AI-powered personal productivity and planning application designed to help students manage their academics, career preparation, personal goals, and everyday routines in one place.

Students often struggle to balance college, assignments, examinations, coding practice, internships, projects, and personal responsibilities. FocusMitra aims to simplify this by providing an intelligent, personalised daily planning experience.

Instead of simply creating a to-do list, FocusMitra helps users organise their entire day, estimate the time required for learning activities, monitor actual progress, identify distractions, and make better decisions about how they spend their time.

The goal is simple:

**To help students become more organised, consistent, productive, and confident about their future.**

---

## 🎯 Project Objectives

- Create personalised daily schedules based on individual routines and goals.
- Help students balance academics and career preparation.
- Make study planning more structured and manageable.
- Support consistent learning through topic-wise study plans.
- Track actual focus time and productivity.
- Understand how time is spent throughout the day.
- Provide AI-powered recommendations and daily reflections.
- Encourage continuous improvement through meaningful progress insights.

---

## ✨ Key Features

### 🏠 1. Home Dashboard

A personalised overview of the user's day.

- Personalised welcome and date.
- Today's priorities and activities.
- Daily goal progress.
- Upcoming tasks.
- Study and productivity summaries.
- Pending activities.
- AI-powered recommendations.

### 🕒 2. My Day — Intelligent Daily Planner

The central feature of FocusMitra.

- Complete 24-hour daily timeline.
- Daily and weekly date selection.
- AI-generated schedule suggestions.
- Editable activity blocks.
- Add, edit, delete, and reschedule activities.
- Planned versus actual activity duration.
- Focus and distraction tracking.
- Learning, revision, coding, college, breaks, and personal activity categories.
- Manual time logging.
- Focus timer and activity check-ins.

**Intelligent scheduling:** The AI can break a learning task into smaller activities such as watching a lecture, preparing notes, practising problems, and revising. Users review and approve the proposed schedule before it is saved.

### 📚 3. Study Planner

A structured space for academic and technical learning.

- Subject-wise study organisation.
- Topic tracking.
- Learning sessions.
- Assignment management.
- Revision planning.
- Lecture and resource tracking.
- Coding practice.
- Project planning.
- Study progress monitoring.

### 🤖 4. AI Assistant

An intelligent assistant designed to support students throughout their learning and productivity journey.

- Daily schedule recommendations.
- Study planning assistance.
- Learning time estimation.
- Goal breakdown.
- Revision suggestions.
- Productivity insights.
- Career preparation guidance.
- Context-aware assistance based on available user information.

### 📊 5. Analytics

Understand productivity through actual activity records.

- Daily, weekly, monthly, and yearly summaries.
- Total focus time.
- Distraction tracking.
- Planned versus actual study time.
- Completed and pending activities.
- Subject-wise progress.
- Goal completion.
- Productivity trends.
- Time distribution insights.

### 🌙 6. Daily Review

Reflect on the day and improve tomorrow.

- Daily reflection questions.
- Completed and incomplete task review.
- Distraction identification.
- Productivity feedback.
- AI-generated daily conclusions.
- Suggestions for the next day.
- Review history.

### ⚙️ 7. Profile & Settings

Personalise the application.

- Personal and academic profile.
- College and routine details.
- Study preferences.
- Career goals.
- Theme settings.
- Light and dark modes.
- Account settings.

---

## 🛠️ Technology Stack

The project uses the following technologies, subject to the existing implementation and configured integrations.

| Technology                             | Purpose                            |
| -------------------------------------- | ---------------------------------- |
| React                                  | Frontend development               |
| TypeScript                             | Type-safe application development  |
| Tailwind CSS / existing styling system | Responsive UI                      |
| Firebase Authentication                | User authentication                |
| Cloud Firestore                        | Data storage                       |
| Google Gemini API                      | AI-powered assistance and planning |
| Progressive Web App (PWA)              | Installable web application        |
| Git & GitHub                           | Version control and collaboration  |

Additional integrations, such as Google Calendar, can be enabled when their required authentication and configuration are completed.

---

## 🏗️ Application Architecture

FocusMitra follows a modular application structure.

```text
FocusMitra/
│
├── public/
│   ├── icons/
│   ├── manifest.json
│   └── assets/
│
├── src/
│   ├── components/
│   │   ├── common/
│   │   ├── navigation/
│   │   ├── dashboard/
│   │   ├── schedule/
│   │   └── analytics/
│   │
│   ├── pages/
│   │   ├── Home/
│   │   ├── MyDay/
│   │   ├── StudyPlanner/
│   │   ├── Analytics/
│   │   └── ProfileSettings/
│   │
│   ├── services/
│   │   ├── firebase/
│   │   ├── ai/
│   │   └── calendar/
│   │
│   ├── hooks/
│   ├── contexts/
│   ├── utils/
│   ├── types/
│   └── App.tsx
│
├── .env.example
├── .gitignore
├── package.json
└── README.md
```

*Note: This is the intended logical structure. The actual folder names may differ depending on the current implementation.*

---

## 🚀 Getting Started

Follow these instructions to run FocusMitra locally.

### Prerequisites

Install the following:

- Node.js (compatible with the project's dependencies).
- npm.
- Git.
- A code editor such as Visual Studio Code.

### 1. Clone the repository

```bash
git clone https://github.com/YOUR-GITHUB-USERNAME/focusmitra.git
```

### 2. Navigate to the project directory

```bash
cd focusmitra
```

### 3. Install dependencies

```bash
npm install
```

### 4. Configure environment variables

Create a `.env` file in the project root using the variables documented in `.env.example`.

Example:

```env
VITE_FIREBASE_API_KEY=your_firebase_api_key
VITE_FIREBASE_AUTH_DOMAIN=your_firebase_auth_domain
VITE_FIREBASE_PROJECT_ID=your_firebase_project_id
```

Add only the configuration variables actually required by the project.

**Security:** Never commit private API keys, service account credentials, or other secrets to GitHub. Gemini API credentials must be handled through an appropriate secure server-side integration.

### 5. Start the development server

```bash
npm run dev
```

Open the local URL displayed in your terminal.

### 6. Create a production build

```bash
npm run build
```

---

## 🔐 Security & Privacy

FocusMitra is designed with user data protection in mind.

- Secure authentication.
- User-specific data access.
- Protected database operations.
- Environment-based configuration.
- Secure handling of AI credentials.
- No plain-text password storage.
- Appropriate access controls for personal information.

Never expose private credentials in public repositories.

---

## 📱 Mobile Experience

FocusMitra is designed with a mobile-first approach.

The interface aims to support:

- Android smartphones.
- iPhones.
- Tablets.
- Desktop and laptop screens.

The application is intended to support Progressive Web App installation where configured, allowing users to access it from their phone's home screen without requiring a Play Store listing.

---

## 🎨 Design Philosophy

FocusMitra uses a soft, friendly, pastel-inspired interface to make daily planning comfortable and engaging.

| Colour       | Meaning                     |
| ------------ | --------------------------- |
| 🌸 Pink      | Learning and study          |
| 🌿 Green     | Progress and success        |
| 💛 Yellow    | Highlights and achievements |
| 💜 Lavender  | AI and planning             |
| 🍑 Peach     | Breaks and rest             |
| 🩵 Soft blue | Information and schedules   |

The design focuses on simplicity, accessibility, readability, and a distraction-free experience.

---

## 🗺️ Development Roadmap

The following roadmap describes the intended development milestones. Items should be marked complete only after implementation and testing.

- [ ] Complete authentication and onboarding.
- [ ] Complete personalised Home dashboard.
- [ ] Complete 24-hour My Day timeline.
- [ ] Implement AI schedule generation and approval.
- [ ] Complete Study Planner.
- [ ] Complete Gemini AI Assistant.
- [ ] Complete focus timer and manual time tracking.
- [ ] Complete Analytics and productivity insights.
- [ ] Complete Daily Review.
- [ ] Complete Profile and Settings.
- [ ] Verify Firebase persistence and security rules.
- [ ] Complete responsive mobile experience.
- [ ] Verify PWA installation.
- [ ] Perform end-to-end testing.
- [ ] Deploy a stable production version.

---

## 🔮 Future Enhancements

Potential improvements include:

- Google Calendar synchronisation.
- Smart notifications and reminders.
- Advanced study recommendations.
- More detailed productivity reports.
- Improved learning analytics.
- Habit and consistency tracking.
- Personalised weekly and monthly planning.
- Additional AI-powered learning workflows.

---

## 👩‍💻 Developer

**Developed by:** Seetha Bindusree

B.Tech — Computer Science and Engineering

**Project:** FocusMitra

**GitHub:** [Your GitHub Profile](https://github.com/YOUR-GITHUB-USERNAME)

---

## 🤝 Contributions

Suggestions, feedback, and improvements are welcome.

If you would like to contribute:

1. Fork the repository.
2. Create a feature branch.
3. Make your changes.
4. Test your implementation.
5. Submit a pull request with a clear description.

---

## 📄 License

A license has not yet been selected for this project.

Until a license is added, all rights are reserved by the copyright holder. Please do not assume that the source code is available for reuse or redistribution.

---

<p align="center">   <strong>🌷 FocusMitra — Make Every Day Count.</strong> </p>
<p align="center">   Your day. Your goals. Your progress. </p>
