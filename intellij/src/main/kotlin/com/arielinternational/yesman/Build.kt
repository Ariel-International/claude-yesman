package com.arielinternational.yesman

/**
 * Build-time switches.
 *
 * [FIRST_RUN_MODE] is what the plugin enables the first time a project is opened
 * after install. The public Marketplace release ships OFF so the plugin is inert
 * until the user opts in under Settings -> Tools -> Claude YesMan. For a private
 * build that should act out of the box, set this to [DefaultMode.BYPASS].
 */
object Build {
    val FIRST_RUN_MODE: DefaultMode = DefaultMode.OFF
}
