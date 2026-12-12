package io.github.pcmnac.xpull;

/** How the children of an element are matched against the declared tags. */
public enum Order {
  /**
   * The children may come in any order and unknown children are skipped. Each tag is matched by
   * name wherever it appears. For a tag that is not a list, the last occurrence wins. This is the
   * default.
   */
  ANY,

  /**
   * The children must follow the order of the declaration (like an {@code xs:sequence}), with
   * unknown children skipped. Once a tag matched, the tags declared before it are no longer
   * searched, and the search never jumps over a required tag. List tags keep collecting while their
   * elements keep coming. Faster than {@link #ANY} on wide declarations, and it makes element order
   * part of the contract.
   */
  SEQUENCE
}
