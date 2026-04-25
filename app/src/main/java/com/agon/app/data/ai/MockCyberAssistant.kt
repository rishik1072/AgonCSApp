package com.agon.app.data.ai

/**
 * Local keyword-based assistant (no network). Educational answers only.
 */
class MockCyberAssistant {
    private val default =
        "I can explain common vulnerabilities, suggest mitigations, and point to safe learning resources. " +
            "Always obtain written authorization before testing systems you do not own."

    fun respond(userMessage: String): String {
        val m = userMessage.trim().lowercase()
        if (m.isEmpty()) return "Ask a short cybersecurity question (e.g. “What is XSS?”)."
        return when {
            m.contains("sql") && m.contains("injection") -> "SQLi tricks the database by injecting SQL into a query. " +
                "Mitigation: use parameterized queries, least privilege, and validate inputs."
            m.contains("xss") || m.contains("cross-site") -> "XSS runs script in a victim’s browser. " +
                "Mitigation: context-aware output encoding, CSP, and treat all user data as untrusted until validated."
            m.contains("port") && m.contains("scan") -> "Open ports are listening services. Red teams map them after scope approval; " +
                "defenders use them to find unexpected exposure. Close unused services and apply patches."
            m.contains("wifi") || m.contains("wpa") -> "Use WPA2/WPA3, unique PSK, disable WPS, and keep router firmware current. " +
                "On public networks, use a VPN and avoid sensitive logins when possible."
            m.contains("report") || m.contains("pdf") -> "The Report screen aggregates in-app results into a shareable document. " +
                "Use it to document your lab exercises, not to store secrets."
            m.contains("ethical") || m.contains("legal") || m.contains("law") -> "Only test systems you own or are explicitly allowed to test. " +
                "Document scope, get sign-off, and follow program rules and local law."
            else -> default
        }
    }
}
