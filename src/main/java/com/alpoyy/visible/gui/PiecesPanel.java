package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.core.Alignment;
import io.wispforest.owo.braid.core.Constraints;
import io.wispforest.owo.braid.core.Insets;
import io.wispforest.owo.braid.framework.BuildContext;
import io.wispforest.owo.braid.framework.instance.WidgetTransform;
import io.wispforest.owo.braid.framework.proxy.WidgetState;
import io.wispforest.owo.braid.framework.widget.StatefulWidget;
import io.wispforest.owo.braid.framework.widget.StatelessWidget;
import io.wispforest.owo.braid.framework.widget.Widget;
import io.wispforest.owo.braid.widgets.basic.*;
import io.wispforest.owo.braid.widgets.button.Clickable;
import io.wispforest.owo.braid.widgets.flex.Column;
import io.wispforest.owo.braid.widgets.flex.CrossAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Flexible;
import io.wispforest.owo.braid.widgets.flex.MainAxisAlignment;
import io.wispforest.owo.braid.widgets.flex.Row;
import io.wispforest.owo.braid.widgets.label.Label;
import io.wispforest.owo.braid.widgets.label.LabelStyle;
import io.wispforest.owo.braid.widgets.scroll.ButtonScrollbar;
import io.wispforest.owo.braid.widgets.scroll.ScrollController;
import io.wispforest.owo.braid.widgets.scroll.ScrollableWithBars;
import io.wispforest.owo.braid.widgets.stack.Stack;
import io.wispforest.owo.braid.widgets.stack.StackBase;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import com.alpoyy.visible.Visible;
import com.alpoyy.visible.config.ArmorConfig;

import java.util.List;

import static com.alpoyy.visible.gui.CrystalTheme.*;
import static com.alpoyy.visible.gui.Glass.dimLabel;

/**
 * Per-piece visibility matrix: each armor piece row offers show/hide for the
 * piece itself, its trim and its enchantment glint; elytra, shield and hat
 * offer show/hide and glint. Clicking the label toggles the whole piece.
 */
public class PiecesPanel extends StatefulWidget {
  private final ArmorConfig armorConfig;
  private final Runnable onUpdate;

  public PiecesPanel(ArmorConfig armorConfig, Runnable onUpdate) {
    this.armorConfig = armorConfig;
    this.onUpdate = onUpdate;
  }

  @Override
  public WidgetState<?> createState() {
    return new State();
  }

  static class State extends WidgetState<PiecesPanel> {
    private ScrollController verticalController;

    @Override
    public void init() {
      this.verticalController = new ScrollController(this);
    }

    @Override
    public Widget build(BuildContext context) {
      return new Column(
        new Padding(Insets.vertical(2)),
        List.of(
          new Row(
            MainAxisAlignment.START,
            CrossAxisAlignment.CENTER,
            List.of(
              new Flexible(dimLabel("gui.visible_id.armor.hint")),
              Glass.button("gui.visible_id.armor.show_all", () -> setAll(true)),
              new Padding(Insets.horizontal(2)),
              Glass.button("gui.visible_id.armor.hide_all", () -> setAll(false))
            )
          ),
          new Padding(Insets.vertical(1), Glass.divider()),
          new Flexible(
            Glass.well(
              new Padding(
                Insets.all(2),
                new ScrollableWithBars(
                  verticalController,
                  null,
                  null,
                  4,
                  ButtonScrollbar::new,
                  new Column(
                    new Padding(Insets.vertical(1)),
                    List.of(
                      pieceRow(widget().armorConfig.head, Component.translatable("gui.visible_id.armor.piece.head")),
                      pieceRow(widget().armorConfig.chest, Component.translatable("gui.visible_id.armor.piece.chest")),
                      pieceRow(widget().armorConfig.legs, Component.translatable("gui.visible_id.armor.piece.legs")),
                      pieceRow(widget().armorConfig.feet, Component.translatable("gui.visible_id.armor.piece.feet")),
                      otherRow(widget().armorConfig.elytra, Component.translatable("gui.visible_id.armor.piece.elytra"), "elytra"),
                      otherRow(widget().armorConfig.shield, Component.translatable("gui.visible_id.armor.piece.shield"), "shield"),
                      otherRow(widget().armorConfig.hat, Component.translatable("gui.visible_id.armor.piece.hat"), "hat")
                    )
                  )
                )
              )
            )
          )
        )
      );
    }

