package com.f1hof.web;

import com.f1hof.domain.CarSpecs;
import com.f1hof.domain.Legend;
import com.f1hof.domain.TimelineEvent;

import java.util.List;

public final class Pages {
    private Pages() {
    }

    public static String home(List<Legend> all, List<Legend> featured) {
        String timeline = timeline(List.of(
                new TimelineEvent("1950", "World Championship begins", "Silverstone hosts the first official Formula 1 World Championship Grand Prix."),
                new TimelineEvent("1988", "Turbo-era peak", "McLaren-Honda produces one of the sport's most dominant seasons."),
                new TimelineEvent("2014", "Hybrid era", "V6 turbo hybrid power units reshape performance and efficiency."),
                new TimelineEvent("2026", "New regulations", "Formula 1 enters a new technical cycle with a 24-round calendar.")
        ));
        return Layout.page("Home", """
                <section class="hero"><div class="hero-bg"></div><div class="hero-speedlines"></div><div class="hero-content reveal">
                  <p class="eyebrow">Grand Prix Heritage Archive</p><h1>Formula 1 Hall of Fame</h1>
                  <p class="hero-copy">A cinematic archive of drivers, teams, circuits, titles, rivalries, and moments that made Formula 1 the sharpest theatre in world motorsport.</p>
                  <div class="actions"><a class="button primary" href="/legends">Explore legends</a><a class="button secondary" href="#showcase">View 3D track</a></div>
                </div></section>
                <section class="stats band reveal"><article><strong>%d</strong><span>Curated entries</span></article><article><strong>24</strong><span>2026 race calendar</span></article><article><strong>1950</strong><span>Championship start</span></article><article><strong>30+</strong><span>World champions</span></article></section>
                <section id="showcase" class="section split reveal"><div><p class="eyebrow">Interactive Circuit</p><h2>Rotatable 3D Grand Prix track</h2><p class="section-copy">A lightweight Three.js circuit model with racing line, pit lane, elevation feel, studio lighting, and orbit controls.</p></div><div class="showcase-shell"><canvas id="track-showcase"></canvas></div></section>
                <section class="photo-strip reveal">
                  <img src="https://commons.wikimedia.org/wiki/Special:FilePath/Max Verstappen 2017 Malaysia 3.jpg" alt="Formula 1 driver">
                  <img src="https://commons.wikimedia.org/wiki/Special:FilePath/McLaren MP4-4 front-left 2015 Honda Collection Hall.jpg" alt="Historic F1 car">
                  <img src="https://commons.wikimedia.org/wiki/Special:FilePath/Circuit de Monaco.png" alt="Monaco circuit map">
                  <img src="https://commons.wikimedia.org/wiki/Special:FilePath/Silverstone Circuit 2020.png" alt="Silverstone circuit map">
                </section>
                <section class="section reveal"><div class="section-head"><p class="eyebrow">Featured</p><h2>Legends in focus</h2><a href="/legends">View all</a></div><div class="grid cards">%s</div></section>
                <section class="section carbon-section reveal"><p class="eyebrow">Timeline</p><h2>Milestones that shaped Formula 1</h2><div class="timeline">%s</div></section>
                <script type="module" src="/static/track.js"></script>
                """.formatted(all.size(), cards(featured), timeline));
    }

    public static String legends(List<Legend> legends) {
        return Layout.page("Legends", """
                <section class="page-hero compact"><p class="eyebrow">Hall Index</p><h1>Legends</h1><p>Search drivers, teams, circuits, titles, history, and open detailed profile previews.</p></section>
                <section class="section"><div class="toolbar"><input class="input" data-search placeholder="Search F1 legends, teams, circuits"><select class="input" data-category><option>All</option><option>Drivers</option><option>Teams</option><option>Circuits</option></select><select class="input" data-sort><option value="name">Sort by name</option><option value="era">Sort by era</option><option value="category">Sort by category</option></select></div><div class="grid cards" data-legend-grid>%s</div></section>
                <dialog class="modal" data-modal><button class="modal-close" data-close>X</button><div data-modal-body></div></dialog>
                """.formatted(cards(legends)));
    }

