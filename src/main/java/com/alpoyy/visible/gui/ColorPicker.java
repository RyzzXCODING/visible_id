package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.core.Alignment;
import io.wispforest.owo.braid.core.Constraints;
import io.wispforest.owo.braid.core.Insets;
import io.wispforest.owo.braid.framework.BuildContext;
import io.wispforest.owo.braid.framework.instance.WidgetTransform;
import io.wispforest.owo.braid.framework.proxy.WidgetState;
import io.wispforest.owo.braid.framework.widget.StatefulWidget;
import io.wispforest.owo.braid.framework.widget.Widget;
import io.wispforest.owo.braid.widgets.basic.*;
import io.wispforest.owo.braid.widgets.button.Clickable;
import io.wispforest.owo.braid.widgets.flex.Column;
import io.wispforest.owo.braid.widgets.flex.CrossAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Flexible;
import io.wispforest.owo.braid.widgets.flex.MainAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Row;
import io.wispforest.owo.braid.widgets.label.Label;
import io.wispforest.owo.braid.widgets.slider.slider.Slider;
import io.wispforest.owo.braid.widgets.stack.Stack;
import io.wispforest.owo.braid.widgets.stack.StackBase;
import io.wispforest.owo.braid.widgets.textinput.MaxLengthFormatter;
import io.wispforest.owo.braid.widgets.textinput.TextEditingController;
import io.wispforest.owo.braid.widgets.textinput.TextEditingValue;
import io.wispforest.owo.braid.widgets.textinput.TextBox;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static com.alpoyy.visible.gui.CrystalTheme.*;
import static com.alpoyy.visible.config.ModConfig.DEFAULT_ACCENT_COLOR;
import static com.alpoyy.visible.gui.Glass.dimLabel;
import static com.alpoyy.visible.gui.Glass.style;
import static com.alpoyy.visible.gui.Glass.well;

/**
 * Full-spectrum Crystal Glass color picker.
 * <p>
 * A 2D saturation/brightness field and a full hue spectrum bar give
 * continuous access to virtually any color. A hex field and RGB sliders
 * allow exact input; presets and a reset button are shortcuts only and
 * never restrict the selectable range.
 */
public class ColorPicker extends StatefulWidget {
  public ColorPicker() {
  }

  @Override
  public WidgetState<?> createState() {
    return new State();
  }

  static class State extends WidgetState<ColorPicker> {
    private static final int SV_WIDTH = 116;
    private static final int SV_HEIGHT = 92;
    private static final int HUE_WIDTH = 12;

    private static final int[] PRESETS = {
      0x4FD8EB, // crystal (default)
      0x2DD4BF, // aqua
      0x51CF66, // mint
      0xB2F2BB, // pale green
      0xFCC419, // gold
      0xFF922B, // amber
      0xFF6B81, // rose
      0xC084FC, // violet
      0x74C0FC, // sky
      0xF1F3F5  // frost
    };

    private float hue = 0.52f, saturation = 0.66f, value = 0.92f;
    private TextEditingController hexController;
    private boolean syncingFromController = false;
    private boolean colorValid = true;

    @Override
    public void init() {
      loadFromConfig();
      hexController = new TextEditingController(hexOf(currentColor()));
      hexController.addListener(this::onHexEdited);
    }

    @Override
    public void dispose() {
      hexController.removeListener(this::onHexEdited);
      super.dispose();
    }

    private void loadFromConfig() {
      float[] hsv = rgbToHsv(accentRgb());
      this.hue = hsv[0];
      this.saturation = hsv[1];
      this.value = hsv[2];
    }

    private int currentColor() {
      return hsvToRgb(hue, saturation, value);
    }