    private void setAll(boolean value) {
      widget().armorConfig.head.setAll(value);
      widget().armorConfig.chest.setAll(value);
      widget().armorConfig.legs.setAll(value);
      widget().armorConfig.feet.setAll(value);
      widget().armorConfig.elytra.setAll(value);
      widget().armorConfig.shield.setAll(value);
      widget().armorConfig.hat.setAll(value);
      setState(() -> {
      });
      widget().onUpdate.run();
    }

    private Widget pieceRow(ArmorConfig.ArmorPieceConfig piece, Component label) {
      return new GlassRow(
        List.of(
          toggleLabel(label, () -> togglePiece(piece)),
          Glass.iconToggle(
            Visible.id("button/armor"),
            Visible.id("button/armor_disabled"),
            piece.base, true,
            value -> update(() -> {
              piece.base = value;
              if (!value) piece.glint = false;
            })
          ),
          Glass.iconToggle(
            Visible.id("button/trim"),
            Visible.id("button/trim_disabled"),
            piece.trim, true,
            value -> update(() -> piece.trim = value)
          ),
          Glass.iconToggle(
            Visible.id("button/glint"),
            Visible.id("button/glint_disabled"),
            piece.glint && (piece.base || piece.trim), true,
            value -> update(() -> {
              piece.glint = value;
              if (!(piece.base || piece.trim)) {
                piece.setAll(true);
              }
            })
          )
        )
      );
    }

    private Widget otherRow(ArmorConfig.PieceConfig piece, Component label, String texture) {
      return new GlassRow(
        List.of(
          toggleLabel(label, () -> toggleOther(piece)),
          Glass.iconToggle(
            Visible.id("button/" + texture),
            Visible.id("button/" + texture + "_disabled"),
            piece.base, true,
            value -> update(() -> {
              piece.base = value;
              if (!value) piece.glint = false;
            })
          ),
          Glass.iconToggle(
            Visible.id("button/glint"),
            Visible.id("button/glint_disabled"),
            piece.glint && piece.base, true,
            value -> update(() -> {
              piece.glint = value;
              if (!piece.base) {
                piece.setAll(true);
              }
            })
          )
        )
      );
    }

    private Widget toggleLabel(Component label, Runnable toggle) {
      return new Flexible(
        new HoverableBuilder((context, hovered) -> new Clickable(
          () -> {
            toggle.run();
            return true;
          },
          SoundEvents.UI_BUTTON_CLICK.value(),
          new Align(
            Alignment.LEFT,
            new Label(
              new LabelStyle(null, fromRgb(TEXT, 1.0), Style.EMPTY.withUnderlined(hovered), true),
              true,
              label
            )
          )
        ))
      );
    }

    private void togglePiece(ArmorConfig.ArmorPieceConfig piece) {
      piece.setAll(!piece.base && !piece.trim);
      setState(() -> {
      });
      widget().onUpdate.run();
    }

    private void toggleOther(ArmorConfig.PieceConfig piece) {
      piece.setAll(!piece.base);
      setState(() -> {
      });
      widget().onUpdate.run();
    }

    private void update(Runnable fn) {
      setState(fn);
      widget().onUpdate.run();
    }

    /** A single glass row: content laid out horizontally with a soft raised surface. */
    private static final class GlassRow extends StatelessWidget {
      private final List<Widget> children;

      private GlassRow(List<Widget> children) {
        this.children = children;
      }

      @Override
      public Widget build(BuildContext context) {
        return new Padding(
          Insets.vertical(1),
          new Stack(
            new StackBase(new CustomDraw((graphics, transform) -> {
              int w = (int) Math.ceil(transform.width());
              int h = (int) Math.ceil(transform.height());
              if (w <= 0 || h <= 0) return;
              graphics.fill(0, 0, w, h, SURFACE_RAISED);
              graphics.fill(0, 0, w, 1, HIGHLIGHT);
              graphics.drawRectOutline(0, 0, w, h, argb(borderRgb(), 0.16));
            })),
            new Padding(
              Insets.both(4, 2),
              new Row(
                MainAxisAlignment.START,
                CrossAxisAlignment.CENTER,
                new Padding(Insets.horizontal(2)),
                children
              )
            )
          )
        );
      }
    }
  }
}
