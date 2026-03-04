// Test the JSON parsing fix directly

import com.google.gson.*;

public class TestJsonParsing {
    public static void main(String[] args) {
        String testJson = "{\"stat\":\"ok\",\"result\":{\"categories\":[{\"id\":1,\"name\":\"Breightmet Wanderers\",\"comment\":\"\",\"permalink\":null,\"status\":\"public\"},{\"id\":2,\"name\":\"Test Category\",\"comment\":\"Test\",\"permalink\":null,\"status\":\"public\"}]}}";
        
        try {
            JsonObject jsonResponse = JsonParser.parseString(testJson).getAsJsonObject();
            if (jsonResponse.has("result")) {
                JsonObject result = jsonResponse.getAsJsonObject("result");
                if (result.has("categories")) {
                    JsonArray categories = result.getAsJsonArray("categories");
                    System.out.println("Found " + categories.size() + " categories:");
                    for (JsonElement elem : categories) {
                        JsonObject cat = elem.getAsJsonObject();
                        String id = cat.get("id").getAsString();
                        String name = cat.get("name").getAsString();
                        System.out.println("  - ID: " + id + ", Name: " + name);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
