# community-event-kit

**Events as Code.** One `event.yml` describes your meetup; everything you publish about it is
generated from that file — banners, social copy, the confirmation e-mail, the agenda PDF, the
registration QR code, and the participation certificates.

```
                        ┌────────────────────────────────────────────┐
                        │              events/aug26.yml              │
                        │  title · date · location · speakers · …    │
                        └──────────────────────┬─────────────────────┘
                                               │  parse + validate (core)
                                               ▼
                                 ┌───────────────────────────┐
                                 │  LayoutPlanner → plan     │
                                 │  themes · i18n · pdf · qr │
                                 └─────────┬─────────┬───────┘
                        renderer (png/pdf) │         │ shared model + i18n
                                           ▼         ▼
        ┌────────────────────────────────────┐   ┌───────────────────────────────────┐
        │ generator (CLI + admin web)        │   │ certificates (public portal)      │
        │ youtube/linkedin/instagram banners │   │ attendee self-service download    │
        │ posts · e-mail · agenda.pdf · QR   │   │ localized certificate.pdf + mail  │
        └────────────────────────────────────┘   └───────────────────────────────────┘
```

## Features

- Single source of truth: `event.yml` is parsed, validated and normalized once. Single-presenter and
  multi-presenter entries both become one `Talk` shape, so nothing downstream special-cases them.
- Deterministic layout: a `LayoutPlanner` produces a serializable `layout.json` (positions, sizes,
  constraints). Renderers only draw — they never make layout decisions, and AI never touches
  positioning.
- Assets out of the box: YouTube / LinkedIn / Instagram feed & story banners, `agenda.pdf`,
  `qr-code.png`, `confirmation-email.html`, and copy written for each audience —
  `linkedin-post.md`, `twitter-post.md` (X), `instagram-caption.md` (hook first, hashtags last,
  link in bio), `whatsapp-message.md` (short and forwardable, also fine for Telegram) and the
  long-form `event-description.md`.
- Two front-ends, one brain: the CLI and the admin web UI call the same service, and a test asserts
  they produce identical bytes.
- Certificates: A4-landscape localized PDF, public attendee download gated by CSV e-mail or a shared
  event keyword, plus bulk e-mailing in the language you choose.
- Themes and i18n: `themes/<name>.yml` (`minimal`, `dark`) and message bundles for `pt-BR` and `en`.
  Every user-facing string resolves through the bundle.
- Optional AI: with no API key everything still works, deterministically.

## Modules

| Module | What it is | Runtime profile | Deployable |
|---|---|---|---|
| `core` | Library: event model & YAML parsing, layout engine, themes, i18n, PDF/QR primitives, storage and user model | none (plain library) | no |
| `generator` | CLI **and** admin web UI that turn `event.yml` into assets | batch, ephemeral, run-and-exit | yes |
| `certificates` | Public certificate portal plus admin configuration UI | always-on, persistent state | yes |

### One repo, two deployables

`core` exists so the event model, i18n bundles and PDF math are defined exactly once. The two apps
never talk to each other directly; they interoperate through `event.yml` and `core`.

- **Deploy `generator` only** — the common case. Monthly banners, social copy and the agenda: run it
  locally from the CLI or host the admin UI for organizers who prefer a form.
- **Also deploy `certificates`** — when you run an event where attendees should download their own
  certificate. It is the only piece with persistent state and a public unauthenticated route, which
  is exactly why it is a separate deployable.

## Quick start

```bash
# Java 25 and Maven 3.9+
mvn package                                   # builds all three modules
java -jar generator/target/quarkus-app/quarkus-run.jar generate events/aug26.yml
ls output/
```

## generator

Build once, then use either front-end. See [generator/README.md](generator/README.md).

```bash
mvn package -pl generator -am

# CLI (one-shot, no auth, no HTTP)
./bin/community-event generate events/aug26.yml
./bin/community-event generate events/aug26.yml --youtube --agenda --locale en --theme dark
./bin/community-event outputs                 # list what this build can produce

# Admin web UI (same features as the CLI); `serve` is what keeps HTTP running
CEK_ADMIN_USERNAME=admin CEK_ADMIN_PASSWORD="$(openssl rand -base64 18)" \
  mvn quarkus:dev -pl generator -Dquarkus.args=serve
# http://localhost:8080/login
```

