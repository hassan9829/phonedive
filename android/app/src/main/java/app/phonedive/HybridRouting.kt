/*
 * PhoneDive — derivative work, copyright (C) 2026 Omar Altamimi (https://omartamimi.com).
 * Original repository: https://github.com/tamtom/phonedive
 * SPDX-License-Identifier: GPL-3.0-only
 * Modifications for the Hassan fork (2026-12-31).
 */
package app.phonedive

/** Local-first routing never opens a live connection or silently picks a paid backend. */
object HybridRouting {
    val turnBased = listOf("openrouter", "gemini_flash", "deepseek", "chatgpt", "claude")

    fun plannerProvider(selected: String, choice: String): String? {
        val provider = if (choice == "selected") selected else choice
        return provider.takeIf { it in turnBased }
    }
}