    public static String driver(Legend legend) {
        var stats = legend.driverStats();
        String statCards = "<article><strong>%d</strong><span>Starts</span></article><article><strong>%d</strong><span>Wins</span></article><article><strong>%d</strong><span>Podiums</span></article><article><strong>%d</strong><span>Poles</span></article><article><strong>%d</strong><span>Titles</span></article>".formatted(stats.starts(), stats.wins(), stats.podiums(), stats.poles(), stats.championships());
        return Layout.page(legend.name(), profileHero(legend) + """
                <section class="section profile-grid"><div><p class="eyebrow">Biography</p><h2>%s</h2><p class="section-copy">%s</p><h3>Achievements</h3>%s<h3>World Championships</h3><p class="chips">%s</p></div><aside class="panel"><h3>Statistics</h3><div class="mini-stats">%s</div></aside></section>
                <section class="section"><h2>Driver photos</h2>%s</section>
                <section class="section carbon-section"><h2>Career timeline</h2><div class="timeline">%s</div></section>
                """.formatted(Html.esc(legend.name()), Html.esc(legend.biography()), Html.list(legend.achievements()), String.join(" / ", legend.championships()), statCards, gallery(legend), timeline(legend.timeline())));
    }

    public static String team(Legend legend) {
        CarSpecs s = legend.carSpecs();
        return entity(legend, "Team history", "Team facts", "Base", s.engine(), "Identity", s.power(), "Icons", s.topSpeed(), "Era", s.production(), "Type", s.layout());
    }

    public static String circuit(Legend legend) {
        CarSpecs s = legend.carSpecs();
        return Layout.page(legend.name(), profileHero(legend) + """
                <section class="section split"><div><p class="eyebrow">3D circuit model</p><h2>%s in three dimensions</h2><p class="section-copy">Rotate the track, inspect its racing line, and use it as a base for future telemetry, corner notes, sector overlays, and photo hotspots.</p></div><div class="showcase-shell"><canvas id="track-showcase"></canvas></div></section>
                <section class="section profile-grid"><div><p class="eyebrow">Circuit history</p><h2>%s</h2><p class="section-copy">%s</p><h3>Famous traits</h3>%s</div><aside class="panel"><h3>Track facts</h3><dl class="specs"><dt>Length</dt><dd>%s</dd><dt>Race distance</dt><dd>%s</dd><dt>Turns</dt><dd>%s</dd><dt>Era</dt><dd>%s</dd><dt>Type</dt><dd>%s</dd></dl></aside></section>
                <section class="section"><h2>Photos and maps</h2>%s</section><section class="section carbon-section"><h2>History timeline</h2><div class="timeline">%s</div></section><script type="module" src="/static/track.js"></script>
                """.formatted(Html.esc(legend.name()), Html.esc(legend.name()), Html.esc(legend.biography()), Html.list(legend.achievements()), Html.esc(s.engine()), Html.esc(s.power()), Html.esc(s.topSpeed()), Html.esc(s.production()), Html.esc(s.layout()), gallery(legend), timeline(legend.timeline())));
    }

    public static String about() {
        return Layout.page("About", "<section class=\"page-hero\"><p class=\"eyebrow\">Legacy</p><h1>Built for titles, circuits, speed, and myth.</h1><p>The Hall of Fame concept turns Formula 1 history into a usable product: clear profiles, circuit exhibits, title records, scalable data, and enough atmosphere to feel worthy of the sport.</p></section><section class=\"section split\"><div><h2>Mission</h2><p class=\"section-copy\">Preserve the human, technical, and geographic stories behind Formula 1: champions, constructors, circuits, eras, titles, controversies, and unforgettable races.</p></div><div class=\"panel\"><h3>Product principles</h3><ul class=\"clean-list\"><li>Fast archive browsing</li><li>3D circuit-ready profiles</li><li>Scalable mock data model</li><li>Admin-ready editorial workflow</li></ul></div></section>");
    }

    public static String admin(List<Legend> legends) {
        String rows = legends.stream().map(l -> "<tr><td>%s</td><td>%s</td><td>%s</td><td><button class=\"small danger\" data-delete=\"%s\">Delete</button></td></tr>".formatted(Html.esc(l.name()), l.category().label(), Html.esc(l.era()), Html.esc(l.id()))).reduce("", String::concat);
        return Layout.page("Admin", """
                <section class="page-hero compact"><p class="eyebrow">Hidden dashboard</p><h1>Admin</h1><p>Mock editorial controls for drivers, teams, circuits, titles, histories, photos, deletes, and category management.</p></section>
                <section class="section admin-grid"><form class="panel form" method="post" action="/api/legends"><h2>Add or replace entry</h2><input class="input" name="name" placeholder="Name" required><input class="input" name="slug" placeholder="slug"><select class="input" name="category"><option>Drivers</option><option>Teams</option><option>Circuits</option></select><input class="input" name="era" placeholder="Era"><input class="input" name="image" placeholder="Hero photo or map URL"><textarea class="input" name="gallery" placeholder="Gallery photo URLs, comma separated or one per line"></textarea><textarea class="input" name="summary" placeholder="Short summary"></textarea><textarea class="input" name="biography" placeholder="History, titles, circuit notes"></textarea><button class="button primary" type="submit">Save profile</button></form><div class="panel table-wrap"><h2>Manage profiles</h2><table><thead><tr><th>Name</th><th>Category</th><th>Era</th><th></th></tr></thead><tbody>%s</tbody></table></div></section>
                """.formatted(rows));
    }

