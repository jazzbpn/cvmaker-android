# Play Store ASO — keyword strategy

Target: rank #1 on Google Play for the **"resume builder / cv maker"** keyword family, first in the US and
the English markets (GB, IN, CA, AU, ZA), then in every language the listing serves.
Package `com.mobotechnology.cvmaker` — "Resume Builder - CV Maker App". Play developer account AI Trendy Apps.

Listing copy is version-controlled under `fastlane/metadata/android/` (39 locales). en-US is the source for the
English variants; `python3 scripts/aso_build_locales.py` derives en-GB/IN/ZA/AU/CA and validates every locale's
30/80/4000 limits. Ship text with `fastlane metadata` (`fastlane metadata_preview` validates without writing);
ship graphics with `fastlane graphics` (replaces the live set per locale — confirm 8 frames per locale first).
Both lanes anchor to the newest production release automatically (`listing_version_code` in the Fastfile) because
the production track carries two releases. The service account key lives at `fastlane/google-play-key.json`
(gitignored); Manage-store-presence on this app was confirmed on 2026-09-03.
Track progress with `python3 scripts/aso_rank_check.py --log` (appends to `docs/aso/rank_history.jsonl`).

## Baseline (measured 2026-09-03)

Live listing, scraped from Play and downloaded through the API:

| Field | Was | Limit | Problem |
|---|---|---|---|
| Title | `Resume Builder - CV Maker App` | 30 | Fine as a keyword carrier (both head terms), but two competitors use the identical title, and "App" carries no search value |
| Short description | `Resume Builder - CV Maker App with professional PDF template and letters.` | 80 | Repeats the title; only new terms are "PDF template" and "letters" |
| Full description | 3261 chars | 4000 | "Resume Builder - CV Maker App with perfect PDF template format" pasted 12 times (repetition is a metadata-policy risk); claimed 100+ templates in one paragraph and 20 in another; "Rate us FIVE STAR" call to action; shouting caps; "BENIFITS"; double "5." |
| Locales | 24 | — | **17 of the 24 were English text under a foreign locale code** (de-DE, es-*, fr-*, it-IT, pl-PL, ro, sv-SE, tr-TR, fil, no-NO, en-GB/IN/AU all carried the same English copy) |
| Screenshots | 8 (en-US) | — | "100M+ CV created" with five gold stars, "1 Million+ Users", "300+ Design", "50+ Languages" — none verifiable against the app (28 templates, 27 languages, 10M+ installs), and star graphics read as rating claims; app bar in the captures says "Profyl.org" (the app now says "ResumePDF.com") |
| Category | Business | — | Correct: 8 of the top 10 for every head term are Business |
| Ads declaration | Contains ads | — | Correct: AdMob banners and interstitials are in the code |

Rank on 2026-09-03 (20 cluster keywords × 6 countries, `docs/aso/baseline_2026-09-03.txt`):

| Country | Ranked cells | Best |
|---|---|---|
| US | 0 / 20 | not visible for any cluster term |
| GB | 1 / 20 | #11 `resume builder` |
| IN | 2 / 20 | #5 `resume builder`, #5 `resume builder app` |
| ZA | 6 / 20 | **#1 `resume builder`**, #2 `resume builder app`, #3 `resume maker`, #4 `cv builder`, #6 `free cv maker`, #8 `cv maker` |
| AU | 0 / 20 | — |
| CA | 0 / 20 | — |

9 of 120 cells. The listing's ~25K monthly acquisitions come from markets where it already ranks (ZA, IN), not from
the US. Dashboard: ~196K installed audience, rating 4.54, 10M+ lifetime installs, 143K reviews.

## What the winners do

Top 10 for `resume builder`, `cv maker`, `resume maker app`, `cv builder` (US, 2026-09-03, full tables in
`docs/aso/competitors.md`). The same app is #1 for all four:

| App | Title | Short description |
|---|---|---|
| icv.resume.curriculumvitae (50M+) | Resume - Intelligent CV maker | Resume, CV Maker in PDF format. Make resume in 2 min for job CV builder template |
| sampson.cvbuilder (5M+) | Resume Builder - CV Engineer | Get job interviews with our AI resume maker \| A library of CV templates & advice |
| com.resume.builder.resumecom | Resume Builder: PDF Resume App | A professional resume builder designed to make your job search easier |
| com.duckresume.cvmaker | Resume Builder - CV Maker App | Professional resume maker with customizable ATS templates & easy PDF download |

Patterns: every title carries "Resume Builder" and/or "CV Maker" (avg 27.6/30 chars); short descriptions stack
`resume maker`, `PDF`, `templates`, `cover letter`, `ATS`, `in 2 min` (avg 71/80); Business category; roughly half
carry ads. "AI" appears in 4 of the top 10 titles — our app has no AI feature, so that term is off-limits.

