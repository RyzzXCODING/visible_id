package com.alpoyy.visible.gui;

import com.alpoyy.visible.config.ModConfig;
import io.wispforest.owo.braid.core.Color;

/**
 * Crystal Glass theme tokens. The accent color is user-configurable and
 * feeds every interactive element; surfaces stay dark and translucent so
 * the blurred world remains visible behind the interface.
 */
public final class CrystalTheme {
  private CrystalTheme() {
  }

  // ── Accent (user configurable) ────────────────────────────────────────────

  public static int accentRgb() {
    return ModConfig.INSTANCE.accentColor & 0xFFFFFF;
  }

  public static Color accent() {
    return fromRgb(accentRgb(), 1.0);
  }

  public static Color accent(double alpha) {
    return fromRgb(accentRgb(), alpha);
  }

  public static int accentArgb(double alpha) {
    return argb(accentRgb(), alpha);
  }

  // ── Color helpers ─────────────────────────────────────────────────────────

  public static Color fromRgb(int rgb, double alpha) {
    return Color.values(
      ((rgb >> 16) & 0xFF) / 255.0,
      ((rgb >> 8) & 0xFF) / 255.0,
      (rgb & 0xFF) / 255.0,
      alpha
    );
  }

  public static int argb(int rgb, double alpha) {
    int a = (int) Math.round(Math.clamp(alpha, 0.0, 1.0) * 255.0);
    return (a << 24) | (rgb & 0xFFFFFF);
  }

  public static int blendRgb(int from, int to, double t) {
    int ar = (from >> 16) & 0xFF, ag = (from >> 8) & 0xFF, ab = from & 0xFF;
    int br = (to >> 16) & 0xFF, bg = (to >> 8) & 0xFF, bb = to & 0xFF;
    int r = (int) Math.round(ar + (br - ar) * t);
    int g = (int) Math.round(ag + (bg - ag) * t);
    int b = (int) Math.round(ab + (bb - ab) * t);
    return (r << 16) | (g << 8) | b;
  }

  // ── HSV math for the color picker ─────────────────────────────────────────

  public static int hsvToRgb(float hue, float saturation, float value) {
    hue = (hue % 1.0f + 1.0f) % 1.0f;
    int h = (int) (hue * 6.0f) % 6;
    float f = hue * 6.0f - h;
    float p = value * (1 - saturation);
    float q = value * (1 - f * saturation);
    float t = value * (1 - (1 - f) * saturation);

    return switch (h) {
      case 0 -> rgb255(value, t, p);
      case 1 -> rgb255(q, value, p);
      case 2 -> rgb255(p, value, t);
      case 3 -> rgb255(p, q, value);
      case 4 -> rgb255(t, p, value);
      default -> rgb255(value, p, q);
    };
  }

  public static float[] rgbToHsv(int rgb) {
    float r = ((rgb >> 16) & 0xFF) / 255f;
    float g = ((rgb >> 8) & 0xFF) / 255f;
    float b = (rgb & 0xFF) / 255f;

    float max = Math.max(r, Math.max(g, b));
    float min = Math.min(r, Math.min(g, b));
    float delta = max - min;

    float hue = 0f;
    if (delta > 0f) {
      if (max == r) {
        hue = ((g - b) / delta) % 6f;
      } else if (max == g) {
        hue = (b - r) / delta + 2f;
      } else {
        hue = (r - g) / delta + 4f;
      }
      hue /= 6f;
      hue = (hue % 1.0f + 1.0f) % 1.0f;
    }

    float saturation = max <= 0f ? 0f : delta / max;
    return new float[]{hue, saturation, max};
  }

  private static int rgb255(float r, float g, float b) {
    return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
  }

  // ── Surfaces (translucent dark glass) ─────────────────────────────────────

  /** Main frosted panel body. */
  public static final int SURFACE = 0x990B1118;
  /** Raised elements: cards, rows. */
  public static final int SURFACE_RAISED = 0x8C141E2A;
  /** Inset wells: lists, input fields. */
  public static final int SURFACE_INSET = 0x8C060B12;
  /** Thin glass sheen drawn along the top edge of panels. */
  public static final int HIGHLIGHT = 0x1AFFFFFF;
  /** Soft shadow along the bottom edge of panels. */
  public static final int SHADOW = 0x4D000000;
  /** Control fill (buttons, switches at rest). */
  public static final int CONTROL = 0x59162230;
  public static final int CONTROL_HOVER = 0x78203042;

  // ── Text ──────────────────────────────────────────────────────────────────

  public static final int TEXT = 0xFFE9F2F8;
  public static final int TEXT_DIM = 0xFF97A9B6;
  public static final int TEXT_FAINT = 0xFF5F7180;

  // ── Derived accents ───────────────────────────────────────────────────────

  /** Pale accent used for thin borders. */
  public static int borderRgb() {
    return blendRgb(accentRgb(), 0xEAF4FB, 0.4);
  }

  public static double borderAlpha() {
    return 0.30;
  }

  /** Color for the hex/readout text matching the accent. */
  public static int accentTextRgb() {
    // lighten dark accents so they stay readable on glass
    return blendRgb(accentRgb(), 0xFFFFFF, 0.25);
  }
}
