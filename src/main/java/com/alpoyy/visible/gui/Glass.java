package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.animation.Easing;
import io.wispforest.owo.braid.core.Alignment;
import io.wispforest.owo.braid.core.Color;
import io.wispforest.owo.braid.core.Insets;
import io.wispforest.owo.braid.framework.BuildContext;
import io.wispforest.owo.braid.framework.instance.WidgetTransform;
import io.wispforest.owo.braid.framework.widget.Widget;
import io.wispforest.owo.braid.widgets.SpriteWidget;
import io.wispforest.owo.braid.widgets.animated.AnimatedAlign;
import io.wispforest.owo.braid.widgets.basic.*;
import io.wispforest.owo.braid.widgets.button.Clickable;
import io.wispforest.owo.braid.widgets.checkbox.Checkbox;
import io.wispforest.owo.braid.widgets.checkbox.TogglingClickable;
import io.wispforest.owo.braid.widgets.focus.Focusable;
import io.wispforest.owo.braid.widgets.label.Label;
import io.wispforest.owo.braid.widgets.label.LabelStyle;
import io.wispforest.owo.braid.widgets.stack.Stack;
import io.wispforest.owo.braid.widgets.stack.StackBase;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.time.Duration;
import java.util.function.Consumer;

import static com.alpoyy.visible.gui.CrystalTheme.*;

/**
 * Building blocks of the Crystal Glass interface: frosted translucent panels
 * with thin accent-tinted borders, soft top sheen and glass-style controls.
 */
public final class Glass {
  private Glass() {
  }

  // ── Labels ────────────────────────────────────────────────────────────────

  public static LabelStyle style(int rgb) {
    return new LabelStyle(null, fromRgb(rgb, 1.0), null, true);
  }

  public static Widget label(String translationKey) {
    return new Label(style(TEXT), true, Component.translatable(translationKey));
  }

  public static Widget label(Component text) {
    return new Label(style(TEXT), true, text);
  }

  public static Widget dimLabel(String translationKey) {
    return new Label(style(TEXT_DIM), true, Component.translatable(translationKey));
  }

  public static Widget dimLabel(Component text) {
    return new Label(style(TEXT_DIM), true, text);
  }

  public static Widget accentLabel(Component text) {
    return new Label(style(accentTextRgb()), true, text);
  }

  // ── Panels ────────────────────────────────────────────────────────────────

  /** Main frosted glass surface with a thin pale-accent border. */
  public static Widget panel(Widget child) {
    return new Stack(
      new StackBase(new CustomDraw((graphics, transform) -> paintPanel(graphics, transform, SURFACE, 1.0))),
      child
    );
  }

  /** Slightly raised glass card for rows and sections. */
  public static Widget card(Widget child) {
    return new Stack(
      new StackBase(new CustomDraw((graphics, transform) -> paintPanel(graphics, transform, SURFACE_RAISED, 0.75))),
      child
    );
  }

  /** Dark inset well for lists and inputs. */
  public static Widget well(Widget child) {
    return new Stack(
      new StackBase(new CustomDraw((graphics, transform) -> paintPanel(graphics, transform, SURFACE_INSET, 0.65))),
      child
    );
  }

