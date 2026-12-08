package com.mininet;

import com.mininet.connectors.Connector;

import java.awt.GraphicsEnvironment;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * Point d'entrée.
 *   (sans argument)   ouvre la fenêtre MiniNet ; données gardées dans mininet-data.ser
 *   --trace           affiche dans la console chaque événement qui passe par le bus
 *   --demo            joue un scénario automatique de vérification (en mémoire, sans fenêtre)
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));

        List<String> options = List.of(args);
        if (options.contains("--demo")) {
            Demo.run();
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Pas d'écran graphique : lancez plutôt le scénario automatique avec --demo");
            return;
        }
        Connector.setTracing(options.contains("--trace"));
        new Configuration(Path.of("mininet-data.ser")).client().run();
    }
}
