package com.rivet.nodes.component;

import com.rivet.nodes.utils.Cables;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.component.Component;
import net.lenni0451.rivet.dragdrop.DropEvent;
import net.lenni0451.rivet.input.keyboard.ModifierKey;
import net.lenni0451.rivet.input.mouse.MouseButton;
import net.lenni0451.rivet.input.mouse.MouseButtonEvent;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

@RequiredArgsConstructor
@Accessors(fluent = true)
@Getter
@Setter
public class PinComponent<T> extends Component {
    private static final Component DUMMY_COMPONENT = new Component() {
        @Override
        protected Size idealSizeInternal(Size constraints) {
            return Size.EMPTY;
        }
    };

    private final NodeComponent node;

    private final int id;
    private final T defaultValue;

    // 1 pin can connect to multiple pins, however this won't apply to input pin.
    private Int2ObjectArrayMap<PinComponent<?>> connectedPins = new Int2ObjectArrayMap<>();
    private Cables cables;

    private final Result<T> result;

    private Color pinColor = Color.fromRGB(240, 60, 93);
    private Color innnerPinColor = Color.fromRGB(66, 59, 60);

    private Shape shape = Shape.Rectangle;
    private float size = 15f;
    private float lineWidth = 1f;

    @Override
    protected void renderInternal(Renderer renderer, Size size, Rectangle visibleArea) {
        boolean connected = !connectedPins.isEmpty();

        switch (shape) {
            case Circle -> {
                renderer.fillCircle(this.size / 2f, this.size / 2f, this.size / 2f, connected ? pinColor : innnerPinColor);
                if (!connected) {
                    renderer.outlineCircle(this.size / 2f, this.size / 2f, this.size / 2f, lineWidth, pinColor);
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
    protected boolean onDropInternal(DropEvent event, Size size) {
        if (event.dragData().isEmpty()) {
            return false;
        }
        Object object = event.dragData().getFirst();
        if (!(object instanceof PinComponent<?> pin) || pin.id == this.id) {
            return false;
        }

        node.canvas().connect(this, pin);

        return true;
    }

    @Override
    protected boolean onMouseDownInternal(MouseButtonEvent event, Size size) {
        boolean result = super.onMouseDownInternal(event, size);

        if (event.heldButtons().contains(MouseButton.LEFT)) {
            if (event.modifiers().contains(ModifierKey.ALT)) {
                connectedPins.values().forEach(pin -> pin.connectedPins.remove(id));
                connectedPins.clear();
            } else {
                if (node.canvas().draggingPin() == null) {
                    node.canvas().draggingPin(this);
                    this.rivet().dragAndDropManager().startDrag(this, DUMMY_COMPONENT);
                }
            }
        }

        return result;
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
        private PinComponent<?> otherPin;

        public void clear() {
            otherPin = null;
        }

        @Override
        public T compile(PinComponent<?> pin, NodeComponent node) {
            if (pin.connectedPins.isEmpty()) {
                return (T) pin.defaultValue;
            }

            if (otherPin == null) {
                otherPin = pin.connectedPins.values().stream().toList().getFirst();
            }

            return (T) otherPin.result().compile(otherPin, otherPin.node);
        }
    }
}