    private static String hexOf(int rgb) {
      return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    private void applyColor(int rgb, boolean persist) {
      float[] hsv = rgbToHsv(rgb);
      this.hue = hsv[0];
      this.saturation = hsv[1];
      this.value = hsv[2];
      this.colorValid = true;
      if (persist) {
        ModConfigAccess.updateAccent(rgb);
      }
      setState(() -> {
      });
      syncHexField();
    }

    private void syncHexField() {
      syncingFromController = true;
      try {
        hexController.setValue(new TextEditingValue(hexOf(currentColor()), hexController.value().selection()));
      } finally {
        syncingFromController = false;
      }
    }

    private void onHexEdited() {
      if (syncingFromController) return;
      String text = hexController.value().text().trim();
      int rgb = parseHex(text);
      if (rgb >= 0) {
        syncingFromController = true;
        try {
          float[] hsv = rgbToHsv(rgb);
          hue = hsv[0];
          saturation = hsv[1];
          value = hsv[2];
        } finally {
          syncingFromController = false;
        }
        colorValid = true;
        ModConfigAccess.updateAccent(rgb);
        setState(() -> {
        });
      } else {
        // keep editing possible; mark invalid until it parses again
        if (!text.isEmpty() && !text.equals("#")) {
          colorValid = false;
          setState(() -> {
          });
        }
      }
    }

    private static int parseHex(String text) {
      String t = text.startsWith("#") ? text.substring(1) : text;
      if (t.length() != 6) return -1;
      try {
        int rgb = Integer.parseInt(t, 16);
        return (rgb & 0xFFFFFF) == rgb ? rgb : -1;
      } catch (NumberFormatException e) {
        return -1;
      }
    }

    @Override
    public Widget build(BuildContext context) {
      int rgb = currentColor();

      var svField = new MouseArea(
        area -> {
          area.dragStartCallback((button, modifiers) -> pickSV(null));
          area.dragCallback((x, y, dx, dy) -> pickSV(new double[]{x, y}));
          area.clickCallback((x, y, button, modifiers) -> {
            pickSV(new double[]{x, y});
            return false;
          });
        },
        new CustomDraw(this::paintSVField)
      );

      var hueBar = new MouseArea(
        area -> {
          area.dragStartCallback((button, modifiers) -> pickHue(null));
          area.dragCallback((x, y, dx, dy) -> pickHue(new double[]{x, y}));
          area.clickCallback((x, y, button, modifiers) -> {
            pickHue(new double[]{x, y});
            return false;
          });
        },
        new CustomDraw(this::paintHueBar)
      );

      var pickerRow = new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.START,
        List.of(
          new Tooltip(
            Component.translatable("gui.visible_id.colors.saturation"),
            new Sized(SV_WIDTH, SV_HEIGHT, svField)
          ),
          new Padding(Insets.left(6), new Tooltip(
            Component.translatable("gui.visible_id.colors.hue"),
            new Sized(HUE_WIDTH, SV_HEIGHT, hueBar)
          )),
          new Padding(Insets.left(8), new Column(
            MainAxisAlignment.START,
            CrossAxisAlignment.START,
            List.of(
              new Sized(24, 24, new CustomDraw((graphics, transform) -> {
                int w = (int) Math.ceil(transform.width());
                int h = (int) Math.ceil(transform.height());
                graphics.fill(0, 0, w, h, argb(rgb, 1.0));
                graphics.drawRectOutline(0, 0, w, h, argb(0xFFFFFF, 0.5));
              })),
              new Padding(Insets.top(4), colorValid
                ? new Label(style(accentTextRgb()), true, Component.literal(hexOf(rgb)))
                : new Label(style(0xFFB0B8), true, Component.translatable("gui.visible_id.colors.invalidHex"))
              ),
              new Padding(Insets.top(2), new Label(style(TEXT_DIM), true,
                Component.literal(String.format(Locale.ROOT, "%d, %d, %d", (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF)))
              )
            )
          ))
        )
      );

      var hexRow = new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.CENTER,
        List.of(
          new Padding(Insets.right(6), dimLabel("gui.visible_id.colors.hex")),
          new Tooltip(
            Component.translatable("gui.visible_id.colors.hexTooltip"),
            new Sized(72, 14, well(new Padding(Insets.of(2, 2, 3, 3), new TextBox(hexController, editable -> editable
              .formatter(new MaxLengthFormatter(7))
            ))))
          )
        )
      );

      // exact RGB input through continuous sliders
      var rgbSliders = new Column(
        new Padding(Insets.vertical(1)),
        List.of(
          channelSlider("R", (rgb >> 16) & 0xFF, v -> applyChannel(0, v)),
          channelSlider("G", (rgb >> 8) & 0xFF, v -> applyChannel(1, v)),
          channelSlider("B", rgb & 0xFF, v -> applyChannel(2, v))
        )
      );

      var presetsRow = new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.CENTER,
        new Padding(Insets.vertical(2)),
        List.of(
          new Padding(Insets.right(6), dimLabel("gui.visible_id.colors.presets")),
          new Row(
            MainAxisAlignment.START,
            CrossAxisAlignment.CENTER,
            java.util.Arrays.stream(PRESETS)
              .mapToObj(preset -> new Padding(Insets.horizontal(1), new Clickable(
                () -> {
                  applyColor(preset, true);
                  return true;
                },
                SoundEvents.UI_BUTTON_CLICK.value(),
                new CustomDraw((graphics, transform) -> {
                  int w = (int) Math.ceil(transform.width());
                  int h = (int) Math.ceil(transform.height());
                  if (w <= 0) return;
                  graphics.fill(0, 0, w, h, argb(preset, 1.0));
                  graphics.drawRectOutline(0, 0, w, h, argb(0xFFFFFF, preset == accentRgb() ? 0.9 : 0.25));
                })
              )))
              .toList()
          )
        )
      );

