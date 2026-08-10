## What and why

<!-- What changes, and the reason. Link the issue if there is one. -->

## Notes for the reviewer

<!-- Anything non-obvious: trade-offs, follow-ups deliberately left out. -->

## Checklist

- [ ] `mvn verify` passes
- [ ] Business logic lives in `core`; the front-ends stayed thin
- [ ] New user-facing strings added to both `msg_pt_BR.properties` and `msg_en.properties`
- [ ] Tests cover the changed behaviour
- [ ] No secrets, `data/` or `output/` committed
