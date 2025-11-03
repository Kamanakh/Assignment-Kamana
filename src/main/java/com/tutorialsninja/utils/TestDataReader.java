package com.tutorialsninja.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Utility class to read test data from JSON files
 */
public class TestDataReader {
    private static final Gson gson = new Gson();
    private static final String TEST_DATA_PATH = "/testdata/";

    /**
     * Read registration validation test data from JSON
     * @return Map of field names to list of invalid values
     */
    public static Map<String, List<String>> getRegistrationValidationData() {
        String fileName = "registration-validation-data.json";
        return readJsonFile(fileName, new TypeToken<Map<String, List<String>>>() {}.getType());
    }

    /**
     * Read error messages from JSON
     * @return Nested map of error messages
     */
    public static Map<String, Map<String, Map<String, String>>> getErrorMessages() {
        String fileName = "error-messages.json";
        return readJsonFile(fileName, new TypeToken<Map<String, Map<String, Map<String, String>>>>() {}.getType());
    }

    /**
     * Get specific error message by path
     * @param category Category (e.g., "registration", "login")
     * @param field Field name (e.g., "email", "password")
     * @param errorType Error type (e.g., "empty", "invalid_format")
     * @return Error message string
     */
    public static String getErrorMessage(String category, String field, String errorType) {
        Map<String, Map<String, Map<String, String>>> allErrors = getErrorMessages();

        if (allErrors.containsKey(category)) {
            Map<String, Map<String, String>> categoryErrors = allErrors.get(category);
            if (categoryErrors.containsKey(field)) {
                Map<String, String> fieldErrors = categoryErrors.get(field);
                return fieldErrors.getOrDefault(errorType, "");
            }
        }

        return "";
    }

    /**
     * Generic method to read JSON file from resources
     * @param fileName Name of the JSON file
     * @param type Type token for Gson deserialization
     * @param <T> Return type
     * @return Deserialized object
     */
    private static <T> T readJsonFile(String fileName, Type type) {
        try {
            String filePath = TEST_DATA_PATH + fileName;
            InputStream inputStream = TestDataReader.class.getResourceAsStream(filePath);

            if (inputStream == null) {
                throw new RuntimeException("Cannot find file: " + filePath);
            }

            InputStreamReader reader = new InputStreamReader(inputStream);
            return gson.fromJson(reader, type);

        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON file: " + fileName, e);
        }
    }
}
