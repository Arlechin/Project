# Formula 1 Hall of Fame Java MVP

Premium Formula 1 Hall of Fame web application built in plain Java with no external build tool required.

## Run

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src/main/java/*.java)
java -cp out com.f1hof.FormulaOneHallOfFameApplication
```

Open `http://localhost:8080`.

## Routes

- `/` home
- `/legends` search, filters, sorting, favorites, modal details
- `/drivers/{slug}` driver profile
- `/teams/{slug}` team profile
- `/circuits/{slug}` circuit profile with history, photos, stats, and 3D track showcase
- `/about` legacy and mission
- `/admin` hidden admin dashboard
- `/api/legends` mock CRUD API for admin

## Architecture

- `domain` typed records for drivers, teams, and circuits
- `data` mock database with realistic Formula 1 sample content
- `server` lightweight HTTP server, routing, JSON helpers
- `web` server-rendered pages and layout components
- `static` premium CSS and browser JavaScript, including Three.js showcase
