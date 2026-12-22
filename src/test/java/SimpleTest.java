import com.rivet.nodes.component.Canvas;
import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.Rivet;
import net.lenni0451.rivet.backend.AssetLoader;
import net.lenni0451.rivet.backend.text.Font;
import net.lenni0451.rivet.backend.thingl.SDLApplication;
import net.lenni0451.rivet.component.impl.SolidColor;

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
    }
}