package com.mininet.components;

import com.mininet.components.gui.Context;
import com.mininet.components.gui.LoginTab;
import com.mininet.components.gui.MessagesTab;
import com.mininet.components.gui.PostsTab;
import com.mininet.components.gui.Services;
import com.mininet.ports.IAuthentication;
import com.mininet.ports.IFriendship;
import com.mininet.ports.IMessaging;
import com.mininet.ports.INotification;
import com.mininet.ports.IPosting;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Supplier;

/**
 * Composant «GuiClient» : l'interface graphique (Swing) à trois onglets
 * Connexion, Publications et Messages.
 * Fournit : rien. Requiert : IAuthentication, IFriendship, IPosting, IMessaging, INotification.
 *
 * Il n'atteint les services que par les ports qu'on lui injecte. Il lit INotification
 * toutes les secondes : quand une notification arrive, les onglets se rafraîchissent.
 */
public final class GuiClient implements Component {

    public static final String NAME = "GuiClient";

    private static final int POLL_MILLIS = 1000;
    private static final DateTimeFormatter CLOCK =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final Services services;
    private final Supplier<String> architecture;

    public GuiClient(IAuthentication authentication, IFriendship friendship, IPosting posting,
                     IMessaging messaging, INotification notification,
                     Supplier<String> architecture) {
        this.services = new Services(authentication, friendship, posting, messaging, notification);
        this.architecture = architecture;
    }

    @Override
    public String name() {
        return NAME;
    }

    /** Ouvre la fenêtre principale ; la fermer quitte le programme. */
    public void run() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // on garde l'apparence par défaut de Swing
        }
        SwingUtilities.invokeLater(() -> openWindow(true));
    }

    // ---------------------------------------------------------------- fenêtres

    private void openWindow(boolean primary) {
        MainWindow window = new MainWindow();
        JFrame frame = new JFrame("MiniNet");
        frame.setDefaultCloseOperation(primary ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        frame.setJMenuBar(menuBar(frame));
        frame.setContentPane(window.root);
        frame.setSize(940, 700);
        frame.setLocationByPlatform(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                window.timer.stop();
            }
        });
        frame.setVisible(true);
    }

    private JMenuBar menuBar(JFrame frame) {
        JMenuItem newWindow = new JMenuItem("Nouvelle fenêtre (autre utilisateur)");
        newWindow.addActionListener(e -> openWindow(false));
        JMenuItem quit = new JMenuItem("Quitter");
        quit.addActionListener(e -> System.exit(0));
        JMenu file = new JMenu("Fichier");
        file.add(newWindow);
        file.add(quit);

        JMenuItem showArchitecture = new JMenuItem("Architecture (composants et connecteurs)");
        showArchitecture.addActionListener(e -> showArchitecture(frame));
        JMenu help = new JMenu("Aide");
        help.add(showArchitecture);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(help);
        return bar;
    }

    private void showArchitecture(JFrame frame) {
        JTextArea area = new JTextArea(architecture.get());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(860, 420));
        JOptionPane.showMessageDialog(frame, scroll, "Architecture de MiniNet", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------------------------------------------------------------- une fenêtre = une session

    /** Une fenêtre : ses trois onglets, son utilisateur connecté, ses notifications. */
    private final class MainWindow implements Context {

        private final JPanel root = new JPanel(new BorderLayout());
        private final JTabbedPane tabs = new JTabbedPane();
        private final LoginTab loginTab = new LoginTab(services, this);
        private final PostsTab postsTab = new PostsTab(services, this);
        private final MessagesTab messagesTab = new MessagesTab(services, this);
        private final DefaultListModel<String> notifications = new DefaultListModel<>();
        private final JLabel status = new JLabel(" ");
        private final Timer timer = new Timer(POLL_MILLIS, e -> poll());
        private String user;

        MainWindow() {
            tabs.addTab("Connexion", loginTab);
            tabs.addTab("Publications", postsTab);
            tabs.addTab("Messages", messagesTab);
            setTabsEnabled(false);

            JScrollPane scroll = new JScrollPane(new JList<>(notifications));
            scroll.setPreferredSize(new Dimension(100, 92));
            JPanel notificationPanel = new JPanel(new BorderLayout());
            notificationPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 10, 0, 10),
                    BorderFactory.createTitledBorder("Notifications")));
            notificationPanel.add(scroll, BorderLayout.CENTER);
            status.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));

            JPanel footer = new JPanel(new BorderLayout());
            footer.add(notificationPanel, BorderLayout.CENTER);
            footer.add(status, BorderLayout.SOUTH);

            root.add(tabs, BorderLayout.CENTER);
            root.add(footer, BorderLayout.SOUTH);
            info("Créez un compte ou connectez-vous pour commencer.");
            timer.start();
        }

        @Override
        public String user() {
            return user;
        }

        @Override
        public void login(String username) {
            user = username;
            notifications.clear();
            setTabsEnabled(true);
            notifyTabs();
            tabs.setSelectedComponent(postsTab);
            info("Connecté en tant que " + username);
            updateTitle();
            poll();
        }

        @Override
        public void logout() {
            user = null;
            notifications.clear();
            setTabsEnabled(false);
            notifyTabs();
            tabs.setSelectedComponent(loginTab);
            info("Déconnecté");
            updateTitle();
        }

        @Override
        public void info(String text) {
            status.setForeground(UIManager.getColor("Label.foreground"));
            status.setText(text);
        }

        @Override
        public void error(String text) {
            status.setForeground(new Color(0xB91C1C));
            status.setText(text);
        }

        private void setTabsEnabled(boolean loggedIn) {
            tabs.setEnabledAt(1, loggedIn);
            tabs.setEnabledAt(2, loggedIn);
        }

        private void notifyTabs() {
            loginTab.onUserChanged(user);
            postsTab.onUserChanged(user);
            messagesTab.onUserChanged(user);
        }

        /** Lit les nouvelles notifications ; s'il y en a, on rafraîchit le fil et les messages. */
        private void poll() {
            if (user == null) {
                return;
            }
            List<String> news = services.notifications().fetchNotifications(user);
            if (news.isEmpty()) {
                return;
            }
            String time = CLOCK.format(Instant.now());
            for (String text : news) {
                notifications.add(0, time + "  " + text);
            }
            postsTab.refresh();
            messagesTab.refresh();
        }

        private void updateTitle() {
            if (SwingUtilities.getWindowAncestor(root) instanceof JFrame frame) {
                frame.setTitle(user == null ? "MiniNet" : "MiniNet — " + user);
            }
        }
    }
}
