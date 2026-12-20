package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.AiMessage;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.AiRequest;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.Role;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import java.util.List;

/** Saran kebutuhan barang lewat penyedia AI apa pun yang mengimplementasikan {@link IAiProvider}. */
public class ProviderNeedAiService implements INeedAiService {

    static final String PURPOSE = "need_suggestion";

    private final IAiProvider provider;

    public ProviderNeedAiService(IAiProvider provider) {
        this.provider = provider;
    }

    @Override
    public List<NeedSuggestion> suggest(NeedQuery query) {
        AiRequest request = new AiRequest(PURPOSE, query.userId(), OpenAiNeedAiService.SYSTEM_PROMPT,
                List.of(new AiMessage(Role.USER, OpenAiNeedAiService.userPrompt(query))), 0.2, true);
        return OpenAiNeedAiService.suggestions(provider.generate(request).text());
    }
}
