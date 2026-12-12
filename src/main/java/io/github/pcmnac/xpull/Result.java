package io.github.pcmnac.xpull;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What {@link XPull#parse} found, by tag. Ask with the same {@link Tag} object you declared. */
public final class Result {

  private final Map<Tag<?>, Object> values;

  Result(Map<Tag<?>, Object> values) {
    this.values = Collections.unmodifiableMap(new IdentityHashMap<>(values));
  }

  /**
   * The value of {@code tag}: never {@code null} for a required tag, {@code null} for an optional
   * tag that was absent, and an empty list for a list tag that was absent.
   */
  @SuppressWarnings("unchecked")
  public <T> T get(Tag<T> tag) {
    Object value = values.get(tag);
    if (value == null && tag.isList()) {
      return (T) List.of();
    }
    return (T) value;
  }

  /** The value of {@code tag}, empty when the element was absent. */
  public <T> Optional<T> find(Tag<T> tag) {
    return Optional.ofNullable(values.get(tag)).map(v -> get(tag));
  }

  /** Whether the document had the element. */
  public boolean has(Tag<?> tag) {
    return values.containsKey(tag);
  }
}
