package com.example.aistudy.stage7;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.List;

public class ProfanityInputGuardrail implements InputGuardrail {

    private static final List<String> BLOCKED_WORDS = List.of("笨蛋", "傻瓜", "混蛋");

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String text = userMessage.singleText();
        for (String blockedWord : BLOCKED_WORDS) {
            if (text.contains(blockedWord)) {
                return fatal("输入包含不文明用语：" + blockedWord);
            }
        }
        return success();
    }
}
