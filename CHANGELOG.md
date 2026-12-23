# Change Log

## [2.2.7_43] - 2026-12-23
* Updated library `org.apache.groovy:groovy` to `5.1.5` (was `5.1.4`)
* Updated plugin `org.ajoberstar.grgit` to `5.3.4` (was `5.3.3`)

## [2.2.7_42] - 2026-12-19
* Fixed `ExtendedHttpClientBuilder.createDefaultConnectionManager` to use the 6-argument `PoolingHttpClientConnectionManager` constructor for `httpclient5` `5.7` compatibility
* Added `./gradlew test --no-daemon` validation gate to `.github/workflows/dependency-update.yml` before committing/merging automated dependency updates

## [2.2.7_41] - 2026-12-19
* Updated library `ch.qos.logback:logback-classic` to `1.6.10` (was `1.6.8`)
* Updated library `org.springframework.boot:spring-boot-autoconfigure` to `4.2.1` (was `4.2.0`)
* Updated library `org.springframework.boot:spring-boot-configuration-processor` to `4.2.1` (was `4.2.0`)

## [2.2.7_40] - 2026-12-17
* Updated library `org.apache.httpcomponents.client5:httpclient5` to `5.7` (was `5.6.6`)

## [2.2.7_37] - 2026-12-11
* Updated library `org.apache.httpcomponents.client5:httpclient5` to `5.6.6` (was `5.6.5`)
* Updated library `org.mozilla:rhino-engine` to `1.9.3` (was `1.9.2`)
* Updated Gradle Wrapper to `9.9.4` (was `9.9.3`)

## [2.2.7_36] - 2026-12-09
* Refreshed prebuilt native `connector` binaries (`win-x86-64`, `win-x86`, `linux-x86-64`, `linux-aarch64`, and `darwin`) against `mpg123 1.34.1`

## [2.2.7_35] - 2026-12-07
* Updated native codec `mpg123` to `1.34.1` (was `1.33.7`)

## [2.2.7_34] - 2026-12-03
* Updated library `org.apache.groovy:groovy` to `5.1.4` (was `5.1.3`)
* Updated Gradle Wrapper to `9.9.3` (was `9.9.2`)

## [2.2.7_33] - 2026-11-21
* Updated library `ch.qos.logback:logback-classic` to `1.6.8` (was `1.6.6`)
* Updated `org.springframework.boot:spring-boot-autoconfigure` and `spring-boot-configuration-processor` to `4.2.0` (was `4.1.2`) and moved them to `gradle/libs.versions.toml`
* Updated Gradle Wrapper to `9.9.2` (was `9.9.1`)

## [2.2.7_32] - 2026-11-12
* Fixed `OPUS_GET_CHANNELS` undefined symbol regression in `natives/connector/opus.c` by tracking channel counts in `opus_encoder_state_t` and `opus_decoder_state_t` JNI state wrappers
* Adapted `natives/fdk-aac/CMakeLists.txt` and `natives/connector/CMakeLists.txt` for `mstorsjo/fdk-aac` `3.0.0` `cpp/` source layout and embedded codec version metadata (`connector_codec_versions`) in `natives/connector/versions.c`
* Switched Xiph `ogg`, `vorbis`, and `opus` native source downloads in `natives/build.gradle` from flaky `downloads.xiph.org` URLs to GitHub Releases and Fastly IPv4 mirrors with SHA-256 verification, version markers, and parameterized CMake codec version arguments
* Updated `.github/workflows/natives.yml`, `.github/workflows/dependency-update.yml`, and `.github/scripts/check_and_update.py` to trigger native builds on `gradle/libs.versions.toml` changes and automatically sync archive SHA-256 hashes in `natives/build.gradle`
* Updated Windows `libmpg123-0.dll` (`win-x86-64` and `win-x86`) to `1.33.7` and rebuilt native `connector` libraries (`win-x86-64`, `win-x86`, `linux-x86-64`, and Universal `x86_64`+`arm64` `darwin`) against `fdk-aac 3.0.0`, `mpg123 1.33.7`, `libopus 1.6.1`, `libVorbis 1.3.7`, `ogg 1.3.6`, and `libsamplerate 0.2.2`

## [2.2.7_31] - 2026-11-11
* Mapped `replaygain_track_peak` to `REPLAYGAIN_TRACK_PEAK` in `MpegFileLoader` so positive ReplayGain on MP4/M4A tracks is peak-limited
* Fixed floor binary search in `OggPacketInputStream.seek()` (eliminating `mid == 0` off-by-one/OOB on 0/1-page streams) and filtered non-audio header/continuation pages in `OggPageScanner.createSeekTable()`
* Delegated mid-track seeks to the active chained sub-stream handler and reset `replayGainApplied`/`replayGainDb` when a chained sub-stream has no ReplayGain in `OggAudioTrack`
* Used frame-header `samplesPerFrame` instead of hardcoded `MPEG1_SAMPLES_PER_FRAME` for MPEG-2/2.5 MP3 duration and seeking, and matched exact NUL-delimited `TXXX` ReplayGain keys under `Locale.ROOT` in `Mp3TrackProvider`
* Added `Reference.reachabilityFence(this)` guards and zero-handle checks in `AacDecoder`
* Unescaped HTML entities via `Parser.unescapeEntities` and guarded null `duration`/`title_link` on pre-order tracks in `BandcampAudioSourceManager`
* Fixed range reconnect `partialRequest` check in `PersistentHttpStream`, closed unbound sockets on `configureSocket` failure in `ExtendedConnectionOperator`, and guarded null `HttpEntity` in `HttpClientTools.assertJsonContentType()`
* Hardened JNI C codecs (`connector.h` `_MSC_VER`, `fdk-aac.c`/`opus.c` direct buffer null & capacity checks, `samplerate.c` overflow & `progress_array` bounds checks, `vorbis.c` re-init cleanup), updated `natives/build.gradle` SHA-256 hashes for `fdk-aac 3.0.0` and `mpg123 1.33.7`, and removed tracked IDE build artifacts under `natives-publish/bin/`
* Referenced `libs.versions.commons.codec` in `build.gradle.kts`, updated JaCoCo tool version to `0.8.16`, and updated Gradle Wrapper to `9.9.1` (was `9.9.0`)

## [2.2.7_30] - 2026-11-09
* Initialized `OggTrackHandler` before `executeProcessingLoop` and moved `try-with-resources` outside the processing loop in `OggAudioTrack` so initial start-offset and mid-track seeks succeed without closing the native decoder
* Updated library `tools.jackson.core:jackson-core` to `3.3.0` (was `3.2.4`)
* Updated library `tools.jackson.core:jackson-databind` to `3.3.0` (was `3.2.4`)
* Updated Gradle Wrapper to `9.9.0` (was `9.8.2`)

