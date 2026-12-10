# Walk a living — Lekgalong Free Application & Internet Service

**Walk a living** is a free, low-data, offline-first Android application designed for community members in Lekgalong, Rustenburg. The app turns the daily steps people already walk into points that can be redeemed for internet and document services (printing, copying, scanning, typing, Wi-Fi hours) or donated to a Community Printing Pot to support those who cannot afford them. 

Application help and guidance at the Lekgalong Help Desk is **ALWAYS 100% FREE** and never requires points.

---

## 🏗️ Architecture & Dual Product Flavors

The project is built as a single Gradle codebase configured with two distinct product flavor variants:

1. **`customer` Variant (`.customer`)**:
   - **App Name**: `Walk a living`
   - **Target Audience**: Community members.
   - **Features Included**: Daily step tracking ring, health wellbeing panel, points balance, service voucher redemption, points donation to Community Pot, free application help requests via WhatsApp, read-only application intake windows, and privacy consent management.
   - **Privacy & Safety Exclusions**: Contains **zero** helper screens, applicant queues, attendance stats, community total counters, or pot budget settings.

2. **`helper` Variant (`.helper`)**:
   - **App Name**: `Walk a living Helper`
   - **Target Audience**: Help Desk volunteer / Manager (his father).
   - **Features Included**: Applicant queue manager, status workflow tracking (`Requested` -> `Booked` -> `In progress` -> `Printed` -> `Submitted`), slot attendance & no-show rate calculation, prefilled WhatsApp/SMS appointment reminders, intake window manager, SHA-256 Base32 code verification scanner (7-day expiry & duplicate code protection), pot rate settings, and aggregated pilot summary report exporter.
   - **Security & Protection**:
     - **PIN Protection**: 4–6 digit PIN required on launch, hashed with SHA-256 and a 16-byte random salt. 3 failed attempts result in a 60-second lockout.
     - **Auto-Lock**: Automatically locks when the app remains in the background for more than 2 minutes.
     - **Screenshot Blocking**: Enforces `FLAG_SECURE` on the window to prevent screenshots and screen recordings.
     - **Encrypted Storage**: Uses `EncryptedSharedPreferences` for local data persistence and excludes backups (`allowBackup="false"`).
   - **Exclusions**: Has **no** step counter hardware listeners, health panel, or points earning logic.

---

## 🛠️ What is Simulated (Prototype-Level Implementations)

1. **Demo Step Manual Entry**:
   - Located behind the `AppConfig.ENABLE_DEMO_MANUAL_ENTRY` build flag.
   - Allows manually entering steps (1 to 30,000) for testing on emulators or non-step-sensor devices.
   - Accompanied by a mandatory disclaimer at all times:
     > *"Manual step entry is for demonstration purposes only and will not be how the real app works. The real app only uses the step data given by your phone's step counter."*
   - Manual entries are tagged as `"Demo"`.
   - Includes testing buttons `"Simulate next day"` (testing daily reset) and `"Simulate phone restart"` (testing baseline recovery).

2. **Shared Secret Code Verification**:
   - Codes are generated and verified locally using a prototype shared secret string (`AppConfig.SECRET = "LEKGALONG_PILOT_2026_SECRET"`).
   - Voucher and donation codes are generated with a 4-character SHA-256 Base32 checksum using the custom 32-character alphabet (`ABCDEFGHJKLMNPQRSTUVWXYZ23456789`) formatted in groups of 4 (e.g., `PR05 312K 7QD9 XA2`).
   - *Note*: Intended for trusted local trial builds. Production deployment requires server-side validation.

3. **Serverless Application Help & WhatsApp Requests**:
   - "Get Help" requests create a prefilled WhatsApp message (`https://wa.me/`) addressed to the helper's number configured in `AppConfig.HELPER_WHATSAPP_NUMBER`.
   - No central server or cloud database required.

---

## ✅ Comprehensive Test Checklist

Use this checklist to verify all features across customer and helper builds:

### 1. Privacy, Consent & Permissions
- [ ] **Consent Modal**: App presents consent choices on first launch before reading steps.
- [ ] **Permission Request**: Requests `android.permission.ACTIVITY_RECOGNITION` after consent.
- [ ] **Delete All Data / Withdraw Consent**: Selecting "Withdraw consent & delete all data" clears local state, stops step listeners, and resets the app.
- [ ] **No ID / Document Storage**: Verifies that no identity document numbers, marks, or personal documents are requested or stored anywhere in the app.

