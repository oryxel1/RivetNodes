import com.rivet.nodes.Canvas;
import com.rivet.nodes.component.NodeComponent;
import com.rivet.nodes.component.PinComponent;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.Rivet;
import net.lenni0451.rivet.backend.AssetLoader;
import net.lenni0451.rivet.backend.render.Renderer;
import net.lenni0451.rivet.backend.text.Font;
import net.lenni0451.rivet.backend.thingl.SDLApplication;
import net.lenni0451.rivet.component.container.Button;
import net.lenni0451.rivet.component.impl.Label;
import net.lenni0451.rivet.component.impl.SolidColor;
import net.lenni0451.rivet.math.Rectangle;
import net.lenni0451.rivet.math.Size;

public class SimpleTest extends SDLApplication {
    void main() {
        this.run();
    }

    @Override
    public Font createFont(final AssetLoader assetLoader) throws Exception {
        return assetLoader.loadFont(40, SimpleTest.class.getResourceAsStream("/NotoSans-Regular.ttf")).derive(40);
    }

    @Override
    public void init(Rivet rivet) {
        rivet.root().add(new SolidColor(Color.WHITE));

        Canvas canvas = new Canvas();
        rivet.root().add(canvas);

        final NodeComponent nodeA = new NodeComponent(canvas, "Node A");
        nodeA.container().add(new PinComponent<>(1, 5f, (pin, node) -> 1f));

        canvas.add(nodeA);

        final NodeComponent nodeB = new NodeComponent(canvas, "Node B");
        PinComponent<Float> input = new PinComponent<>(1, 5f, new PinComponent.InputPinResult<>());
        nodeB.container().add(input);

        nodeB.container().add(new Label("Test: ") {
            @Override
            protected void renderInternal(Renderer renderer, Size size, Rectangle visibleArea) {
                text("Test: " + input.result().compile(input, nodeB));
                super.renderInternal(renderer, size, visibleArea);
            }
        });

        canvas.add(nodeB, 100, 0);

        canvas.add(new Button("Test", c -> canvas.connect(nodeA, nodeB, 1, 1)), 200, 200);
    }
}