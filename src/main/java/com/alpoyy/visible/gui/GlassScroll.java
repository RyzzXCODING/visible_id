package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.core.Constraints;
import io.wispforest.owo.braid.core.Insets;
import io.wispforest.owo.braid.core.LayoutAxis;
import io.wispforest.owo.braid.framework.BuildContext;
import io.wispforest.owo.braid.framework.proxy.WidgetState;
import io.wispforest.owo.braid.framework.widget.StatefulWidget;
import io.wispforest.owo.braid.framework.widget.Widget;
import io.wispforest.owo.braid.widgets.flex.Flexible;
import io.wispforest.owo.braid.widgets.flex.Row;
import io.wispforest.owo.braid.widgets.scroll.ButtonScrollbar;
import io.wispforest.owo.braid.widgets.scroll.ScrollController;
import io.wispforest.owo.braid.widgets.scroll.Scrollable;

/** Vertically scrollable glass area with a slim glass scrollbar. */
public class GlassScroll extends StatefulWidget {
  private final Widget child;

  public GlassScroll(Widget child) {
    this.child = child;
  }

  @Override
  public WidgetState<?> createState() {
    return new State();
  }

  static class State extends WidgetState<GlassScroll> {
    private ScrollController verticalController;

    @Override
    public void init() {
      this.verticalController = new ScrollController(this);
    }

    @Override
    public Widget build(BuildContext context) {
      return new Row(
        new Flexible(
          new Scrollable(
            false,
            true,
            null,
            verticalController,
            null,
            widget().child
          )
        ),
        new io.wispforest.owo.braid.widgets.basic.Constrain(
          Constraints.ofMaxWidth(4d),
          new ButtonScrollbar(
            LayoutAxis.VERTICAL,
            verticalController
          )
        )
      );
    }
  }
}
