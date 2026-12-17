package io.github.kirya343.terminal.runtime;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

public class TerminalConfig {

    private List<String> startupCommands = new ArrayList<>();

    @Getter 
    private Path logFile;

    public void addStartupTask(String command) {
        startupCommands.add(command);
    }

    public List<String> getStartupCommands() {
        return List.copyOf(startupCommands);
    }

    public static TerminalConfig defaultConfig() {
        TerminalConfig config = new TerminalConfig();

        config.addStartupTask("logs -f");

        return config;
    }

    public TerminalConfig logFile(Path path) {
        this.logFile = path;
        return this;
    }
}
