# Mobile redesign comparison

## Baseline

The app in `mobile/` is an Android application built with Kotlin and Jetpack Compose. It already has five bottom tabs, Plus Jakarta Sans, a Haze-backed floating navigation bar, skeleton loading states, pull-to-refresh, attendance history, leave request sheets, face/liveness capture, secure payslip screens, and `FLAG_SECURE` for sensitive content.

`docs/DESIGN.md` describes the same five-tab HRIS experience but specifies Flutter widgets and adds a mint ambient canvas, Liquid Glass surfaces, press feedback, swipe navigation, stronger incomplete-attendance cues, payslip amount masking, and copy-to-clipboard contact rows. Its framework-specific examples cannot be copied into this native app directly. `MASTER.md` records Kotlin/Compose as the mobile architecture, so this copy adapts the visual and interaction requirements to Compose while leaving API and attendance flows intact.

## Changes in this copy

- Assigned the test clone its own Android application ID, `id.albahjah.hris.redesign.r8k4` (debug suffix `.debug`), and launcher name `HRIS Redesign Test`. The Kotlin namespace remains `id.albahjah.hris` for source-package compatibility. This ID is for installing the redesign separately and does not by itself enable production Play Integrity or backend authorization.
- Applied the mint ambient canvas and emerald/ink tokens to the primary tabs; cards now use translucent white fills, specular borders, soft shadows, and 24dp corners.
- Kept real blur confined to the floating navigation dock. Scrollable cards use translucent fills only.
- Added horizontal pager navigation, dock finger scrubbing, animated active-tab icon sizing, selection haptics, and a reusable press-scale/ripple/haptic wrapper for quick-access tiles.
- Added the requested 120dp minimum clearance below scrollable tab content.
- Formatted the Beranda name in title case and applied tabular numeral features to app typography.
- Added collapsing glass headers, staggered row reveals, shimmer loading placeholders, and an animated live-attendance indicator.
- Highlighted attendance rows with a clock-in but no clock-out in amber and labeled them `Belum pulang`; the attendance CTA also uses a slide action.
- Made a single leave-balance tile use the available full width; empty states and request sheets received the matching motion and translucent treatment.
- Masked payslip amounts by default on the list and detail screens; the detail eye control reveals or masks the hero total and all line items together.
- Made available email and phone rows copyable and routed confirmation through the existing snackbar above the bottom dock; the profile avatar opens a larger preview.
- Added animated biometric camera scan framing and a success icon burst while retaining the existing capture and liveness state flow.
- Kept secure-screen protection active only for the visible Profile and Payslip tabs while moving tabs into a pager.
- Replaced the initial blocking spinner with dashboard-shaped loading placeholders; the active shift duration now refreshes every 30 seconds while the app is in the foreground.
- Removed repeated device and face status rows from Beranda, added a clear heading for HR announcements, and clarified the attendance verification step.
- Added one-tap NIPY copy in Profil so employees can identify their account quickly when contacting SDM.
- Refreshes profile and attendance data when returning from camera verification, so clock-in/out and face enrollment appear immediately.
- Rebuilt the Beranda attendance card as a clear work-status hero: high-contrast daily summary, explicit shift state, compact clock-in/out metrics, live duration, work location, and an action tied to the existing attendance flow. Cuti/izin days receive their own heading, and verification guidance only appears when an action is available.
- Added a Compose shared-bounds transition between an announcement attachment preview and its full-screen viewer. The matching attachment preview grows into the viewer and transitions back when closed; the existing API loading and PDF/image rendering are unchanged.

## Preserved behavior and remaining design gaps

The copy retains the existing repository, auth/session handling, secure screen behavior, attendance and liveness capture flow, leave APIs, and navigation contracts. The redesign does not change API contracts, mobile DTOs, or business rules.

Geofence preview remains intentionally deferred: the read-only API review confirms the attendance challenge returns only its ID, nonce, expiry, and liveness action; it contains no radius or geofence result. The server decides location eligibility during attendance submission, so the UI does not invent a distance or WFA bypass result. The biometric screen adds scan framing and a success animation around the existing outcome; it does not change liveness decisions.

This is a source-level review only. No Android build, device preview, or tests were run for this update.
