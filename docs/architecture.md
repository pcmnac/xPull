# Architecture

xPull is a thin layer on `XmlPullParser`. It owns no parser and no document: it walks the one you give it, once, forward.

```mermaid
flowchart LR
    subgraph app["Your code"]
      TAGS["Tag constants"]
      TP["TagParser lambdas"]
    end
    subgraph x["xPull"]
      XP["XPull<br/>engine"]
      RS["Result"]
      AT["Attributes"]
      SP["SafeParsers"]
    end
    subgraph p["Parser"]
      XML["XmlPullParser<br/>Android or kxml2"]
    end
    TAGS --> XP
    TP --> TAGS
    SP -. "creates / hardens" .-> XML
    XP -- "next(), getName(), getDepth()" --> XML
    XP --> RS
    TP -- "nextText(), nested XPull.parse" --> XML
    AT -. "getAttributeValue" .-> XML
```

## Classes

```mermaid
classDiagram
    class Tag~T~ {
      +path() String
      +namespace() String
      +isRequired() boolean
      +isList() boolean
      +required() Tag
      +inNamespace(uri) Tag
      +of(path, TagParser)$ Tag
      +text(path)$ Tag
      +list(Tag)$ Tag
    }
    class TagParser~T~ {
      <<interface>>
      +parse(XmlPullParser) T
    }
    class XPull {
      +parse(parser, tags...)$ Result
      +parse(parser, order, tags...)$ Result
    }
    class Result {
      +get(Tag) T
      +find(Tag) Optional
      +has(Tag) boolean
    }
    class Order {
      <<enumeration>>
      ANY
      SEQUENCE
    }
    class XPullException
    Tag --> TagParser : reads with
    XPull ..> Tag : matches
    XPull --> Result : returns
    XPull ..> Order
    XPull ..> XPullException : throws
```

## One call

```mermaid
sequenceDiagram
    participant App as Your code
    participant X as XPull
    participant P as XmlPullParser
    participant T as TagParser
    App->>X: parse(parser, NAME, BOOKS)
    X->>X: build the levels from the tags (paths become wrappers)
    loop children of the element
      X->>P: next()
      alt start tag matches a leaf tag
        X->>T: parse(parser)
        T->>P: nextText() or a nested XPull.parse
        T-->>X: value (parser on the end tag)
      else start tag matches a wrapper
        X->>X: read its children with the deeper tags
      else unknown
        X->>P: skip to its end tag
      end
    end
    X->>X: every required tag found?
    X-->>App: Result
```

## Design decisions

- **Immutable tags, results on the side.** A tag is a declaration, so it can be a constant shared by threads and documents; the values
  live in the `Result` of one call ([ADR 0005](adr/0005-redesigned-api-immutable-tags-and-result.md)).
- **Direct children only.** Matching one level at a time is what keeps a nested `<title>` from being mistaken for the outer one; paths
  make going deeper explicit.
- **The contract with a `TagParser` is positional.** Start on the start tag, end on the end tag. `XPull` checks it and reports a
  parser that did not stop where it should.
- **No parser of its own.** Creating and hardening parsers is left to `SafeParsers` and to you
  ([ADR 0003](adr/0003-library-never-creates-a-parser-safeparsers.md)).
- **Streaming.** Nothing is kept except the values you ask for; a list holds what you put in it.
