/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.core.ui.theming.engine

/**
 * Themes that ship inside the app. They are ordinary theme documents (same engine, same format a
 * theme author uses) with no assets, so they need no package and can't be removed.
 */
object BuiltInThemes {
    /** The plain Millennium look; its accent (Blue/Orange/Lime) is `UserSettings.palette`. Older `builtin:<palette>` ids mean this too. */
    const val MILLENNIUM_ID = "builtin:millennium"

    /** Settings value of `UserSettings.selectedThemeId` for the Modern theme. */
    const val MODERN_ID = "builtin:modern"

    /** Whether [id] names a theme provided by this object. */
    fun isBuiltIn(id: String?): Boolean = id == MODERN_ID

    private val modern: ThemePackage by lazy { ThemePackage(MODERN_JSON, emptyMap()) }

    /** Parses the Gem Music built-in theme with crisp Lucide / solid vector icons. */
    fun loadModern(cacheDir: String): LoadedTheme {
        val base = requireNotNull(loadTheme(modern, cacheDir, LinkedHashSet())) { "built-in Gem Music theme is invalid" }
        val icons = lucideIconReplacements.mapValues { ThemeIcon.Vector(it.value) }
        return LoadedTheme(
            doc = base.doc, assets = ThemeAssets(icons = icons), problems = base.problems,
            usesItemContext = base.usesItemContext, usesLiveContext = base.usesLiveContext, fontFileCount = 0, iconCount = icons.size, packageBytes = base.packageBytes,
        )
    }
}

/**
 * "Modern": a neutral, flat look in the spirit of shadcn/ui's zinc palette. Solid surfaces, 1px hairline
 * borders, small radii, no gloss, no hover scaling; the primary action is the foreground colour. Icons are Lucide.
 */
