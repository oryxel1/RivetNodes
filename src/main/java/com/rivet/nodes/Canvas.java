package com.rivet.nodes;

import com.rivet.nodes.component.NodeComponent;
import com.rivet.nodes.component.PinComponent;
import com.rivet.nodes.utils.Cables;
import com.rivet.nodes.utils.ScrollByDragContainer;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.input.keyboard.Key;
import net.lenni0451.rivet.input.keyboard.KeyEvent;
import net.lenni0451.rivet.input.mouse.MouseButton;
import net.lenni0451.rivet.input.mouse.MouseButtonEvent;
import net.lenni0451.rivet.input.mouse.MouseMoveEvent;
import net.lenni0451.rivet.layout.absolute.AbsoluteLayout;
import net.lenni0451.rivet.layout.absolute.AbsoluteOptions;
import net.lenni0451.rivet.math.Point;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

import java.util.*;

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

        pinA.cables(null);
        pinB.cables(null);
    }

    public void connect(NodeComponent nodeA, NodeComponent nodeB, int idA, int idB) {
        connect(nodeA.lookupPinById(idA), nodeB.lookupPinById(idB));
    }

    public void connect(PinComponent<?> pinA, PinComponent<?> pinB) {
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

        Cables cables = new Cables();
        input.cables(cables);
    }

    private long last = 0;
    @Override
    protected boolean onMouseDownInternal(MouseButtonEvent event, Size size) {
        if (hoveredConnection != null && event.heldButtons().contains(MouseButton.LEFT)) {
            if (System.currentTimeMillis() - last > 1000L) {
                last = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - last > 0 && System.currentTimeMillis() - last < 1000l) {
                hoveredConnection.points().add(new Cables.Pos2(event.x() + scrollX().get(), event.y() + scrollY().get()));
                last = 0;
            }
        }

        return super.onMouseDownInternal(event, size);
    }

    @Override
    protected boolean onKeyUpInternal(KeyEvent event) {
        if (event.key() == Key.DELETE && hoveredPoint != null && hoveredConnection != null) {
            hoveredConnection.points().remove(hoveredPoint);
        }

        return super.onKeyUpInternal(event);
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

        if (draggingObject == null && hoveredPoint != null && event.isHeld(MouseButton.LEFT)) {
            hoveredPoint.x += (event.x() - prevX);
            hoveredPoint.y += (event.y() - prevY);

            prevX = event.x();
            prevY = event.y();
            return true;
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
            if (draggingObject != null) {
                draggingObject.invalidateLayout();
            }

            draggingObject = null;
            draggingPin = null;
        }

        super.onMouseUpInternal(event, size);
        mouseHandler().clear();
        return true;
    }

    private Cables hoveredConnection;
    private Cables.Pos2 hoveredPoint;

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
        hoveredConnection = null;
        hoveredPoint = null;
        for (Component component : container.children()) {
            if (!(component instanceof NodeComponent node)) {
                continue;
            }

            for (PinComponent<?> pin : node.pins()) {
                if (pin.connectedPins().isEmpty()) {
                    continue;
                }

                for (PinComponent<?> other : pin.connectedPins().values()) {
                    int id = toId(pin, other);
                    if (!drawnPins.add(id)) {
                        continue;
                    }

                    Rectangle pinBounds = pin.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());
                    Rectangle otherPinBounds = other.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());

                    Point pointA = new Point(pinBounds.x() + (pin.size() / 2f), pinBounds.y()  + (pin.size() / 2f));
                    Point pointB = new Point(otherPinBounds.x() + (other.size() / 2f), otherPinBounds.y() + (other.size() / 2f));

                    List<Point> points = new ArrayList<>();
                    PinComponent<?> input;
                    if (other.result() instanceof PinComponent.InputPinResult<?>) {
                        input = other;
                    } else {
                        input = pin;
                    }
                    points.add(pointA);
                    for (Cables.Pos2 pos2 : input.cables().points()) {
                        points.add(new Point(pos2.x - scrollX().get(), pos2.y - scrollY().get()));
                    }
//                    points.sort(Comparator.comparingDouble(p -> (pointA.x() - p.x()) * (pointA.x() - p.x()) + (pointA.y() - p.y()) * (pointA.y() - p.y())));
                    points.add(pointB);

                    for (Cables.Pos2 pos2 : input.cables().points()) {
                        if (Math.abs(prevX - pos2.x + scrollX().get()) < 5 && Math.abs(prevY - pos2.y + scrollY().get()) < 5) {
                            hoveredPoint = pos2;
                        }

                        renderer.fillCircle(pos2.x - scrollX().get(), pos2.y - scrollY().get(), 8, Color.WHITE);
                    }

                    if (isMouseOverLine(prevX, prevY, points)) {
                        hoveredConnection = input.cables();
                        if (hoveredPoint == null) {
                            renderer.polyLine(points.toArray(new Point[0]), 8, Color.fromRGB(255, 205, 205));
                        }
                    }
                    renderer.polyLine(points.toArray(new Point[0]), 5, Color.WHITE);

                    if (hoveredPoint != null) {
                        renderer.outlineCircle(hoveredPoint.x - scrollX().get(), hoveredPoint.y - scrollY().get(), 8, 2, Color.GREEN);
                    }
                }
            }
        }

        if (draggingPin != null) {
            Rectangle pinBounds = draggingPin.absoluteBounds().add(-absoluteBounds.x(), -absoluteBounds.y());

            renderer.polyLine(new Point[]{
                    new Point(pinBounds.x() + (draggingPin.size() / 2f), pinBounds.y()  + (draggingPin.size() / 2f)),
                    new Point(prevX, prevY)
            }, 5, Color.WHITE);
        }
    }

    private boolean isMouseOverLine(float x, float y, List<Point> points) {
        Point prevPoint = null;
        for (Point point : points) {
            if (prevPoint == null) {
                prevPoint = point;
                continue;
            }

            if (isMouseOverSegment(x, y, point, prevPoint)) {
                return true;
            }

            prevPoint = point;
        }

        return false;
    }

    // https://en.wikipedia.org/wiki/Distance_from_a_point_to_a_line
    private boolean isMouseOverSegment(float x, float y, Point pointA, Point pointB) {
        float upper = ((pointB.y() - pointA.y()) * x) - ((pointB.x() - pointA.x()) * y) + (pointB.x() * pointA.y()) - (pointB.y() * pointA.x());
        float yDist = pointB.y() - pointA.y(), xDist = pointB.x() - pointA.x();
        float below = (float) Math.sqrt((yDist * yDist) + (xDist * xDist));

        return (Math.abs(upper) / below) < 5;
    }

    private int toId(PinComponent<?> pinA, PinComponent<?> pinB) {
        if (pinA.result() instanceof PinComponent.InputPinResult<?>) {
            return (pinA.id() + "_" + pinA.node().name() + "-" + pinB.id() + "_" + pinB.node().name()).hashCode();
        } else {
            return (pinB.id() + "_" + pinB.node().name() + "-" + pinA.id() + "_" + pinA.node().name()).hashCode();
        }
    }
}
