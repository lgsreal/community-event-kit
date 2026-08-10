# Contributing

Thanks for helping out. Issues, ideas and pull requests are all welcome.

## Getting started

```bash
mvn verify                       # Java 25, Maven 3.9+
mvn quarkus:dev -pl generator    # admin UI on :8080
mvn quarkus:dev -pl certificates # portal on :8081
```

Browser-backed rendering tests are tagged `playwright` and skipped by default; run them with
`mvn verify -Pplaywright`.

## Module boundaries (the rule that matters)

- **`core` holds the business logic**: parsing, validation, layout planning, themes, i18n, PDF/QR
  primitives, storage. It has no HTTP endpoint and no `main`.
- **`generator` and `certificates` are thin adapters.** A front-end may read a form, call a core
  service and render a template. If you find yourself writing rules in a resource class, it belongs
  in `core`.
- Anything user-facing must be in `core` too if both apps need it — the i18n bundles and the user
  model live there for exactly that reason.
- The CLI and the admin UI must stay at feature parity; `CliWebParityTest` enforces it for the bytes.

## Design principles

- Prefer immutable records, constructor injection, small cohesive methods and honest names.
- Add a pattern only when it earns its place. `OutputGenerator`, `AiProvider`, `LayoutPlanner`,
  `Renderer` and `Storage` are strategies with real alternative implementations; a one-off interface
  with a single implementation and no extension intent is noise.
- No DTO/mapper ceremony, no ports-and-adapters scaffolding for its own sake.
- Use Quarkus mechanisms — CDI, config, Qute — rather than hand-rolled infrastructure. Discover
  plugins with `@All List<T>`, not `ServiceLoader`.
- Renderers draw; planners position. AI may write copy or suggest colours, never coordinates.
- Comments explain why, not what. Most code needs none.

## Pull requests

- Keep changes focused, and add a test for behaviour you change.
- `mvn verify` must pass, and new user-facing strings must exist in both `msg_pt_BR.properties` and
  `msg_en.properties` (a test checks the bundles match).
- Never commit secrets, `data/` or `output/`.

By contributing you agree that your work is licensed under Apache-2.0, and to the
[Code of Conduct](CODE_OF_CONDUCT.md).
