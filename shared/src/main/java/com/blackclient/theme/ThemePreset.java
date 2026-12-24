package com.blackclient.theme;

/**
 * Built-in obsidian theme presets shared between the launcher and in-game mod menu.
 * All palettes keep matte black/charcoal primary surfaces, warm dark brown secondary
 * accents, and subtle grey borders for a cohesive, low-glare identity.
 */
public enum ThemePreset {
    OBSIDIAN(
            "Obsidian",
            "#0D0D0F", // base background
            "#141418", // surface / panel
            "#1B1B20", // elevated card
            "#221C19", // dark brown-tinted hover/secondary surface
            "#2E2E35", // subtle grey border
            "#6B4C35", // warm dark brown accent
            "#8A6447", // accent hover / highlight
            "#ECEAE6", // primary text
            "#9A9791"  // muted text
    ),
    SMOKED_BRONZE(
            "Smoked Bronze",
            "#0B0A09",
            "#141210",
            "#1D1916",
            "#2A211B",
            "#342E2A",
            "#9B6B43",
            "#B88459",
            "#F0EBE3",
            "#A3988C"
    ),
    CARBON_ASH(
            "Carbon Ash",
            "#0E0E10",
            "#161619",
            "#1F1F24",
            "#262321",
            "#32323A",
            "#7D6B5D",
            "#9A8574",
            "#E8E8EC",
            "#9696A0"
    ),
    VOID_ESPRESSO(
            "Void Espresso",
            "#090808",
            "#121010",
            "#1A1615",
            "#251E1B",
            "#2C2725",
            "#5C3D2E",
            "#7A5340",
            "#EAE4DE",
            "#928882"
    );

    public final String displayName;
    public final String backgroundHex;
    public final String surfaceHex;
    public final String cardHex;
    public final String secondaryHex;
    public final String borderHex;
    public final String accentHex;
    public final String accentHoverHex;
    public final String textPrimaryHex;
    public final String textMutedHex;

    ThemePreset(String displayName,
                String backgroundHex,
                String surfaceHex,
                String cardHex,
                String secondaryHex,
                String borderHex,
                String accentHex,
                String accentHoverHex,
                String textPrimaryHex,
                String textMutedHex) {
        this.displayName = displayName;
        this.backgroundHex = backgroundHex;
        this.surfaceHex = surfaceHex;
        this.cardHex = cardHex;
        this.secondaryHex = secondaryHex;
        this.borderHex = borderHex;
        this.accentHex = accentHex;
        this.accentHoverHex = accentHoverHex;
        this.textPrimaryHex = textPrimaryHex;
        this.textMutedHex = textMutedHex;
    }

    public static ThemePreset fromName(String name) {
        if (name == null) {
            return OBSIDIAN;
        }
        for (ThemePreset preset : values()) {
            if (preset.name().equalsIgnoreCase(name) || preset.displayName.equalsIgnoreCase(name)) {
                return preset;
            }
        }
        return OBSIDIAN;
    }
}
