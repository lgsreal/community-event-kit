# generator

CLI and admin web UI that turn `event.yml` into communication assets. Part of
[community-event-kit](../README.md) — read the root README first for the "Events as Code" model and
the shared configuration reference.

Ephemeral by design: it reads an event file, writes assets, and exits. The only thing it keeps
between runs is `data/users.json` (admin accounts for the web UI).

## Build

```bash
mvn package -pl generator -am
```

## Run as CLI

No authentication, no HTTP server:

```bash
./bin/community-event generate events/aug26.yml
./bin/community-event generate events/aug26.yml --social --locale en --output /tmp/assets
./bin/community-event outputs
```

`bin/community-event` is a thin wrapper around
`java -Dquarkus.http.host-enabled=false -jar target/quarkus-app/quarkus-run.jar`.

## Run as admin web app

The `serve` command is the one that keeps the HTTP server running; without it the app behaves as a
one-shot CLI and exits.

```bash
CEK_ADMIN_USERNAME=admin CEK_ADMIN_PASSWORD="$(openssl rand -base64 18)" \
  mvn quarkus:dev -pl generator -Dquarkus.args=serve
# or
CEK_ADMIN_USERNAME=admin CEK_ADMIN_PASSWORD="$(openssl rand -base64 18)" \
  java -jar generator/target/quarkus-app/quarkus-run.jar serve
```

- `/login` — form login, backed by `data/users.json` (bcrypt).
- `/admin` — every CLI flag as a form: event file upload, theme, locale, AI provider, output groups,
  and one-click download of a single asset.

The first start seeds `CEK_ADMIN_USERNAME`/`CEK_ADMIN_PASSWORD` when `users.json` is empty; if they
are unset the app logs a warning and no one can log in (the CLI still works).

## Module configuration

| Property | Default | Meaning |
|---|---|---|
| `cek.event-file` | `events/aug26.yml` | Event used by the admin UI when no file is uploaded |
| `cek.output-dir` | `output` | Where the admin UI writes assets |
| `cek.data-dir` | `data` | Users and uploaded assets |
| `cek.renderer` | `java2d` | `java2d` (no browser needed) or `playwright` (opt-in) |

## Deploy

Usually you do not: run it from a laptop or from CI whenever you need assets. If you do host the
admin UI, put it behind your own ingress — it is not meant to be a public endpoint.
