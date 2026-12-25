# Contributing to wxcount-iam

Thanks for your interest in improving wxcount-iam, the standalone identity service
(OAuth 2.0 / OpenID Connect provider + tenant-scoped identity APIs) of the wxcount
platform!

## Reporting issues

- Bug reports and feature requests go through
  [GitHub Issues](https://github.com/billgone/wxcount-iam/issues). Please use the
  provided templates.
- For security vulnerabilities, do **not** open a public issue — follow
  [SECURITY.md](SECURITY.md).

## Building from source

Prerequisites: JDK 25. The bundled Maven wrapper (`./mvnw`) provides Maven itself;
a local Maven 3.9+ (`mvn`/`mvnd`) works as well.

```bash
git clone https://github.com/billgone/wxcount-iam.git
cd wxcount-iam
./mvnw install
```

The project is a two-module Maven reactor. Every commit must keep `./mvnw install`
green — continuous integration runs exactly this build plus the license header check.

## Modules

- `wxcount-iam-sdk` — contract jar: API interfaces + DTO records; controllers in the
  service implement these interfaces, and the generated clients target the same
  contract
- `wxcount-iam-app` — the Spring Boot service: OAuth 2.0 authorization server,
  resource APIs, Flyway-managed PostgreSQL store
- `wxcount-iam-client-python/`, `wxcount-iam-client-typescript/` — generated API
  clients, regenerated from the OpenAPI spec; do not edit by hand

Dependency direction: `wxcount-iam-sdk` ← `wxcount-iam-app`.

## Source style

- Files carry the SPDX license header (`Copyright (c) 2026 Yiting Qiang` +
  `SPDX-License-Identifier: MPL-2.0`); `mvn license:check` enforces it.
- Java follows the existing formatting in each module; keep diff noise low.
- Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/)
  (`feat:`, `fix:`, `refactor:`, `docs:`, `chore:` …).

## Pull requests

1. Fork the repository and create a topic branch.
2. Keep the change focused; add or adjust documentation when behavior changes.
3. Make sure `./mvnw install` passes locally.
4. Open the pull request using the provided template and link the issue it addresses.

## License

By contributing, you agree that your contributions are licensed under the
[Mozilla Public License 2.0](LICENSE).

In addition, all contributions are subject to the [Contributor License Agreement](CLA.md)
(贡献者许可协议，工程草案): you retain copyright, grant the Maintainer the right to
sublicense your contributions (including commercial dual licensing), grant a patent
license, and the Maintainer commits to releasing contributions under the Repository's
existing open-source license. By submitting a pull request you agree to the CLA.
