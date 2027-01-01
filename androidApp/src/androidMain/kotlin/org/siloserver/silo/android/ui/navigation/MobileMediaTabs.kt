package org.siloserver.silo.android.ui.navigation

import org.siloserver.silo.model.navigation.MediaModeCapabilities

val Tab.isUtilityTab: Boolean
    get() = this == Tab.Downloads

// weflix shell: Home · Libraries · For You · Requests · Live · Downloads.
// Calendar is never a tab here; it opens from the profile menu.
// There is no per-media-type tab — library content (video / audio / reading) is
// reached through the Libraries picker.
fun visibleMobileTabs(
    @Suppress("UNUSED_PARAMETER") capabilities: MediaModeCapabilities,
    @Suppress("UNUSED_PARAMETER") showDownloads: Boolean,
    /** This profile has Live TV on this server. */
    showLiveTv: Boolean,
    /** A tablet or an open foldable. A phone's bar holds five tabs, so there Live TV opens from the
     *  profile menu instead. */
    hasRoomForSixTabs: Boolean,
): List<Tab> = buildList {
    add(Tab.Home)
    add(Tab.Libraries)
    add(Tab.ForYou)
    add(Tab.Requests)
    if (showLiveTv && hasRoomForSixTabs) add(Tab.LiveTv)
    // Keep Downloads present from the first authenticated frame. Capability
    // and local-record hydration may finish later, but navigation must not
    // shift underneath the user while that optional data arrives.
    add(Tab.Downloads)
}

fun fallbackMobileTab(
    visibleTabs: List<Tab>,
    defaultTab: Tab,
): Tab? {
    if (defaultTab in visibleTabs) return defaultTab
    return visibleTabs.firstOrNull { !it.isUtilityTab } ?: visibleTabs.firstOrNull()
}
