# Project Overview

## Identity

- **Name**: ste-fx-components
- **Version**: 0.0.0-SNAPSHOT
- **Summary**: Reusable JavaFX components for desktop applications: a radial menu and a titled pane with actions in its title.

## Team & Roles

| Person | Role | Responsibilities |
|--------|------|------------------|
| [TBD] | [TBD] | [TBD] |

## Timeline

- **Start**: [TBD]
- **Milestones**:
  - [TBD] — [TBD]

## Repositories

- [TBD]([TBD]) — [TBD]

## Architecture

`ActionTitledPane` is a `TitledPane` whose title is a header of its own, holding the title text and the action nodes.

### RadialMenu

The current implementation creates a centered JavaFX pane, renders wedge-shaped `RingSegmentWedge` nodes around a circular hub, and updates the center label when a segment is selected. The menu geometry is built from JavaFX path primitives, while hover and press states change the segment colors to provide interactive feedback. The design is focused on a reusable radial-menu element that can be embedded into a larger JavaFX application. The default styling is intended to align with the AtlantaFX design system and theme tokens so the control looks consistent with modern JavaFX applications.

### Keywords
- project
- overview
- team
- timeline
- repositories
- architecture
- javafx
- radial-menu
- action-titled-pane
