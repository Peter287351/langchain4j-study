package com.example.aistudy.stage7;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;

public class HotelTermOutputGuardrail implements OutputGuardrail {

    @Override
    public OutputGuardrailResult validate(AiMessage responseFromLLM) {
        String text = responseFromLLM.text();
        if (text.contains("酒店")) {
            return successWith(text.replace("酒店", "住宿"));
        }
        return success();
    }
}
