package com.aotr.service;

import com.aotr.security.SafeUrlPolicy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SectionPackParser {
    private static final Pattern HEADER = Pattern.compile(
            "^AOTR-PACK v1 \\| type=section_pack \\| date=(\\d{4}-\\d{2}-\\d{2}) \\| web=(yes|no)$");
    private static final Pattern SOURCE = Pattern.compile(
            "^\\[S(\\d+)\\] \\| title=(\\S(?:.*?)) \\| url=(https?://\\S+) \\| date=(\\d{4}-\\d{2}-\\d{2})$");
    private static final Set<String> REQUIRED_HEADINGS = Set.of(
            "OUTCOMES", "SOURCE PACK", "KEY FACTS & PRODUCTION MECHANICS",
            "RESOURCES (For the Integrated Terminal YouTube Player & Reference Panel)",
            "FREE SECTION CERTIFICATES & CREDENTIALS",
            "LORE (Real-World Production Incident / Post-Mortem)",
            "AUDIO RUBRIC", "LAST VERIFIED", "RULES");
    private static final Set<String> CERTIFICATE_HEADINGS = Set.of(
            "VERIFIED 100% FREE PUBLIC CERTIFICATES & BADGES",
            "STUDENT PACK & DEVELOPER PERK CERTIFICATES",
            "REJECTED PAYWALL TRAPS (DO NOT WASTE TIME)");

    private final SafeUrlPolicy safeUrlPolicy;

    public SectionPackParser(SafeUrlPolicy safeUrlPolicy) {
        this.safeUrlPolicy = safeUrlPolicy;
    }

    public ParsedSectionPack parse(String content) {
        if (content == null || content.contains("\r")) {
            throw new IllegalArgumentException("Pack must use LF line endings");
        }
        String[] lines = content.split("\n", -1);
        if (lines.length < 2 || lines[0].isBlank()) {
            throw new IllegalArgumentException("Pack must start with an AOTR-PACK header");
        }
        Matcher header = HEADER.matcher(lines[0]);
        if (!header.matches()) {
            throw new IllegalArgumentException("First line must be the exact section_pack AOTR-PACK v1 header");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(header.group(1));
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Pack date is invalid");
        }
        if ("yes".equals(header.group(2)) && content.contains("web=[yes or no]")) {
            throw new IllegalArgumentException("Pack contains an unresolved web placeholder");
        }
        if (content.contains("[TITLE]") || content.contains("[URL]") || content.contains("[DATE]")
                || content.contains("[Exact official title]")) {
            throw new IllegalArgumentException("Pack contains an unresolved placeholder");
        }

        Set<String> headings = new HashSet<>();
        List<Source> sources = new ArrayList<>();
        Set<String> tags = new HashSet<>();
        boolean hasReference = false;
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("## ")) {
                headings.add(line.substring(3));
                continue;
            }
            Matcher source = SOURCE.matcher(line);
            if (source.matches()) {
                String tag = "S" + source.group(1);
                if (!tags.add(tag)) throw new IllegalArgumentException("Duplicate source tag [" + tag + "]");
                safeUrlPolicy.requirePublicHttpUrl(source.group(3));
                try {
                    sources.add(new Source(tag, source.group(2).trim(), source.group(3),
                            LocalDate.parse(source.group(4))));
                } catch (RuntimeException exception) {
                    throw new IllegalArgumentException("Source date is invalid for [" + tag + "]");
                }
                continue;
            }
            if (line.matches(".*\\[S\\d+\\].*")) hasReference = true;
        }
        if (!headings.containsAll(REQUIRED_HEADINGS)) {
            Set<String> missing = new TreeSet<>(REQUIRED_HEADINGS);
            missing.removeAll(headings);
            throw new IllegalArgumentException("Missing required headings: " + String.join(", ", missing));
        }
        if (sources.isEmpty()) throw new IllegalArgumentException("Pack must contain at least one [S#] source");
        if (!hasReference) throw new IllegalArgumentException("Pack must reference at least one [S#] source");
        if (headings.contains("FREE SECTION CERTIFICATES & CREDENTIALS")) {
            boolean scannerMapped = headings.stream().anyMatch(CERTIFICATE_HEADINGS::contains);
            if (!scannerMapped && content.contains("cert_scan")) {
                throw new IllegalArgumentException("Certificate scanner headings are not mapped exactly");
            }
        }
        return new ParsedSectionPack(date, sources);
    }

    public record ParsedSectionPack(LocalDate date, List<Source> sources) {}
    public record Source(String sourceId, String title, String url, LocalDate date) {}
}
