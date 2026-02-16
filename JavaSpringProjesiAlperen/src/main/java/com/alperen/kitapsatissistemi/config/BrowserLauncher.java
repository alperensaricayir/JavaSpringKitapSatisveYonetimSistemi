package com.alperen.kitapsatissistemi.config;

import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;

import java.awt.Desktop;
import java.net.URI;

@Component
@Profile("!test")
public class BrowserLauncher {

    @EventListener(ApplicationReadyEvent.class)
    public void openHomePage() {
        try {
            // Small delay to ensure the server is fully ready
            Thread.sleep(500);
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(new URI("http://localhost:8086"));
                }
            }
        } catch (Exception ignored) {
            // In server/headless environments, just skip opening the browser
        }
    }
}



