import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;


public class MusicPlaylist extends JFrame implements ActionListener {

    // ======================================================
    //                 DOUBLY LINKED LIST NODE
    // ======================================================
    class Node {
        String songTitle;
        String artist;
        Node next, prev;

        Node(String songTitle, String artist) {
            this.songTitle = songTitle;
            this.artist = artist;
        }

        String getSongDisplay() {
            return songTitle + " - " + artist;
        }
    }

    // ======================================================
    //                   PLAYLIST LOGIC (DLL)
    // ======================================================
    class Playlist {
        Node head, tail, current;

        // Add at end
        void addSong(String songTitle, String artist) {
            Node newNode = new Node(songTitle, artist);

            if (head == null) {
                head = tail = current = newNode;
            } else {
                tail.next = newNode;
                newNode.prev = tail;
                tail = newNode;
            }
            updatePlaylistView();
        }

        // Delete by object
        boolean deleteSong(Node node) {
            if (node == null) return false;

            if (node == head) head = head.next;
            if (node == tail) tail = tail.prev;
            if (node.prev != null) node.prev.next = node.next;
            if (node.next != null) node.next.prev = node.prev;

            if (node == current) {
                current = head; // Reset current to head
            }
            updatePlaylistView();
            return true;
        }

        // Find node by string "Title - Artist"
        Node findNode(String songDisplay) {
            Node temp = head;
            while (temp != null) {
                if (temp.getSongDisplay().equalsIgnoreCase(songDisplay)) {
                    return temp;
                }
                temp = temp.next;
            }
            return null;
        }

        // Next song
        void playNext() {
            if (current != null && current.next != null) {
                current = current.next;
            }
        }

        // Previous song
        void playPrevious() {
            if (current != null && current.prev != null) {
                current = current.prev;
            }
        }

        // Shuffle
        void shuffle() {
            if (head == null) return;

            ArrayList<Node> nodes = new ArrayList<>();
            Node temp = head;
            while (temp != null) {
                nodes.add(temp);
                temp = temp.next;
            }
            Collections.shuffle(nodes);

            head = nodes.get(0);
            head.prev = null;
            temp = head;
            for (int i = 1; i < nodes.size(); i++) {
                temp.next = nodes.get(i);
                nodes.get(i).prev = temp;
                temp = temp.next;
            }
            tail = temp;
            tail.next = null;
            current = head;
            updatePlaylistView();
        }

        void clearPlaylist() {
            head = tail = current = null;
            updatePlaylistView();
        }
    }

    // ======================================================
    //                 GUI COMPONENTS (SWING)
    // ======================================================
    Playlist playlist = new Playlist();

    // Spotify Colors
    final Color SPOTIFY_GREEN = new Color(29, 185, 84);
    final Color SPOTIFY_BG = new Color(18, 18, 18);
    final Color SPOTIFY_DARK_GRAY = new Color(40, 40, 40);
    final Color SPOTIFY_LIGHT_GRAY = new Color(179, 179, 179);
    final Color SPOTIFY_WHITE = Color.WHITE;

    Font titleFont = new Font("SansSerif", Font.BOLD, 24);
    Font artistFont = new Font("SansSerif", Font.PLAIN, 16);
    Font normalFont = new Font("SansSerif", Font.PLAIN, 14);

    JLabel albumArtLabel, songTitleLabel, artistLabel, timeStartLabel, timeEndLabel;
    JButton playButton, nextButton, prevButton, shuffleButton, repeatButton;
    JSlider progressBar;
    JList<String> playlistJList;
    DefaultListModel<String> playlistModel;
    JTextField songInputField;
    JButton addButton, deleteButton;

    public MusicPlaylist() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setTitle("Music player - Now Playing");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(SPOTIFY_BG);
        setLayout(new BorderLayout(10, 10));
        setIconImage(createIcon('♫').getImage());


        // ----- Main Content (Center) -----
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(SPOTIFY_BG);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Album Art
        albumArtLabel = new JLabel();
        albumArtLabel.setPreferredSize(new Dimension(300, 300));
        albumArtLabel.setHorizontalAlignment(SwingConstants.CENTER);
        albumArtLabel.setVerticalAlignment(SwingConstants.CENTER);
        albumArtLabel.setOpaque(true);
        albumArtLabel.setBackground(SPOTIFY_DARK_GRAY);
        albumArtLabel.setIcon(createIcon('♫'));
        mainPanel.add(albumArtLabel, BorderLayout.CENTER);

