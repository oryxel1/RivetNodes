package com.rivet.nodes.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true)
public class Cables {
    @Getter
    private final List<Pos2> points = new ArrayList<>();

    @AllArgsConstructor
    public static class Pos2 {
        public float x, y;
    }
}
