package com.f1hof.data;

import com.f1hof.domain.CarSpecs;
import com.f1hof.domain.Category;
import com.f1hof.domain.DriverStats;
import com.f1hof.domain.Legend;
import com.f1hof.domain.TimelineEvent;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class LegendRepository {
    private final List<Legend> legends = new ArrayList<>();

    public LegendRepository() {
        legends.addAll(seed());
    }

    public synchronized List<Legend> findAll() {
        return legends.stream().sorted(Comparator.comparing(Legend::name)).toList();
    }

    public synchronized List<Legend> featured() {
        return legends.stream().filter(Legend::featured).toList();
    }

    public synchronized Optional<Legend> findBySlug(String slug) {
        return legends.stream().filter(legend -> legend.slug().equals(slug)).findFirst();
    }

    public synchronized void add(Legend legend) {
        legends.removeIf(item -> item.id().equals(legend.id()) || item.slug().equals(legend.slug()));
        legends.add(legend);
    }

    public synchronized boolean delete(String id) {
        return legends.removeIf(legend -> legend.id().equals(id));
    }

    private static List<Legend> seed() {
        return List.of(
                driver("hamilton", "lewis-hamilton", "Lewis Hamilton", "2007-present", img("Lewis Hamilton 2016 Malaysia 2.jpg"), "Seven-time World Champion and a defining modern F1 figure.", "Hamilton changed the scale of modern Formula 1 with championship dominance, qualifying precision, racecraft under pressure, and a cultural presence far beyond the paddock.", List.of("7 Drivers' Championships", "100+ Grand Prix victories", "Record-setting pole position tally"), new DriverStats(350, 100, 200, 100, 7), List.of("2008", "2014", "2015", "2017", "2018", "2019", "2020"), true, List.of(ev("2007", "Rookie shockwave", "Fought for the title in his debut season."), ev("2008", "First world title", "Won a dramatic championship finale in Brazil."), ev("2020", "Seven crowns", "Matched the all-time title record."))),
                driver("schumacher", "michael-schumacher", "Michael Schumacher", "1991-2012", img("Michael Schumacher Ferrari 2004.jpg"), "The ruthless benchmark of the early-2000s dynasty.", "Schumacher combined development discipline, strategic race execution, and relentless consistency. His peak years became one of the most dominant projects in F1 history.", List.of("7 Drivers' Championships", "91 Grand Prix wins", "Five consecutive titles from 2000 to 2004"), new DriverStats(308, 91, 155, 68, 7), List.of("1994", "1995", "2000", "2001", "2002", "2003", "2004"), true, List.of(ev("1994", "First title", "Won his first championship."), ev("2000", "Era shift", "Began a five-title run."), ev("2004", "Peak control", "Delivered a benchmark campaign."))),
                driver("senna", "ayrton-senna", "Ayrton Senna", "1984-1994", img("Ayrton Senna 8 - Cropped.jpg"), "A three-time champion remembered for qualifying genius and spiritual intensity.", "Senna's legend is built on speed, rain mastery, rivalry, and an almost mythical relationship with the limit. Monaco, Suzuka, and Interlagos remain inseparable from his story.", List.of("3 Drivers' Championships", "Monaco master", "One of F1's greatest qualifying drivers"), new DriverStats(161, 41, 80, 65, 3), List.of("1988", "1990", "1991"), true, List.of(ev("1984", "Monaco rain", "Announced himself with a famous wet-weather drive."), ev("1988", "First crown", "Won the title with McLaren-Honda."), ev("1991", "Home victory", "Won Brazil after a brutal late-race gearbox struggle."))),
                driver("verstappen", "max-verstappen", "Max Verstappen", "2015-present", img("Max Verstappen 2017 Malaysia 3.jpg"), "A generational champion who reset modern race pace and consistency.", "Verstappen's rise brought aggressive precision to the hybrid era. His Red Bull years have been defined by extreme pace, tire control, and tactical clarity.", List.of("Multiple Drivers' Championships", "Youngest F1 race winner", "Record-breaking win streaks"), new DriverStats(210, 60, 110, 40, 4), List.of("2021", "2022", "2023", "2024"), true, List.of(ev("2016", "First win", "Won on Red Bull debut in Spain."), ev("2021", "First title", "Won a historic championship battle."), ev("2023", "Dominant season", "Produced one of F1's most dominant campaigns."))),
                team("mclaren", "mclaren", "McLaren", "1966-present", img("McLaren MP4-4 front-left 2015 Honda Collection Hall.jpg"), "A British racing institution built on innovation, champions, and iconic orange.", "McLaren's F1 story covers Senna-Prost dominance, Mercedes-powered title runs, and a modern rebuild back toward the front.", List.of("Multiple Constructors' Championships", "Senna-Prost era dominance", "Iconic MP4/4 legacy"), new CarSpecs("Woking, United Kingdom", "Constructor profile", "Senna, Prost, Hamilton", "1966-present", "Formula 1 team"), true),
                team("scuderia-ferrari", "scuderia-ferrari", "Scuderia Ferrari", "1950-present", img("Ferrari SF70H front-left 2017 Malaysian GP.jpg"), "Formula 1's oldest active team and the sport's emotional red center.", "The team is central to the championship's identity: continuity, pressure, engineering romance, and one of the largest trophy cabinets in the sport.", List.of("Oldest active Formula 1 team", "Record Constructors' title haul", "Global racing identity"), new CarSpecs("Maranello, Italy", "Historic constructor", "Lauda, Schumacher, Ascari", "1950-present", "Formula 1 team"), true),
                circuit("monaco", "circuit-de-monaco", "Circuit de Monaco", "1929-present", img("Circuit de Monaco.png"), "The slowest, tightest, most glamorous and unforgiving circuit in F1.", "Monaco is less a race track than a pressure chamber: barriers inches away, qualifying magnified, overtaking scarce, and history written through precision.", List.of("Street circuit icon", "Qualifying is often decisive", "Part of motorsport's triple-crown mythology"), new CarSpecs("3.337 km", "78 laps", "19 turns", "1929-present", "Street circuit"), true),
                circuit("spa", "circuit-de-spa-francorchamps", "Circuit de Spa-Francorchamps", "1921-present", img("Spa-Francorchamps of Belgium.svg"), "A fast Ardennes masterpiece known for elevation, weather, and Eau Rouge.", "Spa rewards commitment and aerodynamic confidence, while Ardennes weather can rewrite a Grand Prix in minutes.", List.of("Eau Rouge and Raidillon", "Historic Belgian Grand Prix home", "High-speed elevation changes"), new CarSpecs("7.004 km", "44 laps", "19 turns", "1921-present", "Permanent road course"), true),
                circuit("silverstone", "silverstone-circuit", "Silverstone Circuit", "1948-present", img("Silverstone Circuit 2020.png"), "The home of the British Grand Prix and birthplace of the F1 World Championship.", "Silverstone blends airfield history with modern high-speed corners. Copse, Maggotts, Becketts, and Stowe make it a reference point for aero performance.", List.of("Hosted the first World Championship Grand Prix in 1950", "High-speed corner benchmark", "British Grand Prix home"), new CarSpecs("5.891 km", "52 laps", "18 turns", "1948-present", "Permanent circuit"), false)
        );
    }

    private static Legend driver(String id, String slug, String name, String era, String image, String summary, String bio, List<String> achievements, DriverStats stats, List<String> titles, boolean featured, List<TimelineEvent> timeline) {
        List<String> gallery = switch (id) {
            case "hamilton" -> List.of(image, img("Lewis Hamilton 2016 Malaysia 2.jpg"), img("Lewis Hamilton 2016 Monaco.jpg"));
            case "schumacher" -> List.of(image, img("Michael Schumacher Ferrari 2004.jpg"), img("Michael Schumacher 2005 United States GP.jpg"));
            case "senna" -> List.of(image, img("Ayrton Senna 8 - Cropped.jpg"), img("Ayrton Senna Imola 1989.jpg"));
            case "verstappen" -> List.of(image, img("Max Verstappen 2017 Malaysia 3.jpg"), img("Max Verstappen 2016 Barcelona test.jpg"));
            default -> List.of(image);
        };
        return new Legend(id, slug, name, Category.DRIVERS, era, image, image, summary, bio, achievements, timeline, featured, stats, titles, null, gallery, achievements, "", "");
    }

    private static Legend team(String id, String slug, String name, String era, String image, String summary, String bio, List<String> achievements, CarSpecs facts, boolean featured) {
        List<String> gallery = id.equals("mclaren")
                ? List.of(image, img("McLaren MCL35M 2021 Austria.jpg"), img("McLaren MP4-4 front-left 2015 Honda Collection Hall.jpg"))
                : List.of(image, img("Ferrari SF70H front-left 2017 Malaysian GP.jpg"), img("Ferrari F1-75 at the 2022 British Grand Prix.jpg"));
        return new Legend(id, slug, name, Category.TEAMS, era, image, image, summary, bio, achievements, List.of(ev("1960s", "Foundation era", "The constructor becomes part of F1 history."), ev("Modern era", "Evolution", "The team adapts to new technical and sporting regulations.")), featured, null, List.of(), facts, gallery, achievements, bio, "Constructor");
    }

    private static Legend circuit(String id, String slug, String name, String era, String image, String summary, String bio, List<String> traits, CarSpecs facts, boolean featured) {
        List<String> gallery = switch (id) {
            case "monaco" -> List.of(image, img("Monaco Grand Prix 1996.jpg"), img("Monaco GP 2012 Track.jpg"));
            case "spa" -> List.of(image, img("Circuit Spa-Francorchamps 2018.jpg"), img("Spa-Francorchamps of Belgium.svg"));
            case "silverstone" -> List.of(image, img("Silverstone Wing 2011.jpg"), img("Silverstone Circuit 2020.png"));
            default -> List.of(image);
        };
        return new Legend(id, slug, name, Category.CIRCUITS, era, image, image, summary, bio, traits, List.of(ev(facts.production().split("-")[0], "Circuit origins", "The venue becomes part of Grand Prix culture."), ev("Modern F1", "Championship venue", "The circuit remains a reference point for drivers, teams, and fans.")), featured, null, List.of(), facts, gallery, traits, bio, "Grand Prix circuit");
    }

    private static TimelineEvent ev(String year, String title, String description) {
        return new TimelineEvent(year, title, description);
    }

    private static String img(String file) {
        return "https://commons.wikimedia.org/wiki/Special:FilePath/" + URLEncoder.encode(file, StandardCharsets.UTF_8);
    }
}
