# Security Policy

## Supported versions

This project is pre-1.0: security fixes land on `main` and in the next release.

## Reporting a vulnerability

Please **do not** open a public issue for a security problem. Report it privately through GitHub's
"Report a vulnerability" flow on the repository's Security tab, or by contacting a maintainer
directly. Include what you found, how to reproduce it, and the impact you expect. We aim to
acknowledge reports within a few days and to ship a fix or a mitigation plan promptly.

## Notes for operators

- `certificates` exposes a **public unauthenticated** page by design. Everything else lives behind
  form authentication.
- Administrator passwords are stored bcrypt-hashed in `data/users.json`. Keep `data/` off version
  control and on a private volume; it also holds the attendee CSV, which is personal data.
- Bootstrap credentials come from `CEK_ADMIN_USERNAME`/`CEK_ADMIN_PASSWORD`. Change the seeded
  password after the first login and never bake it into an image.
- SMTP and AI credentials are read from the environment. Nothing is written back to disk.
- Serve both apps over TLS; form authentication sends credentials in the request body.
