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
package ste.fx.control.radialmenu;

/**
 * A menu entry: a label, an optional icon and a caller-defined payload returned
 * on selection.
 *
 * @param <T> the type of the action payload
 * @param label the display text for the segment
 * @param icon the icon shown above the label (may be null)
 * @param actionPayload the payload returned to the selection callback
 */
public record MenuItem<T>(String label, javafx.scene.Node icon, T actionPayload) {

    /**
     * Creates a menu item without an icon.
     *
     * @param label the display text for the segment
     * @param actionPayload the payload returned to the selection callback
     */
    public MenuItem(String label, T actionPayload) {
        this(label, null, actionPayload);
    }
}
