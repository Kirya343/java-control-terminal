package io.github.kirya343.terminal.console;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.impl.BufferImpl;
import org.jline.reader.Buffer;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.InfoCmp;

import io.github.kirya343.terminal.command.execution.CommandExecutor;
import io.github.kirya343.terminal.runtime.TerminalConfig;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import static org.jline.keymap.KeyMap.ctrl;
import static org.jline.keymap.KeyMap.key;

@Slf4j
public class DiagnosticTerminal {

    private static final String INSERT = "INSERT";
    private static final String ENTER = "ENTER";
    private static final String BACKSPACE = "BACKSPACE";
    private static final String DELETE = "DELETE";
    private static final String LEFT = "LEFT";
    private static final String RIGHT = "RIGHT";
    private static final String UP = "UP";
    private static final String DOWN = "DOWN";
    private static final String HOME = "HOME";
    private static final String END = "END";
    private static final String EXIT = "EXIT";
    private static final String PAGE_UP = "PAGE_UP";
    private static final String PAGE_DOWN = "PAGE_DOWN";

    private final Terminal terminal;
    private final BindingReader bindingReader;
    private final Buffer inputBuffer;
    private final KeyMap<String> keyMap;
    private final TerminalConfig config;

    @Getter
    private final DiagnosticScreen screen;

    @Getter
    private final CommandExecutor commandExecutor;

    private boolean running;

    private final List<String> commandHistory = new ArrayList<>();
    private int historyIndex = 0;

    public DiagnosticTerminal(
        Terminal terminal,
        DiagnosticScreen screen,
        CommandExecutor commandExecutor,
        TerminalConfig config
    ) {
        this.terminal = terminal;
        this.screen = screen;
        this.commandExecutor = commandExecutor;

        this.bindingReader = new BindingReader(terminal.reader());
        this.inputBuffer = new BufferImpl();
        this.keyMap = createKeyMap();
        this.config = config;
    }

    public void start() throws IOException {
        Attributes originalAttributes = terminal.enterRawMode();

        try {
            terminal.puts(InfoCmp.Capability.enter_ca_mode);
            terminal.puts(InfoCmp.Capability.keypad_xmit);

            running = true;

            screen.setInput("");

            for (String command : config.getStartupCommands()) {
                commandExecutor.execute(command);
            }

            while (running) {
                String binding = bindingReader.readBinding(keyMap);

                if (binding == null) {
                    break;
                }

                handleBinding(binding);
            }
        } finally {
            running = false;

            terminal.puts(InfoCmp.Capability.exit_ca_mode);
            terminal.puts(InfoCmp.Capability.keypad_local);

            terminal.setAttributes(originalAttributes);
            terminal.flush();
        }
    }

    private KeyMap<String> createKeyMap() {
        KeyMap<String> map = new KeyMap<>();

        map.bind(INSERT, KeyMap.range(" -~"));
        map.setUnicode(INSERT);
        map.setNomatch(null);

        map.bind(ENTER, ctrl('M'), ctrl('J'));
        map.bind(EXIT, ctrl('C'), ctrl('D'));

        map.bind(BACKSPACE, ctrl('H'), KeyMap.del());
        map.bind(DELETE, key(terminal, InfoCmp.Capability.key_dc));

        map.bind(LEFT, key(terminal, InfoCmp.Capability.key_left));
        map.bind(RIGHT, key(terminal, InfoCmp.Capability.key_right));
        map.bind(UP, key(terminal, InfoCmp.Capability.key_up));
        map.bind(DOWN, key(terminal, InfoCmp.Capability.key_down));

        map.bind(PAGE_UP, key(terminal, InfoCmp.Capability.key_ppage));
        map.bind(PAGE_DOWN, key(terminal, InfoCmp.Capability.key_npage));

        map.bind(HOME, ctrl('A'), key(terminal, InfoCmp.Capability.key_home));
        map.bind(END, ctrl('E'), key(terminal, InfoCmp.Capability.key_end));

        return map;
    }

    private void handleBinding(String binding) {
        switch (binding) {
            case INSERT -> insertCharacter();
            case ENTER -> submitCommand();
            case BACKSPACE -> inputBuffer.backspace();
            case DELETE -> inputBuffer.delete();
            case LEFT -> inputBuffer.move(-1);
            case RIGHT -> inputBuffer.move(1);
            case UP -> previousCommand();
            case DOWN -> nextCommand();
            case PAGE_UP -> screen.scrollUp(3);
            case PAGE_DOWN -> screen.scrollDown(3);
            case HOME -> inputBuffer.cursor(0);
            case END -> inputBuffer.cursor(inputBuffer.length());
            case EXIT -> running = false;
        }

        updateInput();
    }

    private void insertCharacter() {
        String sequence = bindingReader.getLastBinding();

        if (sequence == null) {
            return;
        }

        sequence.codePoints().forEach(inputBuffer::write);
    }

    private void submitCommand() {
        String command = inputBuffer.toString().trim();

        inputBuffer.clear();

        if (command.equalsIgnoreCase("exit")) {
            running = false;
            return;
        }

        if (!command.isEmpty()) {
            commandHistory.add(command);
            historyIndex = commandHistory.size();

            commandExecutor.execute(command);
        }
    }

    private void updateInput() {
        screen.setInput(inputBuffer.toString());
    }

    private void previousCommand() {
        if (historyIndex > 0) {
            historyIndex--;
            inputBuffer.clear();
            inputBuffer.write(commandHistory.get(historyIndex));
        }
    }

    private void nextCommand() {
        if (historyIndex < commandHistory.size() - 1) {
            historyIndex++;
            inputBuffer.clear();
            inputBuffer.write(commandHistory.get(historyIndex));
        } else {
            historyIndex = commandHistory.size();
            inputBuffer.clear();
        }
    }
}