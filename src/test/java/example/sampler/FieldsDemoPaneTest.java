package example.sampler;

import com.vaadin.ui.CheckBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.DateTimeField;
import com.vaadin.ui.UI;
import example.AbstractAppTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.github.mvysny.kaributesting.v8.LocatorJ.*;
import static org.junit.jupiter.api.Assertions.*;

class FieldsDemoPaneTest extends AbstractAppTest {
    @BeforeEach
    public void navigate() {
        UI.getCurrent().getNavigator().navigateTo("fields");
    }

    @Test
    public void smoke() {
        _assertOne(FieldsDemoPane.class);
    }

    @Test
    public void dateRangeEnd() {
        final ComponentDemo<?> demo = _get(ComponentDemo.class, s -> s.withCaption("DateField"));
        _setValue(_get(demo, CheckBox.class, s -> s.withCaption("Range end")), true);

        final DateField field = _get(demo, DateField.class);
        assertNull(field.getRangeStart());
        assertTrue(field.getRangeEnd().isAfter(LocalDate.now()));
    }

    @Test
    public void dateTimeRangeEnd() {
        final ComponentDemo<?> demo = _get(ComponentDemo.class, s -> s.withCaption("DateTimeField"));
        _setValue(_get(demo, CheckBox.class, s -> s.withCaption("Range end")), true);

        final DateTimeField field = _get(demo, DateTimeField.class);
        assertNull(field.getRangeStart());
        assertTrue(field.getRangeEnd().isAfter(LocalDateTime.now()));
    }
}
