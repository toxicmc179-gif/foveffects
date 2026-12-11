package com.abdo.foveffects;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "foveffects", name = "FOV Effects", version = "1.0",
     clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class FovEffectsMod {

    private static Configuration config;
    private static float scale = 1.0f; // 1.0 = 100% ، 0.0 = 0%

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        scale = (float) config.get("general", "fovEffectsScale", 1.0,
                "From 0.0 to 1.0").getDouble();
        if (config.hasChanged()) config.save();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        ClientCommandHandler.instance.registerCommand(new FovFxCommand());
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        event.newfov = 1.0f + (event.newfov - 1.0f) * scale;
    }

    private static void setScale(float value) {
        scale = Math.max(0f, Math.min(1f, value));
        config.get("general", "fovEffectsScale", 1.0).set((double) scale);
        config.save();
    }

    public static class FovFxCommand extends CommandBase {
        @Override
        public String getCommandName() { return "fovfx"; }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/fovfx <0-100>";
        }

        @Override
        public int getRequiredPermissionLevel() { return 0; }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            if (args.length != 1) {
                sender.addChatMessage(new ChatComponentText(
                        "FOV Effects: " + Math.round(scale * 100) + "%  |  " + getCommandUsage(sender)));
                return;
            }
            try {
                float percent = Float.parseFloat(args[0]);
                setScale(percent / 100f);
                sender.addChatMessage(new ChatComponentText(
                        "FOV Effects = " + Math.round(scale * 100) + "%"));
            } catch (NumberFormatException e) {
                sender.addChatMessage(new ChatComponentText("Enter a number from 0 to 100"));
            }
        }
    }
}
