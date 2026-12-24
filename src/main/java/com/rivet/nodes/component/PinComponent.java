package com.rivet.nodes.component;

import com.rivet.nodes.utils.Pair;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

@RequiredArgsConstructor
@Accessors(fluent = true)
@Getter
@Setter
public class PinComponent<T> extends Component {
    private final int id;
    private final T defaultValue;

    private Pair<PinComponent<?>, NodeComponent> connectedPin;

    private final Result<T> result;

    private Color pinColor = Color.fromRGB(240, 60, 93);
    private Color innnerPinColor = Color.fromRGB(66, 59, 60);

    private Shape shape = Shape.Rectangle;
    private float size = 15f;
    private float lineWidth = 1f;

    @Override
    protected void renderInternal(Renderer renderer, Size size, Rectangle visibleArea) {
        boolean connected = connectedPin != null;

        switch (shape) {
            case Circle -> {
                renderer.fillCircle(0, 0, this.size, connected ? pinColor : innnerPinColor);
                if (!connected) {
                    renderer.outlineCircle(0, 0, this.size, lineWidth, pinColor);
                }
            }
            case Rectangle -> {
                renderer.fillRect(0, 0, this.size, this.size, connected ? pinColor : innnerPinColor);
                if (!connected) {
                    renderer.outlineRect(0, 0, this.size, this.size, lineWidth, pinColor);
                }
            }
        }
    }

    @Override
    protected Size idealSizeInternal(Size constraints) {
        return new Size(size, size);
    }

    public enum Shape {
        Circle, Rectangle
    }

    public interface Result<T> {
        T compile(PinComponent<?> pin, NodeComponent node);
    }

    @RequiredArgsConstructor
    @SuppressWarnings("ALL")
    public static class InputPinResult<T> implements Result<T> {
        @Override
        public T compile(PinComponent<?> pin, NodeComponent node) {
            final Pair<PinComponent<?>, NodeComponent> pair = pin.connectedPin;
            return pair == null ? (T) pin.defaultValue : (T) pair.left().result().compile(pair.left(), pair.right());
        }
    }
}
