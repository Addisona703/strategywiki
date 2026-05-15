package com.strategywiki.copilot.ai;

import com.strategywiki.copilot.ai.model.ChatRequest;
import com.strategywiki.copilot.ai.model.ChatResult;

public interface ChatModelClient {

    ChatResult generate(ChatRequest request);
}
