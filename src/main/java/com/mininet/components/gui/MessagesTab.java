package com.mininet.components.gui;

import com.mininet.model.Message;
import com.mininet.model.MiniNetException;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

/** Onglet 3 : liste d'amis (ajout, suppression) et messages privés. */
public final class MessagesTab extends JPanel {

    private final Services services;
    private final Context context;
    private final DefaultListModel<String> friendsModel = new DefaultListModel<>();
    private final JList<String> friends = new JList<>(friendsModel);
    private final JTextField newFriend = new JTextField();
    private final JLabel header = Ui.title("Messages");
    private final JTextArea conversation = new JTextArea();
    private final JTextField message = new JTextField();
    private boolean updating;

    public MessagesTab(Services services, Context context) {
        super(new BorderLayout(14, 0));
        this.services = services;
        this.context = context;
        setBorder(Ui.padding(14));
        add(buildFriends(), BorderLayout.WEST);
        add(buildConversation(), BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------- construction

    private JPanel buildFriends() {
        friends.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        friends.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) {
                showConversation();
            }
        });
        JScrollPane scroll = new JScrollPane(friends);
        scroll.setPreferredSize(new Dimension(210, 100));

        JButton add = new JButton("Ajouter");
        add.addActionListener(e -> addFriend());
        newFriend.addActionListener(e -> addFriend());
        JButton remove = new JButton("Retirer l'ami sélectionné");
        remove.addActionListener(e -> removeFriend());

        JPanel addRow = new JPanel(new BorderLayout(6, 0));
        addRow.add(newFriend, BorderLayout.CENTER);
        addRow.add(add, BorderLayout.EAST);
        JPanel actions = new JPanel(new GridLayout(0, 1, 0, 6));
        actions.add(addRow);
        actions.add(remove);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(Ui.title("Mes amis"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildConversation() {
        conversation.setEditable(false);
        conversation.setLineWrap(true);
        conversation.setWrapStyleWord(true);
        conversation.setBorder(Ui.padding(8));

        JButton send = new JButton("Envoyer");
        send.addActionListener(e -> send());
        message.addActionListener(e -> send());
        JPanel input = new JPanel(new BorderLayout(6, 0));
        input.add(message, BorderLayout.CENTER);
        input.add(send, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(header, BorderLayout.NORTH);
        panel.add(new JScrollPane(conversation), BorderLayout.CENTER);
        panel.add(input, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------------------------------------------------------- comportement

    /** Appelé à la connexion (user non null) et à la déconnexion (user null). */
    public void onUserChanged(String user) {
        updating = true;
        friendsModel.clear(); // vide aussi la sélection de l'utilisateur précédent
        updating = false;
        message.setText("");
        newFriend.setText("");
        refreshFriends(null);
    }

    /** Relit les amis et la conversation ouverte. */
    public void refresh() {
        refreshFriends(null);
    }

    /** Relit la liste d'amis ; "select" (ou à défaut l'ami déjà sélectionné) reste sélectionné. */
    private void refreshFriends(String select) {
        String wanted = select != null ? select : friends.getSelectedValue();
        updating = true;
        try {
            friendsModel.clear();
            String user = context.user();
            if (user != null) {
                services.friends().listFriends(user).forEach(friendsModel::addElement);
            }
            if (wanted != null && friendsModel.contains(wanted)) {
                friends.setSelectedValue(wanted, true);
            } else {
                friends.clearSelection();
            }
        } finally {
            updating = false;
        }
        showConversation();
    }

    private void showConversation() {
        String friend = friends.getSelectedValue();
        String user = context.user();
        if (friend == null || user == null) {
            header.setText(user == null ? "Messages" : "Choisissez un ami pour discuter");
            conversation.setText("");
            return;
        }
        header.setText("Conversation avec " + friend);
        context.attempt(() -> {
            StringBuilder text = new StringBuilder();
            for (Message m : services.messages().conversation(user, friend)) {
                text.append('[').append(Ui.TIME.format(m.sentAt())).append("] ")
                        .append(m.from().equals(user) ? "Moi" : m.from())
                        .append(" : ").append(m.content()).append('\n');
            }
            conversation.setText(text.toString());
            conversation.setCaretPosition(conversation.getDocument().getLength());
        });
    }

    private void addFriend() {
        context.attempt(() -> {
            String name = newFriend.getText().trim();
            services.friends().addFriend(context.user(), name);
            newFriend.setText("");
            context.info(name + " est maintenant votre ami");
            refreshFriends(name);
        });
    }

    private void removeFriend() {
        context.attempt(() -> {
            String friend = friends.getSelectedValue();
            if (friend == null) {
                throw new MiniNetException("Sélectionnez d'abord un ami dans la liste");
            }
            services.friends().removeFriend(context.user(), friend);
            context.info(friend + " a été retiré de vos amis");
            refreshFriends(null);
        });
    }

    private void send() {
        context.attempt(() -> {
            String friend = friends.getSelectedValue();
            if (friend == null) {
                throw new MiniNetException("Sélectionnez d'abord un ami dans la liste");
            }
            services.messages().send(context.user(), friend, message.getText());
            message.setText("");
            showConversation();
        });
    }
}
