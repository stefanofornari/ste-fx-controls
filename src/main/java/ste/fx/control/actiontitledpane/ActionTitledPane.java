/*
 * Copyright 2026 the original author or authors from the ste-fx-controls project (https://github.com/stefanofornari/ste-fx-controls)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ste.fx.control.actiontitledpane;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * A {@link TitledPane} with action nodes on the right of its title.
 *
 * <p>The title text is set with {@link #setText(String)} as usual; the actions
 * are added to {@link #actions()}. Mouse events on the actions do not expand or
 * collapse the pane. The component uses the {@code graphic} and
 * {@code contentDisplay} properties to lay out the title, so they must not be
 * changed. The look of the actions is up to the caller.</p>
 */
public class ActionTitledPane extends TitledPane {

    private final Label title = new Label();
    private final HBox actionsBox = new HBox();
    private final HBox header = new HBox(title, actionsBox);

    /**
     * Creates an empty pane.
     */
    public ActionTitledPane() {
        getStyleClass().add("action-titled-pane");
        header.getStyleClass().add("title-header");
        title.getStyleClass().add("title-label");
        actionsBox.getStyleClass().add("title-actions");

        // the title gives up space first, the actions never shrink
        title.textProperty().bind(textProperty());
        title.setMinWidth(0);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);
        actionsBox.setMinWidth(Region.USE_PREF_SIZE);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMinWidth(0);

        // stop here, or the title would take them as a request to toggle
        actionsBox.addEventHandler(MouseEvent.MOUSE_PRESSED, MouseEvent::consume);
        actionsBox.addEventHandler(MouseEvent.MOUSE_RELEASED, MouseEvent::consume);
        actionsBox.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);

        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        setGraphic(header);
    }

    /**
     * Returns the nodes shown on the right of the title, in order.
     *
     * @return the nodes shown on the right of the title, in order
     */
    public ObservableList<Node> actions() {
        return actionsBox.getChildren();
    }

    /**
     * Alias of {@link #actions()}, needed by {@code FXMLLoader} to support
     * {@code <actions>}.
     *
     * @return the same list as {@link #actions()}
     */
    public ObservableList<Node> getActions() {
        return actions();
    }

    @Override
    public String getUserAgentStylesheet() {
        return ActionTitledPane.class.getResource("action-titled-pane.css").toExternalForm();
    }

    @Override
    protected void layoutChildren() {
        fitHeader();
        super.layoutChildren();
    }

    /*
     * The header spans the title bar, so that the actions end up on its right.
     * Its width follows the pane, while the preferred width of the pane is
     * computed from the natural width of the title and the actions: depending
     * on the header width instead would make the pane grow without limit.
     */
    private void fitHeader() {
        final double width = getWidth() - titleBarDecorations();
        if (width > 0 && header.getPrefWidth() != width) {
            header.setPrefWidth(width);
        }
    }

    // the horizontal space of the title bar which is not available to the header
    private double titleBarDecorations() {
        double space = 0;
        if (lookup(".title") instanceof Region titleBar) {
            space += titleBar.getInsets().getLeft() + titleBar.getInsets().getRight();
            if (titleBar.lookup(".arrow-button") instanceof Region arrow && arrow.isVisible()) {
                space += arrow.prefWidth(-1);
            }
        }
        return space;
    }

    @Override
    protected double computePrefWidth(final double height) {
        final Node content = getContent();
        final double contentWidth = (content == null) ? 0 : content.prefWidth(-1);
        final double titleWidth = titleBarDecorations() + title.prefWidth(-1) + actionsBox.prefWidth(-1);
        return snappedLeftInset() + Math.max(titleWidth, contentWidth) + snappedRightInset();
    }

    @Override
    protected double computeMinWidth(final double height) {
        final Node content = getContent();
        final double contentWidth = (content == null) ? 0 : content.minWidth(-1);
        final double titleWidth = titleBarDecorations() + actionsBox.prefWidth(-1);
        return snappedLeftInset() + Math.max(titleWidth, contentWidth) + snappedRightInset();
    }
}
