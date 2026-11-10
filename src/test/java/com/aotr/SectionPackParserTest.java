package com.aotr;

import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.SectionPackParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SectionPackParserTest {
    private SectionPackParser parser;

    @BeforeEach
    void setUp() {
        parser = new SectionPackParser(new SafeUrlPolicy());
    }

    @Test
    void acceptsValidSectionPackAndExtractsSources() {
        String pack = """
                AOTR-PACK v1 | type=section_pack | date=2026-11-09 | web=yes
                ## OUTCOMES
                ## SOURCE PACK
                ## KEY FACTS & PRODUCTION MECHANICS
                ## RESOURCES (For the Integrated Terminal YouTube Player & Reference Panel)
                ## FREE SECTION CERTIFICATES & CREDENTIALS
                ## LORE (Real-World Production Incident / Post-Mortem)
                ## AUDIO RUBRIC
                ## LAST VERIFIED
                ## RULES
                [S1] | title=Official documentation | url=https://example.com/docs | date=2026-11-09
                Use [S1] for the implementation.
                """;

        SectionPackParser.ParsedSectionPack result = parser.parse(pack);

        assertThat(result.sources()).singleElement().extracting("sourceId", "title")
                .containsExactly("S1", "Official documentation");
    }

    @Test
    void rejectsMalformedHeaderDuplicateTagsAndPlaceholders() {
        String base = """
                AOTR-PACK v1 | type=section_pack | date=2026-11-09 | web=yes
                ## OUTCOMES
                ## SOURCE PACK
                ## KEY FACTS & PRODUCTION MECHANICS
                ## RESOURCES (For the Integrated Terminal YouTube Player & Reference Panel)
                ## FREE SECTION CERTIFICATES & CREDENTIALS
                ## LORE (Real-World Production Incident / Post-Mortem)
                ## AUDIO RUBRIC
                ## LAST VERIFIED
                ## RULES
                [S1] | title=[TITLE] | url=https://example.com/docs | date=2026-11-09
                [S1] | title=Duplicate | url=https://example.com/other | date=2026-11-09
                """;

        assertThatThrownBy(() -> parser.parse(base))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("placeholder");
        assertThatThrownBy(() -> parser.parse(base.replace("[TITLE]", "Valid")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate source tag");
        assertThatThrownBy(() -> parser.parse(base.replace(
                "AOTR-PACK v1 | type=section_pack", "AOTR-PACK v1 | type=subject_page")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exact section_pack");
    }

    @Test
    void rejectsMissingHeadingAndUnsafeUrl() {
        String pack = """
                AOTR-PACK v1 | type=section_pack | date=2026-11-09 | web=yes
                ## OUTCOMES
                [S1] | title=Docs | url=http://127.0.0.1/docs | date=2026-11-09
                """;

        assertThatThrownBy(() -> parser.parse(pack))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Private or local");
    }
}
