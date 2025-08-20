package org.example;

import org.json.JSONArray;
import org.json.JSONObject;
import okhttp3.*;



    public class GptClient {
        private final String baseUrl;
        private final String id;
        private final OkHttpClient client = new OkHttpClient();
        public static final String DEFAULT_BASE_URL = "https://app.seker.live/fm1/";

        public GptClient() {
                String envBase = System.getenv("SEKER_BASE_URL");
                if (envBase == null || envBase.isEmpty()) envBase = DEFAULT_BASE_URL;
                this.baseUrl = envBase.endsWith("/") ? envBase : envBase + "/";

                String envId = System.getenv("SEKER_ID");
                if (envId == null || envId.isEmpty()) {
                    envId = "213431851"; // ← לשימוש זמני בלבד, להסיר לפני דחיפה ל-Git
                }
                this.id = envId;
            }

        public String sendMessage(String message) {
            if (id == null || id.isEmpty()) return null;

            JSONObject json = new JSONObject();
            json.put("id", id);
            json.put("text", message);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(baseUrl + "send-message")
                    .post(body)
                    .build();

            try (Response resp = client.newCall(request).execute()) {
                if (!resp.isSuccessful()) return null;
                String s = resp.body().string();
                try {
                    JSONObject obj = new JSONObject(s);
                    if (obj.has("extra")) return obj.getString("extra");
                } catch (Exception ignore) {}
                return s;
            } catch (Exception e) {
                return null;
            }
        }

        public PollData generatePollFromTopic(String topic) {
            String prompt =
                    "תייצר שאלה אחת לסקר לפי הנושא: \"" + topic + "\". " +
                            "תחזיר רק JSON: {\"question\":\"...\",\"options\":[\"...\",\"...\"]} " +
                            "2–4 אפשרויות קצרות.";
            String extra = sendMessage(prompt);
            if (extra == null) return null;
            try {
                JSONObject obj = new JSONObject(extra);
                String q = obj.optString("question", null);
                JSONArray arr = obj.optJSONArray("options");
                if (q == null || arr == null) return null;
                int n = arr.length();
                if (n < 2 || n > 4) return null;
                String[] opts = new String[n];
                int i = 0;
                while (i < n) { opts[i] = arr.getString(i); i = i + 1; }
                return new PollData(q, opts);
            } catch (Exception e) {
                return null;
            }
        }

        public static class PollData {
            public final String question;
            public final String[] options;
            public PollData(String q, String[] o) { this.question = q; this.options = o; }
        }
    }