  private static void paintPanel(io.wispforest.owo.braid.core.BraidGraphics graphics, WidgetTransform transform, int surface, double borderAlphaScale) {
    int w = (int) Math.ceil(transform.width());
    int h = (int) Math.ceil(transform.height());
    if (w <= 0 || h <= 0) return;

    // frosted translucent body
    graphics.fill(0, 0, w, h, surface);
    // glass sheen along the top edge
    graphics.fill(0, 0, w, 1, HIGHLIGHT);
    // soft shadow along the bottom edge
    graphics.fill(0, h - 1, w, h, SHADOW);
    // thin semi-transparent border
    graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), borderAlpha() * borderAlphaScale));
  }

  /** Thin horizontal divider with a faint accent tint. */
  public static Widget divider() {
    return new CustomDraw((graphics, transform) -> {
      int w = (int) Math.ceil(transform.width());
      if (w <= 0) return;
      graphics.fill(0, 0, w, 1, argb(borderRgb(), 0.16));
    });
  }

  // ── Buttons ───────────────────────────────────────────────────────────────

  public static Widget button(String translationKey, Runnable onClick) {
    return button(label(translationKey), onClick);
  }

  public static Widget button(Widget content, Runnable onClick) {
    return new HoverableBuilder((context, hovered) -> new Clickable(
      () -> {
        onClick.run();
        return true;
      },
      SoundEvents.UI_BUTTON_CLICK.value(),
      new Stack(
        new StackBase(new CustomDraw((graphics, transform) -> {
          int w = (int) Math.ceil(transform.width());
          int h = (int) Math.ceil(transform.height());
          if (w <= 0 || h <= 0) return;
          graphics.fill(0, 0, w, h, hovered ? CONTROL_HOVER : CONTROL);
          graphics.fill(0, 0, w, 1, hovered ? argb(0xFFFFFF, 0.10) : HIGHLIGHT);
          graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), hovered ? 0.55 : 0.30));
        })),
        content
      )
    ));
  }

  /** Small square glass button with a custom drawn glyph (used for close). */
  public static Widget iconButton(int glyphSize, GlyphDrawer drawer, String tooltipKey, Runnable onClick) {
    return new Tooltip(
      Component.translatable(tooltipKey),
      new HoverableBuilder((context, hovered) -> new Clickable(
        () -> {
          onClick.run();
          return true;
        },
        SoundEvents.UI_BUTTON_CLICK.value(),
        new Stack(
          new StackBase(new CustomDraw((graphics, transform) -> {
            int w = (int) Math.ceil(transform.width());
            int h = (int) Math.ceil(transform.height());
            if (w <= 0 || h <= 0) return;
            graphics.fill(0, 0, w, h, hovered ? CONTROL_HOVER : CONTROL);
            graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), hovered ? 0.55 : 0.25));
          })),
          new CustomDraw((graphics, transform) -> {
            int w = (int) transform.width();
            int h = (int) transform.height();
            drawer.draw(graphics, (w - glyphSize) / 2.0, (h - glyphSize) / 2.0, glyphSize, hovered);
          })
        )
      ))
    );
  }

  public interface GlyphDrawer {
    void draw(io.wispforest.owo.braid.core.BraidGraphics graphics, double x, double y, int size, boolean hovered);
  }

  // ── Tabs ──────────────────────────────────────────────────────────────────

  public static Widget tab(String translationKey, boolean selected, Runnable onClick) {
    return new Tooltip(
      Component.translatable(translationKey),
      new HoverableBuilder((context, hovered) -> new Clickable(
        () -> {
          onClick.run();
          return true;
        },
        SoundEvents.UI_BUTTON_CLICK.value(),
        new Stack(
          new StackBase(new CustomDraw((graphics, transform) -> {
            int w = (int) Math.ceil(transform.width());
            int h = (int) Math.ceil(transform.height());
            if (w <= 0 || h <= 0) return;
            if (selected) {
              // active tab: soft accent wash + crisp accent underline
              graphics.fill(0, 0, w, h, accentArgb(0.16));
              graphics.fill(0, h - 2, w, h, accentArgb(0.85));
              graphics.fill(0, 0, w, 1, argb(0xFFFFFF, 0.08));
            } else if (hovered) {
              graphics.fill(0, 0, w, h, CONTROL_HOVER);
              graphics.fill(0, h - 1, w, h, argb(0xFFFFFF, 0.14));
            }
          })),
          new Padding(
            Insets.vertical(3),
            new Center(
              selected ? accentLabel(Component.translatable(translationKey)) : dimLabel(Component.translatable(translationKey))
            )
          )
        )
      ))
    );
  }

  // ── Switch toggle ─────────────────────────────────────────────────────────

  /**
   * Crystal glass switch: glass track, sliding knob, accent when on.
   * The knob glides between the two ends when toggled.
   */
  public static Widget glassSwitch(boolean value, Consumer<Boolean> onChange) {
    return new Clickable(
      () -> {
        onChange.accept(!value);
        return true;
      },
      SoundEvents.UI_BUTTON_CLICK.value(),
      new Stack(
        new StackBase(new CustomDraw((graphics, transform) -> {
          int w = (int) Math.ceil(transform.width());
          int h = (int) Math.ceil(transform.height());
          if (w <= 0 || h <= 0) return;
          graphics.fill(0, 0, w, h, value ? accentArgb(0.45) : CONTROL);
          graphics.fill(0, 0, w, 1, value ? argb(0xFFFFFF, 0.14) : HIGHLIGHT);
          graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), value ? 0.5 : 0.25));
        })),
        new Padding(
          Insets.all(2),
          new AnimatedAlign(
            Duration.ofMillis(120),
            Easing.OUT_QUAD,
            value ? Alignment.RIGHT : Alignment.LEFT,
            new CustomDraw((graphics, transform) -> {
              int kw = (int) Math.ceil(transform.width());
              int kh = (int) Math.ceil(transform.height());
              if (kw <= 0 || kh <= 0) return;
              graphics.fill(0, 0, kw, kh, value ? 0xFFFFFFFF : 0xFFB9C9D4);
              graphics.drawRectOutline(0, 0, kw, kh, argb(accentRgb(), 0.55));
            })
          )
        )
      )
    );
  }

  // ── Icon toggle (semantic icons: armor, trim, glint, ...) ─────────────────

  public static Widget iconToggle(net.minecraft.resources.Identifier activeTexture,
                                  net.minecraft.resources.Identifier inactiveTexture,
                                  boolean checked, boolean active,
                                  TogglingClickable.CheckboxCallback onUpdate) {
    var background = new Builder(context2 ->
      new SpriteWidget(Focusable.shouldShowHighlight(context2) ? Checkbox.HIGHLIGHTED_TEXTURE : Checkbox.TEXTURE));

    return new TogglingClickable(
      checked,
      active ? onUpdate : null,
      SoundEvents.UI_BUTTON_CLICK.value(),
      new Stack(
        new StackBase(background),
        new SpriteWidget(checked ? activeTexture : inactiveTexture)
      )
    );
  }
}