internal const val MODERN_JSON = """
{
  "schema": "1.3.0",
  "id": "modern",
  "name": "Gem Music",
  "version": "1.0.0",
  "author": "Gem Music",
  "description": "Deep matte dark theme with Gem pink accents.",

  "parameters": {
    "accent": {
      "type": "enum", "label": "Accent color", "default": "gem",
      "options": [
        { "value": "gem",    "label": "Gem Pink",   "color": "#fa2d56" },
        { "value": "mono",   "label": "Monochrome", "color": "#a1a1aa" },
        { "value": "blue",   "label": "Blue",       "color": "#2563eb" },
        { "value": "green",  "label": "Green",      "color": "#16a34a" },
        { "value": "orange", "label": "Orange",     "color": "#ea580c" },
        { "value": "rose",   "label": "Rose",       "color": "#e11d48" },
        { "value": "violet", "label": "Violet",     "color": "#7c3aed" }
      ]
    },
    "radius": { "type": "number", "label": "Corner radius", "default": 10, "min": 0, "max": 16, "step": 1 },
    "density": {
      "type": "enum", "label": "Density", "default": "comfortable",
      "options": [
        { "value": "compact", "label": "Compact" },
        { "value": "comfortable", "label": "Comfortable" },
        { "value": "spacious", "label": "Spacious" }
      ]
    }
  },

  "vars": {
    "none":      { "type": "color", "default": "#00000000" },
    "r":     { "type": "number", "value": "{params.radius}" },
    "rSm":   { "type": "number", "value": ["max", 0, ["sub", "{params.radius}", 2]] },
    "rLg":   { "type": "number", "value": ["add", "{params.radius}", 2] },
    "rXl":   { "type": "number", "value": ["add", "{params.radius}", 6] },
    "padH":  { "type": "number", "value": ["match", "{params.density}", { "compact": 14, "comfortable": 18, "spacious": 22 }] },
    "padV":  { "type": "number", "value": ["match", "{params.density}", { "compact": 7, "comfortable": 9, "spacious": 11 }] },
    "ctl":   { "type": "number", "value": ["match", "{params.density}", { "compact": 34, "comfortable": 38, "spacious": 44 }] },
    "rowH":  { "type": "number", "value": ["match", "{params.density}", { "compact": 44, "comfortable": 56, "spacious": 68 }] },
    "rowPadH": { "type": "number", "value": ["match", "{params.density}", { "compact": 10, "comfortable": 14, "spacious": 18 }] },
    "rowPadV": { "type": "number", "value": ["match", "{params.density}", { "compact": 6, "comfortable": 10, "spacious": 14 }] },
    "bg":        { "type": "color", "value": { "light": "#ffffff", "dark": "#0f0f11" } },
    "panelBg":   { "type": "color", "value": { "light": "#f8f8fa", "dark": "#141417" } },
    "surfaceBg": { "type": "color", "value": { "light": "#f3f3f6", "dark": "#1a1a1f" } },
    "fg":        { "type": "color", "value": { "light": "#09090b", "dark": "#f5f5f7" } },
    "muted":     { "type": "color", "value": { "light": "#f4f4f5", "dark": "#222227" } },
    "mutedFg":   { "type": "color", "value": { "light": "#63636e", "dark": "#a6a6b0" } },
    "groupLabelFg": { "type": "color", "value": { "light": "#52525b", "dark": "#b4b4be" } },
    "selectedBg":   { "type": "color", "value": { "light": "#ececf0", "dark": "#23232a" } },
    "sliderThumb":  { "type": "color", "default": "#ffffff" },
    "sliderThumbBorder": { "type": "color", "value": { "light": "#d4d4d8", "dark": "#00000000" } },
    "border":    { "type": "color", "value": { "light": "#e4e4e7", "dark": "#26262d" } },
    "subtleBorder": { "type": "color", "value": { "light": "#00000014", "dark": "#ffffff12" } },
    "primary":   { "type": "color", "value": ["match", "{params.accent}", {
      "gem":    { "light": "#e11d48", "dark": "#fa2d56" },
      "mono":   { "light": "#18181b", "dark": "#fafafa" },
      "blue":   { "light": "#2563eb", "dark": "#3b82f6" },
      "green":  { "light": "#16a34a", "dark": "#22c55e" },
      "orange": { "light": "#ea580c", "dark": "#f97316" },
      "rose":   { "light": "#e11d48", "dark": "#f43f5e" },
      "violet": { "light": "#7c3aed", "dark": "#8b5cf6" }
    }] },
    "primaryFg": { "type": "color", "value": ["match", "{params.accent}", {
      "mono": { "light": "#fafafa", "dark": "#18181b" },
      "default": "#ffffff"
    }] },
    "primaryHover": { "type": "color", "value": ["alpha", "{vars.primary}", 0.88] },
    "accentTint":   { "type": "color", "value": ["alpha", "{vars.primary}", 0.16] },
    "destructive":   { "type": "color", "value": { "light": "#ef4444", "dark": "#7f1d1d" } },
    "destructiveText": { "type": "color", "value": { "light": "#dc2626", "dark": "#f87171" } },
    "destructiveFg": { "type": "color", "default": "#fafafa" },
    "destructiveHover": { "type": "color", "value": ["alpha", "{vars.destructive}", 0.9] },
    "ring":      { "type": "color", "value": { "light": "#a1a1aa", "dark": "#d4d4d8" } },
    "wash":      { "type": "color", "value": { "light": "#0000000a", "dark": "#ffffff12" } },
    "shadow":    { "type": "color", "value": { "light": "#0000001a", "dark": "#00000080" } }
  },

  "tokens": {
    "color": {
      "background": "{vars.bg}", "surface": "{vars.bg}", "inset": "{vars.muted}",
      "raised": { "light": "#f3f3f6", "dark": "#1b1b20" },
      "text": "{vars.fg}", "muted": "{vars.mutedFg}", "border": "{vars.border}", "highlight": "{vars.none}",
      "accent": "{vars.primary}", "accentTop": "{vars.primary}", "accentBottom": "{vars.primary}", "onAccent": "{vars.primaryFg}",
      "success": { "light": "#16a34a", "dark": "#22c55e" }, "danger": { "light": "#dc2626", "dark": "#ef4444" },
      "scrim": "#00000080"
    },
    "shape": { "small": "{vars.rSm}", "medium": "{vars.r}", "large": "{vars.rLg}" },
    "interaction": { "lighting": false },
    "surface": { "shadows": false, "glow": false }
  },

  "defaults": { "shape": "{vars.r}", "innerGlowColor": "{vars.none}", "bottomRimColor": null },

  "components": {
    "button": {
      "base": {
        "shape": "pill", "borderWidth": 0, "shadows": ["{vars.none}"], "shadowElevation": 0, "minSize": [40, "{vars.ctl}"], "padding": ["{vars.padH}", "{vars.padV}"],
        "contentSpacing": 8,
        "interactionOverlay": "{vars.none}", "interactionRim": "{vars.none}", "labelShadow": false,
        "motion": { "hoverScale": 1, "pressedScale": 1 },
        "textStyle": { "fontSize": 14, "lineHeight": 18, "fontWeight": 600 }
      },
      "states": {
        "focused":  { "borderWidth": 2 },
        "disabled": { "alpha": 0.5 }
      },
      "variants": {
        "primary": {
          "base": { "background": "{vars.primary}", "foreground": "{vars.primaryFg}", "borderColor": "{vars.none}" },
          "states": { "hovered": { "background": "{vars.primaryHover}" }, "pressed": { "background": "{vars.primaryHover}" }, "focused": { "borderColor": "{vars.ring}" } }
        },
        "secondary": {
          "base": { "background": "{vars.surfaceBg}", "foreground": "{vars.fg}", "borderWidth": 1, "borderColor": "{vars.subtleBorder}" },
          "states": { "hovered": { "background": "{vars.muted}" }, "pressed": { "background": "{vars.muted}" }, "focused": { "borderColor": "{vars.ring}", "borderWidth": 2 } }
        },
        "quiet": {
          "base": { "background": "{vars.none}", "foreground": "{vars.fg}", "borderColor": "{vars.none}" },
          "states": { "hovered": { "background": "{vars.muted}", "borderWidth": 0 }, "pressed": { "background": "{vars.muted}", "borderWidth": 0 }, "focused": { "borderColor": "{vars.ring}" } }
        },
        "danger": {
          "base": { "background": "{vars.destructive}", "foreground": "{vars.destructiveFg}", "borderColor": "{vars.none}" },
          "states": { "hovered": { "background": "{vars.destructiveHover}" }, "pressed": { "background": "{vars.destructiveHover}" }, "focused": { "borderColor": "{vars.ring}" } }
        }
      }
    },

    "iconButton": {
      "base": {
        "shape": "pill", "orb": false, "borderWidth": 0, "shadows": ["{vars.none}"], "shadowElevation": 0, "iconSize": 20,
        "interactionOverlay": "{vars.none}", "interactionRim": "{vars.none}", "motion": { "hoverScale": 1, "pressedScale": 1 }
      },
      "states": { "focused": { "borderWidth": 2, "borderColor": "{vars.ring}" }, "disabled": { "alpha": 0.5 } },
      "variants": {
        "primary":   { "base": { "background": "{vars.primary}", "foreground": "{vars.primaryFg}", "shape": "pill" }, "states": { "hovered": { "background": "{vars.primaryHover}" } } },
        "secondary": { "base": { "background": "{vars.surfaceBg}", "foreground": "{vars.fg}", "borderWidth": 1, "borderColor": "{vars.subtleBorder}" }, "states": { "hovered": { "background": "{vars.muted}" } } },
        "quiet":     { "base": { "background": "{vars.none}", "foreground": "{vars.fg}" }, "states": { "hovered": { "background": "{vars.muted}" } } },
        "danger":    { "base": { "background": "{vars.destructive}", "foreground": "{vars.destructiveFg}" }, "states": { "hovered": { "background": "{vars.destructiveHover}" } } }
      }
    },

    "toggleSwitch": {
      "base": {
        "trackSize": [44, 24], "trackShape": "pill", "thumbShape": "pill",
        "trackBackground": "{vars.border}", "selectedTrackBackground": "{vars.primary}",
        "trackBorderColor": "{vars.none}", "trackGlowColor": "{vars.none}", "trackBottomRimColor": null,
        "thumbBackground": "{vars.bg}", "thumbBorderColor": "{vars.none}", "thumbGlowColor": "{vars.none}", "thumbBottomRimColor": null,
        "thumbElevation": 0, "trackInteractionOverlay": "{vars.none}", "thumbInteractionOverlay": "{vars.none}",
        "thumbHoverScaleX": 1, "thumbHoverScaleY": 1, "thumbPressedScaleX": 1, "thumbPressedScaleY": 1
      },
      "states": { "disabled": { "alpha": 0.5 }, "focused": { "trackBorderColor": "{vars.ring}" } }
    },

    "checkbox": {
      "base": {
        "faceShape": "{vars.rSm}", "faceSize": [16, 16], "faceBackground": "{vars.bg}", "faceBorderColor": "{vars.primary}", "faceBorderWidth": 1,
        "selectedFaceBackground": "{vars.primary}", "selectedFaceBorderColor": "{vars.primary}", "selectedFaceForeground": "{vars.primaryFg}",
        "faceGlowColor": "{vars.none}", "selectedFaceGlowColor": "{vars.none}", "faceElevation": 0, "faceBottomRimColor": null,
        "faceInteractionOverlay": "{vars.none}", "faceHoverScale": 1, "facePressedScale": 1
      },
      "states": { "disabled": { "faceAlpha": 0.5 }, "focused": { "faceBorderColor": "{vars.ring}", "faceBorderWidth": 2 } }
    },

    "slider": {
      "base": {
        "trackBackground": "{vars.muted}", "trackBorderColor": "{vars.none}", "trackInsetShadeColor": "{vars.none}", "trackShape": "pill",
        "trackHeight": 4, "thumbSize": 12, "activeThumbSize": 16, "touchTargetHeight": 32,
        "trackInnerGlowColor": "{vars.none}", "trackBottomRimColor": null,
        "activeTrackBackground": "{vars.primary}", "activeTrackShape": "pill", "activeTrackGlowColor": "{vars.none}",
        "thumbBackground": "{vars.sliderThumb}", "thumbBorderColor": "{vars.sliderThumbBorder}", "thumbBorderWidth": 1, "thumbShape": "pill",
        "thumbGlowColor": "{vars.none}", "thumbBottomRimColor": null, "thumbElevation": 0,
        "trackInteractionOverlay": "{vars.none}", "thumbInteractionOverlay": "{vars.none}"
      },
      "states": { "disabled": { "alpha": 0.5 } }
    },

    "progress": {
      "base": {
        "shape": "pill", "height": 4, "trackBackground": "{vars.muted}", "borderColor": "{vars.none}", "borderWidth": 0,
        "progressBackground": "{vars.primary}", "progressShape": "pill", "progressInnerGlowColor": "{vars.none}", "progressBottomRimColor": null,
        "trackBottomRimColor": null
      }
    },

    "textField": {
      "base": {
        "background": "{vars.bg}", "borderColor": "{vars.border}", "borderWidth": 1, "shape": "{vars.r}", "minimumHeight": "{vars.ctl}",
        "insetShadeColor": "{vars.none}", "cursorColor": "{vars.fg}", "interactionOverlay": "{vars.none}",
        "placeholderColor": "{vars.mutedFg}", "labelColor": "{vars.fg}"
      },
      "states": { "focused": { "borderColor": "{vars.ring}", "borderWidth": 2 }, "disabled": { "alpha": 0.5 } }
    },

    "card": {
      "base": {
        "shape": "{vars.rXl}", "background": "{vars.panelBg}", "borderColor": "{vars.subtleBorder}", "borderWidth": 1,
        "shadowElevation": 0, "shadowColor": "{vars.shadow}", "insetShadeColor": "{vars.none}", "interactionOverlay": "{vars.none}"
      }
    },

    "listTile": {
      "base": {
        "shape": "{vars.r}", "contentPadding": ["{vars.rowPadH}", "{vars.rowPadV}"], "minimumHeight": "{vars.rowH}", "background": "{vars.none}", "selectedBackground": "{vars.muted}", "borderWidth": 0, "shadowElevation": 0,
        "titleForeground": "{vars.fg}", "subtitleForeground": "{vars.mutedFg}",
        "selectedTitleForeground": "{vars.fg}", "selectedSubtitleForeground": "{vars.mutedFg}",
        "interactionOverlay": "{vars.none}"
      },
      "states": {
        "hovered": { "interactionOverlay": ["gradient", "{vars.wash}", "{vars.wash}"] },
        "pressed": { "interactionOverlay": ["gradient", "{vars.wash}", "{vars.wash}"] },
        "focused": { "interactionOverlay": ["gradient", "{vars.wash}", "{vars.wash}"] }
      }
    },

    "icon": { "base": { "size": 20 } },

    "separator": { "base": { "color": "{vars.subtleBorder}", "highlightColor": "{vars.none}", "thickness": 1 } },

    "dialog": {
      "base": {
        "shape": "{vars.rLg}", "panelBackground": "{vars.bg}", "panelBorderColor": "{vars.border}", "panelBorderWidth": 1,
        "panelGlowColor": "{vars.none}", "panelBottomRimColor": null, "panelShadowElevation": 18, "panelShadowColor": "{vars.shadow}",
        "titleBarBackground": "{vars.bg}", "titleBarForeground": "{vars.fg}", "titleBarBorderColor": "{vars.none}", "titleBarDividerThickness": 0,
        "footerBackground": "{vars.bg}", "footerBorderColor": "{vars.none}", "footerDividerThickness": 0,
        "scrimColor": "#00000080", "descriptionForeground": "{vars.mutedFg}",
        "closeCapBackground": "{vars.none}", "closeCapForeground": "{vars.mutedFg}", "closeCapBorderColor": "{vars.none}", "closeCapBorderWidth": 0,
        "closeCapGlowColor": "{vars.none}", "closeCapShape": "pill", "closeCapSize": 32, "closeTargetSize": 36, "closeCapElevation": 0, "closeCapRaisedElevation": 0, "closeCapPressedElevation": 0,
        "closeCapTint": "{vars.none}", "closeCapFocusBorderColor": "{vars.ring}", "closeScaleHover": 1, "closeScalePressed": 1
      },
      "states": {
        "hovered": { "closeCapBackground": "{vars.muted}", "closeCapForeground": "{vars.fg}" },
        "pressed": { "closeCapBackground": "{vars.muted}", "closeCapForeground": "{vars.fg}" },
        "focused": { "closeCapForeground": "{vars.fg}" }
      }
    },

    "dropdownMenu": {
      "base": {
        "panelBackground": "{vars.bg}", "panelShape": "{vars.r}", "panelBorderColor": "{vars.border}", "panelBorderWidth": 1, "panelGlowColor": "{vars.none}",
        "panelShadowElevation": 6, "panelShadowColor": "{vars.shadow}", "iconSize": 16, "itemShape": "{vars.rSm}", "itemForeground": "{vars.fg}",
        "itemActiveBackground": "{vars.muted}", "itemSelectedBackground": "{vars.muted}", "itemActiveForeground": "{vars.fg}", "itemActiveElevation": 0,
        "itemHoverScale": 1, "itemPressedScale": 1, "itemMutedForeground": "{vars.mutedFg}", "groupLabelForeground": "{vars.mutedFg}",
        "separatorBrush": "{vars.border}", "separatorThickness": 1,
        "itemBorderColor": "{vars.none}", "itemBorderWidth": 0, "itemGlowColor": "{vars.none}", "itemActiveBorderColor": "{vars.none}",
        "itemOrbColor": null, "itemBottomRimColor": null, "itemShadowColor": "{vars.none}", "itemOverlayBrush": "{vars.none}",
        "itemIconTint": "{vars.mutedFg}", "itemDestructiveBackground": "{vars.muted}", "itemDestructiveForeground": "{vars.destructiveText}"
      },
      "states": {
        "hovered":  { "itemIconTint": "{vars.fg}", "itemBackground": "{vars.muted}" },
        "focused":  { "itemIconTint": "{vars.fg}", "itemBackground": "{vars.muted}" },
        "pressed":  { "itemIconTint": "{vars.fg}", "itemBackground": "{vars.muted}" },
        "selected": { "itemIconTint": "{vars.fg}", "itemBackground": "{vars.muted}" }
      }
    },

    "tooltip": {
      "base": { "background": "{vars.primary}", "foreground": "{vars.primaryFg}", "shape": "{vars.r}", "borderWidth": 0, "shadowElevation": 0 }
    },

    "autocomplete": {
      "base": {
        "panelBackground": "{vars.bg}", "panelShape": "{vars.r}", "panelBorderColor": "{vars.border}", "panelBorderWidth": 1, "panelGlowColor": "{vars.none}",
        "panelShadowElevation": 6, "panelShadowColor": "{vars.shadow}", "panelBottomRimColor": null,
        "dividerColor": "{vars.border}", "dividerSecondaryColor": "{vars.none}",
        "itemBackground": "{vars.none}", "highlightedItemBackground": "{vars.muted}", "itemForeground": "{vars.fg}", "highlightedItemForeground": "{vars.fg}",
        "itemShape": "{vars.rSm}", "itemBorderColor": "{vars.none}", "itemBorderWidth": 0, "itemShadowElevation": 0, "itemInnerGlowColor": "{vars.none}",
        "itemInteractionOverlay": "{vars.none}", "itemInteractionTint": "{vars.none}", "itemHoverScale": 1, "itemPressedScale": 1
      },
      "states": {
        "hovered": { "itemBackground": "{vars.muted}" },
        "focused": { "itemBackground": "{vars.muted}" },
        "pressed": { "itemBackground": "{vars.muted}" }
      }
    },

    "bottomSheet": {
      "base": {
        "background": "{vars.bg}", "foreground": "{vars.fg}", "shape": ["{vars.rXl}", "{vars.rXl}", 0, 0], "borderColor": "{vars.border}", "borderWidth": 1,
        "shadowElevation": 0, "shadowColor": "{vars.shadow}", "innerGlowColor": "{vars.none}", "bottomRimColor": null, "orbColor": null, "overlayBrush": "{vars.none}",
        "handleColor": "{vars.border}", "handleBrush": "{vars.border}"
      }
    },

    "modalBottomSheet": {
      "base": {
        "background": "{vars.bg}", "foreground": "{vars.fg}", "shape": ["{vars.rXl}", "{vars.rXl}", 0, 0], "borderColor": "{vars.border}", "borderWidth": 1,
        "shadowElevation": 0, "shadowColor": "{vars.shadow}", "innerGlowColor": "{vars.none}", "bottomRimColor": null, "orbColor": null, "overlayBrush": "{vars.none}",
        "handleColor": "{vars.border}", "handleBrush": "{vars.border}", "scrimColor": "#00000080", "scrimBrush": "#00000080"
      }
    },

    "drawer": {
      "base": {
        "background": "{vars.bg}", "foreground": "{vars.fg}", "shape": "rect", "borderColor": "{vars.border}", "borderWidth": 1,
        "shadowElevation": 0, "shadowColor": "{vars.shadow}", "innerGlowColor": "{vars.none}", "bottomRimColor": null, "orbColor": null, "overlayBrush": "{vars.none}",
        "scrimColor": "#00000080", "scrimBrush": "#00000080"
      }
    },

    "loading": {
      "base": {
        "color": "{vars.primary}", "trackColor": "{vars.muted}", "fillBrush": "{vars.primary}", "glossBrush": "{vars.none}", "highlightColor": "{vars.none}",
        "trackBackground": "{vars.muted}", "trackBorderColor": "{vars.none}", "trackBorderWidth": 0, "trackGlowColor": "{vars.none}", "trackBottomRimColor": null,
        "linearShape": "pill", "segmentBackground": "{vars.primary}", "segmentBorderColor": "{vars.none}", "ringBorderColor": "{vars.none}",
        "skeletonBackground": "{vars.muted}", "skeletonShimmerColor": "{vars.wash}"
      }
    },

    "avatar": {
      "base": {
        "shape": "pill", "background": "{vars.muted}", "initialsBackground": "{vars.muted}", "foreground": "{vars.fg}", "borderColor": "{vars.none}", "borderWidth": 0,
        "borderBrush": "{vars.none}", "shadowElevation": 0, "shadowColor": "{vars.none}", "innerGlowColor": "{vars.none}", "bottomRimColor": null,
        "imageOverlay": "{vars.none}", "interactionOverlay": "{vars.none}"
      }
    },

    "radioGroup": {
      "base": {
        "indicatorShape": "pill", "indicatorBackground": "{vars.bg}", "selectedIndicatorBackground": "{vars.bg}", "indicatorSize": [16, 16], "dotSize": 8,
        "dotColor": "{vars.primary}", "dotBrush": "{vars.primary}", "dotShape": "pill", "indicatorBorderColor": "{vars.primary}", "indicatorBorderWidth": 1,
        "labelColor": "{vars.fg}", "selectedLabelColor": "{vars.fg}", "indicatorGlowColor": "{vars.none}", "indicatorElevation": 0, "indicatorBottomRimColor": null,
        "indicatorShadows": ["{vars.none}"], "indicatorHoverScale": 1, "indicatorPressedScale": 1,
        "indicatorInteractionOverlay": "{vars.none}", "indicatorInteractionRim": "{vars.none}", "indicatorInteractionTint": "{vars.none}"
      },
      "states": { "disabled": { "alpha": 0.5 }, "focused": { "indicatorBorderColor": "{vars.ring}", "indicatorBorderWidth": 2 } }
    },

    "triStateCheckbox": {
      "base": {
        "faceShape": "{vars.rSm}", "faceSize": [16, 16], "faceBackground": "{vars.bg}", "faceBorderColor": "{vars.primary}", "faceBorderWidth": 1,
        "selectedFaceBackground": "{vars.primary}", "indeterminateFaceBackground": "{vars.primary}", "selectedFaceBorderColor": "{vars.primary}",
        "selectedFaceForeground": "{vars.primaryFg}", "dashBrush": "{vars.primaryFg}", "faceGlowColor": "{vars.none}", "selectedFaceGlowColor": "{vars.none}",
        "faceElevation": 0, "faceBottomRimColor": null, "faceShadows": ["{vars.none}"], "faceInteractionOverlay": "{vars.none}", "faceInteractionRim": "{vars.none}",
        "faceInteractionTint": "{vars.none}", "faceHoverScale": 1, "facePressedScale": 1
      },
      "states": { "disabled": { "faceAlpha": 0.5 }, "focused": { "faceBorderColor": "{vars.ring}", "faceBorderWidth": 2 } }
    },

    "disclosure": {
      "base": {
        "background": "{vars.bg}", "foreground": "{vars.fg}", "shape": "{vars.r}", "borderColor": "{vars.border}", "borderWidth": 1, "shadowElevation": 0,
        "shadows": ["{vars.none}"], "innerGlowColor": "{vars.none}", "bottomRimColor": null, "headerBackground": "{vars.none}", "contentBackground": "{vars.none}",
        "chevronForeground": "{vars.mutedFg}", "headerPressedScale": 1,
        "headerInteractionOverlay": "{vars.none}", "headerInteractionRim": "{vars.none}", "headerInteractionTint": "{vars.none}"
      },
      "states": {
        "hovered": { "headerBackground": "{vars.muted}" },
        "pressed": { "headerBackground": "{vars.muted}" },
        "focused": { "headerBackground": "{vars.muted}", "borderColor": "{vars.ring}" }
      }
    },

    "pullToRefresh": {
      "base": {
        "indicatorShape": "pill", "indicatorBackground": "{vars.bg}", "indicatorBorderColor": "{vars.border}", "indicatorBorderWidth": 1, "indicatorShadowElevation": 2,
        "indicatorShadowColor": "{vars.shadow}", "indicatorInnerGlowColor": "{vars.none}", "indicatorBottomRimColor": null,
        "indicatorTrackBackground": "{vars.muted}", "indicatorProgressBackground": "{vars.primary}"
      }
    },

    "tabGroup": {
      "base": {
        "listBackground": "{vars.muted}", "listShape": "{vars.r}", "listBorderColor": "{vars.none}", "listBorderWidth": 0, "listShadowElevation": 0,
        "tabShape": "{vars.rSm}", "selectedTabBackground": "{vars.bg}", "selectedTabForeground": "{vars.fg}", "unselectedTabForeground": "{vars.mutedFg}",
        "selectedTabBorderColor": "{vars.none}", "tabGlowColor": "{vars.none}", "tabElevation": 1, "tabHoverScale": 1, "tabPressedScale": 1
      }
    },

    "segmentedButton": {
      "base": {
        "background": "{vars.bg}", "foreground": "{vars.fg}", "borderColor": "{vars.border}", "borderWidth": 1, "shadowElevation": 0,
        "interactionOverlay": "{vars.none}", "interactionRim": "{vars.none}", "motion": { "hoverScale": 1, "pressedScale": 1 }
      },
      "states": { "hovered": { "background": "{vars.muted}" }, "selected": { "background": "{vars.muted}" } }
    },

    "scrollbar": {
      "base": { "trackBackground": "{vars.none}", "thumbBackground": "{vars.border}", "thumbBorderColor": "{vars.none}", "thumbInnerGlowColor": "{vars.none}", "thumbBottomRimColor": null, "trackInnerGlowColor": "{vars.none}", "trackBottomRimColor": null, "thumbInteractionOverlay": "{vars.none}" },
      "states": { "hovered": { "thumbBackground": "{vars.mutedFg}" }, "pressed": { "thumbBackground": "{vars.mutedFg}" } }
    },

    "snackbar": {
      "base": { "background": "{vars.bg}", "foreground": "{vars.fg}", "borderColor": "{vars.border}", "borderWidth": 1, "shape": "{vars.r}", "shadowElevation": 8, "shadowColor": "{vars.shadow}" }
    },

    "topAppBar": { "base": { "background": "{vars.bg}", "separatorColor": "{vars.none}" } },

    "bottomNavigationBar": {
      "variants": {
        "main": {
          "base": {
            "background": "{vars.panelBg}", "foreground": "{vars.fg}", "shape": "rect", "borderWidth": 0, "shadowElevation": 0,
            "minimumHeight": 64, "contentPadding": [8, 6], "itemSpacing": 4, "insetsInsideSurface": true,
            "overlayBrush": ["linear", 180, ["{vars.subtleBorder}", 0], ["{vars.subtleBorder}", 0.015], ["#00000000", 0.015], ["#00000000", 1]]
          }
        },
        "item": {
          "base": {
            "background": "{vars.none}", "foreground": "{vars.mutedFg}", "shape": "{vars.r}", "minimumHeight": 52, "iconSize": 24, "iconLabelSpacing": 4, "borderWidth": 0, "borderColor": "{vars.none}",
            "shadowElevation": 0, "innerGlowColor": "{vars.none}", "bottomRimColor": null, "orbColor": null, "overlayBrush": "{vars.none}",
            "hoverScale": 1, "pressedScale": 1, "labelStyle": { "fontSize": 12, "lineHeight": 16, "fontWeight": 500 }
          },
          "states": {
            "hovered":  { "background": "{vars.wash}", "foreground": "{vars.fg}" },
            "pressed":  { "background": "{vars.wash}", "foreground": "{vars.fg}" },
            "focused":  { "background": "{vars.wash}", "foreground": "{vars.fg}", "borderWidth": 2, "borderColor": "{vars.ring}" },
            "selected": { "background": "{vars.none}", "foreground": "{vars.primary}", "labelStyle": { "fontWeight": 600 } },
            "disabled": { "alpha": 0.5 }
          }
        }
      }
    },

    "sidebar": {
      "variants": {
        "root": {
          "base": {
            "background": "{vars.panelBg}", "foreground": "{vars.fg}", "shape": "rect", "borderWidth": 0, "shadowElevation": 0,
            "overlayBrush": "{vars.none}"
          }
        },
        "header": { "base": { "background": "{vars.none}", "dividerColor": "{vars.none}", "dividerWidth": 0, "dividerHighlightColor": "{vars.none}" } },
        "footer": { "base": { "background": "{vars.none}", "dividerColor": "{vars.subtleBorder}", "dividerWidth": 1, "dividerHighlightColor": "{vars.none}" } },
        "group": {
          "base": {
            "labelStyle": { "fontSize": 12, "lineHeight": 16, "fontWeight": 600 }, "labelForeground": "{vars.groupLabelFg}",
            "labelMinimumHeight": 30, "labelPadding": [10, 6],
            "labelHoveredBackground": "{vars.muted}", "labelFocusedBackground": "{vars.muted}", "labelPressedBackground": "{vars.muted}",
            "labelBorderColor": "{vars.none}", "labelBorderWidth": 0, "labelInnerGlowColor": "{vars.none}", "labelShape": "{vars.r}", "labelOverlayBrush": "{vars.none}",
            "separatorBrush": "{vars.subtleBorder}"
          }
        },
        "item": {
          "base": {
            "background": "{vars.none}", "foreground": "{vars.fg}", "iconTint": "{vars.mutedFg}", "iconSize": 20, "iconLabelSpacing": 12, "minimumHeight": 40, "contentPadding": [10, 8],
            "labelStyle": { "fontSize": 14, "lineHeight": 20, "fontWeight": 500 },
            "shape": "{vars.r}", "borderWidth": 0, "borderColor": "{vars.none}",
            "shadowElevation": 0, "innerGlowColor": "{vars.none}", "bottomRimColor": null, "orbColor": null, "overlayBrush": "{vars.none}",
            "hoverScale": 1, "pressedScale": 1, "hoverBackground": "{vars.muted}", "focusBackground": "{vars.muted}", "pressedBackground": "{vars.muted}",
            "selectedBackground": "{vars.selectedBg}", "selectedIndicatorColor": "{vars.primary}", "selectedIndicatorBrush": "{vars.primary}", "selectedIndicatorWidth": 3
          },
          "states": {
            "hovered":  { "background": "{vars.muted}", "iconTint": "{vars.fg}" },
            "focused":  { "background": "{vars.muted}", "iconTint": "{vars.fg}", "borderWidth": 2, "borderColor": "{vars.ring}" },
            "pressed":  { "background": "{vars.muted}", "iconTint": "{vars.fg}" },
            "selected": { "background": "{vars.selectedBg}", "foreground": "{vars.fg}", "iconTint": "{vars.primary}", "labelStyle": { "fontWeight": 600 } }
          }
        }
      }
    },

    "mediaCard": {
      "variants": {
        "root": {
          "base": { "shape": "{vars.rLg}", "borderWidth": 0 },
          "states": {
            "hovered": { "highlightBackground": ["gradient", "{vars.wash}", "{vars.wash}"], "borderColor": "{vars.none}", "borderWidth": 0, "shadowElevation": 0, "innerGlowColor": "{vars.none}" },
            "pressed": { "highlightBackground": ["gradient", "{vars.wash}", "{vars.wash}"], "borderColor": "{vars.none}", "borderWidth": 0, "shadowElevation": 0, "innerGlowColor": "{vars.none}", "scale": 0.98 },
            "focused": { "highlightBackground": ["gradient", "{vars.wash}", "{vars.wash}"], "borderColor": "{vars.ring}", "borderWidth": 2, "shadowElevation": 0, "innerGlowColor": "{vars.none}" },
            "error":   { "background": ["alpha", "{vars.destructive}", 0.12] }
          }
        },
        "artwork": { "base": { "shape": "{vars.rLg}" } },
        "info": { "base": { "padding": [2, 8, 2, 4], "spacing": 3, "titleStyle": { "fontSize": 14, "lineHeight": 20, "fontWeight": 600 }, "subtitleStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" } } }
      }
    },

    "mediaListTile": {
      "base": { "shape": "{vars.r}", "borderColor": "{vars.none}", "borderWidth": 0 },
      "states": {
        "hovered":  { "background": ["gradient", "{vars.wash}", "{vars.wash}"] },
        "pressed":  { "background": ["gradient", "{vars.wash}", "{vars.wash}"] },
        "selected": { "background": "{vars.muted}" }
      }
    },

    "mediaArtwork": { "base": { "shape": "{vars.rLg}", "background": "{vars.surfaceBg}", "borderColor": "{vars.none}", "borderWidth": 0 } },

    "section": {
      "variants": {
        "header": {
          "base": { "spacing": 12, "horizontalPadding": 16, "itemSpacing": 14, "titleOffset": 0, "titleStyle": { "fontSize": 22, "fontWeight": 700 } }
        }
      }
    },

    "floatingPlayer": {
      "variants": {
        "root": {
          "base": {
            "background": "{vars.surfaceBg}", "shape": "{vars.rXl}", "borderColor": "{vars.subtleBorder}", "borderWidth": 1, "shadowElevation": 0,
            "horizontalMargin": 10, "contentPadding": [10, 0], "progressHeight": 2, "progressSpacing": 8, "controlsSpacing": 2
          }
        },
        "artwork": { "base": { "size": 46, "shape": "{vars.rSm}", "background": "{vars.muted}", "spacing": 10 } },
        "info": { "base": { "titleStyle": { "fontSize": 15, "lineHeight": 20, "fontWeight": 600 }, "subtitleStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" } } }
      }
    },

    "largePlayer": {
      "variants": {
        "root": { "base": { "tint": "{vars.panelBg}", "contentPadding": [16, 10] } },
        "artwork": { "base": { "size": 52, "shape": "{vars.rSm}", "background": "{vars.muted}", "spacing": 12 } },
        "info": { "base": { "titleStyle": { "fontSize": 15, "lineHeight": 20, "fontWeight": 600 }, "artistStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" }, "heartSpacing": 8 } },
        "transport": { "base": { "timeStyle": { "fontSize": 12, "lineHeight": 16, "color": "{vars.mutedFg}" }, "activeTint": "{vars.primary}", "inactiveTint": "{vars.mutedFg}", "volumeWidthFraction": 0.42 } }
      }
    },

    "expandedPlayer": {
      "variants": {
        "root": { "base": { "contentPadding": [20, 0], "topSpacing": 4 } },
        "artwork": { "base": { "widthFraction": 0.84, "shape": "{vars.rXl}", "background": "{vars.surfaceBg}", "padding": [0, 10, 0, 18] } },
        "info": { "base": { "rowPadding": [0, 0], "titleStyle": { "fontSize": 22, "lineHeight": 28, "fontWeight": 700 }, "artistStyle": { "fontSize": 16, "lineHeight": 22, "color": "{vars.mutedFg}" } } },
        "transport": { "base": { "seekPadding": [0, 20, 0, 0], "timePadding": [0, 4, 0, 0], "timeStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" }, "controlsPadding": [0, 18, 0, 14], "playIconSize": 30, "activeTint": "{vars.primary}", "inactiveTint": "{vars.mutedFg}" } },
        "lyrics": { "base": { "shadowElevation": 0 } },
        "optionTile": { "base": { "contentPadding": [8, 10], "iconSize": 24, "spacing": 8, "labelStyle": { "fontSize": 12, "lineHeight": 15, "fontWeight": 500, "color": "{vars.fg}" } } }
      }
    },

    "playerQueue": {
      "variants": {
        "row": {
          "base": { "thumbShape": "{vars.rSm}", "thumbBackground": "{vars.muted}" },
          "states": { "selected": { "titleStyle": { "fontWeight": 600, "color": "{vars.primary}" } } }
        }
      }
    },

    "trackList": {
      "variants": {
        "row": {
          "base": {
            "artworkShape": "{vars.rSm}",
            "artworkOverlay": "#00000066",
            "artistStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" },
            "albumStyle": { "color": "{vars.mutedFg}" },
            "durationWidth": 46,
            "trailingSpacing": 6
          },
          "states": {
            "selected": {
              "titleStyle": { "fontWeight": 600, "color": "{vars.primary}" },
              "selectedBackground": "{vars.selectedBg}"
            }
          }
        }
      }
    },

    "trackOptions": { "base": { "headerArtworkShape": "{vars.r}" } },

    "collectionHeader": {
      "base": {
        "artworkShape": "{vars.rLg}",
        "collapsedArtworkShape": "{vars.rSm}",
        "buttonSpacing": 8,
        "compactTitleStyle": { "fontSize": 18, "lineHeight": 24, "fontWeight": 700 },
        "compactDescriptionStyle": { "fontSize": 13, "lineHeight": 18, "color": "{vars.mutedFg}" },
        "ownerStyle": { "fontSize": 13, "lineHeight": 18, "fontWeight": 500, "color": "{vars.mutedFg}" }
      }
    },

    "featuredCarousel": { "base": { "cardShape": "{vars.rXl}" } },

    "emptyState": { "base": { "iconBoxShape": "{vars.r}", "iconBoxBackground": "{vars.muted}", "iconBoxBorderColor": "{vars.border}" } },

    "loginRequired": { "base": { "badgeShape": "{vars.r}", "badgeBackground": "{vars.muted}" } },

    "connectBanner": {
      "variants": { "row": { "base": { "shape": "{vars.r}" } } }
    }
  }
}
"""

