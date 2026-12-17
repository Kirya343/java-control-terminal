package io.github.kirya343.terminal.runtime;

import io.github.kirya343.terminal.application.ApplicationAdapter;

public class TerminalRuntimeBuilder {

    private final Class<?> applicationClass;
    private final String[] args;
    private final ApplicationAdapter adapter;

    private String applicationName;
    private TerminalConfig config = TerminalConfig.defaultConfig();

    public TerminalRuntimeBuilder(
        Class<?> applicationClass,
        String[] args,
        ApplicationAdapter adapter
    ) {
        this.applicationClass = applicationClass;
        this.applicationName = applicationClass.getSimpleName();
        this.args = args;
        this.adapter = adapter;
    }

    public TerminalRuntimeBuilder applicationName(String applicationName) {
        this.applicationName = applicationName;
        return this;
    }

    public TerminalRuntimeBuilder config(TerminalConfig config) {
        this.config = config;
        return this;
    }

    public void launch() {
        TerminalRuntime.launch(
            applicationClass,
            applicationName,
            args,
            adapter,
            config
        );
    }
}
