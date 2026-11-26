package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.core.Alignment;
import io.wispforest.owo.braid.core.Insets;
import io.wispforest.owo.braid.framework.BuildContext;
import io.wispforest.owo.braid.framework.proxy.WidgetState;
import io.wispforest.owo.braid.framework.widget.StatefulWidget;
import io.wispforest.owo.braid.framework.widget.Widget;
import io.wispforest.owo.braid.widgets.basic.*;
import io.wispforest.owo.braid.widgets.flex.Column;
import io.wispforest.owo.braid.widgets.flex.CrossAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Flexible;
import io.wispforest.owo.braid.widgets.flex.MainAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Row;
import io.wispforest.owo.braid.widgets.label.Label;
import io.wispforest.owo.braid.widgets.slider.slider.Slider;
import io.wispforest.owo.braid.widgets.basic.TextureWidget;
import net.minecraft.network.chat.Component;
import com.alpoyy.visible.Visible;
import com.alpoyy.visible.VisibleClient;
import com.alpoyy.visible.client.Keybinds;
import com.alpoyy.visible.config.ModConfig;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.function.Consumer;

import static com.alpoyy.visible.gui.CrystalTheme.*;
import static com.alpoyy.visible.gui.Glass.dimLabel;

/**
 * Root of the Crystal Glass interface: frosted header with the crystal logo,
 * a tab strip (Armor / Players / Extras / Colors / Settings) and the content
 * area. The layout adapts to any GUI scale and window size.
 */
public class ScreenRoot extends StatefulWidget {
  /** True when the server provides synced settings and we edit our own synced config. */
  final boolean syncedMode;
  final PlayerOption syncedSelf;
  final PlayerOption globalOption;
  final List<PlayerOption> options;

  public ScreenRoot(boolean syncedMode, PlayerOption syncedSelf, PlayerOption globalOption, List<PlayerOption> options) {
    this.syncedMode = syncedMode;
    this.syncedSelf = syncedSelf;
    this.globalOption = globalOption;
    this.options = options;
  }

  @Override
  public WidgetState<?> createState() {
    return new State();
  }

  static class State extends WidgetState<ScreenRoot> {
    static final int TAB_ARMOR = 0, TAB_PLAYERS = 1, TAB_EXTRAS = 2, TAB_COLORS = 3, TAB_SETTINGS = 4;

    int tab = TAB_ARMOR;
    PlayerOption selected;
    boolean resetArmed = false;

    @Override
    public void init() {
      selected = widget().syncedMode ? widget().syncedSelf : widget().globalOption;
    }

    PlayerOption current() {
      return selected;
    }

    /** Persists the edited config: synced to the server or stored locally. */
    void persist() {
      var w = widget();
      if (w.syncedMode) {
        VisibleClient.syncToServer(current().armorConfig());
      } else if (current() != w.globalOption) {
        ModConfig.INSTANCE.overrides.put(current().uuid(),
          new ModConfig.LocalOverride(current().title().getString(), current().armorConfig()));
        ModConfig.INSTANCE.save();
      } else {
        ModConfig.INSTANCE.save();
      }
    }

    void update(Runnable fn) {
      setState(fn);
      persist();
    }

    // ── Structure ─────────────────────────────────────────────────────────────

    @Override
    public Widget build(BuildContext context) {
      return new LayoutBuilder((layoutContext, constraints) -> {
        // Responsive: fit any window size and GUI scale
        int maxW = (int) Math.floor(constraints.maxWidth());
        int maxH = (int) Math.floor(constraints.maxHeight());
        int panelW = Mth.clamp(520, 60, Math.max(60, maxW - 8));
        int panelH = Mth.clamp(460, 60, Math.max(60, maxH - 8));

        return new Align(
          Alignment.CENTER,
          new Sized(panelW, panelH, mainPanel())
        );
      });
    }

    private Widget mainPanel() {
      return Glass.panel(
        new Padding(
          Insets.all(5),
          new Column(
            new Padding(Insets.vertical(1)),
            List.of(
              header(),
              new Padding(Insets.vertical(1), tabBar()),
              Glass.divider(),
              new Flexible(new Padding(Insets.top(4), content()))
            )
          )
        )
      );
    }

    private Widget header() {
      return new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.CENTER,
        List.of(
          // Crystal V logo, linear-filtered so downscaling stays crisp
          new Tooltip(
            Component.literal("Visible"),
            new Sized(18, 18, new TextureWidget(
              Visible.id("textures/gui/logo.png"),
              TextureWidget.Wrap.STRETCH,
              TextureWidget.Filter.LINEAR,
              io.wispforest.owo.braid.core.Color.WHITE
            ))
          ),
          new Padding(Insets.horizontal(3), new Column(
            MainAxisAlignment.CENTER,
            CrossAxisAlignment.START,
            List.of(
              new Label(Glass.style(TEXT), true, Component.translatable("gui.visible_id.title")),
              new Label(Glass.style(TEXT_DIM), true, Component.translatable("gui.visible_id.subtitle"))
            )
          )),
          new Flexible(EmptyWidget.INSTANCE),
          Glass.iconButton(7, HeaderPaint::drawCloseGlyph, "gui.visible_id.close", this::close)
        )
      );
    }

