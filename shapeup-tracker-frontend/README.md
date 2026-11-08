# Shape Up Tracker – Frontend

Angular 22 (standalone, zoneless, signals) + Tailwind CSS 4, tested with Vitest.

```shell
npm install
npm start                    # http://localhost:4200, expects the API on http://localhost:8090
npm test -- --watch=false
npm run build
```

See the root README for the architecture. Shared Tailwind building blocks (`btn-primary`, `card`, `input`, …)
live in `src/styles.css`.
