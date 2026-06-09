package com.f1hof.server;

import com.f1hof.domain.Legend;

import java.util.List;

public final class Json {
    private Json() {
    }

    public static String legends(List<Legend> legends) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < legends.size(); i++) {
            if (i > 0) json.append(",");
            Legend legend = legends.get(i);
            json.append("{\"id\":\"").append(esc(legend.id())).append("\",\"name\":\"").append(esc(legend.name()))
                    .append("\",\"category\":\"").append(legend.category().label()).append("\",\"slug\":\"")
                    .append(esc(legend.slug())).append("\"}");
        }
        return json.append("]").toString();
    }

    private static String esc(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