## Keyword cluster

**Tier 1 — head terms, in title + short description**
`resume builder` · `cv maker` · `resume maker` · `cv builder` · `resume app`

**Tier 2 — app-intent variants, in short + full description**
`resume builder app` · `cv maker app` · `resume maker app` · `cv builder app` · `make resume` · `create resume`
· `resume creator` · `cv creator` · `curriculum vitae`

**Tier 3 — modifiers and adjacent intent, in the full description**
`free resume builder` · `free cv maker` · `resume template` · `cover letter` · `biodata maker` · `resume pdf`
· `professional resume` · `resume format` · `job resume`

## Shipped copy (en-US)

- **Title** `Resume Builder - CV Maker App` (29/30) — unchanged; it already exact-matches both head terms and
  is the name 10M users know. Changing it blind on a listing with real traffic is a loss of exposure; it is the
  A/B challenger slot instead (below).
- **Short** `Resume maker & CV builder: PDF resume in minutes, 28 templates & cover letters` (78/80) —
  adds the two head terms the title lacks (`resume maker`, `cv builder`) plus `pdf resume`, `templates`, `cover letters`.
- **Full** 3283/4000, structured with headers, every claim verified in code (see "Verified facts").

Density change (full description): `resume builder` 12 → 4 (the stuffing is gone) · `cv maker` 12 → 2 ·
`resume maker` 0 → 3 · `cv builder` 0 → 2 · `cover letter` 1 → 5 · `curriculum vitae` 2 → 2 · `template` 8 → 8.

### A/B variants for Play Console store listing experiments

| Slot | A (shipped) | B (challenger) |
|---|---|---|
| Title | `Resume Builder - CV Maker App` | `Resume Builder - CV Maker PDF` |
| Short | `Resume maker & CV builder: PDF resume in minutes, 28 templates & cover letters` | `Make a professional resume or CV in minutes. 28 PDF templates, 300+ letters` |

B swaps the search-neutral "App" for "PDF" (`resume pdf`, `cv maker pdf` are cluster terms) and separates us from the
two clones that use our exact title. With ~25K acquisitions a month a title experiment should conclude in weeks,
not the ~16 years SpeakDaily's estimate showed — read Console's estimate before starting it.

## English locale coverage

Play indexes each English locale separately; each one leads with a different exact-match phrase.

| Locale | Title | Phrase it owns |
|---|---|---|
| en-US | Resume Builder - CV Maker App | resume builder · cv maker |
| en-GB | CV Maker & CV Builder - Resume | cv maker · cv builder |
| en-IN | Resume Maker, CV & Biodata App | resume maker · biodata |
| en-ZA | CV Maker & Resume Builder App | cv maker · resume builder |
| en-AU | Resume Builder & CV Maker: PDF | resume builder · pdf |
| en-CA | Resume Creator & CV Maker: PDF | resume creator |

## Non-English listings (39 Play locales in total)

Each written natively for how that market searches, not translated word for word:

| Locale | Title | Head term |
|---|---|---|
| es-US | Crear Currículum: CV y Resume | crear currículum · resume |
| es-419 | Hoja de Vida y Currículum: CV | hoja de vida |
| es-ES | Currículum Vitae: Crear CV PDF | currículum vitae |
| pt-BR | Fazer Currículo: Criar CV PDF | fazer currículo · criar currículo |
| pt-PT | Curriculum Vitae: Criar CV PDF | curriculum vitae |
| hi-IN | Resume बनाएं: CV & Biodata App | resume banane wala app · biodata (Hinglish) |
| id | Buat CV & Resume: CV Maker PDF | buat cv |
| fr-FR | Créer un CV : CV Maker en PDF | créer un cv |
| fr-CA | Faire un CV : Créateur CV PDF | faire un cv |
| de-DE | Lebenslauf erstellen: CV Maker | lebenslauf erstellen |
| ar | سيرة ذاتية احترافية: CV Maker | سيرة ذاتية |
| ru-RU | Создать резюме: конструктор CV | создать резюме · конструктор резюме |
| tr-TR | CV Hazırlama: Özgeçmiş Oluştur | cv hazırlama · özgeçmiş |
| vi | Tạo CV: Làm CV Xin Việc PDF | tạo cv · cv xin việc |
| it-IT | Curriculum Vitae: Crea CV PDF | curriculum vitae |
| pl-PL | Kreator CV: Stwórz CV w PDF | kreator cv |
| ja-JP | 履歴書作成アプリ: 職務経歴書・レジュメPDF | 履歴書 作成 · 職務経歴書 |
| ko-KR | 이력서 만들기: 영문 이력서·CV 작성 PDF | 이력서 만들기 · 영문 이력서 |
| bn-BD | সিভি তৈরি: বায়োডাটা ও CV PDF | সিভি তৈরি · বায়োডাটা |
| ta-IN / te-IN | ரெசுமே மேக்கர் / రెజ్యూమ్ మేకర్: CV & Biodata | resume maker (native script) |
| ur | سی وی بنائیں: Resume Maker | سی وی بنائیں |
| ms-MY | Buat Resume & CV: Resume Maker | buat resume |
| th | ทำเรซูเม่ สมัครงาน: Resume PDF | ทำเรซูเม่ |
| uk | Створити резюме: CV та PDF | створити резюме |
| zh-TW | 履歷製作: 履歷表・CV 簡歷 PDF | 履歷 · 履歷表 |
| ne-NP | CV बनाउनुहोस्: Biodata Resume | cv · biodata |
| af / fil / nl-NL / no-NO / sv-SE / ro | rewritten natively (were English) | cv maker · resume maker · cv maken · lag cv · skapa cv · creare cv |

