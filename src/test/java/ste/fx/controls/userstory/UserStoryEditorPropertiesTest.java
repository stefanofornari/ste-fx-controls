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
package ste.fx.controls.userstory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.assertj.core.api.BDDAssertions.then;

class UserStoryEditorPropertiesTest extends ApplicationTest {

    private static final String[] TEXT_FIELDS = {
        "#idField", "#domainField", "#titleField", "#roleField", "#wantArea", "#soThatArea",
        "#dependenciesField", "#technicalContextArea", "#notesArea"
    };

    private UserStoryEditor editor;

    @Override
    public void start(final Stage stage) {
        editor = new UserStoryEditor();
        stage.setScene(new Scene(editor, 700, 600));
        stage.show();
    }

    private void fx(final Runnable action) {
        interact(action);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private UserStory show() {
        final UserStory story = new UserStory();
        story.title("A title");
        story.scenarios().setAll("Scenario: A\n  Given x", "Scenario: B\n  Given y");
        fx(() -> editor.story(story));
        fx(() -> lookup("#tabs").queryAs(TabPane.class).getSelectionModel().select(1));
        return story;
    }

    private TextInputControl field(final String id) {
        return lookup(id).queryAs(TextInputControl.class);
    }

    private TitledPane pane(final int index) {
        return lookup(".scenario-pane").queryAllAs(TitledPane.class).stream().toList().get(index);
    }

    private Button button(final int index, final String styleClass) {
        return (Button) pane(index).lookup("." + styleClass);
    }

    @Test
    void story_follows_a_property_of_the_application() {
        final SimpleObjectProperty<UserStory> selected = new SimpleObjectProperty<>();
        fx(() -> editor.storyProperty().bind(selected));

        final UserStory story = new UserStory();
        story.title("Bound");
        fx(() -> selected.set(story));

        then(editor.getStory()).isSameAs(story);
        then(field("#titleField").getText()).isEqualTo("Bound");
    }

    @Test
    void domain_is_editable_unless_the_application_fixes_it() {
        show();
        then(editor.domainEditable()).isTrue();
        then(field("#domainField").isEditable()).isTrue();

        fx(() -> editor.domainEditable(false));

        then(field("#domainField").isEditable()).isFalse();
        then(field("#titleField").isEditable()).isTrue();
    }

    @Test
    void fixed_domain_stays_fixed_when_the_story_changes() {
        fx(() -> editor.domainEditable(false));

        show();

        then(field("#domainField").isEditable()).isFalse();
    }

    @Test
    void read_only_editor_cannot_change_the_story() {
        show();

        fx(() -> editor.readOnly(true));

        for (final String id : TEXT_FIELDS) {
            then(field(id).isEditable()).as(id).isFalse();
            then(field(id).isDisabled()).as(id).isFalse();
        }
        then(lookup("#statusBox").queryAs(ComboBox.class).isDisabled()).isTrue();
        then(lookup("#addScenarioButton").queryAs(Button.class).isDisabled()).isTrue();
        then(button(0, "scenario-delete-button").isDisabled()).isTrue();
        then(button(0, "scenario-up-button").isDisabled()).isTrue();
        then(((TextArea) pane(0).getContent()).isEditable()).isFalse();
    }

    @Test
    void read_only_editor_becomes_editable_again() {
        show();
        fx(() -> editor.readOnly(true));

        fx(() -> editor.readOnly(false));

        for (final String id : TEXT_FIELDS) {
            then(field(id).isEditable()).as(id).isTrue();
        }
        then(lookup("#statusBox").queryAs(ComboBox.class).isDisabled()).isFalse();
        then(lookup("#addScenarioButton").queryAs(Button.class).isDisabled()).isFalse();
        then(button(0, "scenario-delete-button").isDisabled()).isFalse();
        then(((TextArea) pane(0).getContent()).isEditable()).isTrue();
    }

    @Test
    void leaving_read_only_mode_keeps_a_fixed_domain_fixed() {
        show();
        fx(() -> editor.domainEditable(false));
        fx(() -> editor.readOnly(true));

        fx(() -> editor.readOnly(false));

        then(field("#domainField").isEditable()).isFalse();
    }

    @Test
    void read_only_editor_shows_changes_made_by_the_application() {
        final UserStory story = show();
        fx(() -> editor.readOnly(true));

        fx(() -> story.title("Changed"));
        fx(() -> story.scenarios().add("Scenario: C"));

        then(field("#titleField").getText()).isEqualTo("Changed");
        then(lookup(".scenario-pane").queryAllAs(TitledPane.class)).hasSize(3);
        then(((TextArea) pane(2).getContent()).isEditable()).isFalse();
    }

    @Test
    void deleted_scenario_cannot_be_restored_or_edited_in_read_only_mode() {
        show();
        fx(() -> button(0, "scenario-delete-button").fire());

        fx(() -> editor.readOnly(true));

        then(button(0, "scenario-undo-button").isDisabled()).isTrue();

        fx(() -> editor.readOnly(false));

        then(button(0, "scenario-undo-button").isDisabled()).isFalse();
        then(((TextArea) pane(0).getContent()).isEditable()).isFalse();
    }

    @Test
    void read_only_follows_a_property_of_the_application() {
        show();
        final SimpleBooleanProperty review = new SimpleBooleanProperty();
        fx(() -> editor.readOnlyProperty().bind(review));

        fx(() -> review.set(true));

        then(editor.isReadOnly()).isTrue();
        then(field("#titleField").isEditable()).isFalse();
    }

    @Test
    void editor_can_be_declared_in_fxml() throws IOException {
        final String fxml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <?import ste.fx.controls.userstory.UserStoryEditor?>
            <UserStoryEditor readOnly="true" domainEditable="false"/>
            """;
        final UserStoryEditor[] loaded = new UserStoryEditor[1];

        fx(() -> {
            try {
                loaded[0] = new FXMLLoader().load(
                    new ByteArrayInputStream(fxml.getBytes(StandardCharsets.UTF_8)));
            } catch (final IOException x) {
                throw new java.io.UncheckedIOException(x);
            }
        });

        then(loaded[0].readOnly()).isTrue();
        then(loaded[0].domainEditable()).isFalse();
    }
}
