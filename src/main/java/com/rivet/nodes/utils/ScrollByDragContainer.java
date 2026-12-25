package com.rivet.nodes.utils;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.math.MathUtils;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.Parent;
import net.lenni0451.rivet.component.ParentContainer;
import net.lenni0451.rivet.input.mouse.MouseButton;
import net.lenni0451.rivet.input.mouse.MouseButtonEvent;
import net.lenni0451.rivet.input.mouse.MouseMoveEvent;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;
import net.lenni0451.rivet.property.FloatProperty;
import net.lenni0451.rivet.utils.ContainerMouseHandler;

import java.util.List;
import java.util.function.Consumer;

// Dumb and stupid implementation of ScrollContainer, but allows you to move around by holding down instead of scrolling.
@Accessors(fluent = true, chain = true, makeFinal = true)
public class ScrollByDragContainer extends ParentContainer {

    @Getter
    private final Component child;

    private Size childSize = Size.EMPTY;
    private final MouseHandler mouseHandler = new MouseHandler();
    @Getter
    private final FloatProperty scrollX = new FloatProperty(0F);
    @Getter
    private final FloatProperty scrollY = new FloatProperty(0F);

    public ScrollByDragContainer(final Component child) {
        this(child, c -> {});
    }

    public <C extends Component> ScrollByDragContainer(final C child, final Consumer<C> initializer) {
        this.child = child;
        initializer.accept(child);
    }

    @Override
    protected ContainerMouseHandler<?> mouseHandler() {
        return this.mouseHandler;
    }

    @Override
    protected void renderInternal(final Renderer renderer, final Size size, final Rectangle visibleArea) {
        float scrollX = this.scrollX.get(), scrollY = this.scrollY.get();
        renderer.scissor(0, 0, size.width(), size.height(), () -> renderer.translate(-scrollX, -scrollY, () -> {
            Rectangle childVisibleArea = visibleArea.intersection(new Rectangle(0, 0, size.width(), size.height()));
            this.child.render(
                    renderer,
                    this.childSize,
                    net.lenni0451.rivet.utils.MathUtils.relativizeVisibleArea(childVisibleArea, -scrollX, -scrollY, this.childSize)
            );
        }));
    }

    @Override
    protected Size idealSizeInternal(final Size constraints) {
        return constraints;
    }

    @Override
    protected void layoutInternal(final Size size) {
        Size idealChildSize = this.child.idealSize(new Size(Float.MAX_VALUE, Float.MAX_VALUE));

        Size childSize = new Size(
                MathUtils.clamp(Math.max(idealChildSize.width(), size.width()), this.child.minSize().width(), this.child.maxSize().width()),
                MathUtils.clamp(Math.max(idealChildSize.height(), size.height()), this.child.minSize().height(), this.child.maxSize().height())
        );
        this.child.layout(childSize);
        // The size the child actually requires, ignoring the stretching to fill the available space
        if (this.child instanceof Parent parent) {
            Size parentContentSize = parent.contentSize();
            if (!parentContentSize.equals(Size.EMPTY)) {
                childSize = new Size(
                        MathUtils.clamp(Math.max(childSize.width(), parentContentSize.width()), this.child.minSize().width(), this.child.maxSize().width()),
                        MathUtils.clamp(Math.max(childSize.height(), parentContentSize.height()), this.child.minSize().height(), this.child.maxSize().height())
                );
            }
        }
        this.childSize = childSize;
    }

    protected boolean mouseDown;
    protected float prevX = Float.MAX_VALUE, prevY = Float.MAX_VALUE;
    @Override
    protected boolean onMouseMoveInternal(MouseMoveEvent event, Size size) {
        // This will get called again when scrolling, so prevent overflowing.
        if (prevX == event.x() && prevY == event.y()) {
            return super.onMouseMoveInternal(event, size);
        }
        if (event.isHeld(MouseButton.LEFT) && mouseDown && prevX != Float.MAX_VALUE && prevY != Float.MAX_VALUE) {
            scrollY.set(scrollY.get() - event.y() + prevY);
            scrollX.set(scrollX.get() - event.x() + prevX);
        }

        prevX = event.x();
        prevY = event.y();

        return super.onMouseMoveInternal(event, size);
    }

    @Override
    protected boolean onMouseDownInternal(MouseButtonEvent event, Size size) {
        mouseDown = event.heldButtons().contains(MouseButton.LEFT) && !super.onMouseDownInternal(event, size);
        return true; // We need the mouse down input for the dragging implementation.
    }

    @Override
    public Size contentSize() {
        return Size.EMPTY;
    }

    @Override
    public List<Component> children() {
        return List.of(this.child);
    }

    @Override
    public Rectangle childBounds(final Component component) {
        if (component == child) {
            return new Rectangle(-this.scrollX.get(), -this.scrollY.get(), this.childSize);
        }
        return Rectangle.EMPTY;
    }

    private class MouseHandler extends ContainerMouseHandler<Component> {
        @Override
        protected Component map(final Component element) {
            return element;
        }

        @Override
        protected Rectangle relativeBounds(final Size containerBounds, final Component element) {
            if (element == child) {
                return new Rectangle(-scrollX.get(), -scrollY.get(), childSize.width(), childSize.height());
            }
            return Rectangle.EMPTY;
        }

        @Override
        protected List<Component> elementsAt(final float x, final float y, final Size containerBounds) {
            if (x >= 0 && x < containerBounds.width() && y >= 0 && y < containerBounds.height()) {
                return List.of(child);
            }
            return List.of();
        }
    }
}