| Flag | Effect |
|---|---|
| *(none)* | all default outputs |
| `--youtube` | `youtube-banner.png` |
| `--social` | Instagram/LinkedIn banners plus the post markdown files |
| `--email` | `confirmation-email.html` |
| `--agenda` | `agenda.pdf` |
| `--qr` | `qr-code.png` |
| `--website` | `website.html` (stub) |
| `--theme <name>` | theme from `themes/<name>.yml` (default: the one in `event.yml`) |
| `--locale <pt-BR\|en>` | language of every generated string (default `pt-BR`) |
| `--provider <openai\|gemini\|anthropic\|none>` | AI copywriting (default `none`) |
| `--output <dir>` | output directory (default `output/`) |

`community-event serve` starts the admin UI instead of generating; every other command exits when
it is done.

Banners are drawn with the built-in Java2D renderer, which needs nothing installed and is
byte-for-byte deterministic. Set `cek.renderer=playwright` to use a headless browser instead; it
falls back to Java2D when no browser can be launched.

## certificates

Separate deployable with its own port and persistent `data/`. See
[certificates/README.md](certificates/README.md).

```bash
mvn package -pl certificates -am
CEK_ADMIN_USERNAME=admin CEK_ADMIN_PASSWORD="$(openssl rand -base64 18)" \
CEK_PUBLIC_URL=https://certificates.example.org/ \
java -jar certificates/target/quarkus-app/quarkus-run.jar
```

- `/` — public page where attendees download their certificate. No login.
- `/admin` — configure the event, upload the attendee CSV, logos and signature, and bulk-mail the
  certificates. The language selected there drives both the PDF and the e-mail body.

Downloads are gated one of two ways, exactly as configured:

- **CSV check on** — the attendee types the e-mail they registered with and it must be in the CSV.
- **CSV check off** — the attendee types their name plus the shared event keyword (case-insensitive).

## Sample event

`events/aug26.yml`:

```yaml
title: "Cloud Native & AI Meetup"
date: 2026-08-26
time: "19:00"
location:
  name: "Auditório Tech Hub"
  address: "Av. Paulista, 1000"
  city: "São Paulo"
registration:
  url: "https://example.org/events/aug26"
branding:
  organization: "Community Event Kit"
  theme: minimal
speakers:
  - name: "Ada Lovelace"          # single presenter
    role: "Principal Engineer"
    company: "ACME Cloud"
    talk:
      title: "Serverless sem sustos"
  - names: ["Alan Turing", "Barbara Liskov"]   # shared slot
    talk:
      title: "Painel: o futuro das plataformas"
```

## Configuration reference

| Variable | Used by | Meaning |
|---|---|---|
| `CEK_ADMIN_USERNAME`, `CEK_ADMIN_PASSWORD` | both | Seeds the first administrator into `data/users.json` when it is empty. The password must have at least 12 characters and must not be a placeholder such as `change-me`; otherwise no user is seeded and startup logs an error |
| `CEK_DATA_DIR` | both | Where `users.json`, uploads, event config and the attendee CSV live (default `data`) |
| `CEK_PUBLIC_URL` | certificates | URL encoded in the certificate QR code |
| `CEK_SMTP_CONFIGURED` | certificates | Set to `true` once SMTP works; otherwise bulk sending is refused with a clear message |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_FROM`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_START_TLS`, `MAIL_MOCK` | both | Map to `quarkus.mailer.*` |
| `OPENAI_API_KEY`, `ANTHROPIC_API_KEY`, `AI_CHAT_PROVIDER` | generator | Optional AI copywriting |

Copy `.env.example` or `application.properties.example` as a starting point. Passwords are stored
bcrypt-hashed; nothing else about a user is persisted.

## Extending it

Everything pluggable is a CDI bean — implement the interface, annotate the class, rebuild. No
service files, no registry to update.

```java
@Singleton
public class SpotifyBannerGenerator implements OutputGenerator {
    public String id() { return "spotify-banner"; }
    public String fileName() { return "spotify-banner.png"; }
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) { … }
}
```

- **New output** — implement `OutputGenerator`; it appears in the CLI (`outputs` command) and the
  admin UI automatically.
- **New AI provider** — implement `AiProvider` and return a unique `id()`; `--provider <id>` picks it.
- **New renderer** — implement `Renderer`; it consumes a `LayoutPlan` and must not compute layout.
- **New theme** — drop `themes/<name>.yml` next to `minimal.yml` and pass `--theme <name>`.

## Building and testing

```bash
mvn verify                 # all modules; browser-backed tests are skipped
mvn verify -Pplaywright    # adds the tests that need a headless browser
mvn package -Dnative       # optional native build (Playwright not supported natively)
```

## License

[Apache-2.0](LICENSE). Contributions welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).
