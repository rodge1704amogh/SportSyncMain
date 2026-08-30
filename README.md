# 🏟 SportSync

**A multi-role sports venue booking platform** — book turfs and courts, train with verified coaches, compete in tournaments, and run the whole network from an admin control room. Built with **Java 17 + JavaFX + Maven** in a strict **Model–DAO–Controller–View** architecture, with **optional Google Firestore cloud persistence** (the app runs fully offline without it).

> College mini-project. No backend server required — persistence is pluggable: Firestore when configured, an in-memory DAO layer when not.

---

## 1. What SportSync does

Four role-based portals, one platform:

| Portal | What they do |
|---|---|
| 🎮 **Player** | Discover venues, book slots with live pricing, pay via demo checkout, carry a digital pass, browse & register for tournaments, raise support tickets, host their own cups |
| 🎓 **Coach** | Console with session command center, student progress tracking, weekly availability, earnings & payouts, KYC verification submission, help desk, tournament organizing |
| 🏟 **Partner** (venue owner) | Console with venue manager, incoming booking pipeline, slot heatmap, pricing rules, revenue & payouts, venue onboarding, help desk, tournament hosting |
| 🛡 **Admin** | Control room with live overview (real Firestore counts), users & roles, listings approval, bookings & payments, platform analytics, support queue, and a **verification desk** that reviews coach KYC + partner onboarding applications field-by-field |

### Cross-role workflows (the heart of the system)
1. **Verification loop** — Coach submits KYC / Partner submits onboarding → lands in Firestore `verifications` → admin reviews the full application form → Approve/Reject.
2. **Support loop** — Any role raises a ticket → same Firestore `support_tickets` queue → admin resolves → raiser sees RESOLVED live.
3. **Tournament network** — Any role publishes a cup → visible instantly in every console and in the player Tournaments browser.

---

## 2. Tech stack

- **Java 17**, **JavaFX 17** (single-Stage scene-swap navigation)
- **Maven** (`javafx-maven-plugin`)
- **Google Firestore** via Firebase Admin SDK — *optional*, DAO layer only
- Zero HTML/CSS/JS — pure JavaFX styling (inline styles + one PremiumUI design system, GitHub-dark theme)

## 3. Architecture

```
com.sport
├── model/        POJOs: PlayerModel, BookingModel, CoachModel, BusinessModel,
│                 AdminModel, SupportModel, VerificationModel, TournamentModel
├── dao/          Data layer ONLY. Per feature: in-memory DAO + Firestore DAO
│                 (dual-write, cloud-first reads) + FirebaseService bootstrap
├── controller/   Business logic: PlayerController (+BookingController),
│                 CoachController, BusinessController, AdminController,
│                 SupportController, VerificationController, TournamentController
└── view/         JavaFX screens per role package (Homepage, PlayerView,
                  CoachView, BusinessView, AdminView, Shared)
```

**Design patterns**
- **DAO pattern** with two implementations per entity (in-memory + Firestore) behind one interface — persistence is swappable
- **Singleton-style bootstrap** (`FirebaseService.initialize()`, gated by `SPORTSYNC_FIREBASE_CONFIG`)
- **Session object** (`AppSession`) + **role guards** (`AuthGuard.require*Access()`)
- **Template shells** (`CoachMainLayout`, `PartnerMainLayout`, `AdminMainLayout`) — persistent sidebar consoles hosting embeddable page views

### Firestore collections (document ID = email / generated ID)

| Collection | Written by | Read by |
|---|---|---|
| `players`, `coaches`, `businesses`, `admins` | respective portals | admin console |
| `bookings` | player checkout | player, partner view, admin analytics |
| `support_tickets` | all roles (ID `SUP-XXXXX`) | admin queue + raiser's desk |
| `verifications` | coach KYC / partner onboarding | admin verification desk |
| `tournaments` | all roles (ID `TRN-XXXXX`) | every console + player browser |

## 4. Getting started

### Prerequisites
- JDK 17+, Maven 3.8+

### Build
```bash
cd sync
mvn clean compile
```

### Run — offline mode (no cloud, works out of the box)
```bash
cd sync
mvn javafx:run
```
Console will print `Firebase not configured. Using local demo DAO data.` — all features work against the in-memory DAO; data resets on exit.

### Run — with Firestore (optional)
1. Firebase Console → Project settings → Service accounts → **Generate new private key** → save the JSON (e.g. `~/Downloads/firebase-service-account.json`)
2. ```bash
   export SPORTSYNC_FIREBASE_CONFIG="$HOME/Downloads/firebase-service-account.json"
   cd sync && mvn javafx:run
   ```
Console prints `Firebase Firestore connected successfully.` — all writes/reads now hit Firestore.

## 5. Demo accounts (password for all: `password123`)

| Role | Email |
|---|---|
| Player | `aarav@example.com` |
| Coach | `abhishek@coach.com` |
| Partner | `rajesh@turfarena.com` |
| Admin | `admin@sportsync.com` |

## 6. Five-minute demo walkthrough

| ⏱ | Step | What to show |
|---|---|---|
| 0:00 | Launch (`mvn javafx:run`) | Intro onboarding slides → Next / Skip / Get Started → homepage |
| 0:20 | **Player** login | Dashboard live stats → Explore → open Turf Arena Baner → pick date/slot (evening peak pricing!) → duration → live total → Secure Checkout → Pay → **digital pass with booking ID** |
| 1:20 | My Bookings | Premium bookings desk, stat cards, Pay Now / View Pass |
| 1:40 | **Coach** login | Console sidebar → Session Center → Students → Earnings → **KYC form → Submit** |
| 2:20 | **Partner** login | Console → Venue Manager → Incoming Bookings → **Venue Onboarding → Submit** → 🏆 Organize Tournament → **Publish cup** |
| 3:00 | **Admin** login | Control-room overview (**live Firestore counts**) → **Verification Desk**: open the coach KYC → full application field-by-field → **Approve**; same for partner application |
| 3:50 | Support Requests | Tickets from all roles tagged (PLAYER/COACH/PARTNER) → hit **↻ Refresh** → resolve one |
| 4:15 | Back as **Player** | Tournaments page → the cup the partner published is live → Register Team → Help & Support → earlier ticket shows **RESOLVED** |
| 4:45 | Wrap | Homepage → ☰ menu shows role-aware items per login |

## 7. Team & contributions

| Module | Owner (GitHub) |
|---|---|
| Player portal — discovery, booking + payment flow, passes, tournaments browser | @rodge1704amogh |
| Admin console — control room, approvals, verification desk, analytics | @Suraj-M |
| Partner console — venues, bookings, slots, pricing, revenue | @Suraj-J |
| Coach console — sessions, students, availability, earnings, KYC | @Kunal |

**Workflow:** feature branches → PRs into `development` → final release PR `development → main`.

## 8. Notes for evaluators

- No backend was required/instructed; Firestore integration is an optional extra fully isolated in the DAO layer — remove the env var and the app still runs completely.
- Every list page you'll see reads **live data** through controllers (no hardcoded table rows on data pages).
- The payment gateway is a demo — no real money moves.
