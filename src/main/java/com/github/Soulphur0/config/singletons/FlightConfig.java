package com.github.Soulphur0.config.singletons;

import com.github.Soulphur0.config.EanServerSettings;
import com.google.gson.annotations.Expose;
import org.jetbrains.annotations.Nullable;

public class FlightConfig {

    // = Elytra flight attributes

    // ; Flight speed settings.
    @Expose
    private boolean altitudeDeterminesSpeed = true;
    @Expose
    private double minSpeed = 30.35;
    @Expose
    private double maxSpeed = 257.22;
    @Expose
    private double minHeight = 250.0;
    @Expose
    private double maxHeight = 1000.0;

    // ; Flight alignment settings.
    @Expose
    private boolean sneakingRealignsPitch = true;
    @Expose
    private float realignAngle = 0.0F;
    @Expose
    private float realignRate = 0.1F;

    // = Config instance
    public static volatile FlightConfig instance;

    public static FlightConfig getOrCreateInstance() {
        if (instance == null){
            instance = new FlightConfig();
        }
        return instance;
    }

    // $ Constructors
    // € These are used within the scope of the class or EanServerSettings, networking is always handled around the latter.

    // ? Without parameters.
    // ¿ Used in the instance initializer method above.
    public FlightConfig(){}

    // ? With parameters.
    // ¿ Used in the createFromBuffer() method of the ServerSettings class.
    public FlightConfig(boolean altitudeDeterminesSpeed, double minSpeed, double maxSpeed, double minHeight, double maxHeight, boolean sneakingRealignsPitch, float realignAngle, float realignRate) {
        this.altitudeDeterminesSpeed = altitudeDeterminesSpeed;
        this.minSpeed = minSpeed;
        this.maxSpeed = maxSpeed;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.sneakingRealignsPitch = sneakingRealignsPitch;
        this.realignAngle = realignAngle;
        this.realignRate = realignRate;
    }

    //. NETWORKING
    // ? Method to update the current singleton instance with the server's.
    // ¿ Called in the EanClientPacketHandler class' receive() method. Basically a named setter; although not really related with networking, labeled as such for clarity purposes.
    public static void updateClientSettings(FlightConfig flightConfig){
        instance = flightConfig;
    }

    private static final String FILE = "elytra_flight_settings.json";

    public static void readFromDisk() {
        FlightConfig loaded = ConfigFiles.read(FILE, FlightConfig.class, FlightConfig::new);
        String error = loaded.validationError();
        if (error != null) {
            com.github.Soulphur0.ElytraAeronautics.LOGGER.warn("Invalid {} ({}), using defaults", FILE, error);
            loaded = new FlightConfig();
        }
        instance = loaded;
    }

    public static FlightConfig draft() {
        return ConfigFiles.copy(getOrCreateInstance(), FlightConfig.class);
    }

    public static boolean save(FlightConfig settings) {
        if (settings.validationError() != null || !ConfigFiles.write(FILE, settings)) return false;
        instance = settings;
        EanServerSettings.settingsChanged = true;
        return true;
    }

    public void apply(Options option, String value) {
        switch (option) {
            case altitudeDeterminesSpeed -> setAltitudeDeterminesSpeed(parseBoolean(value));
            case sneakingRealignsPitch -> setSneakingRealignsPitch(parseBoolean(value));
            case minSpeed -> setMinSpeed(Double.parseDouble(value));
            case maxSpeed -> setMaxSpeed(Double.parseDouble(value));
            case minHeight -> setMinHeight(Double.parseDouble(value));
            case maxHeight -> setMaxHeight(Double.parseDouble(value));
            case realignAngle -> setRealignAngle(Float.parseFloat(value));
            case realignRate -> setRealignRate(Float.parseFloat(value));
        }
    }

    private static boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        throw new IllegalArgumentException("Expected true or false");
    }

    public @Nullable String validationError() {
        if (!Double.isFinite(minSpeed) || !Double.isFinite(maxSpeed) || minSpeed < 0 || maxSpeed < 0
                || !Double.isFinite(minHeight) || !Double.isFinite(maxHeight)
                || !Float.isFinite(realignAngle) || Math.abs(realignAngle) > 90
                || !Float.isFinite(realignRate) || realignRate < 0) {
            return "command.error.value";
        }
        if (minSpeed > maxSpeed) return "elytra_aeronautics.config.speedRange";
        if (minHeight >= maxHeight) return "elytra_aeronautics.config.heightRange";
        return null;
    }

    // $ GETTERS & SETTERS
    public boolean isAltitudeDeterminesSpeed() {
        return altitudeDeterminesSpeed;
    }

    public void setAltitudeDeterminesSpeed(boolean altitudeDeterminesSpeed) {
        this.altitudeDeterminesSpeed = altitudeDeterminesSpeed;
    }

    public double getMinSpeed() {
        return minSpeed;
    }

    public void setMinSpeed(double minSpeed) {
        this.minSpeed = minSpeed;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(double maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public double getMinHeight() {
        return minHeight;
    }

    public void setMinHeight(double minHeight) {
        this.minHeight = minHeight;
    }

    public double getMaxHeight() {
        return maxHeight;
    }

    public void setMaxHeight(double maxHeight) {
        this.maxHeight = maxHeight;
    }

    public boolean isSneakingRealignsPitch() {
        return sneakingRealignsPitch;
    }

    public void setSneakingRealignsPitch(boolean sneakingRealignsPitch) {
        this.sneakingRealignsPitch = sneakingRealignsPitch;
    }

    public float getRealignAngle() {
        return realignAngle;
    }

    public void setRealignAngle(float realignAngle) {
        this.realignAngle = realignAngle;
    }

    public float getRealignRate() {
        return realignRate;
    }

    public void setRealignRate(float realignRate) {
        this.realignRate = realignRate;
    }

    public enum Options {
        altitudeDeterminesSpeed,
        minSpeed,
        maxSpeed,
        minHeight,
        maxHeight,
        sneakingRealignsPitch,
        realignAngle,
        realignRate
    }
}