Honesty notes baked into every non-English listing: the 300+ sample letters are **English samples**; where the app
does not ship a UI translation (pl, uk, nl, sv, no, fil, zh-TW, ne) the listing says the interface is English and the
CV content can be written in any language.

## Verified facts the copy is built on (grep, not memory)

- 28 resume templates: 10 free + 18 premium, five groups (Basic, Intermediate, Modern, Creative, Professional),
  Arabic RTL variants of every template (`templates/`, `UnlockTemplateActivity`)
- 303 sample letters: 193 cover, 53 resignation, 33 leave, 20 promotion, 4 thank-you (`letter_grid/data_source/`)
- 27 resume languages (`res/values/arrays.xml` `languageItems`); UI translated for 22 of them
- 6 font families + per-element size sliders; template colour picker; signature pad; single-page toggle;
  renameable section headings; 16 interview questions with answer guidance
- PDF built from text objects with iText (39 text calls vs 2 image calls per template) → "text-based PDF" is true;
  share via Intent; print via `PdfDocumentAdapter`
- AdMob banners + interstitials; Premium (monthly/yearly subscription) unlocks templates and skips banner ads
  (`AppSingleton.showBannedAd` returns early for subscribers)
- **Not in the app, so not in the copy:** ATS scoring, AI writing, Word/DOCX export, cloud backup

## Corrections made to the live copy

1. Removed "Rate us FIVE STAR if you love this app" and "THUMBS UP" (rating solicitation in metadata).
2. Removed the 12 repetitions of the title phrase and the shouting caps / "!!" punctuation.
3. Resolved the template count (100+ vs 20 → 28, verified) and the language count (30+ vs 50+ → 27, verified).
4. Fixed "BENIFITS", the duplicated "5.", "We always happy".
5. Added features the old copy never mentioned: interview questions, print, single-page mode, section renaming,
   the Downloads library, the letter types beyond cover letters.

## Graphics (pushed 2026-09-03)

Live set (8 frames, en-US only; af/id/ms-MY/nl-NL/pt-PT had their own, 17 locales fell back to English) carried
"100M+ CV created" with five stars, "1 Million+ Users" and "300+ Design" — unverifiable numbers and star art that
reads as a rating claim. Replaced by eight 1080×1920 frames plus a 1024×500 feature graphic **per locale, 39 locales**,
composed from real captures of build 18.1.33 on the Pixel_5a emulator profile (`scripts/aso/`):
template collage (four real export pages) · live preview · editor · PDF export · cover letters · customise ·
signature · languages. Copy per locale is in `scripts/aso/locales.json` (`merge_locales.py` rebuilds it from the
part files); render with `node scripts/aso/render_locales.js scripts/aso/locales.json [locale,...]`, install with
`python3 scripts/aso/install_frames.py`, ship with `fastlane graphics`. The 7-inch tablet sets that id and pt-BR
carried were deleted deliberately (same stale claims; Play falls back to the phone set).

Capture notes (emulator, not the phone): ads off by cutting the emulator's network, status-bar icons hidden, the
Android-15 edge-to-edge toolbar overlap handled in `crop.py`. The template gallery's remote thumbnails never load,
so that frame is a collage of real export pages rather than the gallery screen.

## Shipped 2026-09-03

- `fastlane metadata` — 39 locales of text, validated then uploaded, **not sent for review** (`changes_not_sent_for_review`).
- `fastlane graphics` — 8 frames + feature graphic per locale, sync-replace.
- **One Play edit at a time.** The first graphics push died with "This Edit has been deleted" because a
  `google_play_track_version_codes` query opened a second edit while the upload edit was open. Edits are atomic,
  nothing partial went live; never run two supply commands concurrently.
