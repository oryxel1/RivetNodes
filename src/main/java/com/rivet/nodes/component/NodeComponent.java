package com.rivet.nodes.component;

import com.rivet.nodes.Canvas;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.ParentContainer;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.component.container.DecoratedContainer;
import net.lenni0451.rivet.component.impl.SolidColor;
import net.lenni0451.rivet.input.mouse.MouseButtonEvent;
import net.lenni0451.rivet.layout.Layout;
import net.lenni0451.rivet.layout.list.VerticalListLayout;
import net.lenni0451.rivet.math.Padding;
import net.lenni0451.rivet.math.Size;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true)
@Getter
public class NodeComponent extends DecoratedContainer {
    private final String name;
    private final Container container;

    private final Canvas canvas;

    public NodeComponent(Canvas canvas, String name) {
        this(canvas, new VerticalListLayout(), name);
    }

    public NodeComponent(Canvas canvas, Layout layout, String name) {
        super(new SolidColor(Color.fromRGB(35, 35, 45)).cornerRadius(5), container = new SelfSelectContainer(layout));
        innerPadding(new Padding(10, 10, 10, 10));

        this.canvas = canvas;
        this.name = name;

        ((SelfSelectContainer)container).component(this);
    }

    public List<PinComponent<?>> pins() {
        return pins(this);
    }

    private List<PinComponent<?>> pins(ParentContainer parent) {
        List<PinComponent<?>> list = new ArrayList<>();

        for (Component component : parent.children()) {
            if (component instanceof ParentContainer other) {
                list.addAll(pins(other));
            }

            if (!(component instanceof PinComponent<?> pin)) {
                continue;
            }
            list.add(pin);
        }

        return list;
    }

    public PinComponent<?> lookupPinById(int id) {
        return lookupPinById(id, this);
    }

    private PinComponent<?> lookupPinById(int id, ParentContainer parent) {
        for (Component component : parent.children()) {
            if (component instanceof ParentContainer other) {
                PinComponent<?> pin = lookupPinById(id, other);
                if (pin != null) {
                    return pin;
                }
            }

            if (!(component instanceof PinComponent<?> pin)) {
                continue;
            }

            if (pin.id() == id) {
                return pin;
            }
        }

        return null;
    }

    @Accessors(fluent = true)
    public static class SelfSelectContainer extends Container {
        @Setter
        private NodeComponent component;

        public SelfSelectContainer(Layout layout) {
            super(layout);
        }

        @Override
        protected boolean onMouseDownInternal(MouseButtonEvent event, Size size) {
            boolean value = super.onMouseDownInternal(event, size);
            if (!value) {
                if (component.canvas.draggingObject() == null && component.canvas.draggingPin() == null) {
                    component.canvas.draggingObject(component);
                }
                return false;
            }

            return true;
        }
    }
}