      return new Column(
        new Padding(Insets.vertical(2)),
        List.of(
          pickerRow,
          new Padding(Insets.vertical(3), hexRow),
          rgbSliders,
          presetsRow,
          new Padding(Insets.vertical(2), new Row(
            MainAxisAlignment.START,
            CrossAxisAlignment.CENTER,
            List.of(
              Glass.button("gui.visible_id.colors.reset", () -> applyColor(DEFAULT_ACCENT_COLOR, true))
            )
          ))
        )
      );
    }

    private Widget channelSlider(String name, int channel, Consumer<Integer> setter) {
      double v = channel / 255.0;
      return new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.CENTER,
        List.of(
          new Padding(Insets.right(6), new Constrain(
            Constraints.ofMinWidth(12),
            new Label(style(TEXT_DIM), true, Component.literal(name))
          )),
          new Flexible(
            new Slider(v, slider -> {
            }, newValue -> setter.accept((int) Math.round(newValue * 255)))
          )
        )
      );
    }

    private void applyChannel(int channel, int newValue) {
      int rgb = currentColor();
      int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
      int updated = switch (channel) {
        case 0 -> (newValue << 16) | (g << 8) | b;
        case 1 -> (r << 16) | (newValue << 8) | b;
        default -> (r << 16) | (g << 8) | newValue;
      };
      applyColor(updated, true);
    }

    private void pickSV(double[] pos) {
      // Coordinates arrive in widget-local space through MouseArea callbacks
      if (pos == null) return;
      double x = Mth.clamp(pos[0], 0, SV_WIDTH - 1);
      double y = Mth.clamp(pos[1], 0, SV_HEIGHT - 1);
      double newSaturation = 1.0 - (x / (SV_WIDTH - 1));
      double newValue = 1.0 - (y / (SV_HEIGHT - 1));
      this.saturation = (float) newSaturation;
      this.value = (float) newValue;
      this.colorValid = true;
      ModConfigAccess.updateAccent(currentColor());
      syncHexField();
      setState(() -> {
      });
    }

    private void pickHue(double[] pos) {
      if (pos == null) return;
      double y = Mth.clamp(pos[1], 0, SV_HEIGHT - 1);
      this.hue = (float) (y / (SV_HEIGHT - 1));
      this.colorValid = true;
      ModConfigAccess.updateAccent(currentColor());
      syncHexField();
      setState(() -> {
      });
    }

    // ── painting ────────────────────────────────────────────────────────────

    private void paintSVField(io.wispforest.owo.braid.core.BraidGraphics graphics, WidgetTransform transform) {
      int w = (int) Math.ceil(transform.width());
      int h = (int) Math.ceil(transform.height());
      if (w <= 0 || h <= 0) return;

      int hueColor = hsvToRgb(hue, 1f, 1f);

      // Single four-corner gradient paints the full HSV square:
      // top-left pure hue, top-right white (saturation axis),
      // bottom row black (brightness axis)
      graphics.drawGradientRect(0, 0, w, h,
        argb(hueColor, 1.0), 0xFFFFFFFF,
        0xFF000000, 0xFF000000);

      // thin border
      graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), 0.35));

      // selection cursor
      int cursorX = (int) Math.round((1 - saturation) * (w - 1));
      int cursorY = (int) Math.round((1 - value) * (h - 1));
      graphics.drawRectOutline(cursorX - 3, cursorY - 3, cursorX + 4, cursorY + 4, 0xFFFFFFFF);
      graphics.drawRectOutline(cursorX - 4, cursorY - 4, cursorX + 5, cursorY + 5, 0xFF000000);
    }

    private void paintHueBar(io.wispforest.owo.braid.core.BraidGraphics graphics, WidgetTransform transform) {
      int w = (int) Math.ceil(transform.width());
      int h = (int) Math.ceil(transform.height());
      if (w <= 0 || h <= 0) return;

      // full spectrum top to bottom, painted as gradient segments
      int segments = 24;
      float[] stops = {0f, 1f / 6f, 2f / 6f, 3f / 6f, 4f / 6f, 5f / 6f, 1f};
      int[] stopColors = {
        hsvToRgb(0f, 1f, 1f), hsvToRgb(1f / 6f, 1f, 1f), hsvToRgb(2f / 6f, 1f, 1f),
        hsvToRgb(3f / 6f, 1f, 1f), hsvToRgb(4f / 6f, 1f, 1f), hsvToRgb(5f / 6f, 1f, 1f),
        hsvToRgb(1f, 1f, 1f)
      };

      int stop = 0;
      for (int i = 0; i < segments; i++) {
        float t0 = i / (float) segments;
        float t1 = (i + 1) / (float) segments;
        while (stop < stops.length - 2 && t0 >= stops[stop + 1]) stop++;
        float local = (t0 - stops[stop]) / (stops[stop + 1] - stops[stop]);
        int c0 = blendRgb(stopColors[stop], stopColors[stop + 1], local);
        int c1 = blendRgb(stopColors[stop], stopColors[stop + 1], (t1 - stops[stop]) / (stops[stop + 1] - stops[stop]));
        int y0 = (int) Math.round(t0 * h);
        int y1 = (int) Math.round(t1 * h);
        // four-corner form: top row c0, bottom row c1
        graphics.drawGradientRect(0, y0, w, y1, argb(c0, 1.0), argb(c0, 1.0), argb(c1, 1.0), argb(c1, 1.0));
      }

      graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), 0.35));

      // selection marker
      int markerY = (int) Math.round(hue * (h - 1));
      graphics.fill(0, markerY - 1, w, markerY + 2, 0xFFFFFFFF);
      graphics.drawRectOutline(0, markerY - 2, w, markerY + 3, 0xFF000000);
    }
  }

  /**
   * Small indirection so picker internals can persist without reaching
   * into ModConfig fields from static contexts.
   */
  private static final class ModConfigAccess {
    static void updateAccent(int rgb) {
      com.alpoyy.visible.config.ModConfig.INSTANCE.update(() ->
        com.alpoyy.visible.config.ModConfig.INSTANCE.accentColor = rgb & 0xFFFFFF);
    }
  }
}
