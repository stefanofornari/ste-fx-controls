# action-titled-pane/US-000009 — Notes

## Design
- The title is a header (title label + actions box) set as the pane's `graphic`, with `GRAPHIC_ONLY`.
- The header width follows the pane in `layoutChildren()`. The pane's preferred and minimum widths are computed from the natural widths of title and actions, not from the header, so there is no feedback loop.
- The actions box consumes mouse events, so that nodes which do not consume them (not a `Button`) do not toggle the pane.

## Testing
- A title bar toggles only a focused pane, so click tests show a stage and wait for the focus; otherwise they pass whatever the component does.

### Keywords
- action-titled-pane
- layout
- testing
