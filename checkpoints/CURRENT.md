# Checkpoint — development-sync (upstream Silo sync)

Branch: `development-sync`, cut from `Development` (`9d8121f54`) and merged with
`upstream/main` (`974ac543b`, 60 commits since the 2026-11-15 merge base `f410d220b`).
Every custom commit is kept; the merge is a `git merge`, never a rebase. Merge commit
`7b844ebcf`. The previous handoff in this file (the Coming Soon hero) was superseded and
lives in this file's git history.

## What was merged

- All 6 conflicts resolved. No conflict markers remain and `git diff --diff-filter=U`
  is empty.
- Highlights from upstream: separate SDR/HDR/Dolby Vision subtitle brightness, a
  multi-episode file shown as one episode, rows of collections on Home and library
  pages, subtitle stack and timing fixes, playback and Dolby Vision recovery work,
  smoother Library Browse scrolling, audiobook phone screens and mini player, a
  collapsing phone bottom bar, two translation syncs, and database schema 17
  (`android-shared/schemas/org.siloserver.silo.common.data.db.SiloDatabase/17.json`).

## Resolutions worth remembering

- Upstream's callbacks now carry the row's library id (`onItemClick`,
  `onContinueWatchingItemClick`, `onPlayClick`, `onItemDetailSelection`,
  `onPlayItem`). The fork takes those signatures everywhere, including through its own
  hero and coming-soon routing. Two call sites in the fork's own code needed a hand
  fix on top of the conflicts: the phone hero passes its row's library id
  (`HomeScreen`), and the TV card router passes none (`TvHomeScreen`).
- The phone hero and curated "Most anticipated" slides stay. Upstream's `hasCards`
  replaces the older `items.isNotEmpty()` the hero used to find populated rows.
- The phone bottom bar takes upstream's new collapse mechanism
  (`ReportBottomNavPageTop` / `LocalBottomNavPageMovedItself`); the fork's older inline
  scroll emulation and the removed `onBottomNavMinimizedChange` callback are gone,
  while the hero's `heroOnScreen` state and the diagnostics row ordinal stay.
- Branding wins where both sides touched the same line: the TV application label stays
  `weflix` and the cast mini bar's unnamed target stays "Weflix TV", with upstream's new
  `largeHeap="true"` kept beside the label.
- Calendar keeps both import sets: the fork's calendar pill colours and upstream's
  bottom-nav reporting.

## Verification

On this Windows host, Gradle must run with the Android Studio bundled JBR as `JAVA_HOME`
(JDK 21). `libass-bridge` compiles at release 21 and the machine's own `JAVA_HOME` is
JDK 17, which fails the build in `:libass-bridge:compileDebugJavaWithJavac` with
`invalid source release: 21`.

- `./gradlew :androidApp:assembleDebug :androidTvApp:assembleDebug` — both succeed; the
  phone and TV debug APKs are rebuilt.
- `./gradlew test --continue` on this branch and on pristine `Development` (in a
  temporary worktree): 59 unique failing tests in both, so the merge adds none. The
  differences are one migration test upstream added in this window
  (`SiloDatabaseMigrationTest.migration16To17…`), which fails on Windows exactly like its
  seven siblings already did, and `CatalogLetterIndexViewModelTest.titleOrderReads…`,
  which is flaky on `Development` and fixed by the merge (upstream #1031).
- The failures come from the host and the fork's branding, not from the merge:
  - Windows path and file-URI construction (`file://C:\…`), Robolectric/SQLite driver
    naming, and source-file reads that assume LF line endings.
  - Four assertions expect upstream's unbranded text while
    `gradle/weflix-brand-catalog.gradle.kts` brands the generated catalog at build time
    (it rewrites the standalone word "Silo" in values only): `PushMessageHandlerTest`
    ("Silo notification"), `ServerSetupPersistenceTest` and `TvServerSetupUrlProbeTest`
    twice ("Could not reach a Silo server…", "…older Silo release…"). All four fail on
    `Development` too.

## Still open

- `development-sync` is local: not merged into `Development` and not pushed.
- The four branding assertions above: update their expectations to the branded text, or
  exempt those keys from the brand overlay. Deciding this is Luther's call.
- No AI-disclosure trailer on `7b844ebcf`, unlike the branch's earlier agent commits.
- `silo-apple` sync is not started.
- `silo-server`'s `beta-sync` top-bar shell fix is already committed and pushed
  (`9a1391aeb`, `24101e4cf`, `2f26ece51`).
