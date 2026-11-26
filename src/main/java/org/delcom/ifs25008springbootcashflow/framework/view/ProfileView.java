package org.delcom.ifs25008springbootcashflow.framework.view;

import org.delcom.ifs25008springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25008springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25008springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends VerticalLayout {
    private final UserUseCase userUseCase;
    private final FileStorage storage;
    private final IUserRepository users;

    private final Avatar avatar = new Avatar();
    private final TextField username = new TextField("Username");
    private final TextField fullName = new TextField("Nama lengkap");
    private final PasswordField newPassword = new PasswordField("Password baru (kosongkan bila tidak diubah)");
    private final PasswordField confirm = new PasswordField("Ulangi password baru");
    private final byte[][] photoData = new byte[1][];
    private final String[] photoName = new String[1];
    private User user;

    public ProfileView(UserUseCase userUseCase, FileStorage storage, IUserRepository users) {
        this.userUseCase = userUseCase;
        this.storage = storage;
        this.users = users;
        setPadding(true);

        username.setReadOnly(true);
        username.setWidthFull();
        fullName.setWidthFull();
        newPassword.setWidthFull();
        confirm.setWidthFull();
        avatar.setHeight("96px");
        avatar.setWidth("96px");

        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            photoData[0] = data;
            photoName[0] = meta.fileName();
        }));
        upload.setAcceptedFileTypes(".png", ".jpg", ".jpeg", ".gif", ".webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) FileStorage.MAX_BYTES);
        upload.getElement().addEventListener("file-remove", e -> {
            photoData[0] = null;
            photoName[0] = null;
        });

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button save = new Button("Simpan perubahan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            if (!newPassword.getValue().equals(confirm.getValue())) {
                Notices.error("Konfirmasi password tidak sama");
                return;
            }
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                userUseCase.updateProfile(user.id(), fullName.getValue(), newPassword.getValue());
                if (photoData[0] != null) {
                    userUseCase.updatePhoto(user.id(), storage.store(photoName[0], photoData[0]));
                }
                Notices.success("Profil berhasil disimpan");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Notices.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });

        Paragraph photoHint = new Paragraph("Foto profil (opsional)");
        photoHint.addClassName("muted");
        PageCard card = new PageCard("Profil Saya", avatar, username, fullName, newPassword, confirm,
                photoHint, upload, progress, save);
        card.addClassName("form-card");
        add(card);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        user = AuthSession.currentUser(users);
        if (user == null) {
            return;
        }
        username.setValue(user.username());
        fullName.setValue(user.fullName());
        avatar.setName(user.fullName());
        if (user.photoPath() != null && !user.photoPath().isBlank()) {
            avatar.setImage("/" + user.photoPath());
        }
    }
}
