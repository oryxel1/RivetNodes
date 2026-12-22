package com.rivet.nodes.component;

import com.rivet.nodes.utils.ScrollByDragContainer;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.layout.absolute.AbsoluteLayout;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

@Accessors(fluent = true)
public class Canvas extends ScrollByDragContainer {
    private final Container container;

    public Canvas() {
        super(container = new Container(AbsoluteLayout.INSTANCE));
    }

    @Override
    protected void renderInternal(Renderer renderer, Size size, Rectangle visibleArea) {
        renderer.fillRect(0, 0, size.width(), size.height(), Color.fromRGB(54, 54, 64));

        float closetStripX = scrollX().get() - (Math.round(scrollX().get() / 60f) * 60f);
        float closetStripY = scrollY().get() - (Math.round(scrollY().get() / 60f) * 60f);

        float x = -closetStripX;
        while (x < size.width()) {
            renderer.fillRect(x, 0, 1, size.height(), Color.fromRGB(64, 64, 74));
            x += 60;
        }

        float y = -closetStripY;
        while (y < size.width()) {
            renderer.fillRect(0, y, size.width(), 1, Color.fromRGB(64, 64, 74));
            y += 60;
        }

        super.renderInternal(renderer, size, visibleArea);
    }
}