    private void close() {
      var screen = io.wispforest.owo.braid.core.BraidScreen.maybeOf(this.context());
      if (screen != null) {
        screen.onClose();
      }
    }

    private Widget tabBar() {
      return new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.STRETCH,
        List.of(
          Glass.tab("gui.visible_id.tab.armor", tab == TAB_ARMOR, () -> setState(() -> tab = TAB_ARMOR)),
          Glass.tab("gui.visible_id.tab.players", tab == TAB_PLAYERS, () -> setState(() -> tab = TAB_PLAYERS)),
          Glass.tab("gui.visible_id.tab.extras", tab == TAB_EXTRAS, () -> setState(() -> tab = TAB_EXTRAS)),
          Glass.tab("gui.visible_id.tab.colors", tab == TAB_COLORS, () -> setState(() -> tab = TAB_COLORS)),
          Glass.tab("gui.visible_id.tab.settings", tab == TAB_SETTINGS, () -> setState(() -> tab = TAB_SETTINGS))
        )
      );
    }

    // ── Content ───────────────────────────────────────────────────────────────

    private Widget content() {
      return switch (tab) {
        case TAB_PLAYERS -> playersContent();
        case TAB_EXTRAS -> extrasContent();
        case TAB_COLORS -> colorsContent();
        case TAB_SETTINGS -> settingsContent();
        default -> armorContent();
      };
    }

    private Widget armorContent() {
      return new LayoutBuilder((ctx, constraints) -> {
        int sideH = Math.max(40, (int) Math.floor(constraints.maxHeight()));
        return new Row(
          MainAxisAlignment.START,
          CrossAxisAlignment.STRETCH,
          List.of(
            new Flexible(new PiecesPanel(current().armorConfig(), this::persist)),
            new Padding(Insets.left(4), new Sized(96, sideH, Glass.panel(new PreviewWidget(current()))))
          )
        );
      });
    }

    private Widget playersContent() {
      if (widget().syncedMode) {
        // The server owns the settings; only our own synced config is available.
        return Glass.panel(
          new Padding(
            Insets.all(5),
            new Column(
              new Padding(Insets.vertical(2)),
              List.of(
                new Label(Glass.style(TEXT), true, current().title()),
                new Padding(Insets.top(3), dimLabel("gui.visible_id.players.syncedHint")),
                new Padding(Insets.top(6), new Row(
                  MainAxisAlignment.START,
                  CrossAxisAlignment.CENTER,
                  List.of(
                    playerOptionToggle("gui.visible_id.armor.combatTooltip", "button/show_in_combat",
                      () -> current().armorConfig().showInCombat, v -> update(() -> current().armorConfig().showInCombat = v)),
                    playerOptionToggle("gui.visible_id.armor.nameTagTooltip", "button/show_nametag",
                      () -> current().armorConfig().showNameTag, v -> update(() -> current().armorConfig().showNameTag = v)),
                    playerOptionToggle("gui.visible_id.armor.forceElytraWhenFlyingTooltip", "button/force_elytra_when_flying",
                      () -> current().armorConfig().forceElytraWhenFlying, v -> update(() -> current().armorConfig().forceElytraWhenFlying = v))
                  )
                )),
                new Padding(Insets.top(4), dimLabel("gui.visible_id.players.editInArmorTab"))
              )
            )
          )
        );
      }

      return new LayoutBuilder((ctx, constraints) -> {
        int sideH = Math.max(40, (int) Math.floor(constraints.maxHeight()));
        return new Row(
          MainAxisAlignment.START,
          CrossAxisAlignment.STRETCH,
          List.of(
            new Sized(104, sideH, new PlayerListWidget(
              widget().globalOption,
              widget().options,
              selected,
              this::selectOption,
              this::deleteOption
            )),
            new Padding(Insets.left(4), new Flexible(
              Glass.panel(
                new Padding(
                  Insets.all(5),
                  new Column(
                    new Padding(Insets.vertical(2)),
                    List.of(
                      new Label(Glass.style(TEXT), true, selected.title()),
                      new Padding(Insets.top(3), dimLabel("gui.visible_id.players.hint")),
                      new Padding(Insets.top(4), playerOptionsPanel()),
                      new Padding(Insets.top(5), Glass.button("gui.visible_id.players.reset", this::resetSelected))
                    )
                  )
                )
              )
            ))
          )
        );
      });
    }

    private Widget playerOptionsPanel() {
      return Glass.well(
        new Padding(
          Insets.all(4),
          new Column(
            new Padding(Insets.vertical(2)),
            List.of(
              switchRow("gui.visible_id.extras.combatTooltipShort", () -> current().armorConfig().showInCombat,
                v -> update(() -> current().armorConfig().showInCombat = v)),
              switchRow("gui.visible_id.extras.nameTagTooltipShort", () -> current().armorConfig().showNameTag,
                v -> update(() -> current().armorConfig().showNameTag = v)),
              switchRow("gui.visible_id.extras.forceElytraTooltipShort", () -> current().armorConfig().forceElytraWhenFlying,
                v -> update(() -> current().armorConfig().forceElytraWhenFlying = v))
            )
          )
        )
      );
    }

    private Widget playerOptionToggle(String tooltipKey, String texture, java.util.function.BooleanSupplier getter, Consumer<Boolean> setter) {
      return new Tooltip(
        Component.translatable(tooltipKey),
        Glass.iconToggle(
          Visible.id(texture),
          Visible.id(texture + "_disabled"),
          getter.getAsBoolean(), true,
          setter::accept
        )
      );
    }

    private void selectOption(PlayerOption option) {
      setState(() -> {
        selected = option;
        if (option != widget().globalOption) {
          ModConfig.INSTANCE.overrides.put(option.uuid(),
            new ModConfig.LocalOverride(option.title().getString(), option.armorConfig()));
          ModConfig.INSTANCE.save();
        }
      });
    }

    private void deleteOption(PlayerOption option) {
      setState(() -> {
        if (option == selected) {
          selected = widget().globalOption;
        }
        option.armorConfig().clear();
        ModConfig.INSTANCE.overrides.remove(option.uuid());
        ModConfig.INSTANCE.save();
      });
    }

    private void resetSelected() {
      update(() -> current().armorConfig().clear());
    }

    private Widget extrasContent() {
      var config = ModConfig.INSTANCE;
      return new GlassScroll(
        new Column(
          new Padding(Insets.vertical(2)),
          List.of(
            Glass.card(
              new Padding(
                Insets.all(5),
                new Column(
                  new Padding(Insets.vertical(2)),
                  List.of(
                    new Row(
                      MainAxisAlignment.START,
                      CrossAxisAlignment.CENTER,
                      List.of(
                        new Tooltip(
                          Component.translatable("gui.visible_id.extras.globalToggleTooltip",
                            Keybinds.GLOBAL_TOGGLE.getTranslatedKeyMessage()),
                          Glass.iconToggle(
                            Visible.id("button/enabled"),
                            Visible.id("button/enabled_disabled"),
                            config.globalEnabled, true,
                            v -> setState(() -> ModConfig.INSTANCE.update(() -> config.globalEnabled = v))
                          )
                        ),
                        new Padding(Insets.left(5), new Flexible(
                          new Tooltip(
                            Component.translatable("gui.visible_id.extras.globalToggleTooltip",
                              Keybinds.GLOBAL_TOGGLE.getTranslatedKeyMessage()),
                            label("gui.visible_id.extras.globalToggle")
                          )
                        ))
                      )
                    ),
                    new Padding(Insets.top(4), new Row(
                      MainAxisAlignment.START,
                      CrossAxisAlignment.CENTER,
                      List.of(
                        new Tooltip(
                          Component.translatable("gui.visible_id.extras.overridesEnabledTooltip"),
                          Glass.glassSwitch(config.overridesEnabledInServerMode,
                            v -> setState(() -> ModConfig.INSTANCE.update(() -> config.overridesEnabledInServerMode = v)))
                        ),
                        new Padding(Insets.left(5), new Flexible(
                          new Tooltip(
                            Component.translatable("gui.visible_id.extras.overridesEnabledTooltip"),
                            label("gui.visible_id.extras.overridesEnabled")
                          )
                        ))
                      )
                    ))
                  )
                )
              )
            ),
            new Padding(Insets.top(4), Glass.card(
              new Padding(
                Insets.all(5),
                new Column(
                  new Padding(Insets.vertical(2)),
                  List.of(
                    sliderRow(
                      "gui.visible_id.extras.combatCooldown",
                      "gui.visible_id.extras.combatCooldownTooltip",
                      config.combatCooldown, 0, 60,
                      v -> setState(() -> ModConfig.INSTANCE.update(() -> {
                        config.combatCooldown = v.floatValue();
                        if (config.fadeOutTime > config.combatCooldown) config.fadeOutTime = config.combatCooldown;
                      })),
                      value -> String.format("%ds", (int) Math.round(value))
                    ),
                    sliderRow(
                      "gui.visible_id.extras.fadeOutTime",
                      "gui.visible_id.extras.fadeOutTimeTooltip",
                      config.fadeOutTime, 0, Math.max(1, config.combatCooldown),
                      v -> setState(() -> ModConfig.INSTANCE.update(() -> config.fadeOutTime = v.floatValue())),
                      value -> String.format("%ds", (int) Math.round(value))
                    )
                  )
                )
              )
            ))
          )
        )
      );
    }

    private Widget colorsContent() {
      return new GlassScroll(new ColorPicker());
    }

    private Widget settingsContent() {
      return new GlassScroll(
        new Column(
          new Padding(Insets.vertical(2)),
          List.of(
            Glass.card(
              new Padding(
                Insets.all(5),
                new Column(
                  new Padding(Insets.vertical(2)),
                  List.of(
                    new Label(Glass.style(TEXT), true, Component.translatable("gui.visible_id.settings.title")),
                    new Padding(Insets.top(3), new Flexible(
                      new Tooltip(
                        Component.translatable("gui.visible_id.settings.keybindHint", Keybinds.OPEN_GUI.getTranslatedKeyMessage()),
                        new Label(Glass.style(TEXT_DIM), true,
                          Component.translatable("gui.visible_id.settings.keybindHint", Keybinds.OPEN_GUI.getTranslatedKeyMessage()))
                      )
                    )),
                    new Padding(Insets.top(4), Glass.button(
                      resetArmed ? "gui.visible_id.settings.resetAllConfirm" : "gui.visible_id.settings.resetAll",
                      this::resetAll
                    ))
                  )
                )
              )
            ),
            new Padding(Insets.top(4), Glass.card(
              new Padding(
                Insets.all(5),
                new Column(
                  new Padding(Insets.vertical(2)),
                  List.of(
                    new Label(Glass.style(TEXT), true, Component.translatable("gui.visible_id.settings.about")),
                    new Padding(Insets.top(3), new Label(Glass.style(TEXT_DIM), true,
                      Component.translatable("gui.visible_id.settings.aboutText", "1.0.0"))),
                    new Padding(Insets.top(2), dimLabel("gui.visible_id.settings.modMenuHint"))
                  )
                )
              )
            ))
          )
        )
      );
    }

    private void resetAll() {
      if (!resetArmed) {
        setState(() -> resetArmed = true);
        return;
      }
      resetArmed = false;
      ModConfig.INSTANCE.resetAll();
      setState(() -> selected = widget().syncedMode ? widget().syncedSelf : widget().globalOption);
    }

    // ── Small helpers ─────────────────────────────────────────────────────────

    private Widget switchRow(String tooltipKey, java.util.function.BooleanSupplier getter, Consumer<Boolean> setter) {
      return new Row(
        MainAxisAlignment.START,
        CrossAxisAlignment.CENTER,
        List.of(
          new Tooltip(
            Component.translatable(tooltipKey),
            Glass.glassSwitch(getter.getAsBoolean(), setter)
          ),
          new Padding(Insets.left(5), new Flexible(dimLabel(tooltipKey)))
        )
      );
    }

    private Widget sliderRow(String labelKey, String tooltipKey, double value, double min, double max,
                             Consumer<Double> onChange, java.util.function.DoubleFunction<String> format) {
      return new Column(
        new Padding(Insets.vertical(1)),
        List.of(
          new Row(
            MainAxisAlignment.START,
            CrossAxisAlignment.CENTER,
            List.of(
              new Flexible(new Tooltip(Component.translatable(tooltipKey), dimLabel(labelKey))),
              new Padding(Insets.horizontal(3), new Label(Glass.style(accentTextRgb()), true, Component.literal(format.apply(value))))
            )
          ),
          new Slider(value, slider -> {
          }, onChange::accept)
            .min(min)
            .max(max)
            .step(1.0)
        )
      );
    }

    private Widget label(String key) {
      return new Label(Glass.style(TEXT), true, Component.translatable(key));
    }
  }

  /** Header glyph painters. */
  static final class HeaderPaint {
    static void drawCloseGlyph(io.wispforest.owo.braid.core.BraidGraphics graphics, double x, double y, int size, boolean hovered) {
      int color = hovered ? 0xFFFFFFFF : 0xFFB9C9D4;
      graphics.drawLine((int) x, (int) y, (int) x + size - 1, (int) y + size - 1, 1, io.wispforest.owo.ui.core.Color.ofArgb(color));
      graphics.drawLine((int) x, (int) y + size - 1, (int) x + size - 1, (int) y, 1, io.wispforest.owo.ui.core.Color.ofArgb(color));
    }
  }
}
