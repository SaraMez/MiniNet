package com.mininet.components.gui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Onglet 1 : inscription, connexion et déconnexion. */
public final class LoginTab extends JPanel {

    private static final String FORM = "form";
    private static final String ACCOUNT = "account";

    private final Services services;
    private final Context context;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final JLabel welcome = Ui.title(" ");

    public LoginTab(Services services, Context context) {
        super(new GridBagLayout());
        this.services = services;
        this.context = context;
        stack.add(buildForm(), FORM);
        stack.add(buildAccount(), ACCOUNT);
        add(stack);
        cards.show(stack, FORM);
    }

    private JPanel buildForm() {
        JButton login = new JButton("Se connecter");
        JButton register = new JButton("Créer un compte");
        login.addActionListener(e -> login());
        register.addActionListener(e -> register());
        password.addActionListener(e -> login());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(register);
        buttons.add(login);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        form.add(Ui.title("Bienvenue sur MiniNet"), c);
        c.gridy = 1;
        form.add(Ui.muted("Connectez-vous ou créez un compte pour continuer."), c);

        c.gridwidth = 1;
        c.gridy = 2;
        form.add(new JLabel("Pseudo"), c);
        c.gridx = 1;
        form.add(username, c);

        c.gridx = 0;
        c.gridy = 3;
        form.add(new JLabel("Mot de passe"), c);
        c.gridx = 1;
        form.add(password, c);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.EAST;
        form.add(buttons, c);
        return form;
    }

    private JPanel buildAccount() {
        JButton logout = new JButton("Se déconnecter");
        logout.addActionListener(e -> context.logout());

        JPanel account = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        account.add(welcome, c);
        c.gridy = 1;
        account.add(Ui.muted("Utilisez les onglets Publications et Messages."), c);
        c.gridy = 2;
        account.add(logout, c);
        return account;
    }

    /** Appelé à la connexion (user non null) et à la déconnexion (user null). */
    public void onUserChanged(String user) {
        password.setText("");
        if (user == null) {
            cards.show(stack, FORM);
        } else {
            welcome.setText("Connecté en tant que " + user);
            cards.show(stack, ACCOUNT);
        }
    }

    private void login() {
        context.attempt(() -> {
            String name = username.getText().trim();
            if (services.auth().login(name, new String(password.getPassword()))) {
                context.login(name);
            } else {
                context.error("Pseudo ou mot de passe incorrect");
            }
        });
    }

    private void register() {
        context.attempt(() -> {
            services.auth().register(username.getText().trim(), new String(password.getPassword()));
            password.setText("");
            context.info("Compte créé. Vous pouvez maintenant vous connecter.");
        });
    }
}
