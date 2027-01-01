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
package ste.fx.control.userstory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import atlantafx.base.theme.Styles;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * A JavaFX control to view and edit a {@link UserStory}.
 *
 * <p>It is added to a scene like any other node, in Java or in FXML, and talks to
 * the application only through its properties:
 * <ul>
 * <li>{@link #storyProperty() story}: the edited story. Setting it refreshes the
 * UI and editing the UI updates the story. With no story the fields are empty and
 * disabled.</li>
 * <li>{@link #domainEditableProperty() domainEditable}: whether the user can
 * change the domain of the story.</li>
 * <li>{@link #readOnlyProperty() readOnly}: shows the story without letting the
 * user change it.</li>
 * </ul>
 * The control does not read or write files. Styling comes from the application's
 * AtlantaFX theme plus a small stylesheet for the scenario panes.
 */
public class UserStoryEditor extends VBox {

    // Room left in a scenario header for the expand arrow, borders and padding.
    private static final double HEADER_MARGIN = 60;
    private static final String SCENARIO_TEMPLATE =
        "Scenario: New scenario\n  Given \n  When \n  Then ";

    private final ObjectProperty<UserStory> story = new SimpleObjectProperty<>();
    private final BooleanProperty domainEditable = new SimpleBooleanProperty(this, "domainEditable", true);
    private final BooleanProperty readOnly = new SimpleBooleanProperty(this, "readOnly", false);
    // Tracked here because UserStory equality is content-based, so change listeners
    // would skip replacing a story with an equal one.
    private UserStory bound;
    private boolean syncingDependencies;
    private final ListChangeListener<String> dependenciesListener =
        change -> syncDependencyText(change.getList());
    private boolean editingScenario;
    private final ListChangeListener<String> scenariosListener = change -> {
        if (!editingScenario) {
            loadRows();
            rebuildScenarios();
        }
    };
    // The rows shown, including the ones flagged as deleted. The story only holds the
    // others, so deleted rows are never saved but can still be restored.
    private final List<ScenarioRow> rows = new ArrayList<>();

    private static final class ScenarioRow {
        private String text;
        private boolean expanded;
        private boolean deleted;

        private ScenarioRow(final String text, final boolean expanded) {
            this.text = text;
            this.expanded = expanded;
        }
    }

    /** FXML-injected {@code headerForm}. */
    @FXML
    protected GridPane headerForm;
    /** FXML-injected {@code idField}. */
    @FXML
    protected TextField idField;
    /** FXML-injected {@code domainField}. */
    @FXML
    protected TextField domainField;
    /** FXML-injected {@code titleField}. */
    @FXML
    protected TextField titleField;
    /** FXML-injected {@code roleField}. */
    @FXML
    protected TextField roleField;
    /** FXML-injected {@code wantArea}. */
    @FXML
    protected TextArea wantArea;
    /** FXML-injected {@code soThatArea}. */
    @FXML
    protected TextArea soThatArea;
    /** FXML-injected {@code statusBox}. */
    @FXML
    protected ComboBox<UserStoryStatus> statusBox;
    /** FXML-injected {@code dependenciesField}. */
    @FXML
    protected TextField dependenciesField;
    /** FXML-injected {@code criteriaTab}. */
    @FXML
    protected Tab criteriaTab;
    /** FXML-injected {@code criteriaForm}. */
    @FXML
    protected VBox criteriaForm;
    /** FXML-injected {@code notesForm}. */
    @FXML
    protected VBox notesForm;
    /** FXML-injected {@code notesArea}. */
    @FXML
    protected TextArea notesArea;
    /** FXML-injected {@code scenarioScroll}. */
    @FXML
    protected ScrollPane scenarioScroll;
    /** FXML-injected {@code scenarioBox}. */
    @FXML
    protected VBox scenarioBox;
    /** FXML-injected {@code addScenarioButton}. */
    @FXML
    protected Button addScenarioButton;

    /** Creates an editor with no story. */
    public UserStoryEditor() {
        final FXMLLoader loader = new FXMLLoader(UserStoryEditor.class.getResource("UserStoryEditor.fxml"));
        loader.setClassLoader(UserStoryEditor.class.getClassLoader());
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (final IOException x) {
            throw new UncheckedIOException(x);
        }

        getStylesheets().add(UserStoryEditor.class.getResource("UserStoryEditor.css").toExternalForm());
        statusBox.getItems().setAll(UserStoryStatus.values());
        initializeDependencies();
        initializeScenarios();
        story.addListener(observable -> {
            final UserStory newStory = story.get();
            final UserStory oldStory = bound;
            bound = newStory;
            rebind(oldStory, newStory);
        });
        rebind(null, null);
        initializeReadOnly();
    }

    /**
     * Returns the edited story.
     *
     * @return the edited story, or {@code null}
     */
    public UserStory story() { return story.get(); }

    /**
     * Sets the story to edit.
     *
     * @param value the story to edit, or {@code null} to clear the editor
     */
    public void story(final UserStory value) { story.set(value); }

    /**
     * The edited story.
     *
     * @return the property holding the edited story
     */
    public ObjectProperty<UserStory> storyProperty() { return story; }

    /**
     * Same as {@link #story()}, for FXML and property tools.
     *
     * @return the edited story, or {@code null}
     */
    public UserStory getStory() { return story(); }

    /**
     * Same as {@link #story(UserStory)}, for FXML and property tools.
     *
     * @param value the story to edit, or {@code null}
     */
    public void setStory(final UserStory value) { story(value); }

    /**
     * Returns whether the user can change the domain field.
     *
     * @return whether the domain is editable, {@code true} by default
     */
    public boolean domainEditable() { return domainEditable.get(); }

    /**
     * Sets whether the user can change the domain field.
     *
     * @param value whether the domain is editable
     */
    public void domainEditable(final boolean value) { domainEditable.set(value); }

    /**
     * Whether the user can change the domain field.
     *
     * @return the domain editable property
     */
    public BooleanProperty domainEditableProperty() { return domainEditable; }

    /**
     * Same as {@link #domainEditable()}, for FXML.
     *
     * @return whether the domain is editable
     */
    public boolean isDomainEditable() { return domainEditable(); }

    /**
     * Same as {@link #domainEditable(boolean)}, for FXML.
     *
     * @param value whether the domain is editable
     */
    public void setDomainEditable(final boolean value) { domainEditable(value); }

    /**
     * Returns whether the editor is read-only.
     *
     * @return whether the editor is read-only, {@code false} by default
     */
    public boolean readOnly() { return readOnly.get(); }

    /**
     * Sets whether the user can only look at the story.
     *
     * @param value {@code true} for read-only
     */
    public void readOnly(final boolean value) { readOnly.set(value); }

    /**
     * Whether the editor is read-only.
     *
     * @return the read-only property
     */
    public BooleanProperty readOnlyProperty() { return readOnly; }

    /**
     * Same as {@link #readOnly()}, for FXML.
     *
     * @return whether the editor is read-only
     */
    public boolean isReadOnly() { return readOnly(); }

    /**
     * Same as {@link #readOnly(boolean)}, for FXML.
     *
     * @param value {@code true} for read-only
     */
    public void setReadOnly(final boolean value) { readOnly(value); }

    // Text stays selectable in read-only mode, so fields are made non-editable
    // rather than disabled. A combo box has no such mode and is disabled.
    private void initializeReadOnly() {
        final var editable = readOnly.not();
        List.of(idField, titleField, roleField, wantArea, soThatArea, dependenciesField,
                notesArea)
            .forEach(field -> field.editableProperty().bind(editable));
        domainField.editableProperty().bind(editable.and(domainEditable));
        statusBox.disableProperty().bind(readOnly);
        readOnly.addListener(observable -> rebuildScenarios());
    }

    private void initializeScenarios() {
        addScenarioButton.setOnAction(e -> addScenario());
    }

    private void addScenario() {
        if (bound == null) {
            return;
        }
        rows.add(new ScenarioRow(SCENARIO_TEMPLATE, true));
        syncScenarios();
        rebuildScenarios();
    }

    private void setDeleted(final ScenarioRow row, final boolean deleted) {
        row.deleted = deleted;
        row.expanded = false;
        syncScenarios();
        rebuildScenarios();
    }

    // The first scenario wraps around to the last position.
    private void moveScenarioUp(final int from) {
        final int to = from == 0 ? rows.size() - 1 : from - 1;
        if (to == from) {
            return;
        }
        rows.add(to, rows.remove(from));
        syncScenarios();
        rebuildScenarios();
    }

    private void loadRows() {
        rows.clear();
        if (bound != null) {
            bound.scenarios().forEach(text -> rows.add(new ScenarioRow(text, false)));
        }
    }

    private void syncScenarios() {
        final List<String> kept = rows.stream().filter(row -> !row.deleted).map(row -> row.text).toList();
        if (kept.equals(bound.scenarios())) {
            return;
        }
        editingScenario = true;
        try {
            bound.scenarios().setAll(kept);
        } finally {
            editingScenario = false;
        }
    }

    private void rebuildScenarios() {
        scenarioBox.getChildren().clear();
        for (int i = 0; i < rows.size(); i++) {
            scenarioBox.getChildren().add(scenarioPane(i));
        }
        addScenarioButton.setDisable(bound == null || readOnly());
    }

    private TitledPane scenarioPane(final int index) {
        final ScenarioRow row = rows.get(index);
        final Label title = new Label(scenarioTitle(row.text));
        title.getStyleClass().add("scenario-title");
        final Button up = iconButton(Feather.ARROW_UP, "scenario-up-button", "Move up");
        up.setOnAction(e -> moveScenarioUp(index));
        final TextArea text = new TextArea(row.text);
        text.getStyleClass().add("scenario-text");
        text.setPrefRowCount(6);
        text.setWrapText(true);
        final Button action;
        text.setEditable(!readOnly() && !row.deleted);
        if (row.deleted) {
            // Still expandable, read-only, so the content can be checked before it is lost.
            title.getStyleClass().add("scenario-deleted");
            action = iconButton(Feather.CORNER_UP_LEFT, "scenario-undo-button", "Undo delete");
            action.setOnAction(e -> setDeleted(row, false));
        } else {
            action = iconButton(Feather.TRASH_2, "scenario-delete-button", "Delete");
            action.setOnAction(e -> setDeleted(row, true));
            text.textProperty().addListener((obs, old, value) -> {
                title.setText(scenarioTitle(value));
                row.text = value;
                syncScenarios();
            });
        }
        up.setDisable(readOnly());
        action.setDisable(readOnly());
        final TitledPane pane = headedPane(title, text, action, up);
        pane.setExpanded(row.expanded);
        pane.expandedProperty().addListener((obs, was, is) -> row.expanded = is);
        if (row.deleted) {
            pane.getStyleClass().add("scenario-deleted-pane");
        }
        return pane;
    }

    // The header holds the title and the action buttons; the title takes the free space.
    private TitledPane headedPane(final Label title, final TextArea content, final Button... buttons) {
        final HBox header = new HBox(4);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        header.getChildren().add(title);
        header.getChildren().addAll(buttons);
        final TitledPane pane = new TitledPane(null, content);
        pane.getStyleClass().add("scenario-pane");
        pane.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        pane.setGraphic(header);
        // Bound to the viewport, not to the pane: binding to the pane's own width
        // feeds back into its preferred width and makes it grow without limit.
        header.prefWidthProperty().bind(
            Bindings.createDoubleBinding(() -> scenarioScroll.getViewportBounds().getWidth() - HEADER_MARGIN,
                scenarioScroll.viewportBoundsProperty()));
        return pane;
    }

    private static Button iconButton(final Feather icon, final String styleClass, final String tip) {
        final Button button = new Button(null, FontIcon.of(icon));
        button.getStyleClass().addAll(Styles.FLAT, Styles.BUTTON_CIRCLE, Styles.BUTTON_ICON, styleClass);
        button.setTooltip(new Tooltip(tip));
        button.setAccessibleText(tip);
        button.setFocusTraversable(false);
        return button;
    }

    private static String scenarioTitle(final String text) {
        final String first = text.lines().findFirst().orElse("").strip();
        return first.isEmpty() ? "(untitled scenario)" : first;
    }

    private void initializeDependencies() {
        dependenciesField.textProperty().addListener((obs, oldText, text) -> {
            if (!syncingDependencies && bound != null) {
                final List<String> parsed = parseDependencies(text);
                if (!parsed.equals(bound.dependencies())) {
                    bound.dependencies().setAll(parsed);
                }
            }
        });
    }

    private void syncDependencyText(final List<? extends String> dependencies) {
        if (!parseDependencies(dependenciesField.getText()).equals(dependencies)) {
            setDependencyText(String.join(", ", dependencies));
        }
    }

    private void setDependencyText(final String text) {
        syncingDependencies = true;
        try {
            dependenciesField.setText(text);
        } finally {
            syncingDependencies = false;
        }
    }

    private List<String> parseDependencies(final String text) {
        return Arrays.stream(text.split(","))
            .map(String::strip)
            .filter(entry -> !entry.isEmpty())
            .distinct()
            .toList();
    }

    private void rebind(final UserStory oldStory, final UserStory newStory) {
        if (oldStory != null) {
            oldStory.dependencies().removeListener(dependenciesListener);
            oldStory.scenarios().removeListener(scenariosListener);
        }
        if (newStory != null) {
            newStory.dependencies().addListener(dependenciesListener);
            newStory.scenarios().addListener(scenariosListener);
        }
        loadRows();
        rebuildScenarios();
        setDependencyText(newStory == null ? "" : String.join(", ", newStory.dependencies()));
        if (oldStory != null) {
            idField.textProperty().unbindBidirectional(oldStory.idProperty());
            domainField.textProperty().unbindBidirectional(oldStory.domainProperty());
            titleField.textProperty().unbindBidirectional(oldStory.titleProperty());
            roleField.textProperty().unbindBidirectional(oldStory.roleProperty());
            wantArea.textProperty().unbindBidirectional(oldStory.wantProperty());
            soThatArea.textProperty().unbindBidirectional(oldStory.soThatProperty());
            statusBox.valueProperty().unbindBidirectional(oldStory.statusProperty());
            notesArea.textProperty().unbindBidirectional(oldStory.notesProperty());
        }
        headerForm.setDisable(newStory == null);
        criteriaForm.setDisable(newStory == null);
        notesForm.setDisable(newStory == null);
        if (newStory == null) {
            idField.clear();
            domainField.clear();
            titleField.clear();
            roleField.clear();
            wantArea.clear();
            soThatArea.clear();
            statusBox.setValue(null);
            notesArea.clear();
            return;
        }
        idField.textProperty().bindBidirectional(newStory.idProperty());
        domainField.textProperty().bindBidirectional(newStory.domainProperty());
        titleField.textProperty().bindBidirectional(newStory.titleProperty());
        roleField.textProperty().bindBidirectional(newStory.roleProperty());
        wantArea.textProperty().bindBidirectional(newStory.wantProperty());
        soThatArea.textProperty().bindBidirectional(newStory.soThatProperty());
        statusBox.valueProperty().bindBidirectional(newStory.statusProperty());
        notesArea.textProperty().bindBidirectional(newStory.notesProperty());
    }
}
