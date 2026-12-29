package com.github.Soulphur0.config.singletons;

import com.github.Soulphur0.config.EanServerSettings;
import com.google.gson.annotations.Expose;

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
        instance = ConfigFiles.read(FILE, FlightConfig.class, FlightConfig::new);
    }

    public static FlightConfig draft() {
        return ConfigFiles.copy(getOrCreateInstance(), FlightConfig.class);
    }

    public static boolean save(FlightConfig settings) {
        if (!ConfigFiles.write(FILE, settings)) return false;
        instance = settings;
        EanServerSettings.settingsChanged = true;
        return true;
    }

    public static void writeToDisk() {
        save(getOrCreateInstance());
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
