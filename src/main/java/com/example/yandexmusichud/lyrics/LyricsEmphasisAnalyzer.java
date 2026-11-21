package com.example.yandexmusichud.lyrics;

import com.example.yandexmusichud.network.TrackMetadataSanitizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LyricsEmphasisAnalyzer {
    private static final Pattern WHITESPACE_TOKEN = Pattern.compile("\\S+");
    private static final Pattern NON_ALNUM_EDGES = Pattern.compile("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$");
    private static final Pattern TITLE_SPLIT = Pattern.compile("[^\\p{L}\\p{N}]+");

    private static final Set<String> STOP_WORDS = Set.of(
        "и", "в", "во", "на", "с", "со", "к", "ко", "о", "об", "обо", "от", "до", "из", "за",
        "по", "под", "над", "у", "про", "без", "для", "при", "но", "а", "да", "не", "ни", "бы",
        "б", "же", "ж", "ли", "ль", "вот", "вон", "тут", "там", "где", "как", "так", "что",
        "чтоб", "чтобы", "кто", "чем", "когда", "если", "то", "это", "этот", "эта", "эти",
        "этих", "том", "той", "тот", "та", "те", "все", "весь", "вся", "всех", "я", "ты",
        "он", "она", "оно", "мы", "вы", "они", "меня", "мне", "мной", "тебя", "тебе", "тобой",
        "его", "ее", "им", "ему", "ей", "их", "нами", "вами", "мой", "моя", "мое", "мои",
        "твой", "твоя", "твое", "твои", "наш", "наша", "наше", "наши", "ваш", "свой", "своя",
        "свое", "свои", "себя", "себе", "собой", "уже", "еще", "или", "лишь", "только", "даже",
        "ведь", "пусть", "раз", "ну", "эй", "ой", "ай", "ох", "ах", "ух", "мм", "ла",
        "a", "an", "the", "and", "or", "but", "nor", "for", "yet", "so", "in", "on", "at",
        "to", "of", "by", "from", "with", "into", "onto", "out", "off", "up", "down", "as",
        "is", "am", "are", "was", "were", "be", "been", "being", "do", "does", "did", "have",
        "has", "had", "will", "would", "can", "could", "may", "might", "must", "shall", "should",
        "i", "me", "my", "mine", "you", "your", "yours", "he", "him", "his", "she", "her",
        "hers", "it", "its", "we", "us", "our", "ours", "they", "them", "their", "this", "that",
        "these", "those", "who", "what", "which", "where", "when", "why", "how", "not", "no",
        "yes", "oh", "ooh", "ah", "uh", "yeah", "yea", "ya", "yo", "hey", "la", "na", "da",
        "woah", "whoa", "im", "i'm", "ive", "i've", "dont", "don't", "cant", "can't", "wont",
        "won't", "aint", "ain't", "gonna", "wanna", "gotta", "just", "like", "got", "get",
        "let", "lets", "let's", "all", "now", "then", "here", "there"
    );

    private static final Set<String> TITLE_NOISE_WORDS = Set.of(
        "remix", "mix", "slowed", "reverb", "speed", "sped", "edit", "version", "ver",
        "feat", "ft", "prod", "live", "acoustic", "instrumental", "nightcore", "radio",
        "clean", "explicit", "bonus", "track", "deluxe", "ost", "vip", "extended",
        "cover", "karaoke", "demo", "remaster", "remastered", "rework"
    );

    private record TokenSpan(
        int wordIdx,
        int charStart,
        int charEnd,
        String raw,
        String norm,
        long durMs,
        boolean hasExclam,
        boolean allCaps
    ) {
    }

    private record ScoredCandidate(
        TokenSpan token,
        double score,
        boolean urgentDropEntry
    ) {
    }

    private LyricsEmphasisAnalyzer() {
    }

    public static void annotateTrack(List<LyricLine> lines, String trackTitle, String trackArtist) {
        if (lines == null || lines.isEmpty()) {
            return;
        }
        Set<String> titleTokens = extractTitleTokens(trackTitle, trackArtist);
        List<List<TokenSpan>> allLineTokens = new ArrayList<List<TokenSpan>>(lines.size());
        Map<String, Integer> wordLineFreq = new HashMap<String, Integer>();
        Map<String, Integer> normalizedLineFreq = new HashMap<String, Integer>();

        for (LyricLine line : lines) {
            if (line == null || line.text == null || line.text.isEmpty()) {
                allLineTokens.add(List.of());
                continue;
            }
            List<TokenSpan> tokens = tokenizeLine(line);
            allLineTokens.add(tokens);

            String normLine = buildNormalizedLineKey(tokens);
            if (!normLine.isEmpty()) {
                normalizedLineFreq.merge(normLine, 1, Integer::sum);
            }

            Set<String> seenInLine = new HashSet<String>();
            for (TokenSpan t : tokens) {
                if (!t.norm.isEmpty() && !STOP_WORDS.contains(t.norm) && seenInLine.add(t.norm)) {
                    wordLineFreq.merge(t.norm, 1, Integer::sum);
                }
            }
        }

        int totalLines = lines.size();
        for (int li = 0; li < totalLines; li++) {
            LyricLine line = lines.get(li);
            if (line == null || line.text == null || line.text.isEmpty()) {
                continue;
            }
            List<TokenSpan> tokens = allLineTokens.get(li);
            if (tokens.isEmpty()) {
                line.setCharEmphasis(null);
                continue;
            }
            long pauseBeforeMs = li > 0 && lines.get(li - 1) != null
                ? Math.max(0L, line.startMs - lines.get(li - 1).vocalEndMs)
                : 0L;
            String normLine = buildNormalizedLineKey(tokens);
            int lineRepCount = normLine.isEmpty() ? 1 : normalizedLineFreq.getOrDefault(normLine, 1);
            boolean repeatedChorusLine = lineRepCount >= 2;
            double medianWordDur = computeMedianDuration(tokens);
            boolean lineEndsExclam = line.text.trim().endsWith("!");

            byte[] emp = scoreTokensForLine(
                line,
                tokens,
                titleTokens,
                wordLineFreq,
                totalLines,
                pauseBeforeMs,
                repeatedChorusLine,
                medianWordDur,
                lineEndsExclam
            );
            line.setCharEmphasis(emp);
        }
    }

    public static void analyzeSingleLine(LyricLine line, String trackTitle, String trackArtist) {
        if (line == null || line.text == null || line.text.isEmpty()) {
            return;
        }
        List<TokenSpan> tokens = tokenizeLine(line);
        if (tokens.isEmpty()) {
            line.setCharEmphasis(null);
            return;
        }
        Set<String> titleTokens = extractTitleTokens(trackTitle, trackArtist);
        double medianWordDur = computeMedianDuration(tokens);
        boolean lineEndsExclam = line.text.trim().endsWith("!");
        byte[] emp = scoreTokensForLine(
            line,
            tokens,
            titleTokens,
            Map.of(),
            1,
            0L,
            false,
            medianWordDur,
            lineEndsExclam
        );
        line.setCharEmphasis(emp);
    }

    private static byte[] scoreTokensForLine(
        LyricLine line,
        List<TokenSpan> tokens,
        Set<String> titleTokens,
        Map<String, Integer> wordLineFreq,
        int totalLines,
        long pauseBeforeMs,
        boolean repeatedChorusLine,
        double medianWordDur,
        boolean lineEndsExclam
    ) {
        int wordCount = tokens.size();
        int maxChorusFreq = Math.max(4, (int)Math.ceil((double)totalLines * 0.45));
        boolean postPauseEligible = pauseBeforeMs >= 3200L;
        boolean postPauseClaimed = false;

        int lastContentIdx = -1;
        for (int ti = tokens.size() - 1; ti >= 0; ti--) {
            TokenSpan t = tokens.get(ti);
            if (isContentToken(t, false)) {
                lastContentIdx = ti;
                break;
            }
        }

        List<ScoredCandidate> scored = new ArrayList<ScoredCandidate>();
        for (int ti = 0; ti < tokens.size(); ti++) {
            TokenSpan t = tokens.get(ti);
            if (hasManualColorInSpan(line, t.charStart, t.charEnd)) {
                continue;
            }
            boolean explicitCue = t.allCaps || t.hasExclam;
            boolean matchesTitle = matchesAnyStem(t.norm, titleTokens);
            if (!isContentToken(t, explicitCue || matchesTitle)) {
                continue;
            }

            double score = 0.0;
            boolean urgentDrop = false;

            if (matchesTitle) {
                score += 3.2;
            }

            if (totalLines >= 6 && t.norm.length() >= 3) {
                int freq = computeStemLineFreq(t.norm, wordLineFreq);
                if (freq >= 3 && freq <= maxChorusFreq) {
                    boolean strongHook = freq >= 4 || repeatedChorusLine || (freq * 100 >= totalLines * 22);
                    score += strongHook ? 2.2 : 1.6;
                }
            }

            if (postPauseEligible && !postPauseClaimed && t.norm.length() >= 3) {
                score += 2.2;
                urgentDrop = true;
                postPauseClaimed = true;
            }

            if (t.durMs >= 650L && medianWordDur > 0.0 && (double)t.durMs >= medianWordDur * 1.75) {
                boolean stronglyBelted = (t.durMs >= 800L && (double)t.durMs >= medianWordDur * 2.15)
                    || t.durMs >= 950L;
                score += stronglyBelted ? 2.2 : 1.5;
            }

            if (t.allCaps) {
                score += 2.4;
            }
            if (t.hasExclam) {
                score += 2.0;
            } else if (lineEndsExclam && ti == lastContentIdx) {
                score += 1.3;
            }

            if (ti == lastContentIdx && wordCount >= 4 && t.norm.length() >= 6) {
                int freq = wordLineFreq.getOrDefault(t.norm, 1);
                if (freq <= 2) {
                    score += 0.9;
                }
            }

            double threshold = wordCount <= 1 ? 2.2 : 2.0;
            if (score >= threshold) {
                scored.add(new ScoredCandidate(t, score, urgentDrop));
            }
        }

        if (scored.isEmpty()) {
            return null;
        }

        scored.sort(Comparator.comparingDouble((ScoredCandidate c) -> c.score).reversed()
            .thenComparingInt(c -> c.token.charStart));

        int maxHighlights = wordCount <= 1 ? 1 : (wordCount <= 4 ? 1 : (wordCount <= 8 ? 2 : 3));
        if (wordCount == 4 && scored.size() >= 2 && scored.get(1).score >= 3.0) {
            maxHighlights = 2;
        }
        byte[] result = new byte[line.text.length()];
        int applied = 0;
        for (ScoredCandidate cand : scored) {
            if (applied >= maxHighlights) {
                break;
            }
            byte level = (cand.score >= 3.3 || cand.urgentDropEntry) ? (byte)2 : (byte)1;
            int s = Math.max(0, cand.token.charStart);
            int e = Math.min(result.length, cand.token.charEnd);
            for (int i = s; i < e; i++) {
                result[i] = level;
            }
            applied++;
        }
        return applied > 0 ? result : null;
    }

    private static List<TokenSpan> tokenizeLine(LyricLine line) {
        String text = line.text;
        boolean lineHasLowercase = hasAnyLowercaseLetter(text);
        List<TokenSpan> tokens = new ArrayList<TokenSpan>();
        if (line.words != null && !line.words.isEmpty()) {
            for (int wi = 0; wi < line.words.size(); wi++) {
                LyricLine.Word w = line.words.get(wi);
                int s = Math.max(0, Math.min(text.length(), w.charStart()));
                int e = Math.max(s, Math.min(text.length(), w.charEnd()));
                if (e <= s) {
                    continue;
                }
                String raw = text.substring(s, e);
                String norm = normalizeToken(raw);
                if (norm.isEmpty()) {
                    continue;
                }
                long durMs = Math.max(0L, w.endMs() - w.startMs());
                boolean exclam = raw.indexOf('!') >= 0;
                boolean caps = isWordAllCaps(raw, lineHasLowercase);
                tokens.add(new TokenSpan(wi, s, e, raw, norm, durMs, exclam, caps));
            }
            if (!tokens.isEmpty()) {
                return tokens;
            }
        }
        Matcher m = WHITESPACE_TOKEN.matcher(text);
        int wi = 0;
        while (m.find()) {
            int s = m.start();
            int e = m.end();
            String raw = m.group();
            String norm = normalizeToken(raw);
            if (norm.isEmpty()) {
                continue;
            }
            boolean exclam = raw.indexOf('!') >= 0;
            boolean caps = isWordAllCaps(raw, lineHasLowercase);
            tokens.add(new TokenSpan(wi++, s, e, raw, norm, 0L, exclam, caps));
        }
        return tokens;
    }

    private static Set<String> extractTitleTokens(String trackTitle, String trackArtist) {
        Set<String> out = new HashSet<String>();
        addTitleCandidateTokens(trackTitle, out);
        if (trackTitle != null && !trackTitle.isBlank()) {
            try {
                TrackMetadataSanitizer.SanitizedMetadata meta = TrackMetadataSanitizer.sanitize(
                    trackTitle,
                    trackArtist != null ? trackArtist : "",
                    ""
                );
                addTitleCandidateTokens(meta.searchTitle(), out);
            } catch (Exception ignored) {}
        }
        return out;
    }

    private static void addTitleCandidateTokens(String text, Set<String> out) {
        if (text == null || text.isBlank()) {
            return;
        }
        String[] parts = TITLE_SPLIT.split(text);
        for (String p : parts) {
            String norm = normalizeToken(p);
            if (norm.length() < 2) {
                continue;
            }
            if (STOP_WORDS.contains(norm) || TITLE_NOISE_WORDS.contains(norm)) {
                continue;
            }
            if (norm.length() == 2 && !hasDigitAndLetter(norm)) {
                continue;
            }
            out.add(norm);
        }
    }

    private static boolean hasDigitAndLetter(String s) {
        boolean hasDigit = false;
        boolean hasLetter = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) hasDigit = true;
            if (Character.isLetter(c)) hasLetter = true;
        }
        return hasDigit && hasLetter;
    }

    private static String normalizeToken(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String stripped = NON_ALNUM_EDGES.matcher(raw.trim()).replaceAll("");
        if (stripped.isEmpty()) {
            return "";
        }
        return stripped.toLowerCase(Locale.ROOT).replace('\u0451', '\u0435');
    }

    private static boolean hasAnyLowercaseLetter(String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLowerCase(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWordAllCaps(String raw, boolean lineHasLowercase) {
        if (!lineHasLowercase || raw == null) {
            return false;
        }
        int upper = 0;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isLowerCase(c)) {
                return false;
            }
            if (Character.isUpperCase(c)) {
                upper++;
            }
        }
        return upper >= 3;
    }

    private static boolean isContentToken(TokenSpan t, boolean allowTwoChars) {
        if (t == null || t.norm.isEmpty() || STOP_WORDS.contains(t.norm)) {
            return false;
        }
        if (t.norm.length() >= 3) {
            return true;
        }
        return allowTwoChars && t.norm.length() == 2;
    }

    private static boolean hasManualColorInSpan(LyricLine line, int start, int end) {
        int s = Math.max(0, start);
        int e = Math.min(line.text.length(), end);
        for (int i = s; i < e; i++) {
            if (line.getRawCharColor(i) != -1) {
                return true;
            }
        }
        return false;
    }

    private static String buildNormalizedLineKey(List<TokenSpan> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (TokenSpan t : tokens) {
            if (t.norm.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(t.norm);
        }
        return sb.toString();
    }

    private static double computeMedianDuration(List<TokenSpan> tokens) {
        int count = 0;
        long[] durs = new long[tokens.size()];
        for (TokenSpan t : tokens) {
            if (t.durMs > 0L) {
                durs[count++] = t.durMs;
            }
        }
        if (count < 2) {
            return 0.0;
        }
        Arrays.sort(durs, 0, count);
        if ((count & 1) == 1) {
            return (double)durs[count / 2];
        }
        return ((double)durs[count / 2 - 1] + (double)durs[count / 2]) * 0.5;
    }

    private static boolean matchesAnyStem(String wordNorm, Set<String> targets) {
        if (wordNorm == null || wordNorm.isEmpty() || targets == null || targets.isEmpty()) {
            return false;
        }
        for (String t : targets) {
            if (sameStem(wordNorm, t)) {
                return true;
            }
        }
        return false;
    }

    private static int computeStemLineFreq(String wordNorm, Map<String, Integer> wordLineFreq) {
        int best = wordLineFreq.getOrDefault(wordNorm, 0);
        if (wordNorm.length() < 4 || wordLineFreq.isEmpty()) {
            return best;
        }
        int sum = 0;
        for (Map.Entry<String, Integer> e : wordLineFreq.entrySet()) {
            if (sameStem(wordNorm, e.getKey())) {
                sum += e.getValue();
            }
        }
        return Math.max(best, sum);
    }

    public static boolean sameStem(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return false;
        }
        if (a.equals(b)) {
            return true;
        }
        int lenA = a.length();
        int lenB = b.length();
        int minLen = Math.min(lenA, lenB);
        int maxLen = Math.max(lenA, lenB);
        if (minLen < 4 || (maxLen - minLen) > 3) {
            return false;
        }
        int lcp = 0;
        while (lcp < minLen && a.charAt(lcp) == b.charAt(lcp)) {
            lcp++;
        }
        if (lcp >= 4 && lcp >= minLen - 2) {
            return true;
        }
        return minLen == 4 && maxLen <= 5 && lcp == 3;
    }
}