    public static String notFound() {
        return Layout.page("Not Found", "<section class=\"page-hero compact\"><h1>404</h1><p>This exhibit is not in the archive.</p><a class=\"button primary\" href=\"/legends\">Back to legends</a></section>");
    }

    private static String entity(Legend l, String eyebrow, String factTitle, String a, String av, String b, String bv, String c, String cv, String d, String dv, String e, String ev) {
        return Layout.page(l.name(), profileHero(l) + "<section class=\"section profile-grid\"><div><p class=\"eyebrow\">%s</p><h2>%s</h2><p class=\"section-copy\">%s</p><h3>Titles and achievements</h3>%s</div><aside class=\"panel\"><h3>%s</h3><dl class=\"specs\"><dt>%s</dt><dd>%s</dd><dt>%s</dt><dd>%s</dd><dt>%s</dt><dd>%s</dd><dt>%s</dt><dd>%s</dd><dt>%s</dt><dd>%s</dd></dl></aside></section><section class=\"section\"><h2>Photos</h2>%s</section><section class=\"section carbon-section\"><h2>History timeline</h2><div class=\"timeline\">%s</div></section>".formatted(eyebrow, Html.esc(l.name()), Html.esc(l.biography()), Html.list(l.awards()), factTitle, a, Html.esc(av), b, Html.esc(bv), c, Html.esc(cv), d, Html.esc(dv), e, Html.esc(ev), gallery(l), timeline(l.timeline())));
    }

    private static String profileHero(Legend l) {
        return "<section class=\"profile-hero\" style=\"--hero-image:url('%s')\"><div><p class=\"eyebrow\">%s / %s</p><h1>%s</h1><p>%s</p></div></section>".formatted(Html.esc(l.heroImage()), l.category().label(), Html.esc(l.era()), Html.esc(l.name()), Html.esc(l.summary()));
    }

    private static String cards(List<Legend> legends) {
        return legends.stream().map(l -> "<article class=\"card\" data-name=\"%s\" data-category=\"%s\" data-era=\"%s\" data-summary=\"%s\" data-bio=\"%s\" data-image=\"%s\"><button class=\"favorite\" data-favorite=\"%s\" aria-label=\"Favorite\">Save</button><img src=\"%s\" alt=\"%s\" loading=\"lazy\"><div class=\"card-body\"><span>%s / %s</span><h3>%s</h3><p>%s</p><div class=\"card-actions\"><a href=\"%s\">Open profile</a><button data-open-modal>Quick view</button></div></div></article>".formatted(Html.esc(l.name()), l.category().label(), Html.esc(l.era()), Html.esc(l.summary()), Html.esc(l.biography()), Html.esc(l.image()), Html.esc(l.id()), Html.esc(l.image()), Html.esc(l.name()), l.category().label(), Html.esc(l.era()), Html.esc(l.name()), Html.esc(l.summary()), url(l))).reduce("", String::concat);
    }

    private static String url(Legend l) {
        if (l.isDriver()) return "/drivers/" + l.slug();
        if (l.isTeam()) return "/teams/" + l.slug();
        return "/circuits/" + l.slug();
    }

    private static String gallery(Legend l) {
        return "<div class=\"gallery\">" + l.gallery().stream().map(url -> "<img src=\"" + Html.esc(url) + "\" alt=\"" + Html.esc(l.name()) + "\">").reduce("", String::concat) + "</div>";
    }

    private static String timeline(List<TimelineEvent> events) {
        return events.stream().map(e -> "<article><span>%s</span><div><h3>%s</h3><p>%s</p></div></article>".formatted(Html.esc(e.year()), Html.esc(e.title()), Html.esc(e.description()))).reduce("", String::concat);
    }
}
