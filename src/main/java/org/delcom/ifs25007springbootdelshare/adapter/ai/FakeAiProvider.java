package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;
import java.util.function.Function;

/** Penyedia AI tiruan: jawabannya deterministik dan tanpa jaringan. Untuk tes dan demo (AI_PROVIDER=fake). */
public class FakeAiProvider implements IAiProvider {

    static final String DEFAULT_JSON = "[{\"name\":\"kalkulator\",\"reason\":\"contoh jawaban penyedia tiruan\"}]";
    static final String DEFAULT_TEXT = "Ini jawaban tiruan.";

    private final Function<AiRequest, String> responder;

    public FakeAiProvider() {
        this(request -> request.json() ? DEFAULT_JSON : DEFAULT_TEXT);
    }

    public FakeAiProvider(Function<AiRequest, String> responder) {
        this.responder = responder;
    }

    @Override
    public boolean configured() {
        return true;
    }

    @Override
    public String name() {
        return "fake";
    }

    @Override
    public AiResponse generate(AiRequest request) {
        String text = responder.apply(request);
        int in = request.messages().stream().mapToInt(m -> m.text().length()).sum() / 4;
        return new AiResponse(text, in, text.length() / 4);
    }
}
