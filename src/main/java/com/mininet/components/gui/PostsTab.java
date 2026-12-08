package com.mininet.components.gui;

import com.mininet.model.Post;
import com.mininet.model.PostType;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.io.File;

/** Onglet 2 : publier un texte, un lien ou une image, et lire le fil d'actualité. */
public final class PostsTab extends JPanel {

    private static final String LIST = "list";
    private static final String EMPTY = "empty";

    private final Services services;
    private final Context context;
    private final DefaultListModel<Post> model = new DefaultListModel<>();
    private final JComboBox<PostType> type = new JComboBox<>(PostType.values());
    private final JTextField content = new JTextField();
    private final JButton browse = new JButton("Parcourir…");
    private final CardLayout cards = new CardLayout();
    private final JPanel feedArea = new JPanel(cards);

    public PostsTab(Services services, Context context) {
        super(new BorderLayout(0, 12));
        this.services = services;
        this.context = context;
        setBorder(Ui.padding(14));
        add(buildComposer(), BorderLayout.NORTH);
        add(buildFeed(), BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------- construction

    private JPanel buildComposer() {
        type.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(Ui.label((PostType) value));
                return this;
            }
        });
        browse.setVisible(false);
        type.addActionListener(e -> browse.setVisible(type.getSelectedItem() == PostType.IMAGE));
        browse.addActionListener(e -> chooseImage());

        JButton publish = new JButton("Publier");
        publish.addActionListener(e -> publish());
        content.addActionListener(e -> publish());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(browse);
        buttons.add(publish);

        JPanel composer = new JPanel(new BorderLayout(8, 6));
        composer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Nouvelle publication"), Ui.padding(8)));
        composer.add(type, BorderLayout.WEST);
        composer.add(content, BorderLayout.CENTER);
        composer.add(buttons, BorderLayout.EAST);
        composer.add(Ui.muted("Texte : 280 caractères maximum · Lien : commence par http:// ou https:// "
                + "· Image : chemin du fichier"), BorderLayout.SOUTH);
        return composer;
    }

    private JPanel buildFeed() {
        JList<Post> feed = new JList<>(model);
        feed.setCellRenderer(new PostCell());
        feed.setEnabled(false); // lecture seule : pas de sélection
        feedArea.add(new JScrollPane(feed), LIST);

        JLabel empty = Ui.muted("Aucune publication pour le moment. Publiez quelque chose ou ajoutez des amis !");
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        feedArea.add(empty, EMPTY);

        JButton refresh = new JButton("Actualiser");
        refresh.addActionListener(e -> refresh());
        JPanel header = new JPanel(new BorderLayout());
        header.add(Ui.title("Fil d'actualité"), BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(header, BorderLayout.NORTH);
        panel.add(feedArea, BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------------- comportement

    /** Appelé à la connexion (user non null) et à la déconnexion (user null). */
    public void onUserChanged(String user) {
        content.setText("");
        refresh();
    }

    /** Relit le fil auprès de IPosting. */
    public void refresh() {
        model.clear();
        String user = context.user();
        if (user != null) {
            context.attempt(() -> services.posts().feed(user).forEach(model::addElement));
        }
        cards.show(feedArea, model.isEmpty() ? EMPTY : LIST);
    }

    private void publish() {
        context.attempt(() -> {
            Post post = services.posts().createPost(
                    context.user(), (PostType) type.getSelectedItem(), content.getText());
            content.setText("");
            context.info("Publication #" + post.id() + " créée");
            refresh();
        });
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            content.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // ---------------------------------------------------------------- affichage d'un post

    /** Dessine un post : auteur, date et type en en-tête, puis le contenu. */
    private static final class PostCell extends JPanel implements ListCellRenderer<Post> {

        private final JLabel header = new JLabel();
        private final JLabel body = new JLabel();

        PostCell() {
            super(new BorderLayout(0, 4));
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE), Ui.padding(8)));
            add(header, BorderLayout.NORTH);
            add(body, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Post> list, Post post, int index,
                                                      boolean selected, boolean focus) {
            header.setText("<html><b>" + Ui.escape(post.author()) + "</b> &nbsp;"
                    + "<span style='color:#6B7280'>" + Ui.TIME.format(post.createdAt())
                    + " · " + Ui.label(post.type()) + "</span></html>");

            // pour une image, on affiche seulement le nom du fichier
            String shown = post.type() == PostType.IMAGE ? new File(post.content()).getName() : post.content();
            String text = Ui.escape(shown);
            if (post.type() == PostType.LINK) {
                text = "<span style='color:#2563EB'>" + text + "</span>";
            }
            body.setText("<html><div style='width:480px'>" + text + "</div></html>");
            setBackground(list.getBackground());
            return this;
        }
    }
}
