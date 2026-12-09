package elite.intel.ui.controller;

import com.google.common.eventbus.Subscribe;
import elite.intel.ui.event.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the events only {@link AppController} answers against a handler silently going missing. A rewrite of the
 * controller's start-up (2026-12-04) dropped eight of them at once: the Calibrate Audio button, the Sleep/Wake button,
 * the spoken sleep and wake commands and the audio sliders all published into the void, with no error anywhere.
 */
class AppControllerSubscribersTest {

    @ParameterizedTest
    @ValueSource(classes = {
            RecalibrateAudioEvent.class,
            ToggleSleepWakeEvent.class,
            NotificationVolumeChangedEvent.class,
            SttVolumeChangedEvent.class,
            RadioVolumeChangedEvent.class,
            SttThreadsChangedEvent.class,
            ToggleServicesEvent.class,
    })
    void answers(Class<?> eventType) {
        boolean subscribed = Arrays.stream(AppController.class.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Subscribe.class))
                .map(Method::getParameterTypes)
                .anyMatch(params -> params.length == 1 && params[0] == eventType);
        assertTrue(subscribed, "AppController must subscribe to " + eventType.getSimpleName());
    }
}
