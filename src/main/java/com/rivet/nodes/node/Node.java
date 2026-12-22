package com.rivet.nodes.node;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Accessors(fluent = true)
public class Node {
    @Getter
    private final String name;
    private final Map<String, Object> inputs = new HashMap<>();
    private final Map<String, Output<?>> outputs = new HashMap<>();

    public void input(String name, Object input) {
    }

    public void output(String name, Output<?> output) {
    }

    public Object input(String name) {
        return inputs.get(name);
    }

    public interface Output<T> {
        T out(Node node);
    }
}