- Both sit in Play Console → Publishing overview until "Send for review" is clicked there. Review usually lands
  within hours to a few days; the first rank read that can show an effect is the weekly run on **2026-09-17**
  (`python3 scripts/aso_rank_check.py --log`), the first meaningful one **2026-10-01**.

## Releases 2026-09-03

| Build | Contents | Internal | Beta | Production |
|---|---|---|---|---|
| 18.1.33 (9101001) | in-app review prompt | superseded | superseded | — |
| 18.1.34 (9101002) | + Android 15 status-bar fix | ✔ | ✔ | **not promoted** |

Both built from `v35` with `./gradlew :app:bundleProRelease`, signed with the repo's `cvmaker.jks`
(CN=Bipin Pandey, SHA-256 27:DC:26:DE…42:15), version verified inside the bundle manifest, tracks verified with
`google_play_track_version_codes`. The production promotion and the API "send for review" were both refused by the
session's permission policy (twice each), so two commands remain manual, from the repo root:

    VERSION_CODE=9101002 ROLLOUT=0.2 fastlane promote_to_production   # 20 % staged rollout
    fastlane submit_listing                                           # sends text + graphics for review
    VERSION_CODE=9101002 ROLLOUT=1.0 fastlane rollout                 # complete when vitals are clean

`submit_listing` is equivalent to opening Play Console → Publishing overview and clicking "Send for review".
Halt from Play Console → Production → Release dashboard if crashes or ANRs spike.

## Code levers (releases 18.1.33 / 9101001 and 18.1.34 / 9101002)

- **In-app review** — the app had none. A random "Enjoying the app?" dialog (1 in 2 on the resume preview, 1 in 3 on
  letter preview) opened the Play page in the browser. `app_utils/ReviewPrompt.java` marks the moment of value (a
  resume or letter was exported) and requests the Google Play in-app review flow when the user returns to
  SendActivity or MainActivity: never if they already rated, at most once per 30 days, at most three times; the
  legacy dialog stays quiet for 30 days after a prompt. Dependency `com.google.android.play:review:2.0.2`.
  Runtime-tested on the API 35 emulator with the 18.1.34 debug build: exporting a cover letter set
  `review_prompt_pending`, returning to the home screen logged `PlayCore … ReviewService : requestInAppReview`, the
  flag was consumed, `shown_count` became 1, and the app stayed alive. The sheet itself cannot render there (the AVD
  has no Play Store to bind to); confirm it visually from the beta track on a real phone.
- **Android 15 status-bar overlap — fixed in 18.1.34 (9101002).** targetSdk 35 enforces edge-to-edge and none of the
  layouts handle insets, so AboutActivity, UserSignatureActivity, LetterListingActivity and LanguageActivity drew the
  toolbar under the status bar and the other screens showed a white status bar with white icons.
  `res/values-v35/styles.xml` re-declares the five app themes with `android:windowOptOutEdgeToEdgeEnforcement=true`,
  restoring the pre-15 behaviour until the layouts are migrated to insets. Verified on the API 35 emulator.
- **Template thumbnails — not a production bug.** The debug flavour reads thumbnails from a separate Firebase Storage
  bucket (`debug-resume-builder-paid`) that holds none; production uses `cv-maker-7077c`. The token list comes from
  Firebase into `AppConstants.tList` preferences at startup. Worth a glance on a real device after the release, no code change.

## Deliberately not done, and why

- **Title change.** `Resume Builder - CV Maker App` already exact-matches both head terms; it is the A/B challenger
  (`Resume Builder - CV Maker PDF`) rather than a blind swap on a 10M-install listing.
- **Console-side changes (category, ads declaration, policy deadlines, data safety, A/B estimate, vitals).** The Claude
  Chrome extension was not connected in this session, so nothing in Play Console was inspected or changed. Category
  (Business) and the ads declaration (Contains ads) were verified from the public listing and the code and are already
  correct. Policy status, vitals thresholds and the experiment estimate still need a look.
- **"AI", "ATS score", "Word export".** None exist in the app; every competitor title carries "AI", and that gap will
  cost impressions until a feature exists.
- **Rating claims, install counts, testimonials.** Removed; none re-added.

## Ratings velocity

Before: the store-page dialog fired at random and sent users out of the app; nothing measured how often it was
accepted. After: the in-app review sheet is requested only after an export. Watch the review count and the rating
in Console → Ratings and reviews from the week after 18.1.33 reaches 100%.
