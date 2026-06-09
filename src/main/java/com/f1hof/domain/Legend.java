package com.f1hof.domain;

import java.util.List;

public record Legend(
        String id, String slug, String name, Category category, String era, String image, String heroImage,
        String summary, String biography, List<String> achievements, List<TimelineEvent> timeline, boolean featured,
        DriverStats driverStats, List<String> championships, CarSpecs carSpecs, List<String> gallery,
        List<String> awards, String racingHistory, String specialty
) {
    public boolean isDriver() {
        return category == Category.DRIVERS;
    }

    public boolean isTeam() {
        return category == Category.TEAMS;
    }

    public boolean isCircuit() {
        return category == Category.CIRCUITS;
    }
}
