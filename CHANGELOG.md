# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - unreleased

Version 2.0.0 replaces [Joda-Time](https://www.joda.org/joda-time/) with `java.time`
throughout the public API. This is a source and binary incompatible change: code that calls
the methods listed below no longer compiles, and already compiled code fails with
`NoSuchMethodError`. `joda-time` is also no longer a dependency of the published artifact,
so consumers that used Joda-Time classes transitively through this library have to declare
it themselves. See the README for migration hints.

### Breaking
- Changed public date/time types from Joda-Time to `java.time`:
  - `SubstitutionScheduleParser.getLastChange()` (`org.joda.time.LocalDateTime` → `java.time.LocalDateTime`)
  - `SubstitutionSchedule.setLastChange`/`getLastChange` (`org.joda.time.LocalDateTime` → `java.time.LocalDateTime`)
  - `SubstitutionScheduleDay.setDate`/`getDate` (`org.joda.time.LocalDate` → `java.time.LocalDate`)
  - `SubstitutionScheduleDay.setLastChange`/`getLastChange` (`org.joda.time.LocalDateTime` → `java.time.LocalDateTime`)
  - `SubstitutionScheduleDayDiff.getDate`/`setDate` (`org.joda.time.LocalDate` → `java.time.LocalDate`)
  - `Credential.getLastCheck`/`setLastCheck` and `BaseCredential.getLastCheck`/`setLastCheck` (`org.joda.time.DateTime` → `java.time.LocalDateTime`)
- Removed the transitive `joda-time` dependency from the published POM.

### Changed
- All instants and the notion of "today" are now interpreted in `Europe/Berlin` instead of the
  JVM default time zone (`TimeZones.BERLIN`). On JVMs running in another zone, date results can
  shift by up to one day.
- `Substitution.toString(...)` prefixes the output with the time range (e.g. `08:00-08:45`, `?`
  for a missing side) when a time is set. Lines of substitutions without a time are unchanged.
- `SubstitutionScheduleDay.toString(...)` orders the substitutions by start time when the source
  provides one; substitutions without a time come last, keeping the previous lesson order. When
  no start time is available, the previous lesson order applies unchanged. This affects the
  debug/console output only: substitutions are still delivered as an unordered set, and consumers
  that order them themselves are unaffected.
- The TK-Planung parser now fills `Substitution.startTime`/`endTime` from the API's `startTime`/
  `endTime` fields.

### Fixed
- Unparseable dates without a year no longer abort parsing with an exception; affected values
  are reported as `null` instead.
- Creating a parser no longer loads the bundled trust store and builds a new SSL context each
  time. All parsers now share one lazily created `SSLContext`; servers that create many parsers
  ran out of heap ("GC overhead limit exceeded") because of this.

### Added
- `TimeZones.BERLIN`, the zone this library works in.
- `SubstitutionSchedule.setLastChangeFromInstant(Instant)` and
  `SubstitutionSchedule.setLastChangeFromDate(Date)` as migration helpers for consumers whose
  sources provide an instant or a `java.util.Date`.
- `Substitution.getStartTime()`/`setStartTime(String)` and `Substitution.getEndTime()`/
  `setEndTime(String)`: the optional start and end time of a substitution, as a free-form string
  (e.g. `08:00`), `null` when the source provides no explicit lesson times. Serializers that
  follow the bean convention (Jackson, the Mongo POJO codec) pick the properties up
  automatically, and consumers that do not know them ignore them.
  The times are part of `equals`/`hashCode`/the `equalsExcluding*` methods, so a change of the time
  alone is detected by equality and substitutions that differ only in their times are no longer
  merged. Migration note for consumers that compare schedules: when a source starts delivering
  times, the substitutions of the previously stored schedule (without a time) compare as edited —
  the first update after such a change reports every substitution of the affected schedules as
  changed. See the `Substitution` javadoc.
- `Substitution.getTimeText()`: a ready-to-display lesson time (`08:00 bis 08:45 Uhr`), built from the optional start/end time — only the set side when just one is set, `null` when neither is. The display format (the separator and the "Uhr" suffix) lives here, so apps, widgets and the server show the same text and none of them has to know the raw values.
