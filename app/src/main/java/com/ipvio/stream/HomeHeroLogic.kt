package com.ipvio.stream

/**
 * Rules for the big picture on the start page (IBO-style dashboard): which channel it shows and what the tile row offers.
 * Pure, without Android, so it can be tested.
 */
object HomeHeroLogic {
    /**
     * The channel of the big picture:
     * 1. the channel that is focused right now, so the picture follows the selection in the rows,
     * 2. otherwise the last watched channel,
     * 3. otherwise the first favorite channel,
     * 4. otherwise the first channel of the list.
     *
     * [live] is the channel list of the start page: a focused movie or series is not a channel and is ignored here (the big
     * picture of the movie and series area still shows titles).
     */
    fun pick(focused: Item?, historyIds: List<String>, favIds: List<String>, live: List<Item>): Item? {
        if (focused != null && focused.kind == Kind.LIVE) {
            live.firstOrNull { it.id == focused.id }?.let { return it }
        }
        for (id in historyIds) live.firstOrNull { it.id == id }?.let { return it }
        for (id in favIds) live.firstOrNull { it.id == id }?.let { return it }
        return live.firstOrNull()
    }

    /**
     * Tiles of the start page in the IBO arrangement: Live, Movies, Series, Catch Up, Search, Change playlist, Settings.
     * The sidebar keeps Favorites and My list, so nothing is lost.
     */
    val TILE_IDS: List<String> = listOf("live", "movies", "series", "catchup", "search", "playlist", "settings")

    /** Subtitle of the Catch Up tile: the number of channels with an archive, or the hint that there is none. */
    fun catchupSub(count: Int, channelsWord: String, emptyText: String): String = if (count > 0) "$count $channelsWord" else emptyText
}
