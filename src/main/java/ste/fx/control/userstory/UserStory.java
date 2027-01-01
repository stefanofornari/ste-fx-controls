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

import java.util.Objects;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A user story in the Uzzo format, exposed through JavaFX properties so that it
 * can be bound to UI controls and observed by host code.
 *
 * <p>Text properties are never {@code null}; an unset text is the empty string.
 * Equality is based on the content of all fields except the domain, which is
 * where the story lives and not part of its content.
 */
public class UserStory {

    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty domain = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty role = new SimpleStringProperty("");
    private final StringProperty article = new SimpleStringProperty("A");
    private final StringProperty want = new SimpleStringProperty("");
    private final StringProperty soThat = new SimpleStringProperty("");
    private final ObjectProperty<UserStoryStatus> status = new SimpleObjectProperty<>(UserStoryStatus.TODO);
    private final StringProperty technicalContext = new SimpleStringProperty("");
    private final StringProperty notes = new SimpleStringProperty("");
    private final ObservableList<String> dependencies = FXCollections.observableArrayList();
    private final ObservableList<String> scenarios = FXCollections.observableArrayList();
    private final ObservableList<String> references = FXCollections.observableArrayList();
    private final ObservableList<String> keywords = FXCollections.observableArrayList();

    /**
     * Creates an empty story.
     */
    public UserStory() {
    }

    /**
     * Returns the story identifier, e.g. {@code US-000064}.
     *
     * @return the story identifier
     */
    public String id() { return id.get(); }

    /**
     * Sets the story identifier, e.g. {@code US-000064}.
     *
     * @param value the story identifier
     */
    public void id(final String value) { id.set(text(value)); }

    /**
     * Returns the property holding the story identifier.
     *
     * @return the story identifier property
     */
    public StringProperty idProperty() { return id; }

    /**
     * Returns the knowledge base domain, e.g. {@code ui/menu}; not part of the story markdown.
     *
     * @return the knowledge base domain
     */
    public String domain() { return domain.get(); }

    /**
     * Sets the knowledge base domain.
     *
     * @param value the knowledge base domain
     */
    public void domain(final String value) { domain.set(text(value)); }

    /**
     * Returns the property holding the knowledge base domain.
     *
     * @return the domain property
     */
    public StringProperty domainProperty() { return domain; }

    /**
     * Returns the story title.
     *
     * @return the story title
     */
    public String title() { return title.get(); }

    /**
     * Sets the story title.
     *
     * @param value the story title
     */
    public void title(final String value) { title.set(text(value)); }

    /**
     * Returns the property holding the story title.
     *
     * @return the title property
     */
    public StringProperty titleProperty() { return title; }

    /**
     * Returns the "AS A" role.
     *
     * @return the "AS A" role
     */
    public String role() { return role.get(); }

    /**
     * Sets the "AS A" role.
     *
     * @param value the "AS A" role
     */
    public void role(final String value) { role.set(text(value)); }

    /**
     * Returns the property holding the "AS A" role.
     *
     * @return the role property
     */
    public StringProperty roleProperty() { return role; }

    /**
     * Returns the article before the role: {@code A} (default) or {@code AN}.
     *
     * @return the article before the role
     */
    public String article() { return article.get(); }

    /**
     * Sets the article before the role. {@code AN} is preserved; anything else is {@code A}.
     *
     * @param value {@code AN}, or anything else for {@code A}
     */
    public void article(final String value) { article.set("AN".equals(value) ? "AN" : "A"); }

    /**
     * Returns the property holding the article.
     *
     * @return the article property
     */
    public StringProperty articleProperty() { return article; }

    /**
     * Returns the "I WANT" goal.
     *
     * @return the "I WANT" goal
     */
    public String want() { return want.get(); }

    /**
     * Sets the "I WANT" goal.
     *
     * @param value the "I WANT" goal
     */
    public void want(final String value) { want.set(text(value)); }

    /**
     * Returns the property holding the "I WANT" goal.
     *
     * @return the want property
     */
    public StringProperty wantProperty() { return want; }

    /**
     * Returns the "SO THAT" benefit.
     *
     * @return the "SO THAT" benefit
     */
    public String soThat() { return soThat.get(); }

    /**
     * Sets the "SO THAT" benefit.
     *
     * @param value the "SO THAT" benefit
     */
    public void soThat(final String value) { soThat.set(text(value)); }

    /**
     * Returns the property holding the "SO THAT" benefit.
     *
     * @return the so-that property
     */
    public StringProperty soThatProperty() { return soThat; }

    /**
     * Returns the workflow status, {@link UserStoryStatus#TODO} by default.
     *
     * @return the workflow status
     */
    public UserStoryStatus status() { return status.get(); }

    /**
     * Sets the workflow status; {@code null} resets to {@link UserStoryStatus#TODO}.
     *
     * @param value the workflow status
     */
    public void status(final UserStoryStatus value) { status.set(value == null ? UserStoryStatus.TODO : value); }

    /**
     * Returns the property holding the workflow status.
     *
     * @return the status property
     */
    public ObjectProperty<UserStoryStatus> statusProperty() { return status; }

    /**
     * Returns the technical context and constraints text.
     *
     * @return the technical context and constraints text
     */
    public String technicalContext() { return technicalContext.get(); }

    /**
     * Sets the technical context and constraints text.
     *
     * @param value the technical context and constraints text
     */
    public void technicalContext(final String value) { technicalContext.set(text(value)); }

    /**
     * Returns the property holding the technical context and constraints text.
     *
     * @return the technical context property
     */
    public StringProperty technicalContextProperty() { return technicalContext; }

    /**
     * Returns the notes text.
     *
     * @return the notes text
     */
    public String notes() { return notes.get(); }

    /**
     * Sets the notes text.
     *
     * @param value the notes text
     */
    public void notes(final String value) { notes.set(text(value)); }

    /**
     * Returns the property holding the notes text.
     *
     * @return the notes property
     */
    public StringProperty notesProperty() { return notes; }

    /**
     * Returns the observable list of dependency story IDs.
     *
     * @return the observable list of dependency story IDs
     */
    public ObservableList<String> dependencies() { return dependencies; }

    /**
     * Returns the observable list of Gherkin scenarios, each as its full text.
     *
     * @return the observable list of Gherkin scenarios
     */
    public ObservableList<String> scenarios() { return scenarios; }

    /**
     * Returns the observable list of references (markdown list item text).
     *
     * @return the observable list of references
     */
    public ObservableList<String> references() { return references; }

    /**
     * Returns the observable list of keywords.
     *
     * @return the observable list of keywords
     */
    public ObservableList<String> keywords() { return keywords; }

    /**
     * Renders this story as Uzzo user story markdown.
     *
     * @return this story rendered as Uzzo user story markdown
     */
    public String toMarkdown() {
        return new UserStoryMarkdown().render(this);
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof UserStory s
            && id().equals(s.id()) && title().equals(s.title())
            && article().equals(s.article()) && role().equals(s.role()) && want().equals(s.want()) && soThat().equals(s.soThat())
            && status() == s.status()
            && technicalContext().equals(s.technicalContext()) && notes().equals(s.notes())
            && dependencies.equals(s.dependencies) && scenarios.equals(s.scenarios)
            && references.equals(s.references) && keywords.equals(s.keywords);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id(), title(), article(), role(), want(), soThat(), status(),
            technicalContext(), notes(), dependencies, scenarios, references, keywords);
    }

    private static String text(final String value) {
        return value == null ? "" : value;
    }
}
