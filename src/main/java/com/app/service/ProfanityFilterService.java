package com.app.service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*Loads a dictionary of profane words/phrases from the classpath (profanity-wordlist.txt,
  English + Romanian, based on the open-source LDNOOBW lists) into a Trie, and censors any
  occurrence found in app text by replacing it with asterisks.

  Before matching, the input is run through an obfuscation-normalization pass so common
  evasion tricks are still caught:
    - leetspeak substitutions, both multi-character ("ph" -> f, "|_|" -> u, "()" -> o, ...)
      and single-character (@ -> a, 4 -> a, 1/! /| -> i, 0 -> o, $/5 -> s, 3 -> e, 7/+ -> t, ...)
    - stretched-out repeated letters ("fuuuuck" -> collapsed run so it still matches "fuck")
  Matching itself is whole-word/whole-phrase and case-insensitive; asterisks are written back
  onto the ORIGINAL text so casing/spacing outside a match is untouched.*/

@Service
public class ProfanityFilterService {

    private static final String WORDLIST_PATH = "profanity-wordlist.txt";

    // Multi-character substitutions, checked longest-first at each position.
    private static final List<Map.Entry<String, Character>> MULTI_CHAR_LEET = List.of(
            Map.entry("|<|<", 'k'),
            Map.entry("ph", 'f'),
            Map.entry("vv", 'w'),
            Map.entry("()", 'o'),
            Map.entry("|_|", 'u'),
            Map.entry("|)", 'd'),
            Map.entry("/\\", 'a'),
            Map.entry("|<", 'k')
    );

    // Single-character substitutions, applied after multi-char rules.
    private static final Map<Character, Character> LEET_MAP = Map.ofEntries(
            Map.entry('@', 'a'),
            Map.entry('4', 'a'),
            Map.entry('1', 'i'),
            Map.entry('!', 'i'),
            Map.entry('|', 'i'),
            Map.entry('0', 'o'),
            Map.entry('$', 's'),
            Map.entry('5', 's'),
            Map.entry('3', 'e'),
            Map.entry('+', 't'),
            Map.entry('7', 't'),
            Map.entry('8', 'b'),
            Map.entry('6', 'g'),
            Map.entry('9', 'g'),
            Map.entry('2', 'z')
    );

    private final TrieNode root = new TrieNode();

    @PostConstruct
    void init() {
        for (String word : loadWordList()) {
            addWord(word);
        }
    }

    private List<String> loadWordList() {
        List<String> words = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource(WORDLIST_PATH).getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim().toLowerCase();
                if (!trimmed.isEmpty()) {
                    words.add(trimmed);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load profanity word list from " + WORDLIST_PATH, e);
        }

        return words;
    }

    private void addWord(String word) {
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            current = current.children.computeIfAbsent(word.charAt(i), k -> new TrieNode());
        }
        current.isEndOfWord = true;
    }

    /**
     * Returns a copy of the given text with every profane word/phrase replaced by
     * asterisks. Returns the input unchanged if it is null, blank, or contains no profanity.
     */
    public String censor(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }

        List<CharSpan> spans = buildSpans(text);
        char[] result = text.toCharArray();

        int i = 0;
        while (i < spans.size()) {
            if (!isSpanWordStart(spans, i)) {
                i++;
                continue;
            }
            int matchEndSpanIdx = walkTrie(spans, i);
            if (matchEndSpanIdx != -1) {
                int from = spans.get(i).start();
                int to = spans.get(matchEndSpanIdx).end();
                for (int k = from; k <= to; k++) {
                    result[k] = '*';
                }
                i = matchEndSpanIdx + 1;
            } else {
                i++;
            }
        }

        return new String(result);
    }

    /** Returns true if the given text contains any profane word/phrase, including obfuscated forms. */
    public boolean containsProfanity(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }

        List<CharSpan> spans = buildSpans(text);
        for (int i = 0; i < spans.size(); i++) {
            if (!isSpanWordStart(spans, i)) {
                continue;
            }
            if (walkTrie(spans, i) != -1) {
                return true;
            }
        }
        return false;
    }

    private int walkTrie(List<CharSpan> spans, int start) {
        TrieNode current = root;
        int matchEnd = -1;
        for (int j = start; j < spans.size(); j++) {
            current = current.children.get(spans.get(j).c());
            if (current == null) {
                break;
            }
            if (current.isEndOfWord && isSpanWordFinish(spans, j)) {
                matchEnd = j;
            }
        }
        return matchEnd;
    }

    /*Normalizes the raw text into a sequence of "spans": one entry per logical character
      after leetspeak substitution, each remembering which original character index range
      it came from (so matches can be written back onto the untouched original text).*/
    private List<CharSpan> buildSpans(String text) {
        String lower = text.toLowerCase();
        List<CharSpan> raw = new ArrayList<>();

        int i = 0;
        int n = lower.length();
        outer:
        while (i < n) {
            for (var rule : MULTI_CHAR_LEET) {
                String pattern = rule.getKey();
                if (lower.regionMatches(i, pattern, 0, pattern.length())) {
                    raw.add(new CharSpan(rule.getValue(), i, i + pattern.length() - 1));
                    i += pattern.length();
                    continue outer;
                }
            }
            char c = lower.charAt(i);
            char mapped = LEET_MAP.getOrDefault(c, c);
            raw.add(new CharSpan(mapped, i, i));
            i++;
        }

        // Collapse runs of 3+ identical letters into a single span covering the whole run,
        // so stretched-out words ("fuuuuck") still line up with the dictionary entry ("fuck").
        List<CharSpan> collapsed = new ArrayList<>();
        int idx = 0;
        while (idx < raw.size()) {
            char c = raw.get(idx).c();
            int runStart = idx;
            while (idx < raw.size() && raw.get(idx).c() == c) {
                idx++;
            }
            int runLen = idx - runStart;
            if (runLen >= 3 && Character.isLetter(c)) {
                collapsed.add(new CharSpan(c, raw.get(runStart).start(), raw.get(idx - 1).end()));
            } else {
                for (int k = runStart; k < idx; k++) {
                    collapsed.add(raw.get(k));
                }
            }
        }

        return collapsed;
    }

    private boolean isSpanWordStart(List<CharSpan> spans, int index) {
        if (index == 0) {
            return true;
        }
        char prev = spans.get(index - 1).c();
        return !Character.isLetterOrDigit(prev);
    }

    private boolean isSpanWordFinish(List<CharSpan> spans, int index) {
        if (index == spans.size() - 1) {
            return true;
        }
        char next = spans.get(index + 1).c();
        return !Character.isLetterOrDigit(next);
    }

    private record CharSpan(char c, int start, int end) {
    }

    private static final class TrieNode {
        final Map<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord;
    }
}