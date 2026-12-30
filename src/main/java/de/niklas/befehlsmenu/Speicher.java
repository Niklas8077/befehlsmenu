package de.niklas.befehlsmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Speicher {
    public record Befehl(String name, String text) {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DATEI = FabricLoader.getInstance().getConfigDir().resolve("befehlsmenu.json");
    public static final List<Befehl> BEFEHLE = laden();

    private static List<Befehl> laden() {
        if (!Files.exists(DATEI)) return new ArrayList<>();
        try {
            Befehl[] gelesen = GSON.fromJson(Files.readString(DATEI), Befehl[].class);
            return gelesen == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(gelesen));
        } catch (IOException | RuntimeException e) {
            // Kaputte Datei sichern, damit sie nicht überschrieben wird
            try {
                Files.copy(DATEI, DATEI.resolveSibling("befehlsmenu.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {}
            return new ArrayList<>();
        }
    }

    public static void speichern() {
        try {
            Files.writeString(DATEI, GSON.toJson(BEFEHLE));
        } catch (IOException e) {
            System.err.println("Befehlsmenü: Speichern fehlgeschlagen: " + e);
        }
    }
}
