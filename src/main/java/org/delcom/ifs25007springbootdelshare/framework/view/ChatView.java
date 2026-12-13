package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ChatUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.Upload;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Pesan: daftar percakapan dan satu percakapan (chat/{idPengguna}) dengan tata letak dua panel prototipe. */
@Route(value = "chat", layout = MainLayout.class)
@PageTitle("Chat | DelShare")
public class ChatView extends HtmlPage implements HasUrlParameter<Integer> {

    private final ChatUseCase chats;
    private final ProfileUseCase profiles;
    private final AuthSession session;
    private Integer otherId;

    public ChatView(ChatUseCase chats, ProfileUseCase profiles, AuthSession session) {
        this.chats = chats;
        this.profiles = profiles;
        this.session = session;
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer other) {
        otherId = other;
        try {
            redraw();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            otherId = null;
            event.forwardTo("chat");
        }
    }

    private void redraw() {
        Integer me = session.user().id();
        var msgs = otherId == null ? List.<org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage>of()
                : chats.thread(me, otherId);
        var other = otherId == null ? null : profiles.get(otherId);
        render(TplChat.page(chats.conversations(me), other, msgs, me, LocalDate.now()));
        if (otherId != null) {
            js("const m = this.querySelector('#cm'); if (m) { m.scrollTop = m.scrollHeight; }"
                    + " const i = this.querySelector('#ci'); if (i && window.matchMedia('(min-width: 721px)').matches) { i.focus(); }");
        }
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if ("call".equals(action)) {
            Ui.ok("Panggilan " + arg + " belum tersedia.");
            return;
        }
        if (!"send".equals(action)) {
            return;
        }
        String text = form.getOrDefault("msg", "").trim();
        if (text.isEmpty()) {
            return;
        }
        chats.send(session.user().id(), Integer.valueOf(arg), text);
        redraw();
    }

    @Override
    protected void onUpload(String key, Upload upload) {
        if (upload == null || otherId == null) {
            return;
        }
        chats.sendAttachment(session.user().id(), otherId, "att:img".equals(key), upload, null);
        clearUploads("att:");
        redraw();
    }
}
