package io.github.kirya343.terminal.command.builtin;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import io.github.kirya343.terminal.api.annotations.Command;
import io.github.kirya343.terminal.api.annotations.CommandGroup;
import io.github.kirya343.terminal.api.annotations.CommandParam;
import io.github.kirya343.terminal.api.provider.StreamingDataProvider;
import io.github.kirya343.terminal.command.result.CommandResult;
import io.github.kirya343.terminal.command.result.StreamMode;
import io.github.kirya343.terminal.command.result.StreamingResult;
import io.github.kirya343.terminal.command.result.TextResult;

@CommandGroup("logs")
public class LogsCommands {

    private int limit = 50;
    private static final Path LOG_FILE = Path.of(
        "logs/application.log"
    );

    @Command(
        description = "Shows application logs"
    )
    public CommandResult getLogs(
        @CommandParam(
            value = "follow",
            aliases = {"f"}, 
            optional = true,
            description = "Follow logs continuously"
        ) boolean follow,
        @CommandParam(
            value = "limit",
            aliases = {"l"}, 
            optional = true,
            description = "Limits logs visibility"
        ) Integer limit
    ) {

        if (limit != null) {
            this.limit = limit;
        }

        if (follow) {
            return new StreamingResult(
                createLogProvider(),
                StreamMode.APPEND
            );
        }

        try (Stream<String> lines = Files.lines(LOG_FILE)) {
            List<String> result = lines.toList();

            int start = Math.max(0, result.size() - this.limit);

            return new TextResult(
                String.join(
                    System.lineSeparator(),
                    result.subList(start, result.size())
                )
            );
        } catch (IOException exception) {
            return new TextResult(
                "Failed to read logs: " + exception.getMessage()
            );
        }
    }

    private StreamingDataProvider createLogProvider() {
        return new StreamingDataProvider() {
            private long position;
            private boolean initialized;

            @Override
            public synchronized String getData() {
                StringBuilder content = new StringBuilder();

                try (RandomAccessFile file = new RandomAccessFile(
                    LOG_FILE.toFile(),
                    "r"
                )) {
                    if (!initialized) {
                        List<String> lines = Files.readAllLines(LOG_FILE);
                        int start = Math.max(0, lines.size() - limit);

                        content.append(
                            String.join(
                                System.lineSeparator(),
                                lines.subList(start, lines.size())
                            )
                        );

                        position = file.length();
                        initialized = true;

                        return content.toString();
                    }

                    if (file.length() < position) {
                        position = 0;
                    }

                    file.seek(position);

                    String line;

                    while ((line = file.readLine()) != null) {
                        if (!content.isEmpty()) {
                            content.append(System.lineSeparator());
                        }

                        content.append(decodeLine(line));
                    }

                    position = file.getFilePointer();

                } catch (IOException exception) {
                    return "Failed to read logs: " + exception.getMessage();
                }

                return content.toString();
            }
        };
    }

    private String decodeLine(String line) {
        return new String(
            line.getBytes(StandardCharsets.ISO_8859_1),
            StandardCharsets.UTF_8
        );
    }
}