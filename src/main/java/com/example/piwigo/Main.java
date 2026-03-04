package com.example.piwigo;

import javax.swing.*;
import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class Main {
    private JFrame frame;
    private JTextArea outputArea;
    private JTextField serverField;
    private CloseableHttpClient httpClient;
    private String authHeader = "pkid-20251124-TESVRtLQjT2uSJRI2yp5:D1TEBmLMOvDpc7dbvrNjREYxrU29weWo2yBdmtxy";

    public Main() {
        // Create HTTP client with connection pooling
        this.httpClient = HttpClients.createDefault();
        initializeGUI();
    }

    private void initializeGUI() {
        frame = new JFrame("Piwigo API Client - Apache HttpClient");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(outputArea);

        // Server input panel
        JPanel serverPanel = new JPanel();
        serverPanel.add(new JLabel("Server:"));
        serverField = new JTextField("https://andyhayman.org/piwigo", 40);
        serverPanel.add(serverField);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        
        JButton categoriesButton = new JButton("Get Categories");
        categoriesButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        categoriesButton.addActionListener(e -> executeHttpRequest("pwg.categories.getList"));
        buttonPanel.add(categoriesButton);

        JButton usersButton = new JButton("Get Users");
        usersButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        usersButton.addActionListener(e -> executeHttpRequest("pwg.users.getList"));
        buttonPanel.add(usersButton);

        JButton checkUploadButton = new JButton("Check Upload Ready");
        checkUploadButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        checkUploadButton.addActionListener(e -> executeHttpRequest("pwg.images.checkUpload"));
        buttonPanel.add(checkUploadButton);

        JButton uploadButton = new JButton("Upload Images");
        uploadButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        uploadButton.addActionListener(e -> handleUpload());
        buttonPanel.add(uploadButton);

        JButton uploadAsyncButton = new JButton("Upload Async");
        uploadAsyncButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        uploadAsyncButton.addActionListener(e -> handleUploadAsync());
        buttonPanel.add(uploadAsyncButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        clearButton.addActionListener(e -> outputArea.setText(""));
        buttonPanel.add(clearButton);

        // Top panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new java.awt.GridLayout(2, 1));
        topPanel.add(serverPanel);
        topPanel.add(buttonPanel);

        frame.add(topPanel, "North");
        frame.add(scrollPane, "Center");

        frame.setVisible(true);
    }

    private void executeHttpRequest(String method) {
        outputArea.append("Executing request for " + method + "...\n");
        new Thread(() -> {
            try {
                String server = serverField.getText().trim();
                if (!server.endsWith("/")) {
                    server += "/";
                }
                server += "ws.php";

                String url = server + "?method=" + method + "&format=json";
                HttpGet httpGet = new HttpGet(url);
                httpGet.setHeader("Authorization", authHeader);

                try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                    String responseBody = EntityUtils.toString(response.getEntity());
                    
                    // Debug logging
                    outputArea.append("DEBUG: Response length: " + responseBody.length() + "\n");
                    if (responseBody.length() < 500) {
                        outputArea.append("DEBUG: Full response: " + responseBody + "\n");
                    }
                    
                    // Format output based on method
                    String result = responseBody;
                    if (method.equals("pwg.users.getList")) {
                        result = formatUsersOutput(responseBody);
                    }
                    
                    final String finalResult = result;
                    SwingUtilities.invokeLater(() -> outputArea.append(finalResult + "\n"));
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> outputArea.append("Error: " + ex.getMessage() + "\n"));
                ex.printStackTrace();
            }
        }).start();
    }

    private String formatUsersOutput(String xmlResponse) {
        StringBuilder formatted = new StringBuilder();
        formatted.append("\n=== Users List ===\n");
        formatted.append(String.format("%-20s %-15s\n", "Username", "Role"));
        formatted.append("-".repeat(35)).append("\n");

        // Extract user elements from XML
        Pattern userPattern = Pattern.compile("<user>.*?</user>", Pattern.DOTALL);
        Matcher userMatcher = userPattern.matcher(xmlResponse);

        while (userMatcher.find()) {
            String userXml = userMatcher.group();
            
            // Extract username
            String username = extractXmlField(userXml, "username");
            
            // Extract status (which represents role)
            String status = extractXmlField(userXml, "status");
            
            if (!username.isEmpty()) {
                formatted.append(String.format("%-20s %-15s\n", username, status));
            }
        }

        return formatted.toString();
    }

    private String extractXmlField(String xml, String fieldName) {
        Pattern pattern = Pattern.compile("<" + fieldName + ">([^<]+)</" + fieldName + ">");
        Matcher matcher = pattern.matcher(xml);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    private String sanitizeJson(String s) {
        if (s == null) return "";
        String out = s.trim();
        // Remove UTF-8 BOM if present
        if (out.startsWith("\uFEFF")) {
            out = out.substring(1);
        }
        // Find first JSON object or array start
        int idxObj = out.indexOf('{');
        int idxArr = out.indexOf('[');
        if (idxObj == -1 && idxArr == -1) return out;
        int idx;
        if (idxObj == -1) idx = idxArr;
        else if (idxArr == -1) idx = idxObj;
        else idx = Math.min(idxObj, idxArr);
        if (idx > 0) out = out.substring(idx);
        return out;
    }

    private void handleUpload() {
        outputArea.append("Fetching categories...\n");
        
        new Thread(() -> {
            try {
                String serverBase = serverField.getText().trim();
                if (!serverBase.endsWith("/")) {
                    serverBase += "/";
                }
                final String server = serverBase + "ws.php";

                // Fetch categories using HttpClient
                String url = server + "?method=pwg.categories.getList&format=json";
                HttpGet httpGet = new HttpGet(url);
                httpGet.setHeader("Authorization", authHeader);

                String categoriesResponse;
                try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                    categoriesResponse = EntityUtils.toString(response.getEntity());
                }

                // Debug logging
                outputArea.append("DEBUG: Categories response length: " + categoriesResponse.length() + "\n");
                if (categoriesResponse.length() < 500) {
                    outputArea.append("DEBUG: Full response: " + categoriesResponse + "\n");
                }

                // Parse categories from JSON response
                java.util.List<String> categoryNames = new java.util.ArrayList<>();
                java.util.Map<String,String> nameToId = new java.util.HashMap<>();
                
                try {
                    JsonObject jsonResponse = JsonParser.parseString(categoriesResponse).getAsJsonObject();
                    if (jsonResponse.has("result")) {
                        JsonObject result = jsonResponse.getAsJsonObject("result");
                        if (result.has("categories")) {
                            JsonArray categories = result.getAsJsonArray("categories");
                            for (JsonElement elem : categories) {
                                JsonObject cat = elem.getAsJsonObject();
                                String id = cat.get("id").getAsString();
                                String name = cat.get("name").getAsString();
                                categoryNames.add(name);
                                nameToId.put(name, id);
                            }
                        }
                    }
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> outputArea.append("Error parsing JSON: " + e.getMessage() + "\n"));
                    return;
                }

                // Debug: log what we found (name + id)
                outputArea.append("Found " + categoryNames.size() + " categories\n");
                for (String cat : categoryNames) {
                    outputArea.append("  - " + cat + " (id=" + nameToId.get(cat) + ")\n");
                }

                if (categoryNames.isEmpty()) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(frame, "No categories found", "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    return;
                }

                // Show category selection dialog on UI thread
                SwingUtilities.invokeLater(() -> {
                    String selectedCategory = (String) JOptionPane.showInputDialog(
                        frame,
                        "Select category:",
                        "Category Selection",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        categoryNames.toArray(),
                        categoryNames.get(0)
                    );

                    if (selectedCategory == null) {
                        return;
                    }

                    // Get files using graphical file chooser - allow multiple selection
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("Select image files to upload");
                    fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                    fileChooser.setMultiSelectionEnabled(true);
                    
                    int result = fileChooser.showOpenDialog(frame);
                    if (result != JFileChooser.APPROVE_OPTION) {
                        return;
                    }

                    File[] files = fileChooser.getSelectedFiles();
                    if (files == null || files.length == 0) {
                        return;
                    }

                    // Resolve category id from selected name
                    String categoryId = nameToId.get(selectedCategory);
                    if (categoryId == null || categoryId.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Unable to determine category ID for " + selectedCategory, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Start upload with selected category and files
                    performUpload(server, selectedCategory, categoryId, files);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> outputArea.append("Error fetching categories: " + ex.getMessage() + "\n"));
                ex.printStackTrace();
            }
        }).start();
    }

    private void performUpload(String server, String categoryName, String categoryId, File[] files) {
        // Perform the uploads with session token
        outputArea.append("Getting session token...\n");
        new Thread(() -> {
            try {
                // First, get the session status to retrieve the pwg_token
                String statusUrl = server + "?method=pwg.session.getStatus&format=json";
                HttpGet statusGet = new HttpGet(statusUrl);
                statusGet.setHeader("Authorization", authHeader);

                String statusResponse;
                try (CloseableHttpResponse response = httpClient.execute(statusGet)) {
                    statusResponse = EntityUtils.toString(response.getEntity());
                }

                    String pwgToken = "";
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(statusResponse).getAsJsonObject();
                        if (jsonResponse.has("result")) {
                            JsonObject result = jsonResponse.getAsJsonObject("result");
                            if (result.has("pwg_token")) {
                                pwgToken = result.get("pwg_token").getAsString();
                            }
                        }
                    } catch (Exception e) {
                        SwingUtilities.invokeLater(() -> outputArea.append("Error parsing pwg_token: " + e.getMessage() + "\n"));
                    }

                if (pwgToken.isEmpty()) {
                    SwingUtilities.invokeLater(() -> outputArea.append("Failed to get pwg_token from session\n"));
                    return;
                }

                outputArea.append("Retrieved pwg_token: " + pwgToken + "\n");
                outputArea.append("Uploading " + files.length + " file(s) to category " + categoryName + " (id=" + categoryId + ")...\n");

                // Upload each file sequentially
                int uploadCount = 0;
                for (File file : files) {
                    uploadCount++;
                    outputArea.append("\n[" + uploadCount + "/" + files.length + "] Uploading: " + file.getName() + "\n");
                    uploadSingleFile(server, categoryId, pwgToken, file);
                }
                
                outputArea.append("\nAll " + uploadCount + " file(s) uploaded.\n");
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> outputArea.append("Error: " + ex.getMessage() + "\n"));
                ex.printStackTrace();
            }
        }).start();
    }

    private void uploadSingleFile(String server, String categoryId, String pwgToken, File file) {
        try {
            String safeName = file.getName();
            
            // Extract filename without extension for the 'name' parameter
            String nameOnly = safeName.lastIndexOf('.') > 0 
                ? safeName.substring(0, safeName.lastIndexOf('.'))
                : safeName;

            // Determine MIME type by extension
            String mimeType = "application/octet-stream";
            String lower = safeName.toLowerCase();
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) mimeType = "image/jpeg";
            else if (lower.endsWith(".png")) mimeType = "image/png";
            else if (lower.endsWith(".gif")) mimeType = "image/gif";

            // Build multipart form
            HttpPost uploadPost = new HttpPost(server);
            uploadPost.setHeader("Authorization", authHeader);

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addTextBody("method", "pwg.images.upload", ContentType.TEXT_PLAIN);
            builder.addTextBody("pwg_token", pwgToken, ContentType.TEXT_PLAIN);
            builder.addTextBody("category", categoryId, ContentType.TEXT_PLAIN);
            builder.addTextBody("name", nameOnly, ContentType.TEXT_PLAIN);
            builder.addBinaryBody("file", file, ContentType.create(mimeType), safeName);

            uploadPost.setEntity(builder.build());

            try (CloseableHttpResponse response = httpClient.execute(uploadPost)) {
                String responseBody = EntityUtils.toString(response.getEntity());
                final String result = responseBody;
                SwingUtilities.invokeLater(() -> outputArea.append(result + "\n"));
            }
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> outputArea.append("Error uploading " + file.getName() + ": " + ex.getMessage() + "\n"));
            ex.printStackTrace();
        }
    }

    private void handleUploadAsync() {
        outputArea.append("Fetching categories for async upload...\n");
        
        new Thread(() -> {
            try {
                String serverBase = serverField.getText().trim();
                if (!serverBase.endsWith("/")) {
                    serverBase += "/";
                }
                final String server = serverBase + "ws.php";

                // Fetch categories using HttpClient
                String url = server + "?method=pwg.categories.getList&format=json";
                HttpGet httpGet = new HttpGet(url);
                httpGet.setHeader("Authorization", authHeader);

                String categoriesResponse;
                try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                    categoriesResponse = EntityUtils.toString(response.getEntity());
                }

                // Parse categories from JSON response (sanitize and try lenient parsing if necessary)
                java.util.List<String> categoryNames = new java.util.ArrayList<>();
                java.util.Map<String,String> nameToId = new java.util.HashMap<>();

                // Quick debug info
                outputArea.append("DEBUG: Categories response length: " + (categoriesResponse == null ? 0 : categoriesResponse.length()) + "\n");
                if (categoriesResponse != null && categoriesResponse.length() < 800) {
                    outputArea.append("DEBUG: Full response: " + categoriesResponse + "\n");
                }

                String sanitized = sanitizeJson(categoriesResponse);
                JsonObject jsonResponse = null;
                try {
                    jsonResponse = JsonParser.parseString(sanitized).getAsJsonObject();
                } catch (com.google.gson.JsonSyntaxException ex) {
                    // Try lenient parsing with a JsonReader
                    try (java.io.StringReader sr = new java.io.StringReader(sanitized);
                         com.google.gson.stream.JsonReader jr = new com.google.gson.stream.JsonReader(sr)) {
                        jr.setLenient(true);
                        JsonElement el = JsonParser.parseReader(jr);
                        if (el != null && el.isJsonObject()) {
                            jsonResponse = el.getAsJsonObject();
                        }
                    } catch (Exception ex2) {
                        SwingUtilities.invokeLater(() -> outputArea.append("Error parsing JSON (lenient attempt): " + ex2.getMessage() + "\n"));
                        return;
                    }
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> outputArea.append("Error parsing JSON: " + e.getMessage() + "\n"));
                    return;
                }

                if (jsonResponse != null) {
                    try {
                        if (jsonResponse.has("result")) {
                            JsonObject result = jsonResponse.getAsJsonObject("result");
                            if (result.has("categories")) {
                                JsonArray categories = result.getAsJsonArray("categories");
                                for (JsonElement elem : categories) {
                                    JsonObject cat = elem.getAsJsonObject();
                                    String id = cat.has("id") ? cat.get("id").getAsString() : "";
                                    String name = cat.has("name") ? cat.get("name").getAsString() : "";
                                    if (!name.isEmpty()) {
                                        categoryNames.add(name);
                                        nameToId.put(name, id);
                                    }
                                }
                            }
                        }
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> outputArea.append("Error reading categories JSON: " + ex.getMessage() + "\n"));
                        return;
                    }
                }

                outputArea.append("Found " + categoryNames.size() + " categories\n");

                if (categoryNames.isEmpty()) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(frame, "No categories found", "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    return;
                }

                // Show category selection dialog on UI thread
                SwingUtilities.invokeLater(() -> {
                    String selectedCategory = (String) JOptionPane.showInputDialog(
                        frame,
                        "Select category:",
                        "Category Selection",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        categoryNames.toArray(),
                        categoryNames.get(0)
                    );

                    if (selectedCategory == null) {
                        return;
                    }

                    // Get files using graphical file chooser - allow multiple selection
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("Select image files for async upload");
                    fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                    fileChooser.setMultiSelectionEnabled(true);
                    
                    int result = fileChooser.showOpenDialog(frame);
                    if (result != JFileChooser.APPROVE_OPTION) {
                        return;
                    }

                    File[] files = fileChooser.getSelectedFiles();
                    if (files == null || files.length == 0) {
                        return;
                    }

                    // Resolve category id from selected name
                    String categoryId = nameToId.get(selectedCategory);
                    if (categoryId == null || categoryId.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Unable to determine category ID for " + selectedCategory, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Start async upload with selected category and files
                    performUploadAsync(server, selectedCategory, categoryId, files);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> outputArea.append("Error fetching categories: " + ex.getMessage() + "\n"));
                ex.printStackTrace();
            }
        }).start();
    }

    private void performUploadAsync(String server, String categoryName, String categoryId, File[] files) {
        outputArea.append("Preparing async upload of " + files.length + " file(s) to category " + categoryName + "...\n");
        new Thread(() -> {
            try {
                // Get session token for authentication
                String statusUrl = server + "?method=pwg.session.getStatus&format=json";
                HttpGet statusGet = new HttpGet(statusUrl);
                statusGet.setHeader("Authorization", authHeader);

                String statusResponse;
                try (CloseableHttpResponse response = httpClient.execute(statusGet)) {
                    statusResponse = EntityUtils.toString(response.getEntity());
                }

                    String pwgToken = "";
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(statusResponse).getAsJsonObject();
                        if (jsonResponse.has("result")) {
                            JsonObject result = jsonResponse.getAsJsonObject("result");
                            if (result.has("pwg_token")) {
                                pwgToken = result.get("pwg_token").getAsString();
                            }
                        }
                    } catch (Exception e) {
                        SwingUtilities.invokeLater(() -> outputArea.append("Error parsing pwg_token: " + e.getMessage() + "\n"));
                    }

                if (pwgToken.isEmpty()) {
                    SwingUtilities.invokeLater(() -> outputArea.append("Failed to get pwg_token from session\n"));
                    return;
                }

                outputArea.append("Retrieved pwg_token: " + pwgToken + "\n");

                // Upload each file with async method
                int uploadCount = 0;
                for (File file : files) {
                    uploadCount++;
                    outputArea.append("\n[" + uploadCount + "/" + files.length + "] Async uploading: " + file.getName() + "\n");
                    uploadSingleFileAsync(server, categoryId, pwgToken, file);
                }
                
                outputArea.append("\nAll " + uploadCount + " file(s) uploaded asynchronously.\n");
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> outputArea.append("Error: " + ex.getMessage() + "\n"));
                ex.printStackTrace();
            }
        }).start();
    }

    private void uploadSingleFileAsync(String server, String categoryId, String pwgToken, File file) {
        try {
            String safeName = file.getName();
            
            // Extract filename without extension for the 'name' parameter
            String nameOnly = safeName.lastIndexOf('.') > 0 
                ? safeName.substring(0, safeName.lastIndexOf('.'))
                : safeName;

            // Calculate MD5 checksum of the file
            byte[] fileBytes = readFileBytes(file);
            String fileMd5 = calculateMD5(fileBytes);
            outputArea.append("  File MD5: " + fileMd5 + "\n");

            // Determine MIME type by extension
            String mimeType = "application/octet-stream";
            String lower = safeName.toLowerCase();
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) mimeType = "image/jpeg";
            else if (lower.endsWith(".png")) mimeType = "image/png";
            else if (lower.endsWith(".gif")) mimeType = "image/gif";

            // Build multipart form for async upload
            HttpPost uploadPost = new HttpPost(server);
            uploadPost.setHeader("Authorization", authHeader);

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addTextBody("method", "pwg.images.uploadAsync", ContentType.TEXT_PLAIN);
            builder.addTextBody("pwg_token", pwgToken, ContentType.TEXT_PLAIN);
            builder.addTextBody("category", categoryId, ContentType.TEXT_PLAIN);
            builder.addTextBody("name", nameOnly, ContentType.TEXT_PLAIN);
            builder.addTextBody("filename", safeName, ContentType.TEXT_PLAIN);
            builder.addTextBody("chunks", "1", ContentType.TEXT_PLAIN);
            builder.addTextBody("chunk", "0", ContentType.TEXT_PLAIN);
            builder.addTextBody("original_sum", fileMd5, ContentType.TEXT_PLAIN);
            builder.addTextBody("chunk_sum", fileMd5, ContentType.TEXT_PLAIN);
            builder.addBinaryBody("file", file, ContentType.create(mimeType), safeName);

            uploadPost.setEntity(builder.build());

            try (CloseableHttpResponse response = httpClient.execute(uploadPost)) {
                String responseBody = EntityUtils.toString(response.getEntity());
                final String result = responseBody;
                SwingUtilities.invokeLater(() -> outputArea.append(result + "\n"));
            }
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> outputArea.append("Error uploading " + file.getName() + " (async): " + ex.getMessage() + "\n"));
            ex.printStackTrace();
        }
    }

    private byte[] readFileBytes(File file) throws Exception {
        FileInputStream fis = new FileInputStream(file);
        byte[] bytes = new byte[(int) file.length()];
        fis.read(bytes);
        fis.close();
        return bytes;
    }

    private String calculateMD5(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
