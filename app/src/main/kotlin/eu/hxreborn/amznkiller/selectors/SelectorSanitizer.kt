package eu.hxreborn.amznkiller.selectors

object SelectorSanitizer {
    fun sanitize(lines: Sequence<String>): List<String> =
        lines.map { it.trim() }.filter(::isSafe).toList()

    private fun isSafe(s: String): Boolean {
        if (s.isEmpty()) return false
        // these would blank the whole page
        if (s.lowercase() in setOf("*", "html", "body", ":root")) return false
        if (s.startsWith("!")) return false
        if ("##" in s || "#@#" in s) return false
        if ("{" in s || "}" in s) return false
        if ("/*" in s || "*/" in s) return false
        if ("\u0000" in s) return false
        if ("\r" in s || "\n" in s) return false
        if (s.startsWith(">") || s.startsWith("+") || s.startsWith("~")) return false
        // "<" only appears in markup, such as an error page served as a rule list
        if (s.startsWith("<")) return false
        return isBalanced(s)
    }

    /** An unclosed quote or bracket would swallow every rule that follows it. */
    private fun isBalanced(s: String): Boolean {
        val open = ArrayDeque<Char>()
        var quote: Char? = null
        var escaped = false
        for (c in s) {
            when {
                escaped -> escaped = false
                c == '\\' -> escaped = true
                quote != null -> if (c == quote) quote = null
                c == '"' || c == '\'' -> quote = c
                c == '(' -> open.addLast(')')
                c == '[' -> open.addLast(']')
                c == ')' || c == ']' -> if (open.removeLastOrNull() != c) return false
            }
        }
        return open.isEmpty() && quote == null && !escaped
    }
}
