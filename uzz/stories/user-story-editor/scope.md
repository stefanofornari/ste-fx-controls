# Project Name: ste-fx-controls (UserStoryEditor domain)
**Version:** 0.1.0

## Overall Description

`UserStoryEditor` is a JavaFX control to edit a user story in the Uzzo story format. It is added to the scene like any other control, from Java or FXML, and serves a user writing a story or reviewing one proposed to them, for example by an LLM.

It lives in the package `ste.fx.controls.userstory`, together with its model (`UserStory`, `UserStoryStatus`) and the markdown conversion (`UserStoryMarkdown`, `UserStoryParseException`).

**Model** — `UserStory` holds ID, domain, title, role, want, so-that, status, dependencies, technical context, notes, acceptance scenarios, references and keywords as JavaFX properties and lists. It renders to markdown and parses back to an equal story.

**The control and its client talk through properties.** The client sets the `story` property and observes it; the story is updated as the user types. `domainEditable` says whether the user can change the domain. Public JavaFX-style accessors make the properties usable from FXML.

**Editing** — structured fields for the header, a status list, dependencies, technical context, notes and a list of Gherkin scenarios. A raw-markdown tab shows and edits the same story as plain text, in sync with the fields, and can preview it. Unsaved changes are indicated and the editor can be read-only.

**No files** — the control does not read or write files. The client reads and writes the text, converts it with the model and handles parse and I/O errors.

**Styling** — layout in FXML; the control relies on an AtlantaFX theme set by the application.

**Demo** — the demo application has a button that opens a sample story in the editor, with a **Read-only** checkbox that switches the `readOnly` property while the story is shown.

**Host example** — the README shows how to embed the editor in an application, from Java and FXML, including reading and writing the story file and setting the theme. The demo's source is the runnable version.

**Dependencies** — `javafx-controls`, `javafx-fxml`, `atlantafx-base`, `ikonli-javafx`, `ikonli-feather-pack` and `lazyjava-core`.

## In-Scope Capabilities

* **user-story-editor**:
  - [ ] `UserStory` model with JavaFX properties and markdown round trip.
  - [ ] `UserStoryEditor` control with `story`, `domainEditable` and `readOnly` properties, usable from Java and FXML.
  - [ ] Structured fields for ID, domain, title, role, want, so-that and status.
  - [ ] Edit dependencies.
  - [ ] Add, delete, undo, reorder and edit Gherkin scenarios.
  - [ ] Edit technical context and notes.
  - [ ] Raw-markdown tab in sync with the fields.
  - [ ] Markdown preview.
  - [ ] Unsaved-changes indication.
  - [ ] Read-only mode.
  - [ ] Document the interface and its use in the README.

* **demo**:
  - [ ] A button that opens a sample story in a `UserStoryEditor`.
  - [ ] A **Read-only** checkbox next to the editor.
  - [ ] An example of embedding the editor in a host application.

## Out-of-Scope / Future Enhancements
* Reading and writing story files, story search, ID generation and `index.md` maintenance: left to the application.
* Constraining dependencies to existing stories (deferred).
* Rich-text editing and syntax highlighting.
* Per-field accept or reject of a proposed story.
* Validation against INVEST or Gherkin semantics: only the structure is parsed.
* Undo/redo, spell checking, localization.
* A separate module for the editor.

## Technical Context & Infrastructure
* **Development Toolchain**: Java 21, JavaFX 21, AtlantaFX, Ikonli, lazyjava, Maven, JUnit 5, AssertJ, Monocle headless tests, TDD workflow.
* **Target Systems/Platforms**: JavaFX desktop applications.
* **Project Reference Docs**:
  - Coding Standard: `uzz/project/coding_standard.md`
  - Development Framework: `uzz/project/development_framework.md`

### Keywords
- scope
- javafx
- user-story-editor
- javafx-properties
- ste-fx-controls
