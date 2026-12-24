package com.blackclient.launcher.ui.panels;

import com.blackclient.authentication.Account;
import com.blackclient.authentication.AccountType;
import com.blackclient.authentication.MicrosoftAuthService;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Account Management panel supporting official Microsoft OAuth 2.0 Device Code sign-in
 * and local offline/dev testing profiles.
 */
public class AccountsPanel extends JPanel {
    private final LauncherContext ctx;
    private final JTextField clientIdField;
    private final JTextField offlineNameField;
    private final JLabel authStatusLabel;
    private final JLabel codeBanner;
    private final ObsidianButton msSignInBtn;
    private final ObsidianButton cancelAuthBtn;
    private final JPanel accountsList;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    public AccountsPanel(LauncherContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(ObsidianComponents.heading("Account Management", ctx::theme));
        header.add(Box.createVerticalStrut(4));
        header.add(ObsidianComponents.muted("Sign in with official Microsoft OAuth 2.0 Device Code authentication or manage local dev profiles.", ctx::theme));

        // Top auth cards grid
        JPanel authGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        authGrid.setOpaque(false);

        ObsidianCard msCard = new ObsidianCard(ctx::theme, 12, true);
        msCard.setLayout(new BorderLayout(0, 10));
        msCard.add(ObsidianComponents.sectionTitle("Official Microsoft Sign-In", ctx::theme), BorderLayout.NORTH);
        JPanel msBody = new JPanel();
        msBody.setOpaque(false);
        msBody.setLayout(new BoxLayout(msBody, BoxLayout.Y_AXIS));
        msBody.add(ObsidianComponents.muted("Azure App Client ID (or set BLACKCLIENT_MSA_CLIENT_ID):", ctx::theme));
        msBody.add(Box.createVerticalStrut(6));
        clientIdField = ObsidianComponents.textField(ctx.accountStore.microsoftClientId(), ctx::theme);
        clientIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        msBody.add(clientIdField);
        msBody.add(Box.createVerticalStrut(8));
        codeBanner = new JLabel(" ");
        codeBanner.setFont(new Font("SansSerif", Font.BOLD, 14));
        codeBanner.setForeground(ObsidianComponents.c(ctx.theme().accentHover()));
        msBody.add(codeBanner);
        authStatusLabel = ObsidianComponents.muted("Uses Xbox Live → XSTS → Minecraft Services chain.", ctx::theme);
        authStatusLabel.setFont(ObsidianComponents.FONT_SMALL);
        msBody.add(Box.createVerticalStrut(4));
        msBody.add(authStatusLabel);

        JPanel msActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        msActions.setOpaque(false);
        msSignInBtn = new ObsidianButton("Sign in with Microsoft", ObsidianButton.Variant.PRIMARY, ctx::theme);
        msSignInBtn.addActionListener(e -> startMicrosoftAuth());
        cancelAuthBtn = new ObsidianButton("Cancel", ObsidianButton.Variant.SECONDARY, ctx::theme);
        cancelAuthBtn.setEnabled(false);
        cancelAuthBtn.addActionListener(e -> cancelled.set(true));
        msActions.add(msSignInBtn);
        msActions.add(cancelAuthBtn);
        msCard.add(msBody, BorderLayout.CENTER);
        msCard.add(msActions, BorderLayout.SOUTH);

        ObsidianCard offlineCard = new ObsidianCard(ctx::theme, 12, true);
        offlineCard.setLayout(new BorderLayout(0, 10));
        offlineCard.add(ObsidianComponents.sectionTitle("Offline / Dev Profile", ctx::theme), BorderLayout.NORTH);
        JPanel offBody = new JPanel();
        offBody.setOpaque(false);
        offBody.setLayout(new BoxLayout(offBody, BoxLayout.Y_AXIS));
        offBody.add(ObsidianComponents.muted("For local singleplayer, LAN, or development testing only:", ctx::theme));
        offBody.add(Box.createVerticalStrut(6));
        offlineNameField = ObsidianComponents.textField("", ctx::theme);
        offlineNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        offBody.add(offlineNameField);
        offBody.add(Box.createVerticalStrut(8));
        JLabel note = ObsidianComponents.muted("Online-mode servers require an authenticated Microsoft account.", ctx::theme);
        note.setFont(ObsidianComponents.FONT_SMALL);
        offBody.add(note);
        ObsidianButton addOffBtn = new ObsidianButton("Add Dev Profile", ObsidianButton.Variant.SECONDARY, ctx::theme);
        addOffBtn.addActionListener(e -> {
            String name = offlineNameField.getText().trim();
            if (name.matches("[a-zA-Z0-9_]{3,16}")) {
                Account acc = Account.createOffline(name);
                ctx.accountStore.addOrUpdate(acc);
                ctx.accountStore.setActive(acc);
                offlineNameField.setText("");
                renderAccounts();
                ctx.notifyStateChanged();
            } else {
                authStatusLabel.setText("Username must be 3-16 alphanumeric/underscore characters.");
            }
        });
        offlineCard.add(offBody, BorderLayout.CENTER);
        offlineCard.add(addOffBtn, BorderLayout.SOUTH);

        authGrid.add(msCard);
        authGrid.add(offlineCard);

        // Saved accounts list
        accountsList = new JPanel();
        accountsList.setOpaque(false);
        accountsList.setLayout(new BoxLayout(accountsList, BoxLayout.Y_AXIS));
        ObsidianCard listCard = new ObsidianCard(ctx::theme, 12, false);
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.add(ObsidianComponents.sectionTitle("Saved Accounts", ctx::theme), BorderLayout.NORTH);
        listCard.add(ObsidianComponents.scrollPane(accountsList, ctx::theme), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(authGrid, BorderLayout.NORTH);
        body.add(listCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        renderAccounts();
    }

    private void startMicrosoftAuth() {
        String clientId = clientIdField.getText().trim();
        ctx.accountStore.setMicrosoftClientId(clientId);
        cancelled.set(false);
        msSignInBtn.setEnabled(false);
        cancelAuthBtn.setEnabled(true);
        authStatusLabel.setText("Requesting device code from Microsoft...");
        codeBanner.setText(" ");

        ctx.executor.submit(() -> {
            try {
                MicrosoftAuthService.DeviceCodeResponse code = ctx.authService.requestDeviceCode(clientId);
                SwingUtilities.invokeLater(() -> {
                    codeBanner.setText("CODE: " + code.userCode() + "   at " + code.verificationUri());
                    authStatusLabel.setText("Complete sign-in in your browser. Waiting for approval...");
                });
                try {
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().browse(URI.create(code.verificationUri()));
                    }
                } catch (Exception ignored) {
                }
                Account signedIn = ctx.authService.pollAndAuthenticate(clientId, code, cancelled::get);
                ctx.accountStore.addOrUpdate(signedIn);
                ctx.accountStore.setActive(signedIn);
                SwingUtilities.invokeLater(() -> {
                    codeBanner.setText("Signed in as " + signedIn.username);
                    authStatusLabel.setText("Microsoft account authenticated and saved.");
                    renderAccounts();
                    ctx.notifyStateChanged();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    codeBanner.setText(" ");
                    authStatusLabel.setText(ex.getMessage());
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    msSignInBtn.setEnabled(true);
                    cancelAuthBtn.setEnabled(false);
                });
            }
        });
    }

    private void renderAccounts() {
        accountsList.removeAll();
        String activeId = ctx.accountStore.activeAccount().map(a -> a.id).orElse(null);
        for (Account acc : ctx.accountStore.all()) {
            boolean isActive = acc.id != null && acc.id.equals(activeId);
            ObsidianCard card = new ObsidianCard(ctx::theme, 10, true);
            card.setLayout(new BorderLayout(12, 0));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel name = new JLabel(acc.username + (isActive ? "   [ACTIVE]" : ""));
            name.setFont(ObsidianComponents.FONT_MEDIUM);
            name.setForeground(ObsidianComponents.c(isActive ? ctx.theme().accentHover() : ctx.theme().textPrimary()));
            JLabel meta = ObsidianComponents.muted(acc.type.displayName + "  ·  " + acc.formattedUuid(), ctx::theme);
            meta.setFont(ObsidianComponents.FONT_SMALL);
            info.add(name);
            info.add(Box.createVerticalStrut(3));
            info.add(meta);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            if (!isActive) {
                ObsidianButton useBtn = new ObsidianButton("Use", ObsidianButton.Variant.PRIMARY, ctx::theme);
                useBtn.addActionListener(e -> {
                    ctx.accountStore.setActive(acc);
                    renderAccounts();
                    ctx.notifyStateChanged();
                });
                actions.add(useBtn);
            }
            if (acc.type == AccountType.MICROSOFT) {
                ObsidianButton refreshBtn = new ObsidianButton("Refresh", ObsidianButton.Variant.SECONDARY, ctx::theme);
                refreshBtn.addActionListener(e -> ctx.executor.submit(() -> {
                    try {
                        Account refreshed = ctx.authService.refresh(ctx.accountStore.microsoftClientId(), acc);
                        ctx.accountStore.addOrUpdate(refreshed);
                        SwingUtilities.invokeLater(() -> {
                            authStatusLabel.setText("Refreshed session for " + refreshed.username);
                            renderAccounts();
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> authStatusLabel.setText(ex.getMessage()));
                    }
                }));
                actions.add(refreshBtn);
            }
            ObsidianButton delBtn = new ObsidianButton("Remove", ObsidianButton.Variant.DANGER, ctx::theme);
            delBtn.addActionListener(e -> {
                ctx.accountStore.remove(acc.id);
                renderAccounts();
                ctx.notifyStateChanged();
            });
            actions.add(delBtn);

            card.add(info, BorderLayout.CENTER);
            card.add(actions, BorderLayout.EAST);
            accountsList.add(card);
            accountsList.add(Box.createVerticalStrut(8));
        }

        if (ctx.accountStore.all().isEmpty()) {
            JLabel empty = ObsidianComponents.muted("No accounts yet. Sign in with Microsoft or add a local dev profile above.", ctx::theme);
            empty.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
            accountsList.add(empty);
        }
        accountsList.revalidate();
        accountsList.repaint();
    }
}
