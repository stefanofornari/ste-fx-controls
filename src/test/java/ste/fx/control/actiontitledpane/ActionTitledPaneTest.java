/*
 * Copyright 2026 the original author or authors from the ste-fx-components project (https://github.com/stefanofornari/fx-radial-menu)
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.Assertions.within;

class ActionTitledPaneTest {

    private static final double WIDTH = 400;

    private final Button copy = new Button("Copy");
    private final Button other = new Button("Other");

    @BeforeAll
    static void startToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException alreadyRunning) {
        }
        Platform.setImplicitExit(false);
    }

    private final List<Stage> stages = new ArrayList<>();

    @AfterEach
    void closeStages() throws Exception {
        onFx(() -> {
            stages.forEach(Stage::close);
            return null;
        });
    }

    private static <T> T onFx(Callable<T> task) throws Exception {
        FutureTask<T> future = new FutureTask<>(task);
        Platform.runLater(future);
        return future.get();
    }

    private ActionTitledPane shown(String title, Node... actions) {
        ActionTitledPane pane = new ActionTitledPane();
        pane.setText(title);
        pane.setContent(new Label("content"));
        pane.setAnimated(false);
        pane.actions().addAll(actions);
        VBox root = new VBox(pane);
        // shown and focused: a title bar toggles only a focused pane
        Stage stage = new Stage();
        stage.setScene(new Scene(root, 1000, 300));
        stage.show();
        stages.add(stage);
        pane.requestFocus();
        resize(pane, WIDTH);
        return pane;
    }

    private static void resize(ActionTitledPane pane, double width) {
        VBox root = (VBox) pane.getParent();
        pane.setMaxWidth(width);
        pane.setPrefWidth(width);
        root.setFillWidth(false);
        // a few pulses, so that any feedback between header and pane shows up
        for (int i = 0; i < 4; i++) {
            root.applyCss();
            root.layout();
        }
    }

    private static Bounds inPane(ActionTitledPane pane, Node node) {
        return pane.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
    }

    private static Label titleLabel(ActionTitledPane pane) {
        return (Label) pane.lookup(".title-label");
    }

    private static void click(Node node) {
        for (var type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
            Event.fireEvent(node, new MouseEvent(type, 2, 2, 2, 2, MouseButton.PRIMARY, 1,
                false, false, false, false, type == MouseEvent.MOUSE_PRESSED, false, false, false, false, true, null));
        }
    }

    @Test
    void actions_are_on_the_right_of_the_title_in_list_order() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("Title", copy, other);

            then(titleLabel(pane).getText()).isEqualTo("Title");
            then(inPane(pane, titleLabel(pane)).getMinX()).isLessThan(inPane(pane, copy).getMinX());
            then(inPane(pane, copy).getMaxX()).isLessThanOrEqualTo(inPane(pane, other).getMinX());
            then(inPane(pane, other).getMaxX()).isBetween(WIDTH - 20, WIDTH);
            return null;
        });
    }

    /**
     * Shows a pane and waits until it has the keyboard focus, which a title bar
     * requires to toggle: without it, no click could ever collapse the pane.
     */
    private ActionTitledPane focused(boolean expanded, Node... actions) throws Exception {
        ActionTitledPane pane = onFx(() -> {
            ActionTitledPane p = shown("Title", actions);
            p.setExpanded(expanded);
            return p;
        });
        for (int i = 0; i < 100; i++) {
            if (onFx(() -> {
                pane.requestFocus();
                return pane.isFocused();
            })) {
                return pane;
            }
            Thread.sleep(50);
        }
        throw new AssertionError("the pane never got the focus");
    }

    @Test
    void clicking_an_action_fires_it_and_leaves_a_collapsed_pane_collapsed() throws Exception {
        AtomicInteger fired = new AtomicInteger();
        copy.setOnMouseClicked(e -> fired.incrementAndGet());
        ActionTitledPane pane = focused(false, copy);

        onFx(() -> {
            click(copy);

            then(fired.get()).isEqualTo(1);
            then(pane.isExpanded()).isFalse();
            return null;
        });
    }

    @Test
    void clicking_a_non_button_action_leaves_an_expanded_pane_expanded() throws Exception {
        Region icon = new Region();
        icon.setMinSize(16, 16);
        ActionTitledPane pane = focused(true, icon);

        onFx(() -> {
            click(icon);

            then(pane.isExpanded()).isTrue();
            return null;
        });
    }

    @Test
    void clicking_the_title_still_toggles_the_pane() throws Exception {
        ActionTitledPane pane = focused(true, copy);

        onFx(() -> {
            click(titleLabel(pane));

            then(pane.isExpanded()).isFalse();
            return null;
        });
    }

    @Test
    void an_added_action_is_shown_and_usable() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("Title", copy);
            pane.setExpanded(false);
            AtomicInteger fired = new AtomicInteger();
            other.setOnAction(e -> fired.incrementAndGet());

            pane.actions().add(other);
            resize(pane, WIDTH);
            other.fire();

            then(inPane(pane, copy).getMaxX()).isLessThanOrEqualTo(inPane(pane, other).getMinX());
            then(inPane(pane, other).getMaxX()).isBetween(WIDTH - 20, WIDTH);
            then(fired.get()).isEqualTo(1);
            then(pane.isExpanded()).isFalse();
            return null;
        });
    }

    @Test
    void a_removed_action_disappears_and_the_other_stays_on_the_right() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("Title", copy, other);

            pane.actions().remove(other);
            resize(pane, WIDTH);

            then(other.getScene()).isNull();
            then(inPane(pane, copy).getMaxX()).isBetween(WIDTH - 20, WIDTH);
            then(pane.isExpanded()).isTrue();
            return null;
        });
    }

    @Test
    void removing_the_last_action_leaves_the_title() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("Title", copy);

            pane.actions().clear();
            resize(pane, WIDTH);

            then(copy.getScene()).isNull();
            then(titleLabel(pane).getText()).isEqualTo("Title");
            return null;
        });
    }

    @Test
    void the_action_follows_the_right_edge_and_the_pane_does_not_grow() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("Title", copy);
            pane.setPrefWidth(Region.USE_COMPUTED_SIZE);
            double natural = pane.prefWidth(-1);

            for (double width : new double[] {700, 250}) {
                resize(pane, width);
                then(pane.getWidth()).isCloseTo(width, within(0.5));
                then(inPane(pane, copy).getMaxX()).isBetween(width - 20, width);
            }
            pane.setPrefWidth(Region.USE_COMPUTED_SIZE);
            pane.requestLayout();
            then(pane.prefWidth(-1)).isCloseTo(natural, within(1.0));
            return null;
        });
    }

    @Test
    void a_long_title_is_truncated_and_the_actions_stay_visible() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = shown("A very long title ".repeat(20), copy, other);

            Label label = titleLabel(pane);
            then(label.getWidth()).isLessThan(label.prefWidth(-1));
            then(copy.getWidth()).isGreaterThanOrEqualTo(copy.prefWidth(-1) - 0.5);
            then(other.getWidth()).isGreaterThanOrEqualTo(other.prefWidth(-1) - 0.5);
            then(inPane(pane, other).getMaxX()).isLessThanOrEqualTo(WIDTH);
            return null;
        });
    }

    @Test
    void actions_can_be_declared_in_fxml() throws Exception {
        onFx(() -> {
            ActionTitledPane pane = FXMLLoader.load(getClass().getResource("actions.fxml"));

            then(pane.actions()).hasSize(1);
            then(((Button) pane.actions().get(0)).getText()).isEqualTo("Copy");
            then(pane.getActions()).isSameAs(pane.actions());
            return null;
        });
    }
}
