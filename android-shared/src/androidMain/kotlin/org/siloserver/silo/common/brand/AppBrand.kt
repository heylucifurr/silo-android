package org.siloserver.silo.common.brand

/**
 * The product name this build ships under.
 *
 * A brand name is not translated, so it stays a literal instead of a string
 * resource: the generated catalog carries upstream's "Silo" for `app_name`, and
 * both manifests use this same literal for `android:label`. Every place that
 * reads the name out to a user — the logo's content description on phone and TV
 * — uses this constant so the two apps cannot drift.
 */
const val APP_BRAND_NAME = "weflix"