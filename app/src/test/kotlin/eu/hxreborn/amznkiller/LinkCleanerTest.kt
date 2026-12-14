package eu.hxreborn.amznkiller

import eu.hxreborn.amznkiller.util.LinkCleaner
import org.junit.Assert.assertEquals
import org.junit.Test

class LinkCleanerTest {
    private fun check(
        input: String,
        expected: String,
    ) = assertEquals(expected, LinkCleaner.clean(input))

    @Test
    fun shortensProductLinks() {
        check(
            "https://www.amazon.es/Echo-Dot-altavoz/dp/B09B8X9RGM/ref=sr_1_1?dib=abc&qid=1&sr=8-1&tag=x-21",
            "https://www.amazon.es/dp/B09B8X9RGM",
        )
        check(
            "https://www.amazon.com.mx/gp/product/b09b8x9rgm?psc=1",
            "https://www.amazon.com.mx/dp/B09B8X9RGM",
        )
        check(
            "https://www.amazon.co.uk/gp/aw/d/B09B8X9RGM/",
            "https://www.amazon.co.uk/dp/B09B8X9RGM",
        )
    }

    @Test
    fun keepsSurroundingText() {
        check(
            "Mira esto: https://www.amazon.es/dp/B09B8X9RGM?ref_=cm_sw_r. ¿Qué tal?",
            "Mira esto: https://www.amazon.es/dp/B09B8X9RGM. ¿Qué tal?",
        )
    }

    @Test
    fun keepsSearchTermsAndDropsTracking() {
        check(
            "https://www.amazon.es/s?k=teclado&crid=1&sprefix=tec&ref=nb_sb_noss",
            "https://www.amazon.es/s?k=teclado",
        )
    }

    @Test
    fun stripsShortLinkQueries() {
        check("https://amzn.eu/d/abc123?social_share=x", "https://amzn.eu/d/abc123")
    }

    @Test
    fun leavesOtherLinksAlone() {
        check("https://example.com/dp/B09B8X9RGM?tag=x", "https://example.com/dp/B09B8X9RGM?tag=x")
        check("https://amazon.es.evil.com/?tag=x", "https://amazon.es.evil.com/?tag=x")
        check("https://notamazon.es/?tag=x", "https://notamazon.es/?tag=x")
        check("sin enlaces", "sin enlaces")
    }
}