### 2. Step Counting, Points & Reset
- [ ] **Real Hardware Counter**: Steps come strictly from `Sensor.TYPE_STEP_COUNTER` on physical devices.
- [ ] **Points Ratio**: 100 steps = 1 point, capped at 20,000 steps (max 200 points per day).
- [ ] **Step Ring & Balance**: Ring accurately fills toward the 10,000 daily goal and updates the points balance pill.
- [ ] **Daily Reset**: Changing the local date resets today's step display to 0, sets a new sensor baseline, finalises yesterday's record, and preserves the total points balance.
- [ ] **Phone Restart Recovery**: If raw sensor reading drops below the baseline (reboot), today's accumulated steps are preserved and baseline is re-established.
- [ ] **Missed Days**: Gaps > 1 day mark missed dates as estimated (`isEstimated = true`).

### 3. Services & Voucher Redemption
- [ ] **`services.json` Loading**: Services load dynamically from assets with name, unit, points per unit, and daily limit.
- [ ] **Always Free Notice**: Displays banner: *"Application help and advice is ALWAYS FREE and is never redeemed with points."*
- [ ] **Single Deduction**: Points are deducted **once** when a voucher is created.
- [ ] **Daily Limit Protection**: Attempting to redeem more units than `dailyLimitPerPerson` blocks redemption and displays a warning toast.
- [ ] **Voucher Code Format**: Code displays in large text grouped in 4s (e.g., `PR05 312K 7QD9 XA2`) with a "Copy Code" button and mandatory text: *"Redeemable while resources last. Points have no cash value."*
- [ ] **Voucher History**: Displays active vouchers showing issue date and 7-day expiry date.

### 4. Community Pot & Donations
- [ ] **Donation Explanation**: Displays text: *"Your steps can help pay for printing and internet for people who cannot afford it."*
- [ ] **Donation Buttons**: Donating 25, 50, or 100 points deducts points **once**, updates personal contribution, and generates a Base32 donation code (e.g., `D050 312K 7QD9 XA2`).
- [ ] **Send to Helper WhatsApp**: "Send to helper" opens prefilled WhatsApp message addressed to helper containing the donation code.
- [ ] **"My Contribution" Stats**: Displays points donated, steps donated, and funded pages (400 steps = 1 page). Community totals are excluded from customer build.

### 5. Get Help Request Form
- [ ] **Get Help Form**: Short form collects First name, What help is needed, Target institution/employer, Deadline date, Preferred contact, and optional Guardian contact.
- [ ] **WhatsApp Integration**: "Send request" saves a local copy and opens a prefilled WhatsApp message to the helper.

### 6. Application Windows & Calendar
- [ ] **`windows.json` Loading**: Reads May, June, July intake dates from assets.
- [ ] **Next Window Countdown**: Prominently displays days until the next closing intake window.

### 7. Helper Variant & Protection
- [ ] **PIN Setup & Authentication**: Prompts for 4–6 digit PIN creation on first run; requires PIN on launch.
- [ ] **PIN Lockout**: 3 incorrect PIN entries lock the helper app for 60 seconds.
- [ ] **Background Auto-Lock**: App auto-locks after remaining in the background for > 2 minutes.
- [ ] **Screenshot Blocking**: `FLAG_SECURE` blocks screenshots and screen recordings in the helper variant.
- [ ] **Encrypted Storage**: Helper data saved via `EncryptedSharedPreferences`; backups disabled in manifest (`allowBackup="false"`).
- [ ] **Code Verification**: SHA-256 Base32 verifier validates customer codes, enforcing 7-day expiry and rejecting duplicate used codes.
- [ ] **Applicant Queue & Attendance**: Manages status workflow (`Requested` -> `Booked` -> `In progress` -> `Printed` -> `Submitted`), tracks attendance/no-show rates, and launches WhatsApp/SMS reminders.
- [ ] **Pilot Summary Exporter**: Exports aggregated plain text report with zero personal details.

### 8. Offline Usability & Accessibility
- [ ] **100% Offline Use**: All functions work without an internet connection or external server.
- [ ] **Dark Mode Theme**: Default dark theme with high-contrast text and 48dp+ touch targets for optimal accessibility.

---

## 🚀 Building & Running

### Build Variants
- **Customer App**: `./gradlew app:assembleCustomerDebug`
- **Helper App**: `./gradlew app:assembleHelperDebug`

### Running Unit Tests
- `./gradlew test`
