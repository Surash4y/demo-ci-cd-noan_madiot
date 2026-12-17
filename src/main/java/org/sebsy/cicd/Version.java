package org.sebsy.cicd;

import java.util.Objects;

/**
 * A semantic version, as the course defines it: MAJOR.MINOR.PATCH.
 *
 * <p>This is the class the labs grow. It has no dependency and no I/O, so a unit test runs in
 * milliseconds and a coverage threshold means something.
 */
public record Version(int major, int minor, int patch) implements Comparable<Version> {

  public Version {
    if (major < 0 || minor < 0 || patch < 0) {
      throw new IllegalArgumentException("a version number is never negative: " + major + "." + minor + "." + patch);
    }
  }

  /** Parses {@code 1.4.2}. Anything else is rejected rather than guessed. */
  public static Version parse(String raw) {
    Objects.requireNonNull(raw, "raw");
    String[] parts = raw.strip().split("\\.");
    if (parts.length != 3) {
      throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw);
    }
    try {
      return new Version(
          Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw, e);
    }
  }

  /** A fix: only the patch moves. */
  public Version nextPatch() {
    return bump(Level.PATCH);
  }

  /** A feature: the minor moves and the patch goes back to zero. */
  public Version nextMinor() {
    return bump(Level.MINOR);
  }

  /** A breaking change: the major moves, minor and patch go back to zero. */
  public Version nextMajor() {
    return bump(Level.MAJOR);
  }

  /** The three numbers, from the most significant to the least. */
  private enum Level {
    MAJOR,
    MINOR,
    PATCH
  }

  /** The one rule behind every release: the bumped level moves, the levels below it reset. */
  private Version bump(Level bumped) {
    return new Version(
        next(major, Level.MAJOR, bumped),
        next(minor, Level.MINOR, bumped),
        next(patch, Level.PATCH, bumped));
  }

  private static int next(int value, Level level, Level bumped) {
    int order = level.compareTo(bumped);
    if (order < 0) {
      return value; // above the bumped level: kept
    }
    return order == 0 ? value + 1 : 0; // the bumped level moves, the ones below reset
  }

  @Override
  public int compareTo(Version other) {
    int m = Integer.compare(major, other.major);
    if (m != 0) {
      return m;
    }
    int n = Integer.compare(minor, other.minor);
    return n != 0 ? n : Integer.compare(patch, other.patch);
  }

  @Override
  public String toString() {
    return major + "." + minor + "." + patch;
  }
}
