import java.net.*;
import java.io.*;
import java.util.*;

public class QuizLeaderboard {

    static String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static String REG_NO = "RA2311003011251";

    public static void main(String[] args) throws Exception {

        Map<String, Integer> scoreMap = new HashMap<>();
        Set<String> seen = new HashSet<>();

        for (int poll = 0; poll < 10; poll++) {

            System.out.println("\nCalling poll: " + poll);

            String urlStr = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;

            String res = fetch(urlStr);

            if (res == null || res.isEmpty()) continue;

            // 🔥 FIXED PARSING (SAFE)
            String[] parts = res.split("\\{");

            for (String p : parts) {

                if (p.contains("participant") && p.contains("score")) {

                    String participant = getValue(p, "participant");
                    String roundId = getValue(p, "roundId");
                    String scoreStr = getValue(p, "score");

                    // CLEAN score
                    scoreStr = scoreStr.replaceAll("[^0-9]", "");
                    if (scoreStr.length() == 0) continue;

                    int score = Integer.parseInt(scoreStr);

                    String key = roundId + "_" + participant;

                    if (!seen.contains(key)) {
                        seen.add(key);
                        scoreMap.put(participant,
                                scoreMap.getOrDefault(participant, 0) + score);
                    }
                }
            }

            Thread.sleep(5000);
        }

        // SORT
        List<Map.Entry<String, Integer>> list = new ArrayList<>(scoreMap.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());

        int total = 0;
        
       System.out.println("Registration No: " + REG_NO);
       System.out.println("\n===== FINAL LEADERBOARD ====="); 

        for (Map.Entry<String, Integer> e : list) {
            System.out.println(e.getKey() + " -> " + e.getValue());
            total += e.getValue();
        }

        System.out.println("Total Score: " + total);
        System.out.println("\nProgram Finished");
    }

    // 🔥 FETCH WITH RETRY + HEADERS
    static String fetch(String urlStr) {

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                System.out.println("Attempt " + attempt);

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                System.out.println("Response Code: " + code);

                if (code == 200) {
                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }

                    return response.toString();
                }

                Thread.sleep(2000);

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        return null;
    }

    // 🔥 STRONG VALUE EXTRACTOR (FIXED)
    static String getValue(String text, String key) {
        try {
            int start = text.indexOf("\"" + key + "\"");
            if (start == -1) return "";

            start = text.indexOf(":", start) + 1;

            // skip spaces and quotes
            while (start < text.length() &&
                    (text.charAt(start) == ' ' || text.charAt(start) == '"')) {
                start++;
            }

            int end = start;

            if (text.charAt(start) == '"') {
                start++;
                end = text.indexOf("\"", start);
            } else {
                while (end < text.length() &&
                        text.charAt(end) != ',' && text.charAt(end) != '}') {
                    end++;
                }
            }

            return text.substring(start, end).replace("\"", "").trim();

        } catch (Exception e) {
            return "";
        }
    }
}