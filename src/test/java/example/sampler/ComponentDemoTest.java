package example.sampler;

import com.vaadin.data.provider.ListDataProvider;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.*;
import example.AbstractAppTest;
import example.NavMenu;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.github.mvysny.kaributesting.v8.LocatorJ.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Drives every control of every {@link ComponentDemo}, on each view and in each demo window: a control that throws
 * breaks the "every aspect is switchable" promise. A checkbox is ticked both ways and a select steps through each option,
 * then both go back to their default; a button is clicked.
 */
class ComponentDemoTest extends AbstractAppTest {
    /**
     * A control the framework refuses to turn on until another control of the same demo is set first: its caption →
     * that other control's caption and the value it needs.
     */
    private static final Map<String, Map.Entry<String, Boolean>> PREREQUISITES = new HashMap<>();
    static {
        PREREQUISITES.put("Column 0: collapsed", new AbstractMap.SimpleImmutableEntry<>("Column collapsing allowed", true));
        PREREQUISITES.put("Has Null selection ItemID", new AbstractMap.SimpleImmutableEntry<>("MultiSelect", false));
    }

    @Test
    public void everyControlOnEveryView() {
        for (Button navButton : _find(_get(NavMenu.class), Button.class)) {
            // Vaadin bug: the V7 and V8 color pickers keep their history in the same "colorPickerHistory" session
            // attribute, each with its own Color class, so a V7 popup throws ClassCastException once a V8 one has shown.
            VaadinSession.getCurrent().setAttribute("colorPickerHistory", null);
            _click(navButton);
            for (ComponentDemo<?> demo : _find(ComponentDemo.class)) {
                driveControls(demo, navButton.getCaption());
            }
        }
    }

    @Test
    public void everyLayoutWindow() {
        UI.getCurrent().getNavigator().navigateTo("layouts");
        for (Button open : _find(Button.class, s -> s.withCaption("Demo").withCount(5))) {
            driveWindow(open);
        }
    }

    @Test
    public void windowDemo() {
        UI.getCurrent().getNavigator().navigateTo("popup");
        driveWindow(_get(Button.class, s -> s.withCaption("Open window")));
    }

    @Test
    public void loginFormWindow() {
        UI.getCurrent().getNavigator().navigateTo("");
        _setValue(_get(CheckBox.class, s -> s.withCaption("Custom username caption")), true);
        _setValue(_get(CheckBox.class, s -> s.withCaption("Custom password caption")), true);
        _setValue(_get(CheckBox.class, s -> s.withCaption("Custom login button caption")), true);
        // the demo's own Caption control has renamed the button, so it's found as its demo's only button
        _click(_get(_get(ComponentDemo.class, s -> s.withCaption("OpenLoginFormButton")), Button.class));

        final LoginForm form = _get(LoginForm.class);
        assertEquals("Custom username", form.getUsernameCaption());
        assertEquals("Custom password", form.getPasswordCaption());
        assertEquals("Custom login button", form.getLoginButtonCaption());
        driveControls(_get(_get(Window.class), ComponentDemo.class), "Login Form");
    }

    /**
     * Opens a window with {@code open}, drives its demo's controls, then closes it unless a control already did.
     */
    private static void driveWindow(@NotNull Button open) {
        _click(open);
        final Window window = _get(Window.class);
        driveControls(_get(window, ComponentDemo.class), window.getCaption());
        window.close();
        _assertNone(Window.class);
    }

    private static void driveControls(@NotNull ComponentDemo<?> demo, @NotNull String where) {
        for (Component control : demo.getControls()) {
            try {
                final Map.Entry<String, Boolean> prerequisite = PREREQUISITES.get(control.getCaption());
                final List<CheckBox> prerequisiteControl = prerequisite == null ? Collections.emptyList()
                        : _find(demo.getControls(), CheckBox.class, s -> s.withCaption(prerequisite.getKey()).withCount(0, 1));
                if (prerequisiteControl.isEmpty()) {
                    drive(control);
                } else {
                    final boolean initial = prerequisiteControl.get(0).getValue();
                    _setValue(prerequisiteControl.get(0), prerequisite.getValue());
                    drive(control);
                    _setValue(prerequisiteControl.get(0), initial);
                }
            } catch (RuntimeException | AssertionError e) {
                throw new AssertionError(where + " › " + demo.getCaption() + " › " + control.getCaption() + ": " + e, e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void drive(@NotNull Component control) {
        if (control instanceof CheckBox) {
            final CheckBox checkBox = (CheckBox) control;
            final boolean initial = checkBox.getValue();
            _setValue(checkBox, !initial);
            _setValue(checkBox, initial);
        } else if (control instanceof NativeSelect) {
            final NativeSelect<Object> select = (NativeSelect<Object>) control;
            final Object initial = select.getValue();
            for (Object option : ((ListDataProvider<Object>) select.getDataProvider()).getItems()) {
                _setValue(select, option);
            }
            _setValue(select, initial);
        } else if (control instanceof Button) {
            _click((Button) control);
        } else {
            fail("No way to drive " + control.getClass().getName() + "; teach drive() about it");
        }
    }
}
