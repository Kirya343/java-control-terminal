package io.github.kirya343.terminal.console;

import java.util.ArrayList;
import java.util.List;

import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.Display;
import org.jline.utils.WCWidth;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DiagnosticScreenRenderer {

    private final String applicationName;

    private final Terminal terminal;
    private final Display display;

    public DiagnosticScreenRenderer(
        String applicationName,
        Terminal terminal
    ) {
        this.terminal = terminal;
        this.applicationName = applicationName;
        this.display = new Display(terminal, true);
        this.display.resize(terminal.getSize());
    }

    public synchronized void render(DiagnosticScreenFrame frame) {
        List<String> lines = new ArrayList<>();

        int width = terminal.getSize().getColumns();
        int innerWidth = width - 2;

        renderHeader(
            lines, 
            frame.status(), 
            innerWidth
        );

        renderContent(
            lines,
            frame.content(),
            frame.contentHeight(),
            innerWidth
        );

        renderFooter(
            lines,
            frame.input(),
            innerWidth
        );

        List<AttributedString> attributedLines = lines.stream()
            .map(AttributedString::new)
            .toList();

        display.resize(terminal.getSize());
        display.update(attributedLines, -1);

        positionCursor(frame);

        terminal.flush();
    }

    private void renderHeader(
        List<String> lines,
        String status,
        int innerWidth
    ) {
        String title = " " + applicationName.toUpperCase() + " ";
        int titleWidth = displayWidth(title);

        int remainingWidth = Math.max(0, innerWidth - titleWidth);

        lines.add(
            "┌"
                + title
                + "─".repeat(remainingWidth)
                + "┐"
        );

        lines.add(
            "│"
                + padRight(" Status: " + status, innerWidth)
                + "│"
        );

        lines.add("├" + "─".repeat(innerWidth) + "┤");
    }

    private void renderContent(
        List<String> lines,
        List<String> content,
        int contentHeight,
        int innerWidth
    ) {
        for (int i = 0; i < contentHeight; i++) {
            String contentLine = i < content.size()
                ? " " + content.get(i)
                : "";

            lines.add(
                "│"
                    + padRight(contentLine, innerWidth)
                    + "│"
            );
        }
    }

    private void renderFooter(
        List<String> lines,
        String input,
        int innerWidth
    ) {
        lines.add("├" + "─".repeat(innerWidth) + "┤");

        lines.add(
            "│"
                + padRight(" > " + input, innerWidth)
                + "│"
        );

        lines.add("└" + "─".repeat(innerWidth) + "┘");
    }

    private String padRight(String value, int width) {
        StringBuilder result = new StringBuilder();
        int currentWidth = 0;

        for (int i = 0; i < value.length();) {
            int codePoint = value.codePointAt(i);
            int charWidth = Math.max(0, WCWidth.wcwidth(codePoint));

            if (currentWidth + charWidth > width) {
                break;
            }

            result.appendCodePoint(codePoint);
            currentWidth += charWidth;

            i += Character.charCount(codePoint);
        }

        if (currentWidth < width) {
            result.append(" ".repeat(width - currentWidth));
        }

        return result.toString();
    }

    private int displayWidth(String value) {
        return value.codePoints()
            .map(codePoint -> Math.max(0, WCWidth.wcwidth(codePoint)))
            .sum();
    }

    private void positionCursor(DiagnosticScreenFrame frame) {
        int row = terminal.getSize().getRows() - 2;
        int width = terminal.getSize().getColumns();

        int cursor = Math.max(
            0,
            Math.min(frame.cursorPosition(), frame.input().length())
        );

        String prefix = frame.input().substring(0, cursor);

        int column = 4 + displayWidth(prefix);
        column = Math.min(column, width - 1);

        terminal.writer().print(
            "\033[" + row + ";" + column + "H"
        );
    }
}