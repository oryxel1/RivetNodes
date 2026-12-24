package com.rivet.nodes.component;

import com.rivet.nodes.Canvas;
import com.rivet.nodes.utils.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.component.ParentContainer;
import net.lenni0451.rivet.component.container.Container;
import net.lenni0451.rivet.component.container.DecoratedContainer;
import net.lenni0451.rivet.component.impl.SolidColor;
import net.lenni0451.rivet.layout.list.VerticalListLayout;
import net.lenni0451.rivet.math.Padding;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true)
@Getter
public class NodeComponent extends DecoratedContainer {
    private final String name;
    private final Container container;

    private final Canvas canvas;

    public NodeComponent(Canvas canvas, String name) {
        super(new SolidColor(Color.fromRGB(35, 35, 45)).cornerRadius(5), container = new Container(new VerticalListLayout()));
        innerPadding(new Padding(10, 10, 10, 10));

        this.canvas = canvas;
        this.name = name;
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
}
