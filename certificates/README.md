# certificates

Always-on portal where attendees download their participation certificate, plus an admin UI to
configure the event and mail certificates in bulk. Part of
[community-event-kit](../README.md).

This is the only module with persistent state and a public unauthenticated route.

## Build and run

```bash
mvn package -pl certificates -am

CEK_ADMIN_USERNAME=admin CEK_ADMIN_PASSWORD="$(openssl rand -base64 18)" \
CEK_PUBLIC_URL=https://certificates.example.org/ \
CEK_DATA_DIR=/var/lib/community-event-kit \
java -jar certificates/target/quarkus-app/quarkus-run.jar
```

Development: `mvn quarkus:dev -pl certificates` (port 8081).

## Routes

| Route | Auth | Purpose |
|---|---|---|
| `GET /` | public | Attendee page; `?lang=pt-BR\|en` |
| `POST /certificate` | public | Validates and returns the PDF |
| `GET /admin` | form login | Event configuration, uploads, attendee list |
| `POST /admin/config` | form login | Saves config, logos and signature |
| `POST /admin/attendees` | form login | Uploads the CSV (`name`, `email` columns) |
| `POST /admin/send` | form login | Mails every attendee their certificate |

## Download gating

Configured on the admin page:

- **Require CSV check** — the attendee enters the e-mail they registered with and it must appear in
  the uploaded CSV; the certificate carries the name from that row.
- **Otherwise** — the attendee enters their full name plus the shared event keyword, compared
  case-insensitively.

## E-mail

Set `quarkus.mailer.*` (see the root README) and `CEK_SMTP_CONFIGURED=true`. Until then bulk sending
is refused with an explanatory message instead of failing silently. The locale selected on the admin
page drives the PDF, the subject, the body and the attachment name.

## Deploy notes

- Mount `CEK_DATA_DIR` on a persistent volume: it holds the event config, the attendee CSV, uploaded
  logos/signature and `users.json`.
- Set `CEK_PUBLIC_URL` to the externally reachable URL — it is what the certificate QR code encodes.
