package spartancombat.config;

import spartancombat.SpartanCombat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ConfigMigrator {

    /**
     * Resets an enum config entry to the default value if the value is not loaded
     *
     * @param configFile   Config file
     * @param propertyKey  The exact property name in the .cfg file that stores the entry
     * @param defaultValue Default enum value replacement, should always be loaded
     * @param enumClass    Enum class
     */
    public static <T extends Enum<T>> void resetNonLoadedEnum(File configFile, String propertyKey, String defaultValue, Class<T> enumClass) {
        String rawKey = propertyKey.replace("\"", "");
        String unquotedPrefix = "S:" + rawKey;
        String quotedPrefix = "S:\"" + rawKey + "\"";

        try {
            List<String> lines = Files.readAllLines(configFile.toPath());
            List<String> updatedLines = new ArrayList<>(lines.size());
            boolean modified = false;
            boolean inTargetArray = false;

            for (String line : lines) {
                String trimmed = line.trim();

                // Check config arrays
                if (inTargetArray) {
                    // End of array, continue looking for more
                    if (trimmed.equals(">")) {
                        inTargetArray = false;
                        updatedLines.add(line);
                        continue;
                    }

                    // Keep
                    if (isEnumConstantLoaded(enumClass, trimmed)) {
                        updatedLines.add(line);
                    }
                    // Replace
                    else {
                        String indent = line.substring(0, line.indexOf(trimmed));
                        updatedLines.add(indent + defaultValue);
                        modified = true;
                    }
                    continue;
                }

                // Look for entry, can be single line or array
                String matchedPrefix = null;
                if (trimmed.startsWith(quotedPrefix)) {
                    matchedPrefix = quotedPrefix;
                }
                else if (trimmed.startsWith(unquotedPrefix)) {
                    matchedPrefix = unquotedPrefix;
                }

                if (matchedPrefix != null) {
                    String remainder = trimmed.substring(matchedPrefix.length()).trim();

                    // Case A: Multi-line array start -> S:"Enum Types" <
                    if (remainder.equals("<")) {
                        inTargetArray = true;
                        updatedLines.add(line);
                        continue;
                    }

                    // Case B: Single-line property -> S:key=VALUE
                    if (remainder.startsWith("=")) {
                        String currentValue = remainder.substring(1).trim();
                        if (!isEnumConstantLoaded(enumClass, currentValue)) {
                            String indent = line.substring(0, line.indexOf(matchedPrefix));
                            updatedLines.add(indent + matchedPrefix + "=" + defaultValue);
                            modified = true;
                            continue;
                        }
                    }
                }

                updatedLines.add(line);
            }

            if (modified) {
                Files.write(configFile.toPath(), updatedLines);
                SpartanCombat.LOGGER.info("Reset not loaded enum: {} in {}", enumClass, configFile.getName());
            }
        } catch (IOException e) {
            SpartanCombat.LOGGER.error("Failed resting not loaded enum: {} in {}, Loader Crash possible", enumClass, configFile.getName());
        }
    }

    private static <T extends Enum<T>> boolean isEnumConstantLoaded(Class<T> enumClass, String constantName) {
        if (constantName == null || constantName.isEmpty()) {
            return false;
        }
        try {
            Enum.valueOf(enumClass, constantName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
