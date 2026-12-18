package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * T-221: the big picture of the start page shows the selected channel. These checks pin the order of the candidates
 * (focused channel, last watched, favorite, first channel) and the tile subtitles.
 */
class HomeHeroLogicTest {
    private fun ch(id: String, title: String = id) = Item(id, Kind.LIVE, title, null, "http://x/$id", null, "News")
    private fun movie(id: String) = Item(id, Kind.MOVIE, id, 2020, "http://x/$id", null, "Filme")

    @Test fun fokussierter_sender_gewinnt() {
        val live = listOf(ch("a"), ch("b"), ch("c"))
        assertEquals("b", HomeHeroLogic.pick(ch("b"), listOf("c"), listOf("a"), live)?.id)
    }

    @Test fun fokussierter_film_zaehlt_nicht() {
        val live = listOf(ch("a"), ch("b"))
        // A focused movie is not a channel: the last watched channel is shown instead
        assertEquals("b", HomeHeroLogic.pick(movie("m1"), listOf("b"), emptyList(), live)?.id)
    }

    @Test fun ohne_fokus_zuletzt_gesehen_dann_favorit_dann_erster() {
        val live = listOf(ch("a"), ch("b"), ch("c"))
        assertEquals("c", HomeHeroLogic.pick(null, listOf("zz", "c"), listOf("a"), live)?.id)
        assertEquals("a", HomeHeroLogic.pick(null, listOf("zz"), listOf("a"), live)?.id)
        assertEquals("a", HomeHeroLogic.pick(null, emptyList(), emptyList(), live)?.id)
    }

    @Test fun fokus_auf_einem_sender_der_nicht_in_der_liste_ist() {
        val live = listOf(ch("a"))
        // A channel of another category (not in this list) does not become the big picture
        assertEquals("a", HomeHeroLogic.pick(ch("other"), emptyList(), emptyList(), live)?.id)
    }

    @Test fun ohne_sender_kein_bild() {
        assertNull(HomeHeroLogic.pick(ch("a"), listOf("a"), listOf("a"), emptyList()))
    }

    @Test fun archiv_kachel_zaehlt_die_sender() {
        assertEquals("3 Sender", HomeHeroLogic.catchupSub(3, "Sender", "Sendungen nachträglich ansehen"))
        assertEquals("Sendungen nachträglich ansehen", HomeHeroLogic.catchupSub(0, "Sender", "Sendungen nachträglich ansehen"))
    }

    @Test fun kacheln_in_der_reihenfolge_des_vorbilds() {
        assertEquals(
            listOf("live", "movies", "series", "catchup", "search", "playlist", "settings"),
            HomeHeroLogic.TILE_IDS
        )
    }
}
