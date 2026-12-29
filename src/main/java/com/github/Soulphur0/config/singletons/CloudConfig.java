package com.github.Soulphur0.config.singletons;

import com.github.Soulphur0.config.commands.EanCommandsHelp;
import com.github.Soulphur0.config.objects.CloudLayer;
import com.google.gson.annotations.Expose;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Arrays;
import java.util.Locale;

public class CloudConfig {

  // ; Cloud positioning settings
  @Expose
  private int numberOfLayers = 3;

  // ; Cloud rendering settings
  @Expose
  private boolean useEanClouds = true;

  // = Config instance
  public static CloudConfig instance;

  // = Layers loaded in memory.
  public static CloudLayer[] cloudLayers;

  public static CloudConfig getOrCreateInstance() {
    if (instance == null) {
      instance = new CloudConfig();
    }
    return instance;
  }

  // $ Config updater
  // € Updates are done via command, a packet is sent to the client with the new
  // settings.

  // ? Updates a specific setting with the provided value.
  // ¿ Called in the EanClientPacketHandler class' processClientSettings method.
  public static void updateGeneralConfig(ClientPlayerEntity player, String settingName, String value) {
    if (player != null) {
      switch (settingName) {
        case "useEanCloudRendering" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.useEanCloudRendering(), true);
            return;
          }

          // _ Validate value
          if (!(value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false"))) {
            player.sendMessage(Text.translatable("command.error.value.boolean").formatted(Formatting.RED), true);
            return;
          }

          // + Set new config value.
          boolean useEanCloudRendering = Boolean.parseBoolean(value);
          CloudConfig.getOrCreateInstance().setUseEanClouds(useEanCloudRendering);

          // + Notify player.
          String notification = (useEanCloudRendering) ? "Elytra Aeronautics cloud rendering is now enabled."
              : "Elytra Aeronautics cloud rendering is now disabled.";
          player.sendMessage(Text.of(notification), true);
        }
        case "setCloudLayerAmount" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.setCloudLayerAmount(), true);
            return;
          }

          // + Set new config value.
          int amount;
          try {
            amount = Integer.parseInt(value);
            if (amount < 0) throw new NumberFormatException();
            CloudConfig.getOrCreateInstance().setNumberOfLayers(amount);
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          String notification = "Set number of cloud layers to " + amount;
          player.sendMessage(Text.of(notification), true);
        }
        case "loadPreset" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.loadPreset(), true);
            return;
          }

          // + Set new config value.
          try {
            setLayers(preset(Presets.valueOf(value.toUpperCase(Locale.ROOT))));
          } catch (IllegalArgumentException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          String notification = "Loaded the " + value + " cloud preset.";
          player.sendMessage(Text.of(notification), true);
        }
      }
    }

    CloudConfig.writeToDisk();
  }

  // ? Updates a specific setting with the provided value.
  // ¿ Called in the EanClientPacketHandler class' processClientSettings method.
  public static void updateCloudLayerConfig(ClientPlayerEntity player, String settingName, String layerNumber,
      String value) {

    if (player != null) {
      switch (settingName) {
        case "altitude" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.altitude(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            double altitude = Double.parseDouble(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setAltitude(altitude);
              }
              notification = "Set altitude of all layers to " + altitude;
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setAltitude(altitude);
              notification = "Set altitude of layer " + layerNumber + " to "
                  + CloudConfig.cloudLayers[layer - 1].getAltitude();
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "cloudType" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.cloudType(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            CloudConfig.CloudTypes cloudType = CloudConfig.CloudTypes.valueOf(value.toUpperCase(Locale.ROOT));

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setCloudType(cloudType);
              }
              notification = "Set cloud type of all layers to " + cloudType;
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setCloudType(cloudType);

              notification = "Set cloud type of layer " + layerNumber + " to "
                  + CloudConfig.cloudLayers[layer - 1].getCloudType();
            }
          } catch (IllegalArgumentException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "verticalRenderDistance" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.verticalRenderDistance(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            float verticalRenderDistance = Float.parseFloat(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setVerticalRenderDistance(verticalRenderDistance);
              }
              notification = "Set vertical render distance of all layers to " + verticalRenderDistance + " blocks.";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setVerticalRenderDistance(verticalRenderDistance);

              notification = "Set vertical render distance of layer " + layerNumber + " to "
                  + CloudConfig.cloudLayers[layer - 1].getVerticalRenderDistance() + " blocks.";
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "lodRenderDistance" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.lodRenderDistance(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            float lodRenderDistance = Float.parseFloat(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setLodRenderDistance(lodRenderDistance);
              }
              notification = "Set LOD render distance of all layers to " + lodRenderDistance + " blocks.";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setLodRenderDistance(lodRenderDistance);

              notification = "Set LOD render distance of layer " + layerNumber + " to "
                  + CloudConfig.cloudLayers[layer - 1].getLodRenderDistance() + " blocks.";
            }

          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "color" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.color(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            int cloudColor = Integer.parseInt(value, 16);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setCloudColor(cloudColor);
              }
              notification = "Set cloud color of all layers to " + value + ".";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setCloudColor(cloudColor);

              notification = "Set cloud color of layer " + layerNumber + " to " + value + ".";
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "opacity" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.opacity(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            float cloudOpacity = Float.parseFloat(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setCloudOpacity(cloudOpacity);
              }
              notification = "Set cloud opacity of all layers to " + value + ".";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setCloudOpacity(cloudOpacity);

              notification = "Set cloud opacity of layer " + layerNumber + " to "
                  + CloudConfig.cloudLayers[layer - 1].getCloudOpacity() + ".";
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "shading" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.shading(), true);
            return;
          }

          // _ Validate value
          if (!(value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false"))) {
            player.sendMessage(Text.translatable("command.error.value.boolean").formatted(Formatting.RED), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            boolean shading = Boolean.parseBoolean(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setShading(shading);
              }
              notification = "Set shading of all layers to " + value + ".";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setShading(shading);

              notification = "Set shading of layer " + layerNumber + " to "
                      + CloudConfig.cloudLayers[layer - 1].isShading() + ".";
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
        case "speed" -> {
          // _ Print help if the value was -help.
          if (value.equals("-help")) {
            player.sendMessage(EanCommandsHelp.speed(), true);
            return;
          }

          // + Set new config value.
          String notification;
          try {
            float cloudSpeed = Float.parseFloat(value);

            if (layerNumber.equals("all")) {
              for (CloudLayer cloudLayer : CloudConfig.cloudLayers) {
                cloudLayer.setCloudSpeed(cloudSpeed);
              }
              notification = "Set speed of all layers to x" + value + " speed.";
            } else {
              int layer = Integer.parseInt(layerNumber);
              CloudConfig.cloudLayers[layer - 1].setCloudSpeed(cloudSpeed);

              notification = "Set speed of layer " + layerNumber + " to x"
                  + CloudConfig.cloudLayers[layer - 1].getCloudSpeed() + " speed.";
            }
          } catch (NumberFormatException e) {
            player.sendMessage(Text.translatable("command.error.value").formatted(Formatting.RED), true);
            return;
          } catch (IndexOutOfBoundsException e) {
            player.sendMessage(Text.translatable("command.error.layerNumber").formatted(Formatting.RED), true);
            return;
          }

          // + Notify player.
          player.sendMessage(Text.of(notification), true);
        }
      }

      writeToDisk();
    }
  }

  private static final String SETTINGS = "cloud_settings.json";
  private static final String LAYERS = "cloud_layers.json";

  public static void readFromDisk() {
    instance = ConfigFiles.read(SETTINGS, CloudConfig.class, CloudConfig::new);
    CloudLayer[] layers = ConfigFiles.read(LAYERS, CloudLayer[].class, CloudConfig::cloudPreset_default);
    for (int i = 0; i < layers.length; i++) {
      if (layers[i] == null) layers[i] = newLayer(i);
      if (layers[i].getCloudType() == null) layers[i].setCloudType(CloudTypes.LOD);
    }
    // The actual array is authoritative if the files disagree.
    setLayers(layers);
  }

  private static void setLayers(CloudLayer[] layers) {
    cloudLayers = layers;
    getOrCreateInstance().numberOfLayers = layers.length;
  }

  public static CloudLayer[] copyLayers(CloudLayer[] cloudLayers) {
    return ConfigFiles.copy(cloudLayers, CloudLayer[].class);
  }

  public static boolean save(boolean enabled, CloudLayer[] layers) {
    CloudConfig settings = new CloudConfig();
    settings.useEanClouds = enabled;
    settings.numberOfLayers = layers.length;
    if (!ConfigFiles.write(LAYERS, layers) || !ConfigFiles.write(SETTINGS, settings)) return false;
    instance = settings;
    cloudLayers = layers;
    return true;
  }

  public static void writeToDisk() {
    save(getOrCreateInstance().useEanClouds, cloudLayers);
  }

  public static CloudLayer[] preset(Presets preset) {
    return switch (preset) {
      case DEFAULT -> cloudPreset_default();
      case DENSE_AND_PUFFY -> cloudPreset_denseAndPuffy();
      case WINDY -> cloudPreset_windy();
      case RAINBOW -> cloudPreset_rainbow();
      case SKY_HIGHWAY -> cloudPreset_skyHighway();
      case SEA_MIST -> cloudPreset_seaMist();
    };
  }

  private static CloudLayer[] cloudPreset_default() {
    CloudLayer[] cloudLayers = new CloudLayer[3];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(192.0D);
    cloudLayers[0].setCloudType(CloudTypes.FANCY);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(250.0D);

    cloudLayers[2] = new CloudLayer();
    cloudLayers[2].setAltitude(1000.0D);
    return cloudLayers;
  }

  private static CloudLayer[] cloudPreset_denseAndPuffy() {
    CloudLayer[] cloudLayers = new CloudLayer[5];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(192.0D);
    cloudLayers[0].setCloudType(CloudTypes.FANCY);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(196.0D);
    cloudLayers[1].setCloudType(CloudTypes.FANCY);

    cloudLayers[2] = new CloudLayer();
    cloudLayers[2].setAltitude(200.0D);
    cloudLayers[2].setCloudType(CloudTypes.FANCY);

    cloudLayers[3] = new CloudLayer();
    cloudLayers[3].setAltitude(256.0D);
    cloudLayers[3].setCloudType(CloudTypes.FANCY);

    cloudLayers[4] = new CloudLayer();
    cloudLayers[4].setAltitude(260.0D);
    cloudLayers[4].setCloudType(CloudTypes.FANCY);
    return cloudLayers;
  }

  private static CloudLayer[] cloudPreset_windy() {
    CloudLayer[] cloudLayers = new CloudLayer[2];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(192.0D);
    cloudLayers[0].setCloudType(CloudTypes.FANCY);
    cloudLayers[0].setCloudSpeed(4.0F);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(242.0D);
    cloudLayers[1].setCloudType(CloudTypes.FAST);
    cloudLayers[1].setCloudSpeed(8.0F);
    return cloudLayers;
  }

  private static CloudLayer[] cloudPreset_rainbow() {
    CloudLayer[] cloudLayers = new CloudLayer[7];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(192.0D);
    cloudLayers[0].setCloudType(CloudTypes.FAST);
    cloudLayers[0].setCloudSpeed(1.0F);
    cloudLayers[0].setCloudColor(0xFFff0000);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(196.0D);
    cloudLayers[1].setCloudType(CloudTypes.FAST);
    cloudLayers[1].setCloudSpeed(2.0F);
    cloudLayers[1].setCloudColor(0xFFffa500);

    cloudLayers[2] = new CloudLayer();
    cloudLayers[2].setAltitude(200.0D);
    cloudLayers[2].setCloudType(CloudTypes.FAST);
    cloudLayers[2].setCloudSpeed(3.0F);
    cloudLayers[2].setCloudColor(0xFFffff00);

    cloudLayers[3] = new CloudLayer();
    cloudLayers[3].setAltitude(204.0D);
    cloudLayers[3].setCloudType(CloudTypes.FAST);
    cloudLayers[3].setCloudSpeed(4.0F);
    cloudLayers[3].setCloudColor(0xFF008000);

    cloudLayers[4] = new CloudLayer();
    cloudLayers[4].setAltitude(208.0D);
    cloudLayers[4].setCloudType(CloudTypes.FAST);
    cloudLayers[4].setCloudSpeed(5.0F);
    cloudLayers[4].setCloudColor(0xFF0000ff);

    cloudLayers[5] = new CloudLayer();
    cloudLayers[5].setAltitude(212.0D);
    cloudLayers[5].setCloudType(CloudTypes.FAST);
    cloudLayers[5].setCloudSpeed(6.0F);
    cloudLayers[5].setCloudColor(0xFF4b0082);

    cloudLayers[6] = new CloudLayer();
    cloudLayers[6].setAltitude(216.0D);
    cloudLayers[6].setCloudType(CloudTypes.FAST);
    cloudLayers[6].setCloudSpeed(7.0F);
    cloudLayers[6].setCloudColor(0xFFee82ee);
    return cloudLayers;
  }

  private static CloudLayer[] cloudPreset_skyHighway() {
    CloudLayer[] cloudLayers = new CloudLayer[3];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(200.0D);
    cloudLayers[0].setCloudType(CloudTypes.FANCY);
    cloudLayers[0].setCloudSpeed(8.0F);
    cloudLayers[0].setCloudColor(0xFF555555);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(220.0D);
    cloudLayers[1].setCloudType(CloudTypes.FAST);
    cloudLayers[1].setCloudSpeed(8.0F);
    cloudLayers[1].setCloudColor(0xFF555555);

    cloudLayers[2] = new CloudLayer();
    cloudLayers[2].setAltitude(250.0D);
    cloudLayers[2].setCloudType(CloudTypes.FAST);
    cloudLayers[2].setCloudSpeed(64.0F);
    cloudLayers[2].setCloudColor(0xFFffff00);
    return cloudLayers;
  }

  private static CloudLayer[] cloudPreset_seaMist() {
    CloudLayer[] cloudLayers = new CloudLayer[2];

    cloudLayers[0] = new CloudLayer();
    cloudLayers[0].setAltitude(192.0D);
    cloudLayers[0].setCloudType(CloudTypes.FANCY);

    cloudLayers[1] = new CloudLayer();
    cloudLayers[1].setAltitude(63.0D);
    cloudLayers[1].setCloudType(CloudTypes.FANCY);
    cloudLayers[1].setCloudOpacity(0.2F);
    return cloudLayers;
  }

  // $ GETTERS & SETTERS
  public boolean isUseEanClouds() {
    return useEanClouds;
  }

  public void setUseEanClouds(boolean useEanClouds) {
    this.useEanClouds = useEanClouds;
  }

  public int getNumberOfLayers() {
    return numberOfLayers;
  }

  private static CloudLayer newLayer(int index) {
    CloudLayer layer = new CloudLayer();
    layer.setAltitude(192.0 + 50.0 * index);
    return layer;
  }

  public static CloudLayer[] resize(CloudLayer[] layers, int size) {
    CloudLayer[] result = Arrays.copyOf(layers, size);
    for (int i = layers.length; i < size; i++) result[i] = newLayer(i);
    return result;
  }

  public void setNumberOfLayers(int numberOfLayers) {
    setLayers(resize(cloudLayers, numberOfLayers));
  }

  public enum Options {
    useEanCloudRendering,
    setCloudLayerAmount,
    configCloudLayer,
    loadPreset
  }

  public enum LayerAttributes {
    altitude,
    cloudType,
    verticalRenderDistance,
    horizontalRenderDistance,
    lodRenderDistance,
    thickness,
    speed,
    color,
    opacity,
    shading,
    skyEffects
  }

  public enum CloudTypes {
    LOD,
    FAST,
    FANCY
  }

  public enum Presets {
    DEFAULT,
    DENSE_AND_PUFFY,
    WINDY,
    RAINBOW,
    SKY_HIGHWAY,
    SEA_MIST
  }
}
