package com.f1hof.web;

public final class Layout {
    private Layout() {
    }

    public static String page(String title, String body) {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <meta name="description" content="Premium Formula 1 Hall of Fame MVP celebrating legendary drivers, teams, circuits, titles, and achievements.">
                  <title>%s | Formula 1 Hall of Fame</title>
                  <link rel="icon" href="/static/favicon.svg">
                  <link rel="preconnect" href="https://fonts.googleapis.com">
                  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800;900&family=Oswald:wght@500;600;700&display=swap" rel="stylesheet">
                  <link rel="stylesheet" href="/static/styles.css">
                </head>
                <body>
                  <header class="site-header">
                    <a class="brand" href="/"><span><i>F</i><b>1</b></span><strong>Hall of Fame</strong></a>
                    <button class="menu-button" data-menu-button aria-label="Open menu">Menu</button>
                    <nav class="nav" data-nav>
                      <a href="/">Home</a><a href="/legends">Legends</a><a href="/about">About</a><a class="muted-link" href="/admin">Admin</a>
                    </nav>
                  </header>
                  %s
                  <footer class="footer"><div><h2>Formula 1 Hall of Fame</h2><p>A premium Java MVP for drivers, teams, circuits, titles, and Grand Prix history.</p></div><div class="footer-links"><a href="/legends">Legends</a><a href="/about">About</a><a href="/admin">Admin</a></div></footer>
                  <script src="/static/app.js"></script>
                </body>
                </html>
                """.formatted(Html.esc(title), body);
    }
}
