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

import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextInputControl;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

/**
 * Drives the controls as a user would, without the mouse and keyboard robot,
 * which does not deliver events on every headless platform.
 */
final class Inputs {

    private Inputs() {
    }

    /** Types at the end of the field, one character at a time. */
    static void type(final ApplicationTest test, final String selector, final String text) {
        final TextInputControl field = test.lookup(selector).queryAs(TextInputControl.class);
        test.interact(() -> {
            field.requestFocus();
            field.end();
        });
        text.codePoints().forEach(c -> test.interact(() -> field.replaceSelection(Character.toString(c))));
        WaitForAsyncUtils.waitForFxEvents();
    }

    static void press(final ApplicationTest test, final String selector) {
        final ButtonBase button = test.lookup(selector).queryAs(ButtonBase.class);
        test.interact(button::fire);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
