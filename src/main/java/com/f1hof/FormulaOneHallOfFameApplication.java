package com.f1hof;

import com.f1hof.data.LegendRepository;
import com.f1hof.server.HallOfFameServer;

public final class FormulaOneHallOfFameApplication {
    private FormulaOneHallOfFameApplication() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new HallOfFameServer(port, new LegendRepository()).start();
        System.out.println("Formula 1 Hall of Fame running at http://localhost:" + port);
    }
}
