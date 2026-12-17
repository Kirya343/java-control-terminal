package io.github.kirya343.terminal.application;

public interface ApplicationLifecycle {

    void onStarted();

    void onStopped();

    void onFailed(Throwable exception);
}