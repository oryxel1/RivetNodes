package com.rivet.nodes.component;

import net.lenni0451.commons.color.Color;
import net.lenni0451.rivet.component.container.DecoratedContainer;
import net.lenni0451.rivet.component.impl.SolidColor;

public class NodeComponent extends DecoratedContainer {
    public NodeComponent() {
        super(new SolidColor(Color.fromRGB(55, 64, 75)), null);
    }

}