internal const val PHOSPHOR_ASSETS_JSON = """
{
  "fonts": {
    "Phosphor": [
      {
        "src": "fonts/phosphor.ttf",
        "weight": 400
      }
    ]
  },
  "iconPack": {
    "font": "Phosphor",
    "icons": {
      "activity": "U+E000",
      "airplay": "U+E004",
      "arrow-left-right": "U+E0A0",
      "arrow-up": "U+E08E",
      "arrow-up-down": "U+E098",
      "audio-lines": "U+E802",
      "ban": "U+E3DE",
      "bluetooth": "U+E0DA",
      "check": "U+E182",
      "chevron-down": "U+E136",
      "chevron-left": "U+E138",
      "chevron-right": "U+E13A",
      "chevron-up": "U+E13C",
      "circle-alert": "U+E4E2",
      "circle-check": "U+E184",
      "circle-pause": "U+E3A0",
      "circle-play": "U+E3D2",
      "circle-stop": "U+E46E",
      "clipboard": "U+E196",
      "clock": "U+E19A",
      "copy": "U+E1CA",
      "database": "U+E1DE",
      "disc-3": "U+ECAC",
      "download": "U+E20C",
      "ellipsis": "U+E1FE",
      "external-link": "U+E5DE",
      "eye": "U+E220",
      "file-down": "U+E232",
      "file-text": "U+E23A",
      "folder": "U+E24A",
      "folder-open": "U+E256",
      "folder-plus": "U+E258",
      "globe": "U+E288",
      "grip-vertical": "U+EAE2",
      "headphones": "U+E2A6",
      "heart": "U+E2A8",
      "house": "U+E2C2",
      "import": "U+E20A",
      "info": "U+E2CE",
      "languages": "U+E4A2",
      "layout-grid": "U+E464",
      "library": "U+E758",
      "link": "U+E2E2",
      "list": "U+E2F0",
      "list-filter": "U+E266",
      "list-minus": "U+EE0C",
      "list-music": "U+E6AA",
      "lock": "U+E2FA",
      "log-in": "U+E428",
      "map-pin": "U+E316",
      "maximize": "U+E0A6",
      "maximize-2": "U+E0A6",
      "minus": "U+E32A",
      "monitor-smartphone": "U+EBA4",
      "moon": "U+E330",
      "music": "U+E340",
      "package": "U+E390",
      "package-plus": "U+E1DA",
      "palette": "U+E6C8",
      "panel-left": "U+E062",
      "panel-right": "U+E064",
      "pause": "U+E39E",
      "pencil": "U+E3B4",
      "play": "U+E3D0",
      "plus": "U+E3D4",
      "refresh-cw": "U+E094",
      "repeat": "U+E3F6",
      "repeat-1": "U+E3F8",
      "rotate-cw": "U+E036",
      "scissors": "U+EAE0",
      "search": "U+E30C",
      "server": "U+E2A0",
      "settings": "U+E272",
      "shapes": "U+EC5E",
      "share-2": "U+E408",
      "shuffle": "U+E422",
      "skip-back": "U+E5A4",
      "skip-forward": "U+E5A6",
      "sliders-vertical": "U+E432",
      "sparkles": "U+E6A2",
      "speaker": "U+EA08",
      "square": "U+E45E",
      "square-check": "U+E186",
      "square-minus": "U+ED4C",
      "square-plus": "U+ED4A",
      "square-x": "U+E4FA",
      "tag": "U+E478",
      "text-align-start": "U+E484",
      "trash-2": "U+E4A6",
      "tv": "U+E754",
      "upload": "U+E4C0",
      "usb": "U+E956",
      "user": "U+E4C2",
      "user-minus": "U+E4CE",
      "volume-1": "U+E44C",
      "volume-2": "U+E44A",
      "volume-x": "U+E45A",
      "wifi": "U+E4EA",
      "x": "U+E4F6",
      "zap": "U+E2DE"
    }
  }
}
"""
