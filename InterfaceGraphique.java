
import javax.swing.*;
import javax.swing.border.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

import Model.ImageInfo;
import Model.MetadataInfo;
import Model.StegoHistory;
import Model.SteganoRecord;


public class InterfaceGraphique extends JFrame {

    private static final Color BG = new Color(5, 9, 17);
    private static final Color PANEL = new Color(12, 20, 34);

    private static final Color WHITE = new Color(225, 235, 248);
    private static final Color MUTED = new Color(125, 145, 165);

    private static final Color TEAL = new Color(45, 205, 177);
    private static final Color BLUE = new Color(65, 145, 255);
    private static final Color PURPLE = new Color(190, 85, 210);


    private final JPanel gallery =
            new JPanel(new GridLayout(0, 3, 16, 16));

    private final JLabel folderLabel =
            new JLabel("Dossier : Images");

    private final DefaultListModel<String> historyModel =
            new DefaultListModel<>();

    private final StegoHistory history =
            new StegoHistory();

    private final ImageScanner scanner =
            new ImageScanner();

    private File currentFolder =
            new File(System.getProperty("user.home"), "Pictures");


    public InterfaceGraphique() {

        super("STEGO // CYBER IMAGE LAB");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));

        getContentPane().setBackground(BG);


        JPanel root = new JPanel(new BorderLayout(18, 18));

        root.setBackground(BG);
        root.setBorder(new EmptyBorder(22, 26, 22, 26));


        JLabel title = new JLabel("S T E G O   /   IMAGE VAULT");

        title.setForeground(WHITE);
        title.setFont(new Font("Consolas", Font.BOLD, 22));


        JLabel subtitle = new JLabel(
                "SELECT AN IMAGE  •  CHOOSE YOUR OPERATION"
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Consolas", Font.PLAIN, 11));


        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));

        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);


        JButton chooseFolder = button("CHOISIR UN DOSSIER", TEAL);

        chooseFolder.addActionListener(e -> chooseFolder());


        JButton historyButton = button("HISTORIQUE", PURPLE);

        historyButton.addActionListener(e -> showHistory());


        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        actions.setOpaque(false);
        actions.add(chooseFolder);
        actions.add(historyButton);


        JPanel top = new JPanel(new BorderLayout());

        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);


        JPanel info = new JPanel(new BorderLayout());

        info.setOpaque(false);

        folderLabel.setForeground(MUTED);
        folderLabel.setFont(new Font("Consolas", Font.PLAIN, 12));

        info.add(folderLabel);


        gallery.setBackground(BG);

        JScrollPane scroll = new JScrollPane(gallery);

        scroll.setBorder(new EmptyBorder(15, 0, 0, 0));
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);


        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(info, BorderLayout.SOUTH);

        setContentPane(root);


        for (SteganoRecord r : history.getRecords()) {

            historyModel.addElement(r.toString());
        }


        setLocationRelativeTo(null);
        setVisible(true);


        if (!currentFolder.isDirectory()) {

            currentFolder = new File(System.getProperty("user.home"));
        }

        loadImages(currentFolder);
    }


    private JButton button(String text, Color color) {

        JButton b = new JButton(text);

        b.setForeground(color);
        b.setBackground(PANEL);
        b.setFont(new Font("Consolas", Font.BOLD, 11));
        b.setFocusPainted(false);

        b.setBorder(
                new CompoundBorder(
                        new LineBorder(color, 1),
                        new EmptyBorder(9, 13, 9, 13)
                )
        );

        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }


    private void chooseFolder() {

        JFileChooser chooser = new JFileChooser(currentFolder);

        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

            loadImages(chooser.getSelectedFile());
        }
    }


    private void loadImages(File folder) {

        currentFolder = folder;

        folderLabel.setText("DOSSIER : " + folder.getAbsolutePath());

        gallery.removeAll();


        JLabel loading = new JLabel(
                "CHARGEMENT DES IMAGES...",
                SwingConstants.CENTER
        );

        loading.setForeground(MUTED);

        gallery.add(loading);

        gallery.revalidate();
        gallery.repaint();


        new SwingWorker<List<File>, Void>() {

            protected List<File> doInBackground() {

                return scanner.scanDirectory(folder);
            }


            protected void done() {

                try {

                    List<File> files = get();

                    gallery.removeAll();


                    if (files.isEmpty()) {

                        JLabel empty = new JLabel(
                                "Aucune image PNG ou JPEG trouvée dans ce dossier.",
                                SwingConstants.CENTER
                        );

                        empty.setForeground(MUTED);

                        gallery.add(empty);

                    } else {

                        for (File file : files) {

                            gallery.add(imageCard(file));
                        }
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            InterfaceGraphique.this,
                            ex.getMessage()
                    );
                }

                gallery.revalidate();
                gallery.repaint();
            }

        }.execute();
    }


    private JPanel imageCard(File file) {

        JPanel card = new JPanel(new BorderLayout(8, 8));

        card.setBackground(PANEL);

        card.setBorder(
                new CompoundBorder(
                        new LineBorder(new Color(38, 65, 88), 1),
                        new EmptyBorder(10, 10, 10, 10)
                )
        );


        JLabel preview = new JLabel("", SwingConstants.CENTER);

        preview.setPreferredSize(new Dimension(190, 125));
        preview.setOpaque(true);
        preview.setBackground(new Color(7, 13, 24));


        ImageIcon icon = new ImageIcon(file.getAbsolutePath());

        Image scaled = icon.getImage().getScaledInstance(
                190, 125, Image.SCALE_SMOOTH
        );

        preview.setIcon(new ImageIcon(scaled));


        JLabel name = new JLabel(file.getName());

        name.setForeground(WHITE);
        name.setFont(new Font("Consolas", Font.BOLD, 12));


        JLabel path = new JLabel(file.getParent());

        path.setForeground(MUTED);
        path.setFont(new Font("Consolas", Font.PLAIN, 9));


        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 4));

        labels.setOpaque(false);

        labels.add(name);
        labels.add(path);


        card.add(preview, BorderLayout.CENTER);
        card.add(labels, BorderLayout.SOUTH);

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Cliquer pour choisir une opération");


        card.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseClicked(java.awt.event.MouseEvent e) {

                chooseOperation(file);
            }
        });


        return card;
    }


    private void chooseOperation(File file) {

        String[] options = {
                "EXTRAIRE LES MÉTADONNÉES",
                "CACHER UN MESSAGE",
                "EXTRAIRE UN MESSAGE",
                "ANNULER"
        };


        int choice = JOptionPane.showOptionDialog(
                this,
                "Image sélectionnée : " + file.getName()
                        + "\nQue souhaitez-vous faire ?",
                "IMAGE : " + file.getName(),
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );


        if (choice == 0) {

            showMetadata(file);

        } else if (choice == 1) {

            hideMessage(file);

        } else if (choice == 2) {

            extractMessage(file);
        }
    }


    private void showMetadata(File file) {

        try {

            MetadataInfo data =
                    new ExifMetadataExtractor().extract(file);


            JTextArea area = new JTextArea(
                    data.isEmpty()
                            ? "Aucune métadonnée EXIF trouvée."
                            : data.toString(),
                    18,
                    55
            );

            area.setEditable(false);
            area.setLineWrap(true);
            area.setBackground(PANEL);
            area.setForeground(TEAL);
            area.setFont(new Font("Consolas", Font.PLAIN, 12));


            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "MÉTADONNÉES EXIF",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            error(ex);
        }
    }


    private void hideMessage(File file) {

        JTextArea area = new JTextArea(5, 32);

        area.setLineWrap(true);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);


        int result = JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(area),
                "MESSAGE À CACHER",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );


        if (result != JOptionPane.OK_OPTION) {

            return;
        }


        String text = area.getText();


        if (text.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Le message est vide."
            );

            return;
        }


        try {

            BufferedImage image = javax.imageio.ImageIO.read(file);


            if (image == null) {

                throw new IllegalArgumentException("Image invalide.");
            }


            String name = file.getName();

            int dot = name.lastIndexOf('.');


            ImageInfo info = new ImageInfo(
                    file,
                    name.substring(dot + 1),
                    image
            );


            File output = new File(
                    file.getParentFile(),
                    name.substring(0, dot) + "_cachee.png"
            );


            new SteganographieEncoder().encode(
                    file,
                    output,
                    info,
                    text.getBytes(StandardCharsets.UTF_8),
                    false
            );


            history.addRecord(
                    new SteganoRecord(output.getAbsolutePath())
            );

            historyModel.addElement(output.getAbsolutePath());


            JOptionPane.showMessageDialog(
                    this,
                    "Message caché avec succès :\n"
                            + output.getAbsolutePath()
            );


            loadImages(currentFolder);

        } catch (Exception ex) {

            error(ex);
        }
    }


    private void extractMessage(File file) {

        try {

            String text = new SteganographieDecoder().decode(file);


            JTextArea area = new JTextArea(text, 8, 35);

            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setEditable(false);

            area.setBackground(PANEL);
            area.setForeground(WHITE);


            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "MESSAGE EXTRAIT",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            error(ex);
        }
    }


    private void showHistory() {

        JList<String> list = new JList<>(historyModel);

        list.setBackground(PANEL);
        list.setForeground(WHITE);
        list.setFont(new Font("Consolas", Font.PLAIN, 11));


        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(list),
                "HISTORIQUE DES IMAGES",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    private void error(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "ERREUR",
                JOptionPane.ERROR_MESSAGE
        );
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(InterfaceGraphique::new);
    }
}
