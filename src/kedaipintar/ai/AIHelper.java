package kedaipintar.ai;

import kedaipintar.exceptions.AIServiceException;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * EVERY AI request in the app goes through this class (rule from the brief).
 *
 * How it works, step by step:
 *  1. Read API_URL, API_KEY and MODEL from config.txt  (the key is never in the code)
 *  2. Build the JSON request by hand with Strings      (no JSON library allowed)
 *  3. Send it with HttpURLConnection
 *  4. Cut the AI's answer out of the JSON reply with indexOf / substring
 *  5. Save the answer to ai_log.txt
 *  If anything fails -> throw AIServiceException, and the GUI shows the fallback tips.
 *
 * Works with any "OpenAI-style" chat API (ILMU, Z.ai GLM, OpenAI, ...): just change config.txt.
 * Explained in the video by: Tayasir
 */
public class AIHelper {
    public static final String CONFIG_FILE = "config.txt";
    public static final String LOG_FILE = "ai_log.txt";

    private static final String SYSTEM_PROMPT =
            "You are KedaiPintar, a friendly business advisor for small Malaysian shops. "
          + "Give short, practical advice in plain text. No markdown, no tables.";

    private String apiUrl;
    private String apiKey;
    private String model;

    /** Sends one prompt to the AI and returns its reply as plain text. */
    public String ask(String prompt) throws AIServiceException {
        loadConfig();

        // ---- 2. build the JSON body by hand ----
        String body = "{"
                + "\"model\":\"" + escape(model) + "\","
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escape(SYSTEM_PROMPT) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escape(prompt) + "\"}"
                + "],"
                + "\"temperature\":0.7"
                + "}";

        // ---- 3. send it ----
        String json;
        try {
            HttpURLConnection con = (HttpURLConnection) URI.create(apiUrl).toURL().openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Authorization", "Bearer " + apiKey);
            con.setConnectTimeout(10000);   // 10 s to connect
            con.setReadTimeout(60000);      // 60 s for the answer
            con.setDoOutput(true);
            try (OutputStream os = con.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int code = con.getResponseCode();
            InputStream in = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
            json = readAll(in);
            if (code < 200 || code >= 300) {
                throw new AIServiceException("AI server error " + code + ": " + shorten(json));
            }
        } catch (IOException e) {
            throw new AIServiceException("Cannot reach the AI service (check internet): " + e.getMessage());
        }

        // ---- 4. cut the answer out of the JSON ----
        String reply = extractContent(json);

        // ---- 5. log it ----
        log(reply);
        return reply;
    }

    /** Reads config.txt lines like KEY=value. Throws AIServiceException if missing or empty. */
    private void loadConfig() throws AIServiceException {
        File f = new File(CONFIG_FILE);
        if (!f.exists()) {
            throw new AIServiceException("config.txt not found. Copy config.example.txt to config.txt and add your key.");
        }
        apiUrl = null; apiKey = null; model = null;
        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                int eq = line.indexOf('=');
                if (eq < 0 || line.trim().startsWith("#")) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (key.equals("API_URL")) apiUrl = value;
                if (key.equals("API_KEY")) apiKey = value;
                if (key.equals("MODEL"))   model = value;
            }
        } catch (IOException e) {
            throw new AIServiceException("Could not read config.txt: " + e.getMessage());
        }
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("PASTE")) {
            throw new AIServiceException("No API key in config.txt.");
        }
        if (apiUrl == null || apiUrl.isEmpty() || model == null || model.isEmpty()) {
            throw new AIServiceException("API_URL or MODEL missing in config.txt.");
        }
    }

    /**
     * Finds  "content":"....."  in the reply and returns the text inside the quotes.
     * We look for the LAST message content, so the system/user echo (if any) is skipped.
     */
    static String extractContent(String json) throws AIServiceException {
        String marker = "\"content\"";
        int pos = json.lastIndexOf(marker);
        if (pos < 0) throw new AIServiceException("Unexpected AI reply: " + shorten(json));

        int colon = json.indexOf(':', pos + marker.length());
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;   // skip spaces
        if (i >= json.length() || json.charAt(i) != '"') {
            throw new AIServiceException("The AI returned an empty answer.");      // e.g. "content": null
        }

        // walk forward until the closing quote that is NOT escaped (\")
        StringBuilder sb = new StringBuilder();
        i++;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(i + 1);
                if (n == 'n') sb.append('\n');
                else if (n == 't') sb.append('\t');
                else if (n == 'r') { /* skip */ }
                else if (n == 'u' && i + 5 < json.length()) {            // é style characters
                    sb.append((char) Integer.parseInt(json.substring(i + 2, i + 6), 16));
                    i += 4;
                }
                else sb.append(n);                                        // \" \\ \/
                i += 2;
            } else if (c == '"') {
                break;                                                    // end of the text
            } else {
                sb.append(c);
                i++;
            }
        }
        String text = sb.toString().trim();
        if (text.isEmpty()) throw new AIServiceException("The AI returned an empty answer.");
        return text;
    }

    /** Makes text safe to put inside a JSON string. */
    static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': break;
                case '\t': sb.append("\\t");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Appends every AI reply to ai_log.txt with the time. */
    private void log(String reply) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, StandardCharsets.UTF_8, true))) {
            pw.println("[" + time + "] " + reply.replace("\n", " | "));
        } catch (IOException e) {
            System.out.println("Could not write ai_log.txt: " + e.getMessage());
        }
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static String shorten(String s) {
        return s.length() > 200 ? s.substring(0, 200) + "..." : s;
    }
}