        // Song Info and Controls Panel
        JPanel infoControlsPanel = new JPanel();
        infoControlsPanel.setBackground(SPOTIFY_BG);
        infoControlsPanel.setLayout(new BoxLayout(infoControlsPanel, BoxLayout.Y_AXIS));

        // Song Info
        JPanel songInfoPanel = new JPanel();
        songInfoPanel.setBackground(SPOTIFY_BG);
        songInfoPanel.setLayout(new BoxLayout(songInfoPanel, BoxLayout.Y_AXIS));
        songInfoPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        songTitleLabel = new JLabel("Song Title");
        songTitleLabel.setFont(titleFont);
        songTitleLabel.setForeground(SPOTIFY_WHITE);
        songTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        artistLabel = new JLabel("Artist");
        artistLabel.setFont(artistFont);
        artistLabel.setForeground(SPOTIFY_LIGHT_GRAY);
        artistLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        songInfoPanel.add(songTitleLabel);
        songInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        songInfoPanel.add(artistLabel);
        infoControlsPanel.add(songInfoPanel);

        // Progress Bar
        JPanel progressPanel = new JPanel(new BorderLayout(5, 0));
        progressPanel.setBackground(SPOTIFY_BG);
        progressBar = new JSlider(0, 100, 0);
        progressBar.setBackground(SPOTIFY_BG);
        timeStartLabel = new JLabel("0:00");
        timeStartLabel.setForeground(SPOTIFY_LIGHT_GRAY);
        timeEndLabel = new JLabel("3:30");
        timeEndLabel.setForeground(SPOTIFY_LIGHT_GRAY);
        progressPanel.add(timeStartLabel, BorderLayout.WEST);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(timeEndLabel, BorderLayout.EAST);
        infoControlsPanel.add(progressPanel);

        // Controls
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlsPanel.setBackground(SPOTIFY_BG);
        shuffleButton = createIconButton("🔀"); // Shuffle
        prevButton = createIconButton("⏮");    // Previous
        playButton = createIconButton("▶");     // Play
        nextButton = createIconButton("⏭");    // Next
        repeatButton = createIconButton("🔁");   // Repeat
        playButton.setFont(new Font("SansSerif", Font.BOLD, 30)); // Make play button bigger

        controlsPanel.add(shuffleButton);
        controlsPanel.add(prevButton);
        controlsPanel.add(playButton);
        controlsPanel.add(nextButton);
        controlsPanel.add(repeatButton);
        infoControlsPanel.add(controlsPanel);

        mainPanel.add(infoControlsPanel, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);

