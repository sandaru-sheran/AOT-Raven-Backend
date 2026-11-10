package com.aotr.service;

import com.aotr.entity.*;
import org.springframework.stereotype.Service;

@Service
public class PromptAssemblyService {
    private static final int PACK_LIMIT = 12000;
    private static final int CONTEXT_LIMIT = 2000;

    public String assemble(Section section, SourcePack pack, GeneratedAttemptType type, String approvedContext) {
        String context = approvedContext == null ? "" : approvedContext;
        if (context.length() > CONTEXT_LIMIT) context = context.substring(0, CONTEXT_LIMIT);
        String content = pack.getContent();
        if (content.length() > PACK_LIMIT) content = content.substring(0, PACK_LIMIT);
        return "AOTR " + type + " generation. Use only the approved Section Pack below.\n"
                + "Section: " + section.getSkillName() + " (" + section.getSkillKey() + ")\n"
                + "Approved context:\n" + context + "\n"
                + "Section Pack:\n" + content + "\n"
                + "Return one bounded item and no result line.";
    }
}
