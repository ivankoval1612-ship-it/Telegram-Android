package org.telegram.mod.links;

import android.util.Base64;

import org.json.JSONObject;
import org.telegram.messenger.FileLog;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Asks what is already known about an address; it never submits pages for scanning. */
final class VirusTotal {
    static final int OK = 0, UNKNOWN = 1, BAD_KEY = 2, LIMIT = 3, ERROR = 4;

    static final class Answer {
        int status = ERROR;
        int malicious, suspicious;
    }

    private VirusTotal() {
    }

    /** Blocking network call. */
    static Answer lookup(String url, String apiKey) {
        Answer answer = new Answer();
        HttpURLConnection connection = null;
        try {
            int hash = url.indexOf('#');
            String clean = hash < 0 ? url : url.substring(0, hash);
            String id = Base64.encodeToString(clean.getBytes(StandardCharsets.UTF_8), Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            connection = (HttpURLConnection) new URL("https://www.virustotal.com/api/v3/urls/" + id).openConnection();
            connection.setRequestProperty("x-apikey", apiKey);
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(6000);
            int code = connection.getResponseCode();
            if (code == 404) answer.status = UNKNOWN;
            else if (code == 401 || code == 403) answer.status = BAD_KEY;
            else if (code == 429) answer.status = LIMIT;
            else if (code == 200) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (InputStream in = connection.getInputStream()) {
                    byte[] buffer = new byte[8192];
                    for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                }
                JSONObject stats = new JSONObject(out.toString("UTF-8"))
                        .getJSONObject("data").getJSONObject("attributes").getJSONObject("last_analysis_stats");
                answer.malicious = stats.getInt("malicious");
                answer.suspicious = stats.getInt("suspicious");
                answer.status = OK;
            }
        } catch (Exception e) {
            FileLog.e(e);
        } finally {
            if (connection != null) connection.disconnect();
        }
        return answer;
    }
}
