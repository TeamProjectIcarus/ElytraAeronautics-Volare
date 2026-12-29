package com.github.Soulphur0.integration;

import com.github.Soulphur0.config.objects.CloudLayer;
import com.github.Soulphur0.config.singletons.CloudConfig;
import com.github.Soulphur0.config.singletons.FlightConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

final class EanConfigScreen extends Screen {
    private enum Page { FLIGHT, CLOUDS, LAYER }
    private record Label(Text text, int x, int y) {}

    private final Screen parent;
    private final FlightConfig flight = FlightConfig.draft();
    private boolean enabled = CloudConfig.getOrCreateInstance().isUseEanClouds();
    private CloudLayer[] layers = CloudConfig.copyLayers(CloudConfig.cloudLayers);
    private final List<Label> labels = new ArrayList<>();
    private final List<BooleanSupplier> checks = new ArrayList<>();
    private Page page = Page.FLIGHT;
    private int layerIndex;
    private int left, top;
    private boolean flightEdited, cloudsEdited;
    private Text error;
    private Text selectedPreset;

    EanConfigScreen(Screen parent) {
        super(Text.literal("Elytra Aeronautics"));
        this.parent = parent;
    }

    private static Text tr(String key, Object... args) {
        return Text.translatable("elytra_aeronautics.config." + key, args);
    }

    @Override
    protected void init() {
        labels.clear();
        checks.clear();
        left = width / 2 - 152;
        top = height / 2 - 118;
        for (Page tab : Page.values()) {
            button(tab.ordinal() * 102, 15, 100, tr(tab.name().toLowerCase(Locale.ROOT)), () -> {
                if (!validateFields()) return;
                page = tab;
                clearAndInit();
            }).active = page != tab && (tab != Page.LAYER || layers.length > 0);
        }
        switch (page) {
            case FLIGHT -> flightPage();
            case CLOUDS -> cloudsPage();
            case LAYER -> layerPage();
        }
        button(0, 215, 150, Text.translatable("gui.cancel"), this::close);
        button(154, 215, 150, tr("save"), this::save);
    }

    private void flightPage() {
        toggle(0, "altitudeSpeed", flight::isAltitudeDeterminesSpeed, flight::setAltitudeDeterminesSpeed);
        toggle(1, "sneak", flight::isSneakingRealignsPitch, flight::setSneakingRealignsPitch);
        number(2, "minSpeed", flight.getMinSpeed(), 0, Double.MAX_VALUE, flight::setMinSpeed);
        number(3, "maxSpeed", flight.getMaxSpeed(), 0, Double.MAX_VALUE, flight::setMaxSpeed);
        number(4, "minHeight", flight.getMinHeight(), -Double.MAX_VALUE, Double.MAX_VALUE, flight::setMinHeight);
        number(5, "maxHeight", flight.getMaxHeight(), -Double.MAX_VALUE, Double.MAX_VALUE, flight::setMaxHeight);
        number(6, "angle", flight.getRealignAngle(), -90, 90, v -> flight.setRealignAngle((float) v));
        number(7, "rate", flight.getRealignRate(), 0, Float.MAX_VALUE, v -> flight.setRealignRate((float) v));
    }

    private void cloudsPage() {
        toggle(0, "enabled", () -> enabled, value -> enabled = value);
        label(1, "count");
        button(154, row(1), 36, Text.literal("−"), () -> resizeLayers(-1)).active = layers.length > 0;
        labels.add(new Label(Text.literal(Integer.toString(layers.length)), 229, row(1) + 6));
        button(268, row(1), 36, Text.literal("+"), () -> resizeLayers(1));
        labels.add(new Label(tr("presets"), 152, 103));
        for (CloudConfig.Presets preset : CloudConfig.Presets.values()) {
            int i = preset.ordinal();
            button(column(i), 117 + i / 2 * 25, 150, tr(preset.name().toLowerCase(Locale.ROOT)), () -> {
                layers = CloudConfig.preset(preset);
                selectedPreset = tr(preset.name().toLowerCase(Locale.ROOT));
                layerIndex = 0;
                cloudsEdited = true;
                clearAndInit();
            });
        }
    }

    private void resizeLayers(int delta) {
        selectedPreset = null;
        layers = CloudConfig.resize(layers, layers.length + delta);
        layerIndex = Math.clamp(layerIndex, 0, Math.max(0, layers.length - 1));
        cloudsEdited = true;
        clearAndInit();
    }

    private void layerPage() {
        CloudLayer layer = layers[layerIndex];
        button(0, 39, 42, Text.literal("<"), () -> changeLayer(-1)).active = layerIndex > 0;
        labels.add(new Label(tr("index", layerIndex + 1, layers.length), 152, 45));
        button(262, 39, 42, Text.literal(">"), () -> changeLayer(1)).active = layerIndex + 1 < layers.length;
        number(0, "altitude", layer.getAltitude(), -Float.MAX_VALUE, Float.MAX_VALUE, layer::setAltitude);
        label(1, "type");
        button(column(1), row(1), 150, Text.literal(layer.getCloudType().name()), () -> {
            if (!validateFields()) return;
            CloudConfig.CloudTypes[] types = CloudConfig.CloudTypes.values();
            layer.setCloudType(types[(layer.getCloudType().ordinal() + 1) % types.length]);
            edited();
            clearAndInit();
        });
        number(2, "distance", layer.getVerticalRenderDistance(), 0, Float.MAX_VALUE,
                v -> layer.setVerticalRenderDistance((float) v));
        number(3, "lod", layer.getLodRenderDistance(), 0, Float.MAX_VALUE,
                v -> layer.setLodRenderDistance((float) v));
        number(4, "speed", layer.getCloudSpeed(), -Float.MAX_VALUE, Float.MAX_VALUE,
                v -> layer.setCloudSpeed((float) v));
        number(5, "opacity", layer.getCloudOpacity(), 0, 1, v -> layer.setCloudOpacity((float) v));
        field(6, "color", String.format(Locale.ROOT, "%06X", layer.getCloudColor() & 0xFFFFFF), value -> {
            if (!value.matches("[0-9a-fA-F]{6}")) throw new NumberFormatException();
            layer.setCloudColor((layer.getCloudColor() & 0xFF000000) | Integer.parseInt(value, 16));
        });
        toggle(7, "shading", layer::isShading, layer::setShading);
    }

    private void changeLayer(int delta) {
        if (!validateFields()) return;
        layerIndex += delta;
        clearAndInit();
    }

    private int column(int slot) {
        return slot % 2 * 154;
    }

    private int row(int slot) {
        return (page == Page.LAYER ? 72 : 58) + slot / 2 * 35;
    }

    private void label(int slot, String key) {
        labels.add(new Label(tr(key), column(slot) + 75, row(slot) - 11));
    }

    private ButtonWidget button(int x, int y, int w, Text text, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(text, b -> action.run())
                .dimensions(left + x, top + y, w, 20).build());
    }

    private void edited() {
        if (page == Page.FLIGHT) flightEdited = true;
        else {
            cloudsEdited = true;
            if (page == Page.LAYER) selectedPreset = null;
        }
        error = null;
    }

    private void toggle(int slot, String key, BooleanSupplier get, Consumer<Boolean> set) {
        label(slot, key);
        addDrawableChild(ButtonWidget.builder(onOff(get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(onOff(get.getAsBoolean()));
            edited();
        }).dimensions(left + column(slot), top + row(slot), 150, 20).build());
    }

    private Text onOff(boolean value) {
        return Text.translatable(value ? "options.on" : "options.off");
    }

    private void number(int slot, String key, Number value, double min, double max, DoubleConsumer set) {
        field(slot, key, value.toString(), input -> {
            double parsed = Double.parseDouble(input);
            if (!Double.isFinite(parsed) || parsed < min || parsed > max) throw new NumberFormatException();
            set.accept(parsed);
        });
    }

    private void field(int slot, String key, String value, Consumer<String> set) {
        label(slot, key);
        TextFieldWidget field = addDrawableChild(new TextFieldWidget(textRenderer,
                left + column(slot), top + row(slot), 150, 20, tr(key)));
        field.setText(value);
        BooleanSupplier check = () -> {
            try {
                set.accept(field.getText());
                field.setEditableColor(0xFFE0E0E0);
                return true;
            } catch (NumberFormatException e) {
                field.setEditableColor(0xFFFF7777);
                return false;
            }
        };
        checks.add(check);
        field.setChangedListener(input -> {
            edited();
            check.getAsBoolean();
        });
    }

    private boolean validateFields() {
        error = null;
        for (BooleanSupplier check : checks) {
            if (!check.getAsBoolean()) error = tr("invalid");
        }
        if (error == null && page == Page.FLIGHT) {
            if (flight.getMinSpeed() > flight.getMaxSpeed()) error = tr("speedRange");
            else if (flight.getMinHeight() >= flight.getMaxHeight()) error = tr("heightRange");
        }
        return error == null;
    }

    private void save() {
        if (!validateFields()) return;
        if (cloudsEdited && !CloudConfig.save(enabled, CloudConfig.copyLayers(layers))) {
            error = tr("saveFailed");
            return;
        }
        if (flightEdited && !FlightConfig.save(flight)) {
            error = tr("saveFailed");
            return;
        }
        close();
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 2, 0xFFFFFFFF);
        for (Label label : labels) {
            context.drawCenteredTextWithShadow(textRenderer, label.text(), left + label.x(), top + label.y(), 0xFFFFFFFF);
        }
        if (error != null) {
            context.drawCenteredTextWithShadow(textRenderer, error, width / 2, top + 201, 0xFFFF7777);
        } else if (page == Page.CLOUDS && selectedPreset != null) {
            context.drawCenteredTextWithShadow(textRenderer, tr("chosen", selectedPreset, layers.length),
                    width / 2, top + 201, 0xFFAAFFAA);
        }
    }
}