## [2.2.7_29] - 2026-11-03
* Updated library `net.bytebuddy:byte-buddy` to `1.18.17` (was `1.18.16`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.17` (was `1.18.16`)
* Updated library `org.jsoup:jsoup` to `1.24.1` (was `1.23.2`)
* Updated plugin `io.github.ben-manes.versions` to `0.67.0` (was `0.66.0`)

## [2.2.7_28] - 2026-10-29
* Updated library `ch.qos.logback:logback-classic` to `1.6.6` (was `1.6.5`)
* Updated library `net.bytebuddy:byte-buddy` to `1.18.16` (was `1.18.15`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.16` (was `1.18.15`)
* Updated library `org.mozilla:rhino-engine` to `1.9.2` (was `1.9.1`)

## [2.2.7_27] - 2026-10-22
* Excluded `soundcloud.cloud` signed CDN URLs from `client_id` parameter injection in `SoundCloudHttpContextFilter` (#202)
* Migrated `updateVersion` task in `main/build.gradle.kts` from deprecated `by registering` delegate to `tasks.register` for Gradle 10 compatibility

## [2.2.7_25] - 2026-10-22
* Bypassed JitPack stale GCS Maven mirror (`~/.gradle/init.gradle` and `repo1.maven.org`) and added `safe.directory` in `jitpack.yml`

## [2.2.7_23] - 2026-10-22
* Updated library `org.springframework.boot:spring-boot-autoconfigure` to `4.1.2` (was `4.1.1`)
* Updated library `org.springframework.boot:spring-boot-configuration-processor` to `4.1.2` (was `4.1.1`)
* Updated library `tools.jackson.core:jackson-core` to `3.2.4` (was `3.2.3`)
* Updated library `tools.jackson.core:jackson-databind` to `3.2.4` (was `3.2.3`)
* Updated Gradle Wrapper to `9.8.2` (was `9.8.1`)

## [2.2.7_22] - 2026-10-13
* Fixed native resource leak in `OggAudioTrack` and properly reloaded handler across chained OGG bitstreams
* Guarded `BandcampAudioTrack` against missing track media stream URL with `FriendlyException`
* Fixed `BufferOverflowException` in `DirectBufferStreamBroker` when capacity request exceeds double existing size
* Adapted upstream PR #200 for HttpClient 5 to apply response timeout during proxy connection establishment in `ExtendedConnectionOperator`
* Implemented upstream Issue #194 to fall back to filename without extension when audio track title metadata is missing in `LocalAudioSourceManager`
* Hardened static `RequestConfig` fields in `HttpClientTools` with `volatile` modifier
* Modernized Gradle DSL property delegates for Gradle 10 compatibility and added Java 25 `--enable-native-access=ALL-UNNAMED` test flag
* Updated library `org.apache.httpcomponents.client5:httpclient5` to `5.6.5` (was `5.6.4`)
* Updated library `net.bytebuddy:byte-buddy` to `1.18.15` (was `1.18.14`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.15` (was `1.18.14`)
* Updated plugin `io.github.ben-manes.versions` to `0.66.0` (was `0.65.0`)
* Updated native source `mstorsjo/fdk-aac` to `3.0.0` (was `2.0.3`)

## [2.2.7_21] - 2026-10-09
* Fix HTTP 308 Permanent Redirect not treated as redirect in HttpClientTools (#201)
* Updated plugin `com.github.ben-manes.versions` to `0.65.0` (was `0.64.0`)
* Updated Gradle Wrapper to `9.8.1` (was `9.8.0`)
* Fixed JitPack OpenJDK 25 SDKMan provisioning by utilizing OpenJDK 21 bootstrap and toolchain convention

## [2.2.7_19] - 2026-10-03
* Updated library `ch.qos.logback:logback-classic` to `1.6.5` (was `1.6.4`)
* Updated library `org.apache.groovy:groovy` to `5.1.3` (was `5.1.2`)

## [2.2.7_18] - 2026-09-25
* Updated library `ch.qos.logback:logback-classic` to `1.6.4` (was `1.6.3`)
* Updated library `org.slf4j:slf4j-api` to `2.0.20` (was `2.0.19`)
* Updated library `tools.jackson.core:jackson-core` to `3.2.3` (was `3.2.2`)
* Updated library `tools.jackson.core:jackson-databind` to `3.2.3` (was `3.2.2`)
* Updated Gradle Wrapper to `9.8.0` (was `9.7.1`)

## [2.2.7_17] - 2026-09-18
* Updated library `net.bytebuddy:byte-buddy` to `1.18.14` (was `1.18.13`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.14` (was `1.18.13`)
* Updated plugin `com.github.ben-manes.versions` to `0.64.0` (was `0.61.0`)

## [2.2.7_16] - 2026-09-11
* Updated library `org.apache.groovy:groovy` to `5.1.2` (was `5.1.1`)

## [2.2.7_15] - 2026-09-06
* Fixed partial HTTP requests taking `Content-Length` as total resource length in `PersistentHttpStream` (lavalink-devs PR #198)
* Implemented stream serial tracking for Ogg files to avoid mixing non-audio streams (lavalink-devs PR #193)
* Updated library `net.bytebuddy:byte-buddy` to `1.18.13` (was `1.18.12`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.13` (was `1.18.12`)
* Updated library `org.slf4j:slf4j-api` to `2.0.19` (was `2.0.18`)

## [2.2.7_14] - 2026-08-29
* Updated library `org.apache.groovy:groovy` to `5.1.1` (was `5.1.0`)

## [2.2.7_13] - 2026-08-25
* Updated Gradle Wrapper to `9.7.1` (was `9.7.0`)
* Updated library `org.jsoup:jsoup` to `1.23.2` (was `1.23.1`)
* Bumped Spring Boot to `4.1.1` (was `4.1.0`) in spring-boot-starter extension

## [2.2.7_12] - 2026-08-19
* Updated library `net.bytebuddy:byte-buddy` to `1.18.12` (was `1.18.11`)
* Updated library `net.bytebuddy:byte-buddy-agent` to `1.18.12` (was `1.18.11`)
* Updated library `org.apache.groovy:groovy` to `5.1.0` (was `5.0.8`)

## [2.2.7_11] - 2026-08-15
* Updated library `ch.qos.logback:logback-classic` to `1.6.3` (was `1.6.2`)
* Updated library `org.json:json` to `20260814` (was `20260719`)
* Updated library `tools.jackson.core:jackson-core` to `3.2.2` (was `3.2.1`)
* Updated library `tools.jackson.core:jackson-databind` to `3.2.2` (was `3.2.1`)

## [2.2.7_2] - 2026-07-13
* Fixed bug in Dependency Autopilot version calculation when higher semver base versions had lower suffixes
* Updated library `org.junit.platform:junit-platform-launcher` to `6.1.2` (was `6.1.1`)
* Updated library `org.objenesis:objenesis` to `3.5` (was `3.4`)
* Updated library `tools.jackson.core:jackson-core` to `3.2.1` (was `3.2.0`)
* Updated library `tools.jackson.core:jackson-databind` to `3.2.1` (was `3.2.0`)

## [2.2.7_1] - 2026-07-12
* Merged upstream 2.2.7 bug fixes:
  * Fixed Ogg playback position being set to 0 on seek
  * Fixed AAC per-frame decode errors being treated as fatal
  * Fixed MP4 probing of invalid files causing excessive CPU usage
  * Fixed the incorrect sha256Hash in `TwitchAudioSourceManager`
  * Changed the `SoundCloudAudioSourceManager` search prefix public
* Merged upstream post-2.2.7 update:
  * Unescape HTML entities in Bandcamp stream URLs

## [2.2.6_36] - 2026-07-11
* Compiled Linux-x86-64 connector library inside a manylinux2014 Docker container on GHA, targeting glibc 2.17 to resolve UnsatisfiedLinkErrors on older Linux environments (such as JitPack's Ubuntu 16.04 builder)

## [2.2.6_35] - 2026-07-11
* Compiled Linux-x86-64 connector library on ubuntu-22.04 instead of ubuntu-latest, targeting an older glibc version (2.35) to resolve UnsatisfiedLinkErrors on JitPack and other older Linux build environments

## [2.2.6_34] - 2026-07-11
* Fixed Darwin build compiler flags to allow clean native compilation on macOS
* Rebuilt and updated native connector libraries for Windows, Linux, and macOS to match the 7-argument JNI signature for Opus codecs, resolving JVM SIGSEGV crashes
* Restored native Opus round-trip and MP3 header-parsing unit tests

## [2.2.6_33] - 2026-07-11
* Added comprehensive unit tests for core engine components using Spock (OrderedExecutor, PersistentHttpStream, AllocatingAudioFrameBuffer, DefaultAudioPlayer)

## [2.2.6_32] - 2026-07-11
* Released compiled version bump for JitPack compatibility and local builds

## [2.2.6_31] - 2026-07-10
* Added SHA-256 integrity checks for all downloaded native source archives to secure the build pipeline
* Hardened native JNI connector binary flags with stack canaries, Control Flow Guard, fortify source, and read-only relocations
* Enforced consistent static runtime linkage globally for all MSVC targets using CMP0091 and target properties, resolving MSVCRT conflicts
* Fixed unquoted compiler ID check in `samplerate/CMakeLists.txt`
* Wrapped check-and-clear logic for `clearOnInsert` in `AllocatingAudioFrameBuffer` in a synchronized block to guarantee thread safety
* Aligned `PersistentHttpStream` status validation with standard stream contract by throwing `IOException` instead of `RuntimeException`

## [2.2.6_30] - 2026-07-09
* Completed the event-listener deadlock fix in `DefaultAudioPlayer`: `handleTerminator` (natural track end) and `stopWithReason` now dispatch `TrackEndEvent` outside the `trackSwitchLock`, so consumer callbacks no longer run under the lock on the audio thread
* `DefaultAudioPlayer` event dispatch now catches `Throwable` (was `Exception`), preventing a listener-thrown `Error` from killing the audio provide loop
* Ogg/Opus seek table and stream length now use the fixed 48 kHz granule rate (RFC 7845) instead of the informational OpusHead input-rate field, fixing seek/duration accuracy for non-48 kHz sources
* `NativeLibraryLoader` stale-directory cleanup now skips recently-created extraction directories, avoiding deletion of a concurrently-starting JVM's native libraries when the temp base is shared
* Corrected the Opus encoder output-length bound in `opus.c` (`output_length - output_offset`) and removed an incorrect header include in `mpg123.c`

## [2.2.6_29] - 2026-07-09
* Fix compile flags to force -fPIC on all compiled targets for Unix platforms (fixes Linux JNI linkage error)

## [2.2.6_28] - 2026-07-09
* Upgraded native Opus to `1.6.1` and migrated its compilation system to CMake
* Updated library `ch.qos.logback:logback-classic` to `1.5.38` (was `1.5.37`)

## [2.2.6_27] - 2026-07-05
* Migrated `NativeResourceHolder` to use Java's `Cleaner` API, replacing deprecated `finalize()` and implementing `AutoCloseable` for `try-with-resources` support
* Implemented automatic JNI binary cache directory cleanup in `NativeLibraryLoader` to prevent disk space leaks
* Robustified `/proc/[pid]/stat` telemetry parser in Linux native connector against spaces and parentheses in process command names
* Fixed JNI NULL pointer dereferences and handle validation checks in `fdk-aac.c`, `mpg123.c`, `vorbis.c`, and `samplerate.c`
* Resolved event listener deadlock risk in `DefaultAudioPlayer` by moving the `TrackEndEvent` dispatch outside of the synchronized lock
* Fixed task stranding race condition in `OrderedExecutor` by synchronizing queue additions
* Cap playback thread pool size to 2048 in `DefaultAudioPlayerManager` to avoid OS-level thread exhaustion
* Fixed concurrency and race conditions in `youtube-rotator` route planners (HashMap to ConcurrentHashMap and atomic IP rotation signal consumption)
* Added volatile visibility qualifiers on frame buffer control flags and corrected copy-paste logger declaration in `XmAudioTrack`

## [2.2.6_26] - 2026-07-05
* Fix natives.gradle to dynamically resolve cmake and JAVA_HOME for both CI and local builds

## [2.2.6_25] - 2026-07-04
* Fixed Ogg/Opus parsing issue where metadata tags could overwrite broker buffers before channel count and header gain were read

## [2.2.6_24] - 2026-07-04
* Forced Opus decoder to always use 48000 Hz sample rate for consistency

## [2.2.6_23] - 2026-07-04
* CI optimization: Only publish artifacts on release workflow runs

## [2.2.6_22] - 2026-07-04
* Resolved a critical race condition in `YoutubeSignatureCipherManager` by isolating the Rhino `ScriptEngine` into a `ThreadLocal` context
* Fixed missing double-checked locking that caused a stampeding herd when evaluating un-cached YouTube cipher scripts
* Bound the size of `cipherCache` to prevent unbounded memory leaks when YouTube rotates script URLs
* Eliminated lock starvation in `YoutubeAccessTokenTracker` by splitting locks and making tokens volatile
* Fixed an `InputStream` contract violation in `YoutubePersistentHttpStream` where returning `0` bytes instead of blocking or reconnecting could cause consumers to infinitely poll
* Removed an unnecessary 400ms delay at the end of VOD MPEG streams and decoupled synchronous blocking from the `YoutubeMpegStreamAudioTrack` constructor
* Patched a potential Server-Side Request Forgery (SSRF) vulnerability in `YoutubeAudioSourceManager`'s anonymous routing via `URLEncoder`

## [2.2.6_21] - 2026-07-04
* Resolved a garbage collection regression in volume processing that caused heavy allocations in the real-time audio pipeline
* Fixed ReplayGain serialization by updating the track info version to preserve ReplayGain metadata across track state restoration
* Reverted `AudioTrack` default methods for ReplayGain to restore consistent contract behavior for tracks overriding them

## [2.2.6_20] - 2026-07-03
* Implemented ReplayGain extraction during track probing and applied volume optimizations
* Exposed applied ReplayGain value via `AudioTrack.getReplayGainDb()`
* Handled deleted/private videos in Vimeo source and handled Cloudflare blocking in Getyarn source

## [2.2.6_16] - 2026-06-25
* Fixed the native build toolchain (CMake 4, Visual Studio 2022, newer automake) and added a CI matrix workflow that builds the connector from source on Windows, Linux, and macOS
* Rebuilt the `win-x86-64`, `linux-x86-64`, and `darwin` native connectors from source; `darwin` is now arm64-only (previously a universal x86_64+arm64 build)

## [2.2.6_15] - 2026-06-24
* Updated Logback to `1.5.35` and the Gradle Maven Publish plugin to `0.37.0`
* Reconciled native codec versions with real upstream releases: libvorbis `1.3.7`, libogg `1.3.6`, and mpg123 `1.33.6`; reverted Opus to `1.3.1` (later releases drop the Visual Studio solution the native build depends on)

## [2.2.6_14] - 2026-06-17
* Bumped Spring Boot to `4.1.0` (autoconfigure and configuration processor) and Jackson to `3.2.0`
* Updated Logback to `1.5.34` and Gradle wrapper to `9.5.1`
* Updated GitHub Actions `gradle/actions/setup-gradle` to `v4`
* Suppressed `finalize()` deprecation warning in `NativeResourceHolder`
* Corrected `README.md` to state the fork requires Java 25 or newer

## [2.2.6_12] - 2026-05-30
* Updated various dependencies: SLF4J `2.0.18`, Jackson `3.1.4`, JSON `20260522`, Logback `1.5.33`, and JUnit Platform Launcher `6.1.0`
* Documented ReplayGain support and Spring Boot Starter extension in `README.md`

## [2.2.6_11] - 2026-05-07
* Included updated Gradle wrapper scripts
* Minor internal build optimizations

## [2.2.6_10] - 2026-04-18
* Fixed `SO_LINGER` bug in `ExtendedConnectionOperator` where `-1` could be used, throwing an exception
* Ensured complete removal of any remaining HttpClient 4 references (`HttpUriRequest`, etc.) across all source managers

## [2.2.6_9] - 2026-04-18
* Fixed lingering HttpClient 4 references in HLS segment provider causing `NoClassDefFoundError`

## [2.2.6_8] - 2026-04-18
* Modernized codebase to Java 25 and Gradle 9.5.0-rc-3
* Fully migrated to Apache HttpClient 5 (Classic API) with native HTTP/2 support
* Upgraded to Jackson 3.0.0 GA and refactored `JsonBrowser` for the new API
* Added `extensions/spring-boot-starter` for seamless Spring Boot 4 integration (v4.0.5)

## [2.2.6_7] - 2026-04-18
* Updated `commons-codec` to `1.21.0`
* Updated `junit-platform-launcher` to `6.0.3`

## [2.2.6_6] - 2026-04-09
* Updated `opus` to `1.6.1`
* Updated `junit-platform-launcher` to `1.14.3`
* Added and configured `com.github.ben-manes.versions` plugin at `0.53.0` for automated dependency scanning

## [2.2.6_5] - 2026-04-05
* Centralized dependency version management using Gradle Version Catalogs
* Unified `commons-codec` resolution strategy across all modules
* Cleaned up legacy and unused `demo-d4j` and `demo-jda` projects
* Updated project metadata and repository URLs for the current fork
* Shortened Git hash in snapshot versions for better readability

## [2.2.6_4] - 2026-01-06
* (Added missing log for v2.2.6_4 if applicable, or just keep going)

## [2.2.6_3] - 2025-12-25
* Fixed MP3 ReplayGain tag overwriting issue (prevent overwriting by other TXXX tags)
* Added comprehensive ReplayGain support for Ogg Opus (R128_TRACK_GAIN and Output Gain)
* Added ReplayGain support for Matroska/WebM containers (Opus, Vorbis, AAC)
* Added ReplayGain support for MP4/M4A containers (AAC)
* Fixed buffer limit bug in OpusPacketRouter preventing correct volume application on multi-channel tracks

## [2.2.7] - 2026-07-03
* Fixed Ogg playback position being set to 0 on seek in https://github.com/lavalink-devs/lavaplayer/commit/94f9d5706414ef50b21e92628f212b6e16260302
* Fixed AAC per-frame decode errors being treated as fatal in https://github.com/lavalink-devs/lavaplayer/pull/192
* Fixed MP4 probing of invalid files causing excessive CPU usage in https://github.com/lavalink-devs/lavaplayer/pull/192
* Fixed the incorrect sha256Hash in `TwitchAudioSourceManager` in https://github.com/lavalink-devs/lavaplayer/pull/190
* Changed the `SoundCloudAudioSourceManager` search prefix public in https://github.com/lavalink-devs/lavaplayer/pull/188

## [2.2.6] - 2025-12-21
* Fixed breaking change in `new SoundCloudAudioSourceManager` in https://github.com/lavalink-devs/lavaplayer/commit/0e67279600b8be62eebc2ab114934d24c6a0b54d

## [2.2.5] - 2025-12-21
* Fixed equality check for format mime type in https://github.com/lavalink-devs/lavaplayer/pull/177
* Added optional filter for Soundcloud preview tracks in https://github.com/lavalink-devs/lavaplayer/pull/181
* Return NO_TRACK for empty liked and search track lists in https://github.com/lavalink-devs/lavaplayer/pull/183

## [2.2.4] - 2025-06-18
* Fixed timecode when seeking a SoundCloudM3uAudioTrack in https://github.com/lavalink-devs/lavaplayer/pull/173
* Don't overwrite existing sampleSizes in a fragmented MP4 track header if present in https://github.com/lavalink-devs/lavaplayer/commit/2fc96d70b9f632ceb7b8387b69a874cbf86c05c0

## [2.2.3] - 2025-02-01
* Make PersistentHttpStream$getConnectionRequest overridable in https://github.com/lavalink-devs/lavaplayer/pull/159
* Added constructor with ByteByffer to MutableAudioFrame in https://github.com/lavalink-devs/lavaplayer/pull/158
* Allow overriding default & no cookies request timeouts in https://github.com/lavalink-devs/lavaplayer/pull/160

## [2.2.2] - 2024-09-18
* Fixed GetyarnAudioSourceManager URL regex in https://github.com/lavalink-devs/lavaplayer/pull/144
* Fixed playback of vimeo (please note seeking doesn't seem to work) in https://github.com/lavalink-devs/lavaplayer/pull/149

## [2.2.1] - 2024-07-09
* Fixed reading of Matroska files with embedded SimpleTags https://github.com/lavalink-devs/lavaplayer/pull/133
* Fixed reading of Matroska SimpleTags that contain UTF8 characters https://github.com/lavalink-devs/lavaplayer/pull/133
* Added loadItemSync method to AudioPlayerManager without result handler https://github.com/lavalink-devs/lavaplayer/pull/134

## [2.2.0] - 2024-06-05
### Added
* Added support for searching Bandcamp tracks
* Added support for WAV files with 32 bit samples
* Added support for reading ISRC from MP3, OGG and Matroska files
* Added support for extracting ISRC from Bandcamp tracks
* Added method for registering multiple source managers in one call

### Fixed
* Fixed AAC decoder initialisation
* Fixed header validation of FLAC files
* Fixed an issue with playing inner m3u8 playlists directly
* Fixed a rare thread leak caused by a race condition when stopping track executors

## [2.1.2] - 2024-05-05
* Fixed Twitch source sometimes failing to initialise causing errors when registering source managers https://github.com/lavalink-devs/lavaplayer/pull/99
* Fixed metadata extraction for some OGG files https://github.com/lavalink-devs/lavaplayer/pull/101
* Fixed OGG opus duration extraction https://github.com/lavalink-devs/lavaplayer/pull/103
* Fixed clamping of lower values during volume changing https://github.com/lavalink-devs/lavaplayer/pull/105
* Improve handling of some MP3 files with multiple IDv3 blocks https://github.com/lavalink-devs/lavaplayer/pull/108
* Added basic metadata extraction for Matroska files https://github.com/lavalink-devs/lavaplayer/pull/108
* Bump `sourceCompatibility` specifically to Java 11 (Java 11 was already needed anyway) https://github.com/lavalink-devs/lavaplayer/pull/81
* Add new `AudioSourceManagers.registerRemoteSources` method which allows excluding specific source managers from being registered (useful for excluding the old YouTube source manager)

> [!WARNING]
> The `YoutubeSourceManager` is now deprecated and won't receive further updates. Please use https://github.com/lavalink-devs/youtube-source#v2 instead.

## [2.1.1] -- 2024-10-03
* Fixed invalid search request (code 400) https://github.com/lavalink-devs/lavaplayer/pull/70
* Fixed YoutubeMpegStreamAudioTrack default to `0` if `state.absoluteSequence` is `null` https://github.com/lavalink-devs/lavaplayer/pull/73
* Update youtube music client version https://github.com/lavalink-devs/lavaplayer/pull/74

## [2.1.0] -- 2024-11-01

* Added support for multiple track markers https://github.com/lavalink-devs/lavaplayer/pull/56
* Fixed NicoNico https://github.com/lavalink-devs/lavaplayer/pull/50
* Fixed playback of some Vimeo tracks by adding HLS support https://github.com/lavalink-devs/lavaplayer/pull/63
* Added support for `/live/` YouTube URLs https://github.com/lavalink-devs/lavaplayer/pull/53
* Added proper handling of relative URLs in m3u8 playlists https://github.com/lavalink-devs/lavaplayer/pull/48
* Fixed handling of Twitch URLs with uppercase paths https://github.com/lavalink-devs/lavaplayer/pull/57
* Made frame buffers pass their format to other frames https://github.com/lavalink-devs/lavaplayer/pull/55
* Fixed JitPack compilation https://github.com/lavalink-devs/lavaplayer/pull/60

## [2.0.4] -- 2023-03-12

* Fix NPE on missing author in playlist tracks in https://github.com/lavalink-devs/lavaplayer/pull/45
* Add ISRC to soundcloud in https://github.com/lavalink-devs/lavaplayer/pull/35
* Use Twitch stream preview thumbnail instead of channel icon in https://github.com/lavalink-devs/lavaplayer/pull/47

## [2.0.3] -- 2023-05-11

- Updated `IDENTITY_REGEX` in https://github.com/lavalink-devs/lavaplayer/pull/44

## [2.0.2] -- 2023-27-09

- Fix a bug with MPEG parsing that would lead to range exceptions in https://github.com/lavalink-devs/lavaplayer/pull/31
- Specify all request timeouts in https://github.com/lavalink-devs/lavaplayer/pull/33

## [2.0.1] -- 2023-14-08

### Added

- Support MPEG 2.5 by [@markozajc](https://github.com/markozajc) in https://github.com/lavalink-devs/lavaplayer/pull/30

## [2.0.0] -- 2023-03-08

### Fixed

- Fixed YouTube 403 errors in https://github.com/lavalink-devs/lavaplayer/pull/16
- Fixed YouTube access token issue in https://github.com/lavalink-devs/lavaplayer/pull/15

### Removed

- Removed `stream-merger` module
- Removed `node` module & classes in `main` module
- Removed `test-samples` module

### Updated

- Updated `commons-io:commons-io` to `2.13.0`
- Updated `org.apache.httpcomponents:httpclient` to `4.5.14`
- Updated `com.fasterxml.jackson.core:jackson-core` to `2.15.2`
- Updated `com.fasterxml.jackson.core:jackson-databind` to `2.15.2`
- Updated `org.slf4j:slf4j-api` to `2.0.7`
- Updated `ch.qos.logback:logback-classice` to `1.4.8`
- Updated `org.codehaus.groovy:groovy` to `4.0.13`
- Updated `org.spockframework:spock-core` to `2.4-M1-groovy-4.0`
- Updated `org.json` to `20230618`
- Updated `org.jsoup:jsoup` to `1.16.1`

## Added

- Added `AudioPlayerManager#loadItemSync` to allow loading tracks synchronously
- Added `natives` & `natives-publish` modules for lavaplayer native libraries
- Added support soundcloud short urls for in https://github.com/lavalink-devs/lavaplayer/pull/4

## [1.5.5] - 2024-09-18
> [!CAUTION]
> This is the last Lavaplayer v1 release, see: https://github.com/lavalink-devs/lavaplayer/discussions/150

* Fixed GetyarnAudioSourceManager URL regex in https://github.com/lavalink-devs/lavaplayer/pull/144
* Fixed playback of vimeo (please note seeking doesn't seem to work) in https://github.com/lavalink-devs/lavaplayer/pull/149
* Updated org.json in https://github.com/lavalink-devs/lavaplayer/pull/114

## [1.5.4] - 2024-05-05
* Fixed Twitch source sometimes failing to initialise causing errors when registering source managers in https://github.com/lavalink-devs/lavaplayer/pull/100
* Fixed metadata extraction for some OGG files in https://github.com/lavalink-devs/lavaplayer/pull/102
* Fixed OGG opus duration extraction in https://github.com/lavalink-devs/lavaplayer/pull/104
* Fixed clamping of lower values during volume changing in https://github.com/lavalink-devs/lavaplayer/pull/106
* Improve handling of some MP3 files with multiple IDv3 blocks in https://github.com/lavalink-devs/lavaplayer/pull/109
* Added basic metadata extraction for Matroska files in https://github.com/lavalink-devs/lavaplayer/pull/108

> [!WARNING]
> The `YoutubeSourceManager` is now deprecated and won't receive further updates. Please use https://github.com/lavalink-devs/youtube-source#common instead.

## [1.5.3] -- 2023-10-03
* Fix `Target host is not specified` with HLS relative urls in m3u8 playlists in https://github.com/lavalink-devs/lavaplayer/pull/49
* Fix invalid search request (code 400) in https://github.com/lavalink-devs/lavaplayer/pull/71
* Added support for youtube `/live/` URLs in https://github.com/lavalink-devs/lavaplayer/pull/54
* Update youtube music client version in https://github.com/lavalink-devs/lavaplayer/pull/75

## [1.5.2] -- 2023-03-12

* Fix NPE on missing author in playlist tracks in https://github.com/lavalink-devs/lavaplayer/pull/46

## [1.5.1] -- 2023-05-11

* Updated all request timeouts in https://github.com/lavalink-devs/lavaplayer/pull/34
* Updated `IDENTITY_REGEX` in https://github.com/lavalink-devs/lavaplayer/pull/44

## [1.5.0] -- 2023-03-08

### Fixed

- Fixed YouTube 403 errors in https://github.com/lavalink-devs/lavaplayer/pull/16
- Fixed YouTube access token issue in https://github.com/lavalink-devs/lavaplayer/pull/15

### Removed

- Removed `stream-merger` module
- Removed `node` module & classes in `main` module
- Removed `test-samples` module

## Added

- Added `natives` & `natives-publish` modules for lavaplayer native libraries

## [1.3.78] -- 2021-06-28

### Fixed

- Fixed loading YouTube tracks with age verification.
- Fixed SoundCloud Client ID detection which broke loading SoundCloud tracks.

## [1.3.77] -- 2021-05-25

### Fixed

- Fixed playing YouTube tracks which require a separate verification request (PR #615 by Walkyst).
- Fixed quotes in YouTube Music search breaking the request (PR #618 by Walkyst).
- Fixed playing age restricted YouTube tracks (PR #627 by Walkyst).
- Fixed SoundCloud URLs not working if they end with a slash (PR #626 by NavyCake).

### Added

- Added a method to load tracks from the player manager by AudioReference (PR #620 by duncte123).

## [1.3.76] -- 2021-04-05

### Fixed

- Fixed using natives dependency which may have had outdated files in the new repository.

## [1.3.75] -- 2021-04-02

### Fixed

- Fix loading YouTube playlists not working due to non-error alerts.

## [1.3.74] -- 2021-04-01

### Fixed

- Fix playing YouTube tracks by using a hardcoded consent cookie.

## [1.3.73] -- 2021-03-07

### Fixed

- Fix for YouTube playlists with pagination not loading (PR #592 by Walkyst)

## [1.3.72] -- 2021-03-03

### Fixed

- Fixed a specific MP3 frame type (version 2, layer 1, 144kbps) being decoded incorrectly.

## [1.3.71] -- 2021-02-15

### Fixed

- Fixed YouTube music search failing if some results did not include duration.

## [1.3.70] -- 2021-02-15

### Fixed

- Fixed a bug with MP4 AAC decoding introduced in 1.3.68.

## [1.3.69] -- 2021-02-13

### Fixed

- Fixed YouTube age restricted videos which broke due to embed page content change.

## [1.3.68] -- 2021-02-13

### Added

- Added support for AAC profiles other than AAC-LC in MP4 files.

## [1.3.67] -- 2021-01-30

### Added

- Added support for `music.youtube.com` URLs (PR 562 by Walkyst).

### Changed

- Internal changes to allow custom `AudioPlayerManager` implementations (PR 572 by ToxicMushroom).

## [1.3.66] -- 2020-12-30

### Changed

- All YouTube requests are now retried once if they get a connection reset during connection establishment.

## [1.3.65] -- 2020-12-20

### Added

- Attached LP, OS and JDK version information to all FriendlyExceptions as a suppressed exception.

## [1.3.64] -- 2020-12-17

### Fixed

- Fixed SoundCloud not working due to a change in the site (PR 570 by reptar25).

## [1.3.63] -- 2020-12-01

### Added

- Added option to override logging handler for errors with large payloads.

### Removed

- Removed Mixer implementation, source manager class kept for now to not cause a breaking change.

### Changed

- YouTube playlist loader logs response content if content type is not JSON.

## [1.3.62] -- 2020-11-30

### Changed

- Status code 429 from YouTube now causes an exception which explains YouTube block.
- GC logging no longer warns about pauses shorter than 200ms.

## [1.3.61] -- 2020-11-19

### Fixed

- Fixed age restricted YouTube videos (PR 559 by Walkyst).
- Fixed YouTube search results using current locale language (PR 557 by madeyoga).

## [1.3.60] -- 2020-11-11

### Fixed

- Fixed removing/adding player listeners failing when done from within listener callback.

## [1.3.59] -- 2020-11-07

### Fixed

- Fixed YouTube playlist pagination being broken (PR 552 by Xavinlol).

## [1.3.58] -- 2020-11-06

### Fixed

- Fixed AAC streams possibly detected as MP3 even if their mime type is set to audio/aac.

## [1.3.57] -- 2020-11-06

### Added

- Added support for SoundCloud tracks which only have MP3 HLS format available.

## [1.3.56] -- 2020-11-05

### Fixed

- Fixed some YouTube live streams caused by MP4 audio data being skipped in MP4 with no sidx.

## [1.3.55] -- 2020-10-31

### Fixed

- Fixed no exception thrown when native lib loading fails.
- Fixed seeking on MKV files with cues in the end of the file.

## [1.3.54] -- 2020-10-29

### Fixed

- Fixed YouTube VOD duration set to unknown.

## [1.3.53] -- 2020-10-26

### Fixed

- Fixed Bandcamp track and album loading which broke due to url changes (PR 527 by Walkyst).
- Fixed Twitch stream loading failure which broke due to access token changes (PR 410 by kimcore).
- Fixed Twitch stream including ads which also broke stream start sometimes.

## [1.3.52] -- 2020-10-25

### Fixed

- Fixed a redundant request made for YouTube age-restricted tracks.

## [1.3.51] -- 2020-10-25

### Fixed

- Fixed various issues with YouTube track loading and searches.
- Fixed YouTube playlist track titles being null (PR 534 by gmfonseca).

## [1.3.50] -- 2020-06-17

### Fixed

- Fixed YT search sometimes not finding anything because of YT providing different format (PR 492 by Frederikam).

## [1.3.49] -- 2020-05-21

### Fixed

- Fixed Twitch streaming breaking due to API change (PR 480 by Devoxin).
- Fixed YT private videos providing invalid result instead of failing (PR 479 by Devoxin).

## [1.3.48] -- 2020-05-12

### Fixed

- Fixed some YouTube tracks not working because of cipher detection issues (PR 475 by Devoxin).

## [1.3.47] -- 2020-04-13

### Fixed

- Fixed loading YouTube live streams within playlists (PR 294 by Devoxin).

## [1.3.46] -- 2020-04-07

### Fixed

- Fixed YouTube mix loading, mixes loaded with just one request now (PR 293 by Devoxin).

## [1.3.45] -- 2020-04-07

### Fixed

- Fixed some YouTube live streams not being loaded and randomly stopping (PR 291 by Devoxin).

## [1.3.44] -- 2020-04-04

### Fixed

- Fixed failing to load SoundCloud playlists with more than 50 tracks (PR 290 by Devoxin).

## [1.3.43] -- 2020-04-02

### Fixed

- Fixed SoundCloud connection leaks which eventually caused pool limit to be reached and new connections getting stuck.

## [1.3.42] -- 2020-04-01

### Added

- Added `AbstractHttpContextFilter` to easily create additional HTTP context filters with delegates.

## [1.3.41] -- 2020-04-01

### Added

- Added support for GetYarn.io as a source (PR 277 by duncte123).

### Fixed

- Fixed audio event adapter method with stuck stacktrace included not getting called.

## [1.3.40] -- 2020-03-28

### Added

- Added `SimpleHttpClientConnectionManager` to sources which can be used to disable pooling for HTTP of some source.

## [1.3.39] -- 2020-03-27

### Added

- Added method to set Apache HTTP connection manager factory to customize connection handling.

### Changed

- Track stuck events now provide stacktrace of the struck thread.

## [1.3.38] -- 2020-03-23

### Fixed

- Fixed unable to fetch YouTube player script for ciphered URLs.

## [1.3.37] -- 2020-03-23

### Changed

- Unexpected response code from YouTube player script request now logs more details.

## [1.3.36] -- 2020-03-22

### Added

- Added method to provide a set of IPs to be used for making an HTTP connection without choosing a specific one.

### Changed

- HTTP connection failure exceptions now contain all details about the connection that was being established.

## [1.3.35] -- 2020-03-09

### Fixed

- Fixed NPE for unavailable SoundCloud tracks (PR 276 by duncte123).

## [1.3.34] -- 2020-01-27

### Fixed

- Fixed YouTube missing fallback to embed page for "objectionable content" videos (PR 270 by Xavinlol).

## [1.3.33] -- 2020-01-05

### Fixed

- Fixed NPE instead of common exception for missing YouTube video (PR 264 by duncte123).
- Fixed blocked tracks included in SoundCloud liked tracks result (PR 261 by nikammerlaan).

### Added

- Added builder for SoundCloud source manager.
- Added a more concise way to create an extended media container registry.

## [1.3.32] -- 2019-12-01

### Fixed

- Fixed SoundCloud tracks longer than 30 minutes breaking during playback due to URLs expiring.

## [1.3.31] -- 2019-12-01

### Fixed

- Fixed redundant retry attempts for SoundCloud liked tracks and search result pages.

## [1.3.30] -- 2019-12-01

### Changed

- SoundCloud source manager is now modular and more easily extendable.

### Fixed

- Fixed non-opus tracks no longer working due to old stream API not being available anymore.
- Fixed SoundCloud opus seeking not working when applied before track starts.

## [1.3.29] -- 2019-11-25

### Fixed

- Fixed SoundCloud opus seeking not working.

## [1.3.28] -- 2019-11-25

### Fixed

- Fixed response code 203 treated as an error everywhere.

## [1.3.27] -- 2019-11-19

### Fixed

- Fixed SoundCloud track loading failing if no opus track is available.

## [1.3.26] -- 2019-11-19

### Added

- Support for SoundCloud opus streams by default, old MP3 streams only used if opus is not available.

## [1.3.25] -- 2019-11-06

### Changed

- Manipulation of HTTP requests and triggering retries with HTTP context filter instead of a simple request modifier.

## [1.3.24] -- 2019-11-06

### Added

- HTTP request modifier interface which allows modifying outgoing requests.

## [1.3.23] -- 2019-10-28

### Changed

- Use YouTube pbj=1 requests for tracks and playlists.

## [1.3.22] -- 2019-09-11

### Fixed

- Fixed new track formats breaking YouTube track loading (PR 210 by Ferderikam)

## [1.3.21] -- 2019-09-09

### Fixed

- Fixed playing direct SoundCloud tracks which broke due to site change (PR 208 by Devoxin).
- Fixed some cases where YouTube tracks broke because of duplicate parameters (PR 180 by Joakim).
- Fixed new format YouTube pages where no cipher was used (PR 205 by Devoxin).

## [1.3.20] -- 2019-08-08

### Fixed

- Fixed playback for YouTube when format list is only provided through player_response.

## [1.3.19] -- 2019-07-30

### Fixed

- Fixed broken YouTube track loading due to changes the site (PR 199 by Frederikam).

## [1.3.18] -- 2019-07-19

### Changed

- YouTube track info JSON now gets logged if it does not contain any expected fields.

### Fixed

- Fixed closing MKV Opus track throwing an exception if playback initialization had thrown an exception earlier.
- Fixed exception from track close reported instead of playback exception on MKV close.
- Fixed passing an invalid parameter to YouTube embed page URL.

## [1.3.17] -- 2019-04-26

### Fixed

- Fixed age-restricted videos not being playable (PR 172 by Devoxin).

## [1.3.16] -- 2019-04-02

### Fixed

- Fixed probe hint matching logic for aac/ts causing HTTP source to not resolve tracks when mime type was present.

## [1.3.15] -- 2019-04-01

### Fixed

- Fixed no automatic reconnect on connection reset for some JDK versions.

## [1.3.14] -- 2019-03-28

### Fixed

- Fixed MKV frame size parsing which caused some MKV/WEBM files to fail in the middle of playback.

## [1.3.13] -- 2019-03-21

### Fixed

- Fixed an old x86 Linux native being bundled with main LP artifact, causing previous libc conflict to still manifest.

## [1.3.12] -- 2019-03-20

### Fixed

- Fixed natives crashing due to libc conflict.
- Fixed exception when calling provide on an ending track.

## [1.3.11] -- 2019-02-28

### Added

- Support for playing MPEG-TS files directly, including metadata support.
- Metadata for OGG vorbis files.

### Changed

- AAC and MP3 decoders updated to newer versions.
- Linux native libraries have better compatibility with alternate libc implementations (musl on Alpine for example)
- More flexibility for specifying which native libraries and from where to load.

### Fixed

- Fixed file format detected incorrectly due to check order when file extension is known.
- Fixed exception when processing the last frame of some FLAC files.
- Fixed YouTube video signature using wrong parameter name in some cases.
- Fixed ImmutableAudioFrame#getData doing the wrong thing.
- Fixed MP3 track length detected incorrectly if they contain certain type of metadata.
- Fixed a race condition which could sometimes drop the last frame of a track.

## [1.3.10] -- 2018-10-24

### Added

- Generic HLS stream support.
- Ability to add custom file format support (as custom MediaContainerRegistry).

### Fixed

- Fixed YouTube streams not reconnecting due to SSL exception wrapper changes in JDK10+.

## [1.3.9] -- 2018-10-18

### Fixed

- Fixed playing age-restricted videos using the embed page (PR 136 by duncte123).

## [1.3.8] -- 2018-10-18

### Added

- Added support for YouTube watch_videos urls (PR 123 by matsprehn).
- Added support for YouTube music.youtube.com domain links (PR 134 by GigaFyde).

### Fixed

- Fixed Mixer streams.
- Fixed Twitch streams by using the Helix API (PR 132 by tdeeb).
- Fixed OGG metadata memory usage exploit (PR 131 by napstr).

## [1.3.7] -- 2018-07-02

### Fixed

- Fixed YouTube search not working in some regions due to different time format.

## [1.3.6] -- 2018-06-19

### Changed

- Made it easier to use custom AudioPlayer implementations.

## [1.3.5] -- 2018-06-13

### Fixed

- Fixed volume formula not scaling well beyond 150 - now switches to linear mode after 150.

## [1.3.4] -- 2018-06-12

### Changed

- Maximum volume setting set to 1000.

### Fixed

- Fixed AAC+SBR+PS not working properly for MP4/MKV containers.

## [1.3.3] -- 2018-06-05

### Added

- Ability to write more custom audio players as the player is now an interface.
- HTTP stream reconnect when using Conscrypt as SSL provider.

## [1.3.2] -- 2018-06-03

### Fixed

- Fixed mutable audio frames and non-allocating buffer exploding in some use cases.

## [1.3.1] -- 2018-06-03

### Fixed

- Fixed PCM output format regression.

## [1.3.0] -- 2018-06-02

### Added

- Option for allocation-free frame provision pipeline by allowing to set NonAllocatingAudioFrameBuffer as the default
  frame buffer implementation and then using the new provide methods that take mutable audio frame instances.
- Ability to set SSL context for internally used HTTP clients. This allows for custom SSL providers such as Conscrypt.
- Support for custom output formats using custom implementations of AudioDataFormat.

### Changed

- Audio frame is now an interface, which is a breaking change for all use cases.
- Removed the concept of audio hooks.

### Fixed

- Some audio sources not freeing their HTTP clients when they were discarded.
- Potential NPE when the only node went down when a track was playing on it.
- Not closing OGG decoders created during track probing (still got closed on finalize).
- Missing Javadocs.

## [1.2.64] -- 2018-06-01

### Fixed

- Fixed WAV files with format header longer than 16 bytes not working.

## [1.2.63] -- 2018-04-12

### Fixed

- Fixed Twitch or Mixer tracks ending when next chunk of the stream is not available yet.
- Fixed non-mono inputs being distorted or passing the wrong number of channels to custom filters.
- Fixed loading a mix on a non-existing track throwing an exception instead of triggering no matches.

### Added

- Ogg FLAC and Ogg Opus metadata (title and artist).
- Track length detection for Ogg Opus and Ogg FLAC on a seekable stream.
- Metadata detection from ShoutCast stream headers.

## [1.2.62] -- 2018-04-02

### Added

- Method to set track frame buffer duration per player.

## [1.2.61] -- 2018-04-02

### Fixed

- Fixed HTTP 403 for some YouTube tracks due to adding one parameter to the playback URL twice.

## [1.2.60] -- 2018-04-02

### Added

- Equalizer filter and its filter factory to LavaPlayer classes (still need to be applied manually).

## [1.2.59] -- 2018-03-30

### Added

- Ability to add a custom audio filter factory to an instance of an audio player.

## [1.2.58] - 2018-03-26

### Fixed

- Fixed Twitch stream loading regression.

## [1.2.57] - 2018-03-26

### Fixed

- Fixed YouTube mix loading regression.

## [1.2.56] - 2018-02-28

### Added

- Added method to get Twitch track channel name.

### Fixed

- Fixed NPE when YouTube URL has parameters without values.

## [1.2.55] - 2018-02-27

### Fixed

- Fixed Windows native libraries being mixed up.

## [1.2.54] - 2018-02-23

### Changed

- Attempt to retry connection in case of socket read timeout.

### Fixed

- Fixed mobile SoundCloud links not working.
- Fixed 32-bit Windows natives being incompatible.

## [1.2.53] - 2018-02-21

### Changed

- YouTube search result loader performs HTTP requests with cookies disabled by default now.

## [1.2.52] - 2018-02-20

### Fixed

- Fixed YouTube URLs with extra characters after video ID not working even though YouTube accepts them.
- Fixed NPE when video ID is not in valid format, now triggers `noMatches` instead.
- Fixed missing YouTube video triggering `loadFailed` instead of `noMatches`.

## [1.2.51] - 2018-02-15

### Fixed

- Fixed attempting to load a native library that does not exist since last version on Windows x86.
- Fixed all consecutive HTTP connections failing after the HTTP of a source manager is reconfigured.

## [1.2.50] - 2018-02-15

### Fixed

- Fixed ADTS/AAC streams with SBR and/or PS enabled (also known as AAC+ streams).
- Fixed ADTS/AAC streams with MPEG version 2 refused.
- Fixed MPEG2 MP3 file frames read incorrectly, causing artifacts and spam in standard error stream.

## [1.2.49] - 2018-02-12

### Added

- Methods to allow reconfiguring HTTP builders used by source managers.

## [1.2.48] - 2018-02-11

### Added

- Method to change YouTube mix loader thread pool size.

## [1.2.47] - 2018-02-07

### Fixed

- Fixed YouTube ciphers being broken due to slight change to YouTube player script.

## [1.2.46] - 2018-02-04

### Changed

- All dependencies updated to latest versions (solves some issues with mismatching versions of Jackson).

## [1.2.45] - 2017-11-25

### Added

- Support for twitch streams with domain `go.twitch.tv`.
- Support for `m.soundcloud.com` domain for Soundcloud URLs.

### Fixed

- Fixed Twitch stream segment URL resolution occasionally producing incorrect URLs.
- Fixed YouTube links not working when they contain extra parameters.

## [1.2.44] - 2017-10-08

### Added

- Local tracks can now be encoded.

### Fixed

- Fixed Bandcamp source being broken due to URL format change.

## [1.2.43] - 2017-08-15

### Added

- Support for `mixer.com` (new `beam.pro` domain name).

### Fixed

- Fixed YouTube search being broken due to page style change.

## [1.2.42] - 2017-06-17

### Changed

- Improved efficiency of `.mkv`/`.webm` processing by making it practically garbage-free.

## [1.2.41] - 2017-06-14

### Fixed

- Fixed NPE thrown when an MPEG stream ends gracefully.

## [1.2.40] - 2017-06-05

### Fixed

- Fixed dual channel mono MP3 files not working.

## [1.2.39] - 2017-05-18

### Fixed

- Properly fixed the YouTube cipher detection (previous one missed some operations).

## [1.2.38] - 2017-05-18

### Fixed

- Partially fixed YouTube cipher detection where reserved keywords are function names.

## [1.2.37] - 2017-05-18

### Added

- Ability to store one user data object in audio track instances.
- Dumping YouTube scripts where cipher detection does not work.

## [1.2.36] - 2017-04-09

### Fixed

- Fixed YouTube tracks with only mixed audio-video MP4.

## [1.2.35] - 2017-04-08

### Changed

- Twitch stream title is now stream status rather than channel name.

## [1.2.34] - 2017-03-22

### Fixed

- Fixed MP3 not working with local files.

## [1.2.33] - 2017-03-22

### Fixed

- Fixed only MP3 working with local files.

## [1.2.32] - 2017-03-21

### Fixed

- Fixed deadlock when starting tracks from exception event

## [1.2.31] - 2017-03-19

### Fixed

- Fixed seeking while track is initialising possibly interrupting load.

## [1.2.30] - 2017-03-12

### Fixed

- Fixed stopped track threads sometimes not exiting.

## [1.2.29] - 2017-03-08

### Added

- Added track URL field to track info object.

## [1.2.28] - 2017-03-06

### Fixed

- Fixed SoundCloud client ID not updated if expiration was discovered on a request for search or playlist.

## [1.2.27] - 2017-03-06

### Fixed

- Fixed SoundCloud not working due to client ID change.

### Changed

- SoundCloud client ID now fetched from their page now, not hardcoded.

## [1.2.26] - 2017-03-05

### Added

- Support for mono MP3 format.
- PlayerLibrary which exposes the library version.

## [1.2.25] - 2017-03-04

### Fixed

- Fixed using nodes not working after node list is cleared once.

## [1.2.24] - 2017-03-04

### Fixed

- Fixed read timeout exception thrown when playing some YouTube live streams.
- Fixed excessive amount of requests made for YouTube live streams.

## [1.2.23] - 2017-03-02

### Added

- Added a way to configure HTTP request settings for source managers.

### Fixed

- Changing volume with PCM output rebuilds frame buffer into silence.

## [1.2.22] - 2017-03-01

### Added

- Added NicoNico source manager.

## [1.2.21] - 2017-02-26

### Fixed

- Fixed exploding on seekable YouTube live streams.
- Fixed using an unnecessary high track start message version when communicating with node.

## [1.2.20] - 2017-02-26

### Fixed

- Fixed a potential issue with YouTube ciphers not being detected correctly (403 error) and added more cipher logging.

## [1.2.19] - 2017-02-26

### Fixed

- Fixed some reconnect cases for HTTP connections not actually working.
- Fixed inaccurate seek on resampled streams.

## [1.2.18] - 2017-02-26

### Fixed

- Retry connection also on premature HTTP response end exception.

## [1.2.17] - 2017-02-26

### Changed

- Abandoned tracks are taken over by other nodes more quickly.

## [1.2.16] - 2017-02-26

### Changed

- When remote nodes go offline, their tracks are slowly taken over by other nodes.

### Fixed

- Fixed Beam.pro tracks not playable in nodes.
- Fixed seeking on tracks which had not been started yet.

## [1.2.15] - 2017-02-25

### Fixed

- Fixed a possible crash when a Vorbis track was shut down before being successfully initialised.

## [1.2.14] - 2017-02-24

### Fixed

- Retry stream connection on NoHttpResponseException, which may be caused by connection reuse.
- Retry stream connection on SSL errors, which may be caused by severed connection.
- Retry stream connection once on 500 series errors, due to possibly flaky server side issues.
- Fixed loadFailed being called for exceptions in other callbacks.

### Changed

- Improved logging to know causes of all failed requests and changes some inappropriate logging levels.

## [1.2.13] - 2017-02-22

### Fixed

- Fixed a regression with YouTube dashmpd-only tracks not working.

## [1.2.12] - 2017-02-18

### Added

- Support for alternative YouTube JSON format (adaptive_fmts -> url_encoded_fmt_stream_map).

## [1.2.11] - 2017-02-18

### Fixed

- Fixed interrupts from previous tracks may be carried over to executors of new tracks.

## [1.2.10] - 2017-02-11

### Added

- Beam.pro source manager.

## [1.2.9] - 2017-02-09

### Fixed

- Fixed reused clients restricting the number of concurrent connections to a very low value.
- Fixed track stop or seek throwing an exception in some conditions due to InterruptedException getting wrapped.

## [1.2.8] - 2017-02-09

### Changed

- Track info loader queue full exception is passed to loadFailed instead of being thrown directly.

### Fixed

- Fixed using wrong version of lavaplayer-common dependency (again).

## [1.2.7] - 2017-02-09

### Fixed

- Fixed track loading queue throwing "queue full" exception when the queue is not empty.

## [1.2.6] - 2017-02-08

### Fixed

- Fixed using wrong version of lavaplayer-common dependency.

## [1.2.5] - 2017-02-08

### Added

- Added the option to increase the number of threads used to load tracks.

## Changed

- Reusing HTTP client objects as much as possible.
- Limited the size of the track info loader queue.

## [1.2.4] - 2017-02-08

### Fixed

- Fixed YouTube live streams opening a new connection for each request.
- Fixed no read timeout applied to requests to nodes.
- Fixed track getting locked when seek gets stuck.
- Fixed attempting to read the entire response on closing a stream mid-way.

## [1.2.3] - 2017-02-07

### Changed

- Increased timeout for terminating the tracks of a node if its processing is stuck.

## [1.2.2] - 2017-02-06

### Fixed

- Fixed Vorbis MKV tracks not working if the channel count was not specified in MKV audio section.

## [1.2.1] - 2017-02-05

### Added

- Partial support for YouTube live streams (only MP4).

## [1.2.0] - 2017-02-04

### Added

- Method to poll frames from AudioPlayer in a blocking way.
- Support for different audio output formats.
- Utility class for getting an AudioInputStream from AudioPlayer.

## [1.1.47] - 2017-02-01

### Changed

- Fixed another smaller leak with Vorbis.

## [1.1.46] - 2017-02-01

### Fixed

- Fixed a native memory leak with Vorbis tracks.

## [1.1.45] - 2017-01-28

### Changed

- ARM binaries are now loaded from natives/linux-arm and natives/linux-aarch64 directories instead of x86 ones.

## [1.1.44] - 2017-01-28

### Added

- WAV file support (16-bit PCM).

## [1.1.43] - 2017-01-28

### Added

- Loading unlisted SoundCloud tracks.
- Searching on SoundCloud with scsearch: prefix.
- Option to specify maximum number of YouTube playlist pages to load (was hardcoded to 6).

### Fixed

- Fixed SoundCloud playlist tracks in wrong order.
- Fixed paid movies appearing in YouTube search results.
- Fixed YouTube playlists with UU prefix not working.

## [1.1.42] - 2017-01-16

### Added

- Support for OS X (native library).

## [1.1.41] - 2017-01-15

### Fixed

- Fixed YouTube tracks broken when player.js URL was given without hostname.

## [1.1.40] - 2017-01-14

### Fixed

- Fixed constant delay on processing node messages.
- Fixed making a new HTTP connection for each node request.

## [1.1.39] - 2017-01-14

### Changed

- Reduced playing track count effect on node balancing.

## [1.1.38] - 2017-01-09

### Changed

- Node balancing takes CPU and latency more seriously.
- Node messaging changed, requires node update to 1.1.38.

## [1.1.37] - 2017-01-04

### Changed

- MKV file handling refactored to be more lightweight.

## [1.1.36] - 2017-01-01

### Fixed

- Fixed track marker and position reset when starting the track.

## [1.1.35] - 2016-12-31

### Fixed

- Fixed loading HTTP urls with local redirects.

## [1.1.34] - 2016-12-29

### Fixed

- YouTube search results no longer include ads.

## [1.1.33] - 2016-12-27

### Fixed

- Fixed a regression with loading native libraries on Windows.

## [1.1.32] - 2016-12-24

### Fixed

- Fixed an issue when JDA-NAS and LavaPlayer were used together with different classloaders.

## [1.1.31] - 2016-12-22

### Added

- Made node balancing weight data available.

### Changed

- Request time to nodes also used for balancing between nodes.

## [1.1.30] - 2016-12-19

### Fixed

- Fixed an issue with MP3 files sometimes being detected as ADTS streams.

## [1.1.29] - 2016-12-17

### Added

- Made various statistics about remote nodes available.

## [1.1.28] - 2016-12-13

### Changed

- Made requests to nodes tolerate higher latency without stuttering.

## [1.1.27] - 2016-12-12

### Changed

- Changing remote node list does not stop tracks on unaffected nodes.

## [1.1.26] - 2016-12-11

### Changed

- Dependency restructuring for compatibility with JDA-NAS.

## [1.1.25] - 2016-12-08

### Added

- Support for legacy MP3 ID3v2.2 tags.

### Fixed

- Fixed nonexistent YouTube tracks being tried as raw HTTP urls.

## [1.1.24] - 2016-12-08

### Added

- Title and artist information for MP4/M4A files.

## [1.1.23] - 2016-12-01

### Added

- Can check if playlist is a search result.

### Fixed

- Fixed SoundCloud not working because because of SoundCloud client ID expiring.

## [1.1.22] - 2016-11-19

### Added

- Option to disable YouTube searches.

## [1.1.21] - 2016-11-18

### Added

- Support YouTube searches by using "ytsearch: query" as identifier.

## [1.1.20] - 2016-11-18

### Added

- Made it simple to register all bundled sources through the methods of AudioSourceManagers.

## [1.1.19] - 2016-11-18

### Changed

- Allow redirects from raw HTTP urls to other source providers.

### Fixed

- Fixed an exception on the end of some MP4 tracks.

## [1.1.18] - 2016-11-18

### Added

- Added mayEndTrack field to end reasons.

### Changed

- Special end reason for failed track initialization.

## [1.1.17] - 2016-11-16

### Fixed

- Fixed an issue with resolving correct YouTube stream URL due to a bug in cipher detection.

## [1.1.16] - 2016-11-13

### Changed

- Lowered default resampling quality.

## [1.1.15] - 2016-11-12

### Fixed

- Fixed some tracks mistakenly detected as MP3 streams.

## [1.1.14] - 2016-11-11

### Added

- Allow icy:// urls, which are used in some radio stream playlists.

## [1.1.13] - 2016-11-11

### Fixed

- Fixed exception on OGG streams when they end.
- SoundCloud fix + provider more resilient to site updates.

## [1.1.12] - 2016-11-11

### Added

- Track markers.

### Removed

- Loop feature. It can be done with markers.

## [1.1.11] - 2016-11-06

### Added

- SoundCloud liked tracks page loadable as a playlist.

## [1.1.10] - 2016-11-05

### Changed

- Common exception in case a playlist is private.

### Fixed

- Fixed YouTube track not loaded if it is part of a private playlist.

## [1.1.9] - 2016-11-05

### Added

- Twitch stream support.

## [1.1.8] - 2016-11-05

### Added

- Vimeo support.
- Support for the more common non-fragmented format of MP4/M4A.

## [1.1.7] - 2016-11-03

### Added

- IDv2.3 tag support.

### Fixed

- Fixed exception on long ID3 tags on streams.

## [1.1.6] - 2016-11-03

### Added

- Plain text files with an URL loaded as radio stream playlist.

### Fixed

- Fixed SoundCloud not working due to site update.

## [1.1.5] - 2016-11-03

### Added

- Support for PLS playlists for radio streams.
- Support for ICY protocol to fix some SHOUTcast streams.

## [1.1.4] - 2016-11-01

### Added

- Support for ADTS+AAC radio streams.

## [1.1.3] - 2016-10-31

### Added

- Bundled some LetsEncrypt SSL root certificate missing on some JDK installations.
- Support for adding custom SSL certificates.

### Fixed

- Fixed SoundCloud URLs not working with a slash in the end.

## [1.1.2] - 2016-10-30

### Added

- BandCamp support.

## [1.1.1] - 2016-10-28

### Added

- M3U support for radio streams.

## [1.1.0] - 2016-10-27

### Added

- MPEG2+layerIII MP3 format support.

### Fixed

- Fixed an exception on OGG stream playback.

## [1.0.14] - 2016-10-27

### Added

- OGG stream support.

### Fixed

- Fixed exception on loading age-restricted YouTube videos.
- Fixed an exception on decoding some FLAC files.

## [1.0.13] - 2016-10-23

### Fixed

- Fixed huge CPU load on tracks from local files.

## [1.0.12] - 2016-10-23

### Added

- FLAC support.

## [1.0.11] - 2016-10-22

### Added

- MP3 stream support.

### Fixed

- Fixed NPE on missing Content-Length in HTTP responses.

## [1.0.10] - 2016-10-22

### Added

- HTTP source for loading any URL as a track.
- Loading artist and title from MP3 tags.
- Custom executor support.

### Fixed

- Fixed track end not triggering on exception.

## [1.0.9] - 2016-10-22

### Added

- Accurate seeking and duration for VBR MP3 files.

## [1.0.8] - 2016-10-22

### Added

- Track serialization.

### Fixed

- Fixed only one thread used for loading track info.

## [1.0.7] - 2016-10-21

### Added

- Shutting down player managers and source managers.
- Cleaning up abandoned players.
- File type detection based on content.
- Track end reasons.

### Fixed

- Fixed TrackStartEvent event not called.

## [1.0.6] - 2016-10-17

### Added

- Audio output hook for experimental native UDP packet scheduling.

## [1.0.5] - 2016-10-17

### Fixed

- Fixed huge CPU load from GC monitor.
- Fixed track duration reported in microsecons.

## [1.0.4] - 2016-10-16

### Added

- GC pause monitor for logging the number of GC pauses in different duration ranges.

## [1.0.3] - 2016-10-16

### Changed

- Made null a valid argument for playTrack with identical behavior to stopTrack.

## [1.0.2] - 2016-10-15

### Added

- SoundCloud playlist support.

## [1.0.1] - 2016-10-15

### Fixed

- Fixed YouTube tracks which use dash XML and are protected with cipher.

## [1.0.0] - 2016-10-14

### Added

- Offloading audio processing to remote nodes with load balancing.

### Changed

- Refactoring of track execution.

## [0.1.9] - 2016-10-08

### Added

- Method for loading items in order.
- Opus encoding quality setting.

### Fixed

- Fixed SoundCloud tracks with underscores not working.

## [0.1.8] - 2016-10-07

### Added

- Resampling quality setting.

## [0.1.7] - 2016-10-07

### Changed

- Track length info provided in milliseconds instead of seconds.

### Fixed

- Fixed getPosition always returning 0 when setPosition was called before start.

## [0.1.6] - 2016-10-07

### Added

- Tracks can be cloned (for replay).

## [0.1.5] - 2016-10-06

### Added

- SoundCloud support (single tracks)
- Support for special playlist types on YouTube (liked videos, favorites, mixes).
- MP3 support.

## [0.1.4] - 2016-10-05

### Changed

- YouTube track is loaded as a playlist if playlist is referenced in the URL.

## [0.1.3] - 2016-10-05

### Fixed

- Fixed broken special characters in track info when system default charset is not UTF8.

## [0.1.2] - 2016-10-04

### Added

- Severity levels for FriendlyException.
- Report YouTube errors with the proper error message and COMMON severity.

### Fixed

- Fixed smooth transition not working from volume 0.

## [0.1.1] - 2016-10-04

### Added

- Volume support with smooth transition.
- Support for nonstandard opus streams, such as mono.

### Fixed

- Fixed onTrackException not being called.

## [0.1.0] - 2016-10-02

### Added

- Initial release.
