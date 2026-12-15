package io.github.eslamasabry.oc.ui.design.color

import io.github.eslamasabry.oc.ui.design.generated.FlutterKitRoles

/**
 * The 24 colour roles (plan 06 §4.1; Dart `ThemeRoles`, `lib/ui/theme_roles.dart`). The truth for every colour the kit
 * draws; the Material scheme is derived from it (kit `MaterialBridge`). There is no danger or error role: nothing in
 * the interface is red (owner rule R2).
 */
public data class Roles(
    val dark: Boolean,
    val ground: Argb,
    val surface1: Argb,
    val surface2: Argb,
    val surface3: Argb,
    /** Translucent; never re-alpha'd. */
    val hairline: Argb,
    val text1: Argb,
    val text2: Argb,
    val text3: Argb,
    val accent: Argb,
    val onAccent: Argb,
    val partner: Argb,
    val onPartner: Argb,
    val attention: Argb,
    val attentionFill: Argb,
    val onAttentionFill: Argb,
    val attentionSurface: Argb,
    val attentionLine: Argb,
    val success: Argb,
    val scrim: Argb,
    val codeKeyword: Argb,
    val codeString: Argb,
    val codeType: Argb,
    /** Black 30 % in both brightnesses. */
    val elevationShadow: Argb,
) {
    val codeAdded: Argb get() = success
    val codeRemoved: Argb get() = text2
    val codeAddedSurface: Argb get() = success.withAlpha(0.10f)
    val codeRemovedSurface: Argb get() = text2.withAlpha(0.10f)

    /**
     * Saver (true black): a dark theme on #000000 with its surfaces moved a third of the way to black; every other
     * role kept. A light theme is returned as is (Saver is always dark). Dart `ThemeRoles.saver`.
     */
    public val saver: Roles
        get() {
            if (!dark) return this
            val black = argb(0xFF000000)
            return copy(
                ground = black,
                surface1 = lerp(surface1, black, 0.3f),
                surface2 = lerp(surface2, black, 0.3f),
                surface3 = lerp(surface3, black, 0.3f),
            )
        }
}

/** Graphite, the default pack (stored as `opencode`), using the approved editorial role mapping. */
public object Graphite {
    /** Editorial dark roles, from [FlutterKitRoles], re-toned for RezZ Aurora. */
    public val dark: Roles get() = FlutterKitRoles.graphiteDark.rezzAuroraDark()

    /** Editorial light roles, from [FlutterKitRoles], re-toned for RezZ Aurora. */
    public val light: Roles get() = FlutterKitRoles.graphiteLight.rezzAuroraLight()

    public fun of(dark: Boolean): Roles = if (dark) this.dark else light
}

/**
 * RezZ default palette: light, glassy, clean white/slate surfaces with Node-green accent.
 * Matches the provided HTML's light glass look (frosted white surfaces, slate text) while
 * keeping Node green as the primary accent. Mesh background provides the breathing color.
 * Only the default (Graphite, stored as `opencode`) is re-toned.
 */
private fun Roles.rezzAuroraDark(): Roles =
    copy(
        ground = argb(0xFF0B1210),
        surface1 = argb(0xCC141E1A),
        surface2 = argb(0xD91B2924),
        surface3 = argb(0xE623342E),
        hairline = argb(0x335FA04E),   // node rim
        text1 = argb(0xFFF1F5F9),
        text2 = argb(0xFFA8BDB2),
        text3 = argb(0xFF86A395),
        accent = argb(0xFF83CD29),     // Node green (bright)
        onAccent = argb(0xFF0F1A00),
        partner = argb(0xFF5FA04E),    // Node green
        onPartner = argb(0xFFFFFFFF),
        attention = argb(0xFFFCD34D),
        attentionFill = argb(0xFFFCD34D),
        onAttentionFill = argb(0xFF1A1600),
        attentionSurface = argb(0x1AFCD34D),
        attentionLine = argb(0x59FCD34D),
        success = argb(0xFF6EE7A0),
        scrim = argb(0xA6000008),
        codeKeyword = argb(0xFF83CD29),
        codeString = argb(0xFFFCA5A5),
        codeType = argb(0xFF7DD3FC),
        elevationShadow = argb(0x66000000),
    )

private fun Roles.rezzAuroraLight(): Roles =
    copy(
        ground = argb(0xFFF8FAFC),     // clean light ground (HTML)
        surface1 = argb(0xD9FFFFFF),   // frosted glass
        surface2 = argb(0xEBFFFFFF),
        surface3 = argb(0xF5FFFFFF),
        hairline = argb(0x2E5FA04E),   // subtle node rim
        text1 = argb(0xFF0F172A),      // slate-900
        text2 = argb(0xFF475569),      // slate-600
        text3 = argb(0xFF64748B),      // slate-500
        accent = argb(0xFF5FA04E),     // Node green
        onAccent = argb(0xFFFFFFFF),
        partner = argb(0xFF3C873A),    // Node dark green
        onPartner = argb(0xFFFFFFFF),
        attention = argb(0xFFB45309),
        attentionFill = argb(0xFFF59E0B),
        onAttentionFill = argb(0xFF1A1200),
        attentionSurface = argb(0x14F59E0B),
        attentionLine = argb(0x4DF59E0B),
        success = argb(0xFF3C873A),
        scrim = argb(0x66111827),
        codeKeyword = argb(0xFF3C873A),
        codeString = argb(0xFFBE123C),
        codeType = argb(0xFF2563EB),
        elevationShadow = argb(0x26000000),
    )
