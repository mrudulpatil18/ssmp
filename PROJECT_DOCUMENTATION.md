# Project Documentation: SSMP

## Table of Contents

- [Project Overview](#project-overview)
- [Features and Functionality](#features-and-functionality)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Codebase Structure](#codebase-structure)
- [Technical Implementation](#technical-implementation)
- [Data and API Design](#data-and-api-design)
- [End-to-End Workflows](#end-to-end-workflows)
- [Security, Performance, and Reliability](#security-performance-and-reliability)
- [Testing and Deployment](#testing-and-deployment)
- [Engineering Decisions and Challenges](#engineering-decisions-and-challenges)
- [Limitations and Future Improvements](#limitations-and-future-improvements)
- [Resume and Interview Preparation](#resume-and-interview-preparation)

## Project Overview

SSMP is a Java implementation of a **Stupidly Simple Markdown Parser**. Its implemented pipeline reads Markdown-like text or a file, splits it into block records, cleans block markers, lexes inline syntax, builds a renderable tree, and emits HTML.

The project addresses the common need to convert a constrained Markdown subset into HTML without introducing a third-party parser dependency. Its design separates block recognition, inline tokenization, tree construction, and HTML rendering. The repository is a prototype/library-style codebase rather than a packaged command-line tool: `com.ssmp.App` demonstrates usage, while the reusable entry point is `MarkdownParser`.

### Product vision and target users

The source and examples support a small educational or experimental parser intended for:

- Developers studying lexer/parser/AST design.
- Applications needing conversion of the project’s supported Markdown subset.
- Experiments with semantic HTML rendering, including sidenote markup.

There is no published API contract, release documentation, benchmark, or stated production target. The following documentation distinguishes implemented behavior from the syntax listed in the example specification but not fully implemented.

### Core value proposition

- No runtime dependencies beyond the Java standard library.
- A visible, decomposed parsing pipeline.
- Tree-based rendering rather than direct string substitution.
- HTML escaping for ordinary text.
- Support for headings, paragraphs, code blocks, quotes, images, unordered lists, and several inline constructs.

## Features and Functionality

### Input modes

`MarkdownParser` supports:

- File input through `new MarkdownParser(String fileName)`.
- In-memory input through `MarkdownParser.fromString(String markdownText)`.

`BlockSplitter` provides the corresponding file and raw-string constructors. File-not-found errors are surfaced as a `RuntimeException` with the file name as context.

### Block parsing

`BlockSplitter.generateBlocks()` scans line by line and creates `Block(BlockType, content)` records.

| Syntax / condition | Block type | Implemented behavior |
|---|---|---|
| `#` through `######` followed by a space | `HEADING1`–`HEADING6` | Heading level is inferred from the number of leading hashes |
| `> ` at the start of a block | `QUOTE` | Consecutive quote lines are collected |
| `![alt](url)` | `IMAGE` | Recognized as a complete image block |
| `- ` | `LIST_ITEM` | Consecutive items are grouped into one unordered-list node |
| Fenced lines beginning with ``` | `CODE_BLOCK` | Content is collected without inline lexing |
| Anything else | `PARAGRAPH` | Text is collected until a blank line |

Blocks are primarily separated by blank lines. A nonblank line changes neither the current block type nor the block boundary once a block has started. This is a significant current behavior: the demo input in `App.main` has no blank lines between its heading, paragraph, and list, so it is parsed as one heading block rather than three independent blocks.

### Block cleanup

`BlockCleaner.cleanBlock()` removes syntax markers before inline parsing:

- `handleHeading()` strips leading whitespace, all leading `#` characters, and one following space.
- `handleQuote()` removes quote markers and uses the internal `‹` character as a paragraph separator for quote rendering.
- `handleImage()` removes the leading `!`.
- `handleListItem()` removes the leading list marker.

The cleaner is package-private in use and is invoked by `MarkdownParser.generateCleanBlocks()`.

### Inline syntax

`Lexer.tokenize()` recognizes the following marker tokens:

| Markdown syntax | Token type | Rendered element |
|---|---|---|
| `**...**` | `BOLD` | `<strong>...</strong>` |
| `*...*` | `ITALIC` | `<em>...</em>` |
| `` `...` `` | `INLINE_CODE` | `<code>...</code>` |
| `[text](url)` | link delimiter tokens | `<a href="url">text</a>` |
| `==...==` | `SIDENOTE` | Label/input/sidenote span structure |
| ordinary characters | `TEXT` | Escaped text |

The lexer emits delimiter tokens even when syntax is unmatched. `Parser` then applies fallback behavior for unmatched emphasis, sidenotes, inline code, or malformed links by preserving marker text where possible.

### HTML rendering

`HTMLRenderer.renderHtml()` wraps every rendered root in a `<section>`. `RendererContext` provides:

- `openTag()` for opening tags and attributes.
- `closeTag()` for non-self-closing tags.
- `text()` for HTML-escaped text.
- `appendHtml()` for already formatted HTML.
- `getFormattedOutput()` which converts newline characters to `<br>`.

Implemented node renderers include:

- `AbstractBlockNode` — generic open/children/close block rendering.
- `AbstractInlineNode` — generic inline wrapper rendering.
- `CodeBlockNode` — `<pre><code>...</code></pre>`.
- `BlockQuoteNode` — `<blockquote>` containing paragraph wrappers.
- `ImageNode` — `<figure><img .../><figcaption>...</figcaption></figure>`.
- `LinkNode` — `<a href="...">...</a>`.
- `SideNoteNode` — checkbox-driven label/input/span markup.
- `TextNode` — escaped text.

### Edge cases and observed behavior

- A heading with more than six hashes is treated as a paragraph.
- A hash sequence not followed by a space is not treated as a heading.
- A quote marker without a following space is not recognized as a quote.
- An image block is flushed immediately after its line because `BlockSplitter` checks `currType == IMAGE`.
- Ordered lists are not implemented, despite the example specification mentioning them.
- Horizontal rules are not represented in `BlockType` and are not implemented.
- Image captions are not parsed by the lexer; `ImageNode` relies on the image tree shape and can fail if malformed input reaches it.
- `HtmlTag.isSelfClosing()` identifies only `IMAGE`; `INPUT` is therefore rendered with an opening tag and no explicit closing tag.
- `SideNoteNode` opens a `<span>` but does not close it in the current implementation.
- HTML attribute values are not escaped in `RendererContext.openTag()`.
- `BlockTypeToHtmlTagMapper` maps headings 4–6 to `HtmlTag.HEADING3`, producing `<h3>` for those levels.
- `MarkdownParser.generateParseTree()` appends to internal lists and does not reset them, so repeated calls duplicate state.
- `BlockSplitter.generateBlocks()` writes every parsed line to standard output.

## Technology Stack

| Technology | Role |
|---|---|
| Java 17 | Language and source/target level declared in `pom.xml` |
| Maven | Build metadata and compiler configuration |
| Maven Compiler Plugin 3.7.0 | Configures Java compilation |
| Java standard library | `Scanner`, collections, regex, records, UUIDs, and string processing |
| HTML | Renderer output format |
| Git/GitHub | Source control and public repository hosting |

`pom.xml` declares group `com.ssmp`, artifact `ssmp`, version `1.0.1`, UTF-8 encoding, and no external dependencies. No database, web framework, HTTP API, container, CI workflow, or deployment manifest is present.

## System Architecture

### Component architecture

```mermaid
flowchart LR
    Input[Markdown string or file] --> Splitter[BlockSplitter]
    Splitter --> Cleaner[BlockCleaner]
    Cleaner --> MarkdownParser[MarkdownParser]
    MarkdownParser --> Lexer[Lexer]
    Lexer --> Parser[Parser]
    Parser --> AST[Renderable block/inline tree]
    AST --> Renderer[HTMLRenderer]
    Renderer --> Context[RendererContext]
    Context --> HTML[HTML string]
```

### Responsibilities

- `BlockSplitter` performs line-oriented block classification and accumulation.
- `BlockCleaner` strips block-level syntax.
- `Lexer` converts inline delimiters and text into `Token` objects.
- `Parser` recursively builds nested inline nodes from token ranges.
- `MarkdownParser` coordinates blocks and creates block-root nodes.
- `BlockNode` and `InlineNode` provide the tree structure.
- Node classes provide semantic rendering behavior.
- `HTMLRenderer` creates the document fragment boundary.
- `RendererContext` centralizes HTML serialization and text escaping.

### Tree model

```mermaid
classDiagram
    class TreeNode {
      <<interface>>
      +getChildren()
      +addChild(TreeNode)
      +print(int)
      +getHTMLTag()
    }
    class RenderableNode {
      <<interface>>
      +render(RendererContext)
    }
    class BlockNode
    class InlineNode
    class AbstractBlockNode
    class AbstractInlineNode
    TreeNode <|-- BlockNode
    TreeNode <|-- InlineNode
    BlockNode <|-- AbstractBlockNode
    InlineNode <|-- AbstractInlineNode
    RenderableNode <|.. AbstractBlockNode
    RenderableNode <|.. AbstractInlineNode
    BlockNode "1" o-- "*" TreeNode
    InlineNode "1" o-- "*" TreeNode
```

## Codebase Structure

```text
ssmp/
├── .gitignore
├── README.md
├── pom.xml
├── src/main/java/com/ssmp/
│   ├── App.java
│   ├── enums/
│   │   ├── BlockType.java
│   │   ├── HtmlTag.java
│   │   └── TokenType.java
│   ├── interfaces/
│   │   ├── RenderableNode.java
│   │   └── TreeNode.java
│   ├── mapper/
│   │   ├── BlockTypeToHtmlTagMapper.java
│   │   ├── InlineNodeFactory.java
│   │   └── TokenTypeToHtmlTagMapper.java
│   ├── model/
│   │   ├── Block.java
│   │   ├── Token.java
│   │   ├── node/
│   │   └── tree/
│   ├── parser/
│   │   ├── BlockCleaner.java
│   │   ├── BlockSplitter.java
│   │   ├── Lexer.java
│   │   ├── MarkdownParser.java
│   │   └── Parser.java
│   └── renderer/
│       ├── HTMLRenderer.java
│       └── RendererContext.java
└── src/main/resources/examples/
    ├── file.md
    └── file.txt
```

### Entry points and core classes

- `App.main(String[] args)` — hard-coded demonstration using `MarkdownParser.fromString()` and `HTMLRenderer`.
- `MarkdownParser.fromString(String)` — public factory for in-memory parsing.
- `MarkdownParser.generateParseTree()` — coordinates block parsing and tree construction.
- `HTMLRenderer.renderHtml()` — public rendering operation.
- `BlockSplitter.generateBlocks()` — block-level scanner.
- `Lexer.tokenize()` — package-private inline scanner.
- `Parser.generateParseTree()` — package-private recursive inline parser.

## Technical Implementation

### Block pipeline

`MarkdownParser.generateParseTree()` first calls `generateCleanBlocks()`. The splitter emits raw `Block` records; the cleaner maps each record to a cleaned record. The parser then handles consecutive list items specially, creating one `UnorderedListNode` with one `ListItem` child per item. Other block types receive a root node selected by a switch expression.

Code blocks bypass `Lexer` and `Parser`: their content is wrapped directly in a `TextNode`. This preserves code characters as text and avoids interpreting Markdown markers inside fenced code.

### Inline parser algorithm

`Parser.parseLimits(root, start, end)` recursively consumes token ranges:

1. Inspect the token at `start`.
2. Dispatch to a construct-specific parser.
3. Locate a closing delimiter with `findClosingTag()`.
4. Create an inline node through `InlineNodeFactory` or directly for links/code.
5. Recursively parse the child range.
6. Continue after the closing delimiter.

For unmatched simple delimiters, `parseSimple()` emits the opening marker as text and continues parsing. For links, `parseLink()` requires a `]` immediately followed by `(` and then a matching `)`.

### Link representation

The lexer emits link text and URL delimiters. `parseLink()` collects URL tokens into a `LinkNode` token whose value is the URL, then recursively parses the bracketed text as the link’s children. This means link nodes use `TokenType.LINK_TEXT_OPEN` as an internal representation while rendering through `TokenTypeToHtmlTagMapper` to obtain `HtmlTag.LINK`.

### Rendering and escaping

Normal text goes through `RendererContext.text()`, which escapes `&`, `<`, and `>`. Renderer-generated tags and `appendHtml()` bypass that escaping. Attributes are concatenated directly in `openTag()`, so URL and other attribute values are not sanitized or escaped.

The renderer is state-light: each `RendererContext` owns a `StringBuilder`, and rendering is synchronous. `BlockQuoteNode` creates temporary contexts for children, concatenates their formatted output using the `‹` separator, and then wraps each resulting segment in `<p>`.

### Sidenotes

`SideNoteNode.render()` generates a random UUID-backed checkbox id (`sn-...`), a label with `for`, an input checkbox, and a `span.sidenote`. This is a UI-oriented rendering choice rather than a general Markdown AST feature. The generated identifier is non-deterministic across renders.

### Mappings

`BlockTypeToHtmlTagMapper` and `TokenTypeToHtmlTagMapper` use `EnumMap` static maps. They centralize semantic HTML selection, but the block mapping contains an implementation defect: `HEADING4`, `HEADING5`, and `HEADING6` all map to `HEADING3`.

## Data and API Design

SSMP has no network API or database. Its in-process API is object-oriented:

```java
MarkdownParser parser = MarkdownParser.fromString(markdown);
parser.generateParseTree();
String html = new HTMLRenderer(parser.getBlockTrees()).renderHtml();
```

### Data models

| Model | Shape | Purpose |
|---|---|---|
| `Block` | `record Block(BlockType type, String content)` | Cleanable block-level input |
| `Token` | `record Token(TokenType type, String value)` | Inline delimiter or text unit |
| `BlockNode` | block type plus mutable child list | Block AST/rendering node |
| `InlineNode` | token plus mutable child list | Inline AST/rendering node |

`BlockType` contains paragraph, six heading levels, code block, image, quote, unordered list, and list item. `TokenType` contains bold, italic, inline code, text, link delimiters, URL delimiters, and sidenotes.

There is no validation schema beyond lexical checks and parser branches. Invalid syntax is generally handled as plain text, but malformed structures can still produce runtime exceptions in specialized renderers.

## End-to-End Workflows

### String to HTML

```mermaid
sequenceDiagram
    participant Caller
    participant MP as MarkdownParser
    participant BS as BlockSplitter
    participant BC as BlockCleaner
    participant L as Lexer
    participant P as Parser
    participant R as HTMLRenderer
    participant C as RendererContext

    Caller->>MP: fromString(markdown)
    Caller->>MP: generateParseTree()
    MP->>BS: generateBlocks()
    BS-->>MP: List<Block>
    MP->>BC: cleanBlock(block)
    BC-->>MP: cleaned Block
    MP->>L: tokenize(block content)
    L-->>MP: List<Token>
    MP->>P: generateParseTree()
    P-->>MP: RenderableNode tree
    Caller->>R: renderHtml()
    R->>C: open section
    R->>C: render each root
    C-->>R: HTML string
    R-->>Caller: section-wrapped HTML
```

### File input

1. Caller constructs `new MarkdownParser(fileName)`.
2. `generateCleanBlocks()` constructs `new BlockSplitter(fileName)`.
3. `BlockSplitter` opens a `Scanner` on the file.
4. Missing files become `RuntimeException("File not found: ...", cause)`.
5. Remaining processing is identical to string input.

### Lists

When `MarkdownParser` encounters a `LIST_ITEM`, it consumes all consecutive list-item blocks, lexes each item independently, creates a `ListItem`, and adds it to one `UnorderedListNode`. The list is then appended as one block root.

## Security, Performance, and Reliability

### Security

- Ordinary text is escaped for `&`, `<`, and `>` in `RendererContext.text()`.
- Raw renderer output can be injected through `appendHtml()`, used by `BlockQuoteNode`.
- HTML attribute values are not escaped, so untrusted URLs, image attributes, and generated attributes should not be treated as safe HTML serialization.
- No URL scheme allowlist, sanitization policy, authentication, authorization, or secret-management layer exists.
- No credentials or secrets are present in the repository.

### Performance

The parser is synchronous and in-memory. Most operations are linear in the input size, but recursive parsing repeatedly scans token ranges in `findClosingTag()`, and quote rendering creates intermediate strings and contexts. There are no benchmarks or stated performance targets.

Potential constraints include:

- Memory proportional to source text, blocks, tokens, and AST nodes.
- Recursive nesting depth limited by the Java call stack.
- Repeated parsing or rendering can accumulate state because parser lists are not reset.
- `Scanner` is simple but not optimized for high-throughput parsing.

### Reliability

Errors are explicit for missing files and unsupported inline factory token types. Other malformed inputs are inconsistently handled: some fall back to text, while image and node-rendering assumptions can trigger index or cast failures. There is no logging framework; block-line debug output uses standard output.

## Testing and Deployment

### Tests

No test source tree is present. `pom.xml` declares no test dependencies or test plugins. The repository therefore has no automated regression coverage for block splitting, tokenization, tree construction, rendering, escaping, or malformed input.

### Build

`pom.xml` configures Java 17 source and target compatibility through `maven-compiler-plugin` version `3.7.0`. There are no runtime dependencies. The source also compiles with the standard JDK compiler because it uses only Java platform classes.

### Demonstration

`App.main()` constructs:

```java
MarkdownParser.fromString("# Hello\nThis is **bold**\n- Item 1\n- Item 2")
```

It generates the parse tree and prints rendered HTML. Because no blank lines separate those lines, the current block splitter keeps them in one block; this makes the demo useful as an executable smoke example but not as a reliable demonstration of independent heading, paragraph, and list output.

### Deployment and operations

There is no packaged executable, HTTP server, Dockerfile, CI workflow, release configuration, logging backend, metrics, or monitoring integration. Deployment would require a consuming application to embed the parser or add a CLI/service wrapper.

## Engineering Decisions and Challenges

### Deliberate decomposition

The project separates block parsing and inline parsing rather than applying a single regular-expression transformation. This makes the AST and renderer extensible: new block or inline nodes can be added alongside mapping and parsing rules.

### Standard-library-only implementation

Using records, enums, collections, regex, `Scanner`, and `UUID` avoids dependency management and keeps the parser easy to run. The trade-off is that syntax handling, validation, escaping, and standards compliance are maintained manually.

### Tree-first rendering

The renderer consumes `RenderableNode` trees, allowing nested constructs such as bold text inside links or sidenotes. This is more expressive than direct replacement, but it requires consistent node shape invariants that specialized renderers currently assume.

### HTML-specific semantics

The output model includes `<figure>`, `<figcaption>`, checkbox sidenotes, and a top-level `<section>`. These choices go beyond minimal Markdown conversion and couple output to a particular HTML presentation style.

### Historical evolution

The repository history records incremental additions including lists, sidenotes, image handling, multiline quotes, links, Maven setup, and a code-block lexing fix. The current source reflects that iterative design, including some unfinished or inconsistent edges.

## Limitations and Future Improvements

The most important improvements are:

1. Define block boundaries more precisely, including line-based headings, paragraphs, and lists.
2. Add focused tests for every supported block and inline construct.
3. Correct heading mappings for levels 4–6.
4. Close the sidenote span and model HTML void elements consistently.
5. Escape attribute values and define a safe URL policy.
6. Validate image AST shape before indexing children.
7. Support ordered lists, horizontal rules, captions, and language-aware code fences only if they are part of the intended scope.
8. Remove unconditional debug printing or replace it with configurable logging.
9. Reset parser state on repeated `generateParseTree()` calls or make parsing objects single-use.
10. Add a public usage README and a packaged API/CLI contract.
11. Add Maven test configuration and CI.
12. Consider an explicit AST validation phase before rendering.

These items are not implemented in the current repository.

## Resume and Interview Preparation

### Resume bullet candidates

- Implemented a dependency-free Java 17 Markdown-to-HTML pipeline with block splitting, inline lexing, recursive parse-tree construction, and semantic rendering.
- Designed an extensible AST using `TreeNode`/`RenderableNode` abstractions, specialized block and inline nodes, and enum-based HTML tag mappings.
- Added support for headings, paragraphs, fenced code blocks, block quotes, images, unordered lists, emphasis, inline code, links, and checkbox-based sidenotes.
- Built a recursive inline parser that resolves delimiter pairs, preserves malformed constructs as text where possible, and nests inline nodes.
- Implemented centralized HTML serialization with text escaping and support for attributes, self-closing images, and formatted newline output.
- Structured the project as a Java 17 Maven artifact with no external runtime dependencies.
- Identified parser correctness and safety boundaries, including malformed image trees, unescaped attributes, heading mapping defects, and state accumulation.

Only claim features as shipped if the current behavior and limitations are acceptable for the role; ordered lists and horizontal rules, for example, are not implemented.

### Key engineering contributions and technologies

- Java 17 records, enums, collections, regex, and UUIDs.
- Maven project configuration.
- Lexer/parser separation.
- Recursive token-range parsing.
- Mutable AST/tree composition.
- Semantic HTML rendering.
- Input validation and malformed-syntax fallback decisions.
- Standard-library-only implementation.

### Likely technical interview questions

1. **Why separate `BlockSplitter`, `Lexer`, and `Parser`?**  
   Block splitting establishes document structure; lexing identifies inline syntax; parsing builds nesting. The separation keeps each stage focused and extensible.
2. **How does the recursive parser handle nested inline content?**  
   `parseLimits()` dispatches on the first token, finds a closing delimiter, recursively parses the child range, then resumes after the close.
3. **How are malformed emphasis and links handled?**  
   Unmatched simple delimiters are emitted as text. Links require adjacent `](` and a closing URL delimiter; otherwise the opening bracket is preserved as text.
4. **Why bypass lexing for code blocks?**  
   Markdown markers inside fenced code should remain code content, not become emphasis or link nodes.
5. **What are the current block-boundary assumptions?**  
   Blank lines delimit blocks. Once a block starts, later nonblank lines do not independently change its type.
6. **How is HTML escaping implemented, and what remains unsafe?**  
   Text escapes ampersand and angle brackets. Attributes are concatenated without escaping, and `appendHtml()` deliberately bypasses escaping.
7. **How would you fix heading rendering for levels 4–6?**  
   Map each `BlockType.HEADINGn` to its matching `HtmlTag.HEADINGn` and add regression tests.
8. **What is the AST representation of a link?**  
   The URL is stored in a `LinkNode` token while the bracketed label is represented by child nodes.
9. **What happens when parsing the same `MarkdownParser` twice?**  
   Existing block and tree lists are not cleared, so results accumulate; state reset or single-use enforcement would resolve it.
10. **How would you productionize the project?**  
    Add a documented API/CLI, robust grammar and validation, tests/fuzzing, safe attribute/URL handling, logging, CI, and packaging.

### Project explanation

**30 seconds:** SSMP is a Java 17, standard-library-only Markdown subset parser. It splits input into blocks, cleans block markers, lexes inline syntax, builds a renderable tree, and emits section-wrapped HTML. The code is organized into `BlockSplitter`, `BlockCleaner`, `Lexer`, `Parser`, AST nodes, and `HTMLRenderer`.

**2 minutes:** SSMP converts constrained Markdown-like input into HTML through a staged pipeline. `BlockSplitter` reads a file or string line by line and recognizes headings, quotes, images, fenced code, list items, and paragraphs. `BlockCleaner` removes block markers. Each non-code block is tokenized by `Lexer` and recursively parsed by `Parser` into block and inline nodes. `HTMLRenderer` traverses those nodes through `RendererContext`, escaping ordinary text and generating semantic HTML for emphasis, links, images, code, quotes, lists, and sidenotes. The main engineering trade-off is a clear, dependency-free architecture versus incomplete Markdown coverage and manually maintained HTML safety; the current code also has known edge cases such as blank-line-dependent block boundaries, incorrect h4–h6 mappings, and unescaped attributes.
