package com.tomergamertv.autoparkour.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "autoparkour.json");

    public boolean autoParkourEnabled = true;
    public boolean autoSprintEnabled = false;
    public double minDepth = 0.5;
    public double edgeDistance = 0.001;
    public boolean jumpWhileSneaking = false;
    public int minimumJumpCooldown = 10;

    public static ModConfig INSTANCE = new ModConfig();

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                INSTANCE = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException e) {
                System.err.println("Could not load Auto Parkour config!");
                e.printStackTrace();
            }
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (IOException e) {
            System.err.println("Could not save Auto Parkour config!");
            e.printStackTrace();
        }
    }
}