        // ----- Playlist (East) -----
        playlistModel = new DefaultListModel<>();
        playlistJList = new JList<>(playlistModel);
        playlistJList.setBackground(SPOTIFY_DARK_GRAY);
        playlistJList.setForeground(SPOTIFY_WHITE);
        playlistJList.setFont(normalFont);
        playlistJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playlistJList.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane playlistScrollPane = new JScrollPane(playlistJList);
        playlistScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(SPOTIFY_GREEN), "Playlist", 0, 0, titleFont.deriveFont(18f), SPOTIFY_GREEN
        ));
        playlistScrollPane.setBackground(SPOTIFY_BG);
        playlistScrollPane.setPreferredSize(new Dimension(250, 0));
        add(playlistScrollPane, BorderLayout.EAST);


        // ----- Management (South) -----
        JPanel managementPanel = new JPanel(new BorderLayout(10, 0));
        managementPanel.setBackground(SPOTIFY_BG);
        managementPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        songInputField = new JTextField("Song Title - Artist");
        songInputField.setFont(normalFont);
        songInputField.setBackground(SPOTIFY_DARK_GRAY);
        songInputField.setForeground(SPOTIFY_WHITE);
        songInputField.setCaretColor(SPOTIFY_GREEN);
        addButton = new JButton("Add");
        styleButton(addButton);
        deleteButton = new JButton("Delete");
        styleButton(deleteButton);
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        buttonPanel.setBackground(SPOTIFY_BG);
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        managementPanel.add(songInputField, BorderLayout.CENTER);
        managementPanel.add(buttonPanel, BorderLayout.EAST);
        add(managementPanel, BorderLayout.SOUTH);

        // Add Action Listeners
        playButton.addActionListener(this);
        nextButton.addActionListener(this);
        prevButton.addActionListener(this);
        shuffleButton.addActionListener(this);
        repeatButton.addActionListener(this);
        addButton.addActionListener(this);
        deleteButton.addActionListener(this);

        playlistJList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedValue = playlistJList.getSelectedValue();
                if (selectedValue != null) {
                    playlist.current = playlist.findNode(selectedValue);
                    updateNowPlaying();
                }
            }
        });

        // Initial state
        playlist.addSong("Bohemian Rhapsody", "Queen");
        playlist.addSong("Stairway to Heaven", "Led Zeppelin");
        playlist.addSong("Hotel California", "Eagles");
        updateNowPlaying();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createIconButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 20));
        btn.setFocusPainted(false);
        btn.setBorder(null);
        btn.setContentAreaFilled(false);
        btn.setForeground(SPOTIFY_LIGHT_GRAY);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setForeground(SPOTIFY_WHITE);
            }
            public void mouseExited(MouseEvent evt) {
                btn.setForeground(SPOTIFY_LIGHT_GRAY);
            }
        });
        return btn;
    }

    private void styleButton(JButton btn) {
        btn.setBackground(SPOTIFY_GREEN);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(normalFont.deriveFont(Font.BOLD));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private ImageIcon createIcon(char symbol) {
        BufferedImage image = new BufferedImage(300, 300, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(60, 60, 60));
        g2d.fillRect(0, 0, 300, 300);
        g2d.setColor(SPOTIFY_LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 200));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (300 - fm.stringWidth(String.valueOf(symbol))) / 2;
        int y = ((300 - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(String.valueOf(symbol), x, y);
        g2d.dispose();
        return new ImageIcon(image);
    }

    private void updatePlaylistView() {
        playlistModel.clear();
        Node temp = playlist.head;
        while (temp != null) {
            playlistModel.addElement(temp.getSongDisplay());
            temp = temp.next;
        }
    }

    private void updateNowPlaying() {
        if (playlist.current != null) {
            songTitleLabel.setText(playlist.current.songTitle);
            artistLabel.setText(playlist.current.artist);
            playlistJList.setSelectedValue(playlist.current.getSongDisplay(), true);
        } else {
            songTitleLabel.setText("No Song Playing");
            artistLabel.setText("Add a song to the playlist");
            playlistJList.clearSelection();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == playButton) {
            // In a real app, this would toggle play/pause. Here, it just ensures the UI is current.
            updateNowPlaying();
        } else if (source == nextButton) {
            playlist.playNext();
            updateNowPlaying();
        } else if (source == prevButton) {
            playlist.playPrevious();
            updateNowPlaying();
        } else if (source == shuffleButton) {
            playlist.shuffle();
            updateNowPlaying();
        } else if (source == repeatButton) {
            // Toggle repeat logic here if implemented
            JOptionPane.showMessageDialog(this, "Repeat functionality not implemented.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } else if (source == addButton) {
            String[] parts = songInputField.getText().split("-");
            if (parts.length == 2) {
                playlist.addSong(parts[0].trim(), parts[1].trim());
                if (playlist.current == null) { // If playlist was empty
                    playlist.current = playlist.head;
                }
                updateNowPlaying();
            } else {
                JOptionPane.showMessageDialog(this, "Please enter in 'Song Title - Artist' format.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (source == deleteButton) {
            String selectedValue = playlistJList.getSelectedValue();
            if (selectedValue != null) {
                Node toDelete = playlist.findNode(selectedValue);
                if (playlist.deleteSong(toDelete)) {
                     updateNowPlaying();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a song from the playlist to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // ======================================================
    //                         MAIN
    // ======================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MusicPlaylist::new);
    }
}
