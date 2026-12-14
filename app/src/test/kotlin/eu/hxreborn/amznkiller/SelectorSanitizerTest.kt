package eu.hxreborn.amznkiller

import eu.hxreborn.amznkiller.selectors.SelectorSanitizer
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class SelectorSanitizerTest {
    @Test
    fun acceptsEveryPublishedRule() {
        // unit tests run from the app module directory
        val rules =
            File("src/main/resources/payload/css/embedded.css")
                .readLines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("!") }
        assertEquals(rules, SelectorSanitizer.sanitize(rules.asSequence()))
    }

    @Test
    fun rejectsRulesThatWouldBreakTheStylesheet() {
        val bad =
            sequenceOf(
                "div[a=\"x",
                "div:has(.a",
                ".a)",
                "[id=x",
                "a{color:red}",
                "<html>",
                ".a\\",
                "*",
                "body",
                "HTML",
            )
        assertEquals(emptyList<String>(), SelectorSanitizer.sanitize(bad))
    }

    @Test
    fun allowsBracketsInsideQuotes() {
        val rules = listOf("div[data-x=\"a)b]\"]", "div:has(> span[title='(']) .b")
        assertEquals(rules, SelectorSanitizer.sanitize(rules.asSequence()))
    }
}
