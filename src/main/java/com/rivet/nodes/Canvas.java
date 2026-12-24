package com.rivet.nodes;

import com.rivet.nodes.component.NodeComponent;
import com.rivet.nodes.component.PinComponent;
import com.rivet.nodes.utils.Pair;
import com.rivet.nodes.utils.ScrollByDragContainer;
import it.unimi.dsi.fastutil.longs.Long2ObjectArrayMap;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.layout.absolute.AbsoluteLayout;
import net.lenni0451.rivet.layout.absolute.AbsoluteOptions;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

@Accessors(fluent = true)
public class Canvas extends ScrollByDragContainer {
    private final Container container;

    public Canvas() {
        super(container = new Container(AbsoluteLayout.INSTANCE));
    }

    public void add(Component component) {
        add(component, 0, 0);
    }

    public void add(Component component, float x, float y) {
        container.add(component, c -> c.layoutOptions(AbsoluteOptions.EMPTY.at(x, y)));
    }

    public void disconnect(NodeComponent nodeA, NodeComponent nodeB, int idA, int idB) {
        PinComponent<?> pinA = nodeA.lookupPinById(idA);
        PinComponent<?> pinB = nodeB.lookupPinById(idB);
        if (pinA == null || pinB == null || pinA.connectedPin().left() != pinB || pinB.connectedPin().left() != pinA) {
            return;
        }

        pinA.connectedPin(null);
        pinB.connectedPin(null);
    }

    public void connect(NodeComponent nodeA, NodeComponent nodeB, int idA, int idB) {
        PinComponent<?> pinA = nodeA.lookupPinById(idA);
        PinComponent<?> pinB = nodeB.lookupPinById(idB);
        if (pinA == null || pinB == null) {
            return;
        }

        // 2 input pins cannot connect to each other.
        if (pinA.result() instanceof PinComponent.InputPinResult<?> && pinB.result() instanceof PinComponent.InputPinResult<?>) {
            return;
        }

        pinA.connectedPin(new Pair<>(pinB, nodeB));
        pinB.connectedPin(new Pair<>(pinA, nodeA));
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

    public NodeComponent lookupByName(String name) {
        for (Component component : this.children()) {
            if (!(component instanceof NodeComponent node)) {
                continue;
            }

            if (node.name().equals(name)) {
                return node;
            }
        }

        return null;
    }
}
