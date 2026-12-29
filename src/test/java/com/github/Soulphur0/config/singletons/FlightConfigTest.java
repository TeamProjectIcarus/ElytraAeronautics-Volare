package com.github.Soulphur0.config.singletons;

import com.github.Soulphur0.config.EanServerSettings;
import com.github.Soulphur0.config.singletons.FlightConfig.Options;
import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FlightConfigTest {
    @Test void invalidValuesAreRejectedBeforeWriting() {
        for (String input : new String[]{"minSpeed=-1", "maxSpeed=NaN", "maxSpeed=20", "minHeight=1000",
                "maxHeight=-Infinity", "realignAngle=91", "realignRate=-1", "realignRate=1e50"}) {
            String[] parts = input.split("=");
            FlightConfig draft = new FlightConfig();
            draft.apply(Options.valueOf(parts[0]), parts[1]);
            assertNotNull(draft.validationError(), input);
            assertFalse(FlightConfig.save(draft));
        }
        FlightConfig settings = new FlightConfig();
        assertThrows(IllegalArgumentException.class, () -> settings.apply(Options.altitudeDeterminesSpeed, "tru"));
        assertTrue(settings.isAltitudeDeterminesSpeed());
        settings.apply(Options.sneakingRealignsPitch, "FALSE");
        settings.apply(Options.minHeight, "-64");
        settings.apply(Options.realignAngle, "-90");
        assertFalse(settings.isSneakingRealignsPitch());
        assertNull(settings.validationError());
    }

    @Test void onlyPublishAfterSuccessfulWrite(@TempDir Path temp) throws IOException {
        var original = FlightConfig.instance;
        boolean changed = EanServerSettings.settingsChanged;
        var loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            when(loader.getConfigDir()).thenReturn(Files.createFile(temp.resolve("not-a-directory")));
            var active = new FlightConfig();
            FlightConfig.instance = active;
            EanServerSettings.settingsChanged = false;
            var draft = FlightConfig.draft();
            draft.apply(Options.minSpeed, "40");
            assertFalse(FlightConfig.save(draft));
            assertSame(active, FlightConfig.instance);
            assertEquals(30.35, active.getMinSpeed());
            assertFalse(EanServerSettings.settingsChanged);

            when(loader.getConfigDir()).thenReturn(temp);
            assertTrue(FlightConfig.save(draft));
            assertTrue(EanServerSettings.settingsChanged);
            FlightConfig.readFromDisk();
            assertEquals(40.0, FlightConfig.getOrCreateInstance().getMinSpeed());
        } finally {
            FlightConfig.instance = original;
            EanServerSettings.settingsChanged = changed;
        }
    }
}
