package com.xurify.elytraassistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class LocalizationConsistencyTest {
  private static final Gson GSON = new Gson();
  private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

  @Test
  void allLocaleFilesMatchEnglishKeys() throws IOException {
    Path langDirectory = Path.of("src/main/resources/assets/elytraassistant/lang");
    Map<String, String> english = readLangFile(langDirectory.resolve("en_us.json"));
    Set<String> expectedKeys = english.keySet();

    List<Path> localeFiles;
    try (Stream<Path> paths = Files.list(langDirectory)) {
      localeFiles = paths.filter(path -> path.toString().endsWith(".json")).toList();
    }

    assertTrue(localeFiles.size() >= 10, "Expected at least 10 locale files");

    for (Path localeFile : localeFiles) {
      Map<String, String> translations = readLangFile(localeFile);
      assertEquals(
          expectedKeys,
          translations.keySet(),
          "Locale file key mismatch in " + localeFile.getFileName());
    }
  }

  private static Map<String, String> readLangFile(Path path) throws IOException {
    String json = Files.readString(path, StandardCharsets.UTF_8);
    return GSON.fromJson(json, MAP_TYPE);
  }
}
