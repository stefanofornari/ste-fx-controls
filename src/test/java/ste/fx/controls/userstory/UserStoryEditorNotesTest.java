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

import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.assertj.core.api.BDDAssertions.then;

class UserStoryEditorNotesTest extends ApplicationTest {

    private UserStoryEditor editor;

    @Override
    public void start(final Stage stage) {
        editor = new UserStoryEditor();
        stage.setScene(new Scene(editor, 700, 600));
        stage.show();
    }

    private void show(final UserStory story) {
        interact(() -> editor.story(story));
        interact(() -> ((javafx.scene.control.TabPane) lookup("#tabs").query()).getSelectionModel().select(2));
        WaitForAsyncUtils.waitForFxEvents();
    }

    private TextArea area(final String id) {
        return lookup(id).queryAs(TextArea.class);
    }

    @Test
    void sections_are_in_separate_tabs() {
        then(lookup(".tab").queryAll()).hasSize(3);
    }

    @Test
    void shows_technical_context_and_notes() {
        final UserStory story = new UserStory();
        story.technicalContext("JavaFX\n\nTestFX");
        story.notes("1. first");

        show(story);

        then(area("#technicalContextArea").getText()).isEqualTo("JavaFX\n\nTestFX");
        then(area("#notesArea").getText()).isEqualTo("1. first");
    }

    @Test
    void multi_line_typing_updates_the_model() {
        final UserStory story = new UserStory();
        show(story);

        clickOn("#notesArea").write("one").type(javafx.scene.input.KeyCode.ENTER).write("two");

        then(story.notes()).isEqualTo("one\ntwo");
    }

    @Test
    void empty_notes_are_editable() {
        show(new UserStory());

        then(area("#notesArea").getText()).isEmpty();
        then(area("#notesArea").isEditable()).isTrue();
        then(area("#notesArea").isDisabled()).isFalse();
    }
}
