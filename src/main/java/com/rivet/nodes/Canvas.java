package com.rivet.nodes;

import com.rivet.nodes.component.NodeComponent;
import com.rivet.nodes.component.PinComponent;
import com.rivet.nodes.utils.Pair;
import com.rivet.nodes.utils.ScrollByDragContainer;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.input.mouse.MouseButton;
import net.lenni0451.rivet.input.mouse.MouseButtonEvent;
import net.lenni0451.rivet.input.mouse.MouseMoveEvent;
import net.lenni0451.rivet.layout.absolute.AbsoluteLayout;
import net.lenni0451.rivet.layout.absolute.AbsoluteOptions;
import net.lenni0451.rivet.math.Point;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

import java.util.HashSet;
import java.util.Set;

@Accessors(fluent = true)
public class Canvas extends ScrollByDragContainer {
    private final Container container;

    @Getter
    @Setter
    private Component draggingObject;

    @Getter
    @Setter
    private PinComponent<?> draggingPin;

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
        if (pinA == null || pinB == null) {
            return;
        }

        pinA.connectedPins().remove(idB);
        pinB.connectedPins().remove(idA);
    }

    public void connect(NodeComponent nodeA, NodeComponent nodeB, int idA, int idB) {
        connect(nodeA, nodeB, nodeA.lookupPinById(idA), nodeB.lookupPinById(idB));
    }

    public void connect(NodeComponent nodeA, NodeComponent nodeB, PinComponent<?> pinA, PinComponent<?> pinB) {
        if (pinA == null || pinB == null) {
            return;
        }

        PinComponent<?> input = null, output = null;
        if (pinA.result() instanceof PinComponent.InputPinResult<?>) {
            input = pinA;
            output = pinB;
        }
        if (pinB.result() instanceof PinComponent.InputPinResult<?>) {
            if (input == null) {
                input = pinB;
                output = pinA;
            } else {
                return; // 2 input pins cannot connect to each other.
            }
        }

        if (input == null) {
            return; // 2 output pins cannot connect to each other.
        }

        input.connectedPins().clear();
        input.connectedPins().put(output.id(), output);
        ((PinComponent.InputPinResult<?>)input.result()).clear();

        output.connectedPins().put(input.id(), input);
    }

    @Override
    protected boolean onMouseMoveInternal(MouseMoveEvent event, Size size) {
        if (prevX == event.x() && prevY == event.y()) {
            return super.onMouseMoveInternal(event, size);
        }

        if (draggingPin != null) {
            skipScroll = true;
            return super.onMouseMoveInternal(event, size);
        }

        if (!event.isHeld(MouseButton.LEFT) || draggingObject == null) {
            return super.onMouseMoveInternal(event, size);
        }

        final Rectangle bounds = draggingObject.relativeBounds();
        draggingObject.layoutOptions(AbsoluteOptions.EMPTY.at(bounds.x() + (event.x() - prevX), bounds.y() + (event.y() - prevY)));
        draggingObject.invalidateLayout();

        prevX = event.x();
        prevY = event.y();
        return true;
    }

    @Override
    protected boolean onMouseUpInternal(MouseButtonEvent event, Size size) {
        if (event.heldButtons().contains(MouseButton.LEFT)) {
            draggingObject = null;
            draggingPin = null;
        }

        return super.onMouseUpInternal(event, size);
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

        Rectangle absoluteBounds = this.absoluteBounds();
        Set<Integer> drawnPins = new HashSet<>();
        for (Component component : container.children()) {
            if (!(component instanceof NodeComponent node)) {
                continue;
            }

            for (PinComponent<?> pin : node.pins()) {
                if (pin.connectedPins().isEmpty()) {
                    continue;
                }

                for (PinComponent<?> other : pin.connectedPins().values()) {
                    int id = (pin.id() + "-" + other.id()).hashCode();
                    if (!drawnPins.add(id)) {
                        continue;
                    }

                    Rectangle pinBounds = pin.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());
                    Rectangle otherPinBounds = other.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());

                    renderer.polyLine(new Point[]{
                            new Point(pinBounds.x() + (pin.size() / 2f), pinBounds.y()  + (pin.size() / 2f)),
                            new Point(otherPinBounds.x() + (other.size() / 2f), otherPinBounds.y() + (other.size() / 2f))
                    }, 2, Color.WHITE);
                }
            }
        }

        if (draggingPin != null) {
            Rectangle pinBounds = draggingPin.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());

            renderer.polyLine(new Point[]{
                    new Point(pinBounds.x() + (draggingPin.size() / 2f), pinBounds.y()  + (draggingPin.size() / 2f)),
                    new Point(prevX, prevY)
            }, 2, Color.WHITE);
        }
    }

    private void renderPinLine(PinComponent<?> pin, float x) {

    }
}
