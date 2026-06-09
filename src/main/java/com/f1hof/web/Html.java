package com.f1hof.web;

import java.util.List;

public final class Html {
    private Html() {
    }

    public static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static String list(List<String> items) {
        StringBuilder html = new StringBuilder("<ul class=\"clean-list\">");
        for (String item : items) html.append("<li>").append(esc(item)).append("</li>");
        return html.append("</ul>").toString();
    }
}
