# Checkpoint: upstream Silo sync, 1 January 2027

Branch `claude/project-thread-jklv25`, cut from `Development` (`f5ac9324d`) and merged with
`upstream/main` (`35857448e`, 389 commits since `974ac543b`) as `429b1bfcb`. It is a real merge:
every custom commit is kept. Luther gave the OK to merge into `Development` on 2 Jan 2027. The previous
handoff in this file lives in its git history.

## How the fork's changes are carried now

- Take upstream's file, then re-apply the fork's intent. Hidden surfaces are gated by
  `OFFERS_SERVER_SWITCHING` and `OFFERS_UPSTREAM_SUPPORT` (`common/startup/DefaultServer.kt`), not
  deleted. Upstream navigates to Change Account from many places, so its route must stay.
- Branding-only hardcoded English is gone. Screens use upstream's catalog strings, and
  `gradle/weflix-brand-catalog.gradle.kts` rewrites "Silo" and "Watch Party" at build time.
- The branded catalog must be added after `setRoot` in each app's `sourceSets`, which resets the
  source directories.
- Phone: home hero, Requests tab, Calendar in the profile menu, Live TV there too when six tabs
  do not fit, no search in Settings, logo on sign-in.
- TV: Coming Soon cards open their own page, no Change server / Change account, no Account & Server
  or Support & About in Settings. Sign Out in the profile menu now asks first, as upstream does.
- Coming Soon state is read from `anticipated_availability`; text in `availability` still works and
  an object there is ignored. The server's compatibility text for "weflix" clients is safe for
  both old and new builds.
- The notification icon is a W instead of the Silo mark.

## Verification

- Debug builds of both apps and minified release builds compile in a Linux container.
- Debug unit tests of `shared`, `android-shared`, `androidApp` and `androidTvApp`: all pass except
  `ParallelRangeTest.aSkipFindsAnOpenConnectionHoweverManyCameBefore` and
  `TvChannelPlayerViewModelTest.theNextProgramStartsAtTheFirstTry`, which failed in the full run
  and passed when run again on their own. Both cover code identical to upstream's.
- Branded resources checked in the built phone APK: no standalone "Silo" left.
- Both apps open to the sign-in screen on emulators. Not tested: sign-in, playback, a real phone or
  TV, beta.weflix.me.

## Still open

- Check sign-in and playback on a real phone and TV.
- 1.3.3 (version codes 6 and 7, built from `2e6480eb1`) is live on https://weflix.me/android/.
- Release signing: the hosted apps use the debug key on Luther's PC. Builds signed with any other
  key do not install over them.
- The app has no 1080p/4K request choice; neither did `Development`.
