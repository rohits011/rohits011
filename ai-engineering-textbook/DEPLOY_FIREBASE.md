# Deploying the textbook to Firebase Hosting

The book is a fully static site: plain HTML, CSS, JavaScript and font files, with no server code, no database, no build step and no third-party requests at runtime. Firebase Hosting can serve it exactly as it sits in this folder.

`firebase.json` is already included and was tested with the Firebase Hosting emulator (firebase-tools 15.37.0, December 2026):

- All 74 pages rendered in a browser with no errors.
- Search, Mermaid diagrams, KaTeX maths, syntax highlighting, the interactive simulations and the bundled fonts all worked.
- No request returned an error.

---

## 1. Prerequisites

| Requirement | Notes |
|---|---|
| A Google account | Used to sign in to Firebase. |
| A Firebase project | Create one at <https://console.firebase.google.com/>, then **Add project**. Google Analytics is optional and not needed. |
| Node.js 20 or later | Needed for the Firebase CLI. Check with `node --version`. Recent CLI releases dropped older Node versions; see the [CLI install page](https://firebase.google.com/docs/cli). |
| This repository | The book lives in the `ai-engineering-textbook/` folder. |

Hosting is available on the free **Spark** plan, so a billing account is not required to get started.

## 2. Install the Firebase CLI and sign in

```bash
npm install -g firebase-tools
```

```bash
firebase login
```

On a machine without a browser (for example a remote server), use `firebase login --no-localhost` instead.

## 3. Get the book and connect it to your project

```bash
git clone --branch claude/sleepy-babbage-hs8ztl https://github.com/rohits011/rohits011.git
```

```bash
cd rohits011/ai-engineering-textbook
```

Link the folder to your Firebase project. Pick your project from the list and give it the alias `default`:

```bash
firebase use --add
```

This creates a small `.firebaserc` file containing your project ID. You can also write it by hand:

```json
{ "projects": { "default": "your-firebase-project-id" } }
```

You do **not** need to run `firebase init hosting`: `firebase.json` is already set up. If you do run it, answer **No** when it asks to overwrite `index.html` or configure a single-page app, otherwise it will replace the book's home page or break navigation.

## 4. Preview locally (optional)

```bash
firebase emulators:start --only hosting
```

Open <http://localhost:5000>. This serves the book exactly as Firebase Hosting will, including the cache headers.

The local emulator serves every file in the folder. The `ignore` list in `firebase.json` (tools, reviews, Markdown files) only takes effect when you deploy, so seeing those files locally is expected.

## 5. Preview on a temporary URL (optional, recommended)

Deploy to a preview channel first. It gets its own temporary URL and does not touch your live site:

```bash
firebase hosting:channel:deploy preview --expires 7d
```

The command prints a URL like `https://your-project--preview-abc123.web.app`. Check it on desktop and phone, then go live.

## 6. Deploy to production

```bash
firebase deploy --only hosting
```

The book is now live at both of these addresses:

- `https://<your-project-id>.web.app`
- `https://<your-project-id>.firebaseapp.com`

The first upload sends about 125 files (around 22 MB). Later deploys only upload files that changed.

## 7. Verify the deployment

1. Open the site. You should see the cover page and the contents.
2. Open any chapter, e.g. `/chapters/p2-07-kafka-event-driven.html`. Diagrams, code highlighting and the Kafka simulator should work.
3. Press `/`, type `consumer lag`, and confirm that search returns results.
4. Toggle dark mode, and resize to phone width.
5. Confirm that the non-book files were **not** deployed. Each of these should return `404`:

   ```bash
   curl -s -o /dev/null -w "%{http_code}\n" https://<your-project-id>.web.app/README.md
   ```

   ```bash
   curl -s -o /dev/null -w "%{http_code}\n" https://<your-project-id>.web.app/tools/build.py
   ```

## 8. Custom domain (optional)

In the Firebase console, open **Hosting → Add custom domain**. Enter your domain (e.g. `book.example.com`) and add the DNS records it shows at your DNS provider. Firebase issues the TLS certificate automatically. DNS changes and certificate issuance can take from a few minutes to a day or so. See the [custom domain guide](https://firebase.google.com/docs/hosting/custom-domain).

## 9. Updating the book

After you change content:

```bash
python3 tools/build.py
```

```bash
firebase deploy --only hosting
```

`tools/build.py` validates every chapter and regenerates the search index. Always run it before deploying content changes, otherwise search will be out of date.

## 10. Rolling back

In the Firebase console, open **Hosting → Release history**, choose an earlier release and select **Rollback**. Previous releases are kept, so a bad deploy can be undone in seconds.

## 11. Automatic deploys from GitHub (optional)

To deploy every time the branch changes, run this from the `ai-engineering-textbook` folder:

```bash
firebase init hosting:github
```

It creates a GitHub Actions workflow and stores a deploy key as a repository secret. Two adjustments are needed:

- **Folder:** the book is in a subfolder, so the generated workflow must run from it. In the generated `.github/workflows/*.yml`, set `entryPoint: ./ai-engineering-textbook` on the `FirebaseExtended/action-hosting-deploy` step.
- **Workflow location:** the workflow file must sit in the repository's top-level `.github/workflows/` folder, not inside `ai-engineering-textbook/`.

See [GitHub integration](https://firebase.google.com/docs/hosting/github-integration).

---

## What `firebase.json` does

| Setting | Why |
|---|---|
| `"public": "."` | Serves the `ai-engineering-textbook` folder itself. `index.html` is the home page. |
| `ignore` | Keeps `tools/`, `reviews/`, the Markdown files and `firebase.json` itself off the public site. |
| `cleanUrls: false` | Chapters stay at `/chapters/<id>.html`, matching every link inside the book. |
| No `rewrites` | The book is a multi-page site, not a single-page app. A catch-all rewrite would hide broken links. |
| HTML cached 5 minutes | Content updates show up quickly after a deploy. |
| Book JS/CSS cached 1 hour | Balances freshness and speed. |
| Vendored libraries and fonts cached 1 year (`immutable`) | Mermaid, KaTeX, highlight.js and the fonts never change between deploys. |
| `nosniff`, `Referrer-Policy` headers | Basic security headers for the HTML pages. |

## Things to know

- **The site is public.** Anyone with the URL can read it. Firebase Hosting has no built-in password protection. Options for restricting access:
  - Keep using the private claude.ai link.
  - Use a preview channel with an unguessable URL. This is obscurity, not security.
  - Put the site behind an authenticated proxy, e.g. Identity-Aware Proxy on Cloud Run or a small Firebase Auth gate.
- **Free-tier transfer limits.**
  - The Spark plan includes a fixed amount of free storage and daily data transfer. Check current figures on the [Firebase pricing page](https://firebase.google.com/pricing). The book uses about 22 MB of storage, well inside any free quota.
  - A reader's first visit downloads the diagram library (about 2.5 MB uncompressed, less after Firebase compresses it) and the fonts; repeat visits use the browser cache.
  - The 8 MB search index only downloads when someone opens search.
  - If traffic outgrows the free tier, upgrade to the pay-as-you-go **Blaze** plan.
- **Progress, bookmarks and quiz answers** are stored in each reader's browser (`localStorage`), so they are per device and never sent to Firebase.
- **No environment variables or secrets** are involved. Nothing in the book needs configuration per environment.

## Troubleshooting

| Symptom | Fix |
|---|---|
| `Error: Failed to get Firebase project` | Run `firebase use --add` and choose your project, or check `.firebaserc`. |
| `Error: Not in a Firebase app directory` | Run commands from inside `ai-engineering-textbook/`, where `firebase.json` lives. |
| The home page shows "Firebase Hosting Setup Complete" | `firebase init` overwrote `index.html`. Restore it with `git checkout -- index.html` and redeploy. |
| Every URL shows the home page | A catch-all `rewrites` rule was added. Remove it from `firebase.json`. |
| Search finds nothing or misses new content | Run `python3 tools/build.py` and redeploy. |
| Old content after deploying | Hard-refresh (Ctrl/Cmd+Shift+R). HTML is cached for 5 minutes. |
