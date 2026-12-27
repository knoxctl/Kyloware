# KyloWare

Fabric utility client for Minecraft 1.21.11.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.19.5+
- Fabric API 0.141.6+1.21.11
- Java 21+

## Build

~~~powershell
.\gradlew.bat build
~~~

The mod jar is generated at build/libs/kyloware-<version>.jar.

## Project layout

- dev.kyloware.feature - feature base, categories, hotkeys
- dev.kyloware.option - typed options and config serialization
- dev.kyloware.signal - signal bus and dispatch primitives
- dev.kyloware.signals - concrete client signals
- dev.kyloware.registry - feature registry
- dev.kyloware.bootstrap - client bootstrapper
- dev.kyloware.mixin - client mixins

## License

MIT. See LICENSE and THIRD-PARTY-NOTICES.md.