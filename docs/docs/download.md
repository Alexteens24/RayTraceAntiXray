# Download

Download the latest release from **[Modrinth — RayTraceAntiXray (fork)](https://modrinth.com/plugin/forkedraytraceantixray)**.

Place the `.jar` in your server's `plugins/` folder and follow the [Installation](/docs/installation) guide.

## Supported versions

| Minecraft / Paper | Server Java |
|-------------------|-------------|
| **26.4.1 / 26.4** | 25 |
| **26.3** | 25 recommended |
| **26.2** | 25 recommended |
| **26.1.2** (26.x) | 25 recommended |
| **1.21.11** | 21+ |

One universal JAR covers all supported versions — no classifier suffix.

## Development builds

Every successful `main`, pull request, and manually triggered CI build publishes the universal plugin JAR as a GitHub Actions artifact for 14 days.

Open the relevant [CI workflow run](https://github.com/Alexteens24/RayTraceAntiXray/actions/workflows/ci.yml), then use the **RayTraceAntiXray universal JAR** link in its summary or the **Artifacts** section. GitHub may require you to sign in before downloading.

## Building from source

For contributors only — server operators should use Modrinth.

```bash
git clone https://github.com/Alexteens24/RayTraceAntiXray.git
cd RayTraceAntiXray
./gradlew build
```

Output: `build/libs/RayTraceAntiXray-<version>.jar`. See [Development](/docs/development) for tests and local servers.

## Credits

Original plugin by **stonar96** — [stonar96/RayTraceAntiXray](https://github.com/stonar96/RayTraceAntiXray).

Dirty-tracking and supporting data-structure design were inspired by **TauCu's fork** — [TauCu/RayTraceAntiXray](https://github.com/TauCu/RayTraceAntiXray).

Licensed [MIT](https://github.com/Alexteens24/RayTraceAntiXray/blob/main/LICENSE).
