# Project Name: ste-fx-components (ActionTitledPane domain)
**Version:** 0.1.0

## Overall Description

The library grows from a single radial menu into a container of reusable JavaFX components, and is renamed from `fx-radial-menu` to `ste-fx-components`.

**Rename** — the Maven artifact and the project name change. The `groupId`, the version and the `ste.fx.control` packages stay, so consumers only change the dependency.

**ActionTitledPane** — a `TitledPane` with action nodes in its title, in the package `ste.fx.control.actiontitledpane`.
- `actions()` returns the `ObservableList<Node>` shown in the title. A public `getActions()` alias returns the same list, so FXML can declare `<actions>`.
- `setText()` and `getText()` behave as in `TitledPane`.
- The title takes the free space and the actions sit on the right, in list order. A long title is truncated and the actions stay visible.
- The component lays out the title. The look of the actions is up to the consumer.
- The title's `graphic` and `contentDisplay` are used by the component and are not available to consumers.

**Dependencies** — `javafx-controls` becomes a required dependency. AtlantaFX stays optional.

## In-Scope Capabilities

* **library**:
  - [ ] Rename the artifact and project to `ste-fx-components`.
  - [ ] Update the README and the project overview to present a component library.
  - [ ] Make `javafx-controls` a required dependency.

* **action-titled-pane**:
  - [ ] Provide `ActionTitledPane` with `actions()`.
  - [ ] Allow actions to be declared in FXML through `getActions()`.
  - [ ] Show added and removed actions at once.
  - [ ] Keep the actions right-aligned and visible when the pane is resized, without the pane growing on its own.
  - [ ] Truncate a title that does not fit.
  - [ ] Clicking an action does not expand or collapse the pane.
  - [ ] Ship the stylesheet the title layout needs.

* **demo**:
  - [ ] Show an `ActionTitledPane` with an action in the demo application.

## Out-of-Scope / Future Enhancements
* Built-in actions such as Copy: consumers provide their own nodes.
* Styling the action nodes.
* Overflow handling when the actions are wider than the pane.
* A custom graphic in the title besides the actions.
* Changes to `RadialMenu`.
* Publishing or distribution workflows.

## Technical Context & Infrastructure
* **Development Toolchain**: Java 21, JavaFX 21, Maven, JUnit 5, AssertJ, Monocle headless tests, TDD workflow.
* **Target Systems/Platforms**: JavaFX desktop applications.
* **Project Reference Docs**:
  - Coding Standard: `uzz/project/coding_standard.md`
  - Development Framework: `uzz/project/development_framework.md`

### Keywords
- scope
- javafx
- titled-pane
- actions
- action-titled-pane
- ste-fx-components
- rename
