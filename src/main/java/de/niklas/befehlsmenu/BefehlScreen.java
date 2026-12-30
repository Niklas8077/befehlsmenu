package de.niklas.befehlsmenu;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BefehlScreen extends Screen {
    private EditBox nameFeld;
    private EditBox textFeld;
    private int seite = 0;

    public BefehlScreen() {
        super(Component.literal("Befehlsmenü"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 150;
        String alterName = nameFeld == null ? "" : nameFeld.getValue();
        String alterText = textFeld == null ? "" : textFeld.getValue();

        nameFeld = new EditBox(this.font, x, 20, 80, 20, Component.literal("Name"));
        nameFeld.setHint(Component.literal("Name"));
        nameFeld.setValue(alterName);
        addRenderableWidget(nameFeld);

        textFeld = new EditBox(this.font, x + 84, 20, 150, 20, Component.literal("Befehl"));
        textFeld.setMaxLength(256);
        textFeld.setHint(Component.literal("/time set day"));
        textFeld.setValue(alterText);
        addRenderableWidget(textFeld);

        addRenderableWidget(Button.builder(Component.literal("Speichern"), b -> hinzufuegen())
                .bounds(x + 238, 20, 62, 20).build());

        int proSeite = Math.max(1, (this.height - 90) / 24);
        int seiten = Math.max(1, (Speicher.BEFEHLE.size() + proSeite - 1) / proSeite);
        seite = Math.min(seite, seiten - 1);

        int ende = Math.min(Speicher.BEFEHLE.size(), (seite + 1) * proSeite);
        for (int i = seite * proSeite; i < ende; i++) {
            Speicher.Befehl befehl = Speicher.BEFEHLE.get(i);
            int y = 50 + (i - seite * proSeite) * 24;
            addRenderableWidget(Button.builder(Component.literal(befehl.name()), b -> ausfuehren(befehl.text()))
                    .bounds(x, y, 276, 20).build());
            addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                Speicher.BEFEHLE.remove(befehl);
                Speicher.speichern();
                rebuildWidgets();
            }).bounds(x + 280, y, 20, 20).build());
        }

        if (seiten > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), b -> {
                seite = Math.max(0, seite - 1);
                rebuildWidgets();
            }).bounds(x, this.height - 28, 40, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> {
                seite++;
                rebuildWidgets();
            }).bounds(x + 260, this.height - 28, 40, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Schließen"), b -> onClose())
                .bounds(x + 100, this.height - 28, 100, 20).build());
    }

    private void hinzufuegen() {
        String text = textFeld.getValue().trim();
        if (text.isEmpty()) return;
        String name = nameFeld.getValue().trim();
        Speicher.BEFEHLE.add(new Speicher.Befehl(name.isEmpty() ? text : name, text));
        Speicher.speichern();
        nameFeld.setValue("");
        textFeld.setValue("");
        rebuildWidgets();
    }

    private void ausfuehren(String text) {
        var player = this.minecraft.player;
        onClose();
        if (player == null) return;
        if (text.startsWith("/")) player.connection.sendCommand(text.substring(1));
        else player.connection.sendChat(text);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
