# CareerForge web

Angular 22 single-page app (standalone components, signals, zoneless, Angular Material 3, Firebase Auth JS SDK).

## Run locally

Prerequisites: Node 22+, the backend running on `http://127.0.0.1:8080` (see `../docs/setup.md`), and either a
Firebase project or the Firebase Auth emulator.

```bash
npm ci
npm start            # http://localhost:4200, /api is proxied to 127.0.0.1:8080 (proxy.conf.json)
npm test -- --watch=false
npm run build        # output in dist/careerforge-web/browser
```

## Runtime configuration

`public/config.json` is loaded before the app starts, so one build works in every environment. Replace it at deploy
time:

| Key | Meaning |
|-----|---------|
| `apiBaseUrl` | Origin of the API, e.g. `https://api.example.com`. Empty means same origin (dev proxy or Hosting rewrite). |
| `firebase` | The Firebase web app config (public values: apiKey, authDomain, projectId, appId). |
| `authEmulatorUrl` | Set only for local development against the Auth emulator; leave empty in production. |

The checked-in file points at the emulator project `demo-careerforge` and is for development only.
