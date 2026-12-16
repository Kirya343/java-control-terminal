package io.github.kirya343.terminal.console;

import java.util.List;

public record DiagnosticScreenFrame(
    String status,
    String input,
    List<String> content,
    int contentHeight,
    int cursorPosition
) {
    public DiagnosticScreenFrame {
        status = status == null ? "ONLINE" : status;
        input = input == null ? "" : input;
        content = List.copyOf(content);
        contentHeight = Math.max(1, contentHeight);
        cursorPosition = Math.max(0, cursorPosition);
    }
}