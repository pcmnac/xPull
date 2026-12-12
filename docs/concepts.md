# Concepts

| Term | What it is | In code |
|---|---|---|
| **Tag** | The declaration of an element you expect: name or path, how to read it, required or not. Immutable. | `Tag.text("title")` |
| **TagParser** | Turns one element into a value. The parser is on the start tag when called and must end on the end tag. | `p -> ...` |
| **XPull** | The engine: reads the children of an element and matches them with the tags. | `XPull.parse(parser, tags...)` |
| **Result** | What was found, asked with the tag object. | `result.get(tag)` |
| **Order** | Whether the order of the children matters. | `Order.ANY`, `Order.SEQUENCE` |

## Matching

`XPull.parse` is called on an element (the parser is on its start tag; if the parser has not started, it moves to the root). It reads
the **direct children** one by one:

![Only direct children that match a declared tag are read; the rest is skipped](images/matching.svg)

- A child that matches a declared tag is read by that tag's `TagParser`.
- A child that matches nothing is skipped **with everything inside it**, so a `<title>` inside `<image>` is never taken for the
  `<title>` of the channel.
- To reach deeper, use a **path**: `Tag.text("channel/item/title")` enters `channel` and `item` and skips everything else.

```mermaid
flowchart TD
    A["parse parser, tags"] --> B{"parser on start tag?"}
    B -- "START_DOCUMENT" --> C["move to the root element"] --> D
    B -- "yes" --> D["next event"]
    B -- "no" --> X["XPullException: START TAG expected"]
    D --> E{"end tag of this element?"}
    E -- "yes" --> R{"every required tag found?"}
    E -- "no" --> F{"start tag of a child?"}
    F -- "no (text, comment)" --> D
    F -- "yes" --> G{"matches a declared tag?"}
    G -- "no" --> H["skip the child and its content"] --> D
    G -- "path wrapper" --> I["read its children with the deeper tags"] --> D
    G -- "leaf tag" --> J["TagParser reads the element"] --> D
    R -- "yes" --> OK["return Result"]
    R -- "no" --> Y["XPullException: Missing required tag"]
```

## Order

| Order | Rule |
|---|---|
| `Order.ANY` (default) | Children may come in any order. A single tag that appears twice keeps the **last** value; a list collects all. |
| `Order.SEQUENCE` | The children must follow the declaration, like an `xs:sequence`. Once a tag matched, the tags declared before it are no longer searched, and the search never jumps over a required tag. Lists keep collecting while their elements keep coming. |

## Required, optional and lists

| Declaration | Absent in the document | Present |
|---|---|---|
| `Tag.text("a")` | `get` is `null` | the text |
| `Tag.text("a").required()` | `XPullException` | the text |
| `Tag.list(Tag.text("a"))` | `get` is an empty list | all of them, in order |
| `Tag.list(Tag.text("a").required())` | `XPullException` (at least one) | all of them |

A tag prints its cardinality (`<a/>` one, `<a?/>` optional, `<a*/>` list, `<a+/>` required list), which shows up in messages.

## Nested objects

A `TagParser` can call `XPull.parse` again on its own element, with its own tags. That is how nested structures are read, and why tags
are plain constants: there is no state to carry between levels.
