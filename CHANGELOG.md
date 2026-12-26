## [1.5.3](https://github.com/glandais/gpx2web/compare/v1.5.2...v1.5.3) (2026-12-26)

### Bug Fixes

* **gpx:** never loop forever on consecutive points at the same place ([fb90432](https://github.com/glandais/gpx2web/commit/fb90432cc6525b5c14d0958f5fff0853ba2a04b9))

### Documentation

* deprecate in favour of vcyclist and add a migration guide ([#213](https://github.com/glandais/gpx2web/issues/213)) ([2479b99](https://github.com/glandais/gpx2web/commit/2479b995573bf2d6b1ec6c7a46c15858a96b920c))
* replace repsy repository with Maven Central coordinates ([b94c7ef](https://github.com/glandais/gpx2web/commit/b94c7ef4298c7218cc9b339a6bca1301db2cb95c))

## [1.5.2](https://github.com/glandais/gpx2web/compare/v1.5.1...v1.5.2) (2026-09-25)

### Bug Fixes

* **gpx:** never cache a partial elevation tile download ([8627ce2](https://github.com/glandais/gpx2web/commit/8627ce273e4867cd628b4e698446767195ff6829))
* **gpx:** time out stalled tile downloads ([64f3c4b](https://github.com/glandais/gpx2web/commit/64f3c4b332f97100233982a47adc384f2742b2cb))

## [1.5.1](https://github.com/glandais/gpx2web/compare/v1.5.0...v1.5.1) (2026-09-25)

### Bug Fixes

* **gpx:** never cache a failed tile download ([86a584c](https://github.com/glandais/gpx2web/commit/86a584c92461c470b8fd4d342fcd0e34b9d282e1))

## [1.5.0](https://github.com/glandais/gpx2web/compare/v1.4.5...v1.5.0) (2026-09-15)

### Features

* **gpx:** measure cumulative ascent at a stated scale ([#185](https://github.com/glandais/gpx2web/issues/185)) ([ff78f9c](https://github.com/glandais/gpx2web/commit/ff78f9cac5755eb53b21f6cea3227befe561206c))

### Bug Fixes

* **release:** pin conventional-changelog preset to v9 for writer 8 compat ([fdc6443](https://github.com/glandais/gpx2web/commit/fdc644370ba23e8fc093f673d5b46ed8d8c427f5)), closes [#178](https://github.com/glandais/gpx2web/issues/178)

## [1.4.5](https://github.com/glandais/gpx2web/compare/v1.4.4...v1.4.5) (2026-08-17)

## [1.4.4](https://github.com/glandais/gpx2web/compare/v1.4.3...v1.4.4) (2026-07-10)

### Bug Fixes

* bump the minor-and-patch group across 1 directory with 10 updates ([#158](https://github.com/glandais/gpx2web/issues/158)) ([004121d](https://github.com/glandais/gpx2web/commit/004121dba26bc8d950fc5610757212e0fa30f54e))

## [1.4.3](https://github.com/glandais/gpx2web/compare/v1.4.2...v1.4.3) (2026-07-10)

### Bug Fixes

* GPX writer emitted invalid XML that the reader could not read back ([#160](https://github.com/glandais/gpx2web/issues/160)) ([75ff865](https://github.com/glandais/gpx2web/commit/75ff865556ba4428737b05fc8c468273855a6a0a)), closes [#1](https://github.com/glandais/gpx2web/issues/1)

## [1.4.2](https://github.com/glandais/gpx2web/compare/v1.4.1...v1.4.2) (2026-07-10)

### Bug Fixes

* harden GPX XML parser against XXE ([24b0dfd](https://github.com/glandais/gpx2web/commit/24b0dfd31ab1bdb7326ceaa20f2ad81bf3d37d0e))

## [1.4.1](https://github.com/glandais/gpx2web/compare/v1.4.0...v1.4.1) (2026-07-09)

### Bug Fixes

* GPX bounds mixed waypoint radians with path degrees ([ec96ece](https://github.com/glandais/gpx2web/commit/ec96ecea72ac13d9fb03548e81f8cf9ef11b26fe))

## [1.4.0](https://github.com/glandais/gpx2web/compare/v1.3.1...v1.4.0) (2026-05-05)

### Features

* mapterhorn elevation ([09b90b0](https://github.com/glandais/gpx2web/commit/09b90b087eaff8b085ec28e1a3186e80131d3c08))
* remove hr simulator ([03af1ca](https://github.com/glandais/gpx2web/commit/03af1ca00826e31102dff7e6be1faafb75765199))

## [1.3.1](https://github.com/glandais/gpx2web/compare/v1.3.0...v1.3.1) (2026-02-04)

### Bug Fixes

* serializable climbs ([79f04b4](https://github.com/glandais/gpx2web/commit/79f04b40616fbe01a498434f14b73baad7332a9a))

## [1.3.0](https://github.com/glandais/gpx2web/compare/v1.2.7...v1.3.0) (2026-01-31)

### Features

* route colors ([b4cbe52](https://github.com/glandais/gpx2web/commit/b4cbe521d42a87d800be78b821cef26aa9e33d76))

## [1.2.7](https://github.com/glandais/gpx2web/compare/v1.2.6...v1.2.7) (2025-12-15)

### Bug Fixes

* update versions ([b79e635](https://github.com/glandais/gpx2web/commit/b79e63503ebcc4256888f1854d8f85b9c2b30801))

## [1.2.6](https://github.com/glandais/gpx2web/compare/v1.2.5...v1.2.6) (2025-12-15)

### Bug Fixes

* release ([97d1a5b](https://github.com/glandais/gpx2web/commit/97d1a5be1ae7980504954c4d7eb272d9307ed502))

## [1.2.5](https://github.com/glandais/gpx2web/compare/v1.2.4...v1.2.5) (2025-12-15)

### Bug Fixes

* release ([136296c](https://github.com/glandais/gpx2web/commit/136296c31db50b4e08adb57cb1b01666a409ba43))

## [1.2.4](https://github.com/glandais/gpx2web/compare/v1.2.3...v1.2.4) (2025-12-15)

### Bug Fixes

* release ([388922e](https://github.com/glandais/gpx2web/commit/388922e340174e19de79af369d59f4ba61935f3f))

## [1.2.3](https://github.com/glandais/gpx2web/compare/v1.2.2...v1.2.3) (2025-12-15)

### Bug Fixes

* release ([488353d](https://github.com/glandais/gpx2web/commit/488353dadc086c9256782a67d085fc0877b39cce))
* release ([b6e8b34](https://github.com/glandais/gpx2web/commit/b6e8b34b69d067880dc03003e38463b7e2232ebf))

## [1.2.2](https://github.com/glandais/gpx2web/compare/v1.2.1...v1.2.2) (2025-12-15)

### Bug Fixes

* release ([df4b332](https://github.com/glandais/gpx2web/commit/df4b332eb250ac32736d9963aeb2fb38f9d57ebd))

## [1.2.1](https://github.com/glandais/gpx2web/compare/v1.2.0...v1.2.1) (2025-12-15)

### Bug Fixes

* release ([bbeb5d0](https://github.com/glandais/gpx2web/commit/bbeb5d078f96bd1ea64f4c211cb18d38f2ab009d))
* release ([fa16db0](https://github.com/glandais/gpx2web/commit/fa16db0b38d0a4fff563242645f3c19ceeff86b3))

## [1.2.0](https://github.com/glandais/gpx2web/compare/v1.1.18...v1.2.0) (2025-12-15)

### Features

* release ([51ec96d](https://github.com/glandais/gpx2web/commit/51ec96d1d19b38c203f1e11eb24c4851b3fc66f7))
* release ([37d9043](https://github.com/glandais/gpx2web/commit/37d9043c0ef470f61fdc7e95c9194a75780ae560))
