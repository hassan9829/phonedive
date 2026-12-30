/*
 * PhoneDive — derivative work, copyright (C) 2026 Omar Altamimi (https://omartamimi.com).
 * Original repository: https://github.com/tamtom/phonedive
 * SPDX-License-Identifier: GPL-3.0-only
 * Modifications for the Hassan fork (2026-12-31).
 */
package app.phonedive

import org.junit.Assert.*
import org.junit.Test

class HybridRoutingTest {
    @Test fun doesNotOpenLiveProvidersOrChoosePaidBackendsSilently() {
        assertNull(HybridRouting.plannerProvider("skydive", "selected"))
        assertNull(HybridRouting.plannerProvider("openai_realtime", "selected"))
        assertNull(HybridRouting.plannerProvider("gemini_live", "selected"))
        assertNull(HybridRouting.plannerProvider("chatgpt", "off"))
        assertEquals("openrouter", HybridRouting.plannerProvider("skydive", "openrouter"))
        assertEquals("gemini_flash", HybridRouting.plannerProvider("gemini_flash", "selected"))
        assertNull(HybridRouting.plannerProvider("skydive", "unexpected"))
    }

    @Test fun iraqiDialectAndLocale() {
        assertEquals(QuickCommand.Back, QuickCommandMatcher.match("ارجع ورا"))
        assertEquals(QuickCommand.ScrollUp, QuickCommandMatcher.match("صعد فوك"))
        assertEquals(QuickCommand.ScrollDown, QuickCommandMatcher.match("نزل جوه"))
        assertEquals(QuickCommand.CloseApp, QuickCommandMatcher.match("سد التطبيق"))
        assertNull(QuickCommandMatcher.match("سد التطبيق وافتح يوتيوب"))
        assertEquals("ar-IQ", VoiceLanguages.bcp47Locale("ar-IQ"))
        assertEquals("Iraqi Arabic", VoiceLanguages.englishName("ar-IQ"))
    }

    @Test fun rateLimitMachineCodeHasCorrectDiagnosis() {
        val fault = SessionFault.classify("Skydive", "Skydive reported a problem (rate_limit_exceeded other). Try again.")
        assertEquals("PD-65", fault.label)
        assertEquals(SessionFault.Fix.SWITCH_ASSISTANT, fault.fix)
    }
}
