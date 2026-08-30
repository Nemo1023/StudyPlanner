
package studyplanner;

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class StudyPlanner extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public StudyPlanner() {
        setTitle("Study Planner");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Card layout for sections
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Section panels
        WelcomePanel welcomePanel = new WelcomePanel();
        ToDoListPanel toDoListPanel = new ToDoListPanel();
        MoodPlaylistPanel moodPlaylistPanel = new MoodPlaylistPanel();
        RoutinePlannerPanel routinePlannerPanel = new RoutinePlannerPanel();
        TimerTrackerPanel timerTrackerPanel = new TimerTrackerPanel();

        mainPanel.add(welcomePanel, "welcome");
        mainPanel.add(toDoListPanel, "todolist");
        mainPanel.add(moodPlaylistPanel, "moodplaylist");
        mainPanel.add(routinePlannerPanel, "routineplanner");
        mainPanel.add(timerTrackerPanel, "timertracker");

        setContentPane(mainPanel);

        // Show welcome first
        cardLayout.show(mainPanel, "welcome");

        // Switcher from welcome
        welcomePanel.addMenuListener(section -> {
            switch (section) {
                case "To-Do List": cardLayout.show(mainPanel, "todolist"); break;
                case "Mood-Based Playlist": cardLayout.show(mainPanel, "moodplaylist"); break;
                case "Routine Planner": cardLayout.show(mainPanel, "routineplanner"); break;
                case "Time Tracker": cardLayout.show(mainPanel, "timertracker"); break;
            }
        });

        // Add menu bar for section navigation
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Sections");
        JMenuItem todoItem = new JMenuItem("To-Do List");
        JMenuItem moodItem = new JMenuItem("Mood-Based Playlist");
        JMenuItem routineItem = new JMenuItem("Routine Planner");
        JMenuItem timerItem = new JMenuItem("Time Tracker");
        JMenuItem homeItem = new JMenuItem("Home");

        todoItem.addActionListener(e -> cardLayout.show(mainPanel, "todolist"));
        moodItem.addActionListener(e -> cardLayout.show(mainPanel, "moodplaylist"));
        routineItem.addActionListener(e -> cardLayout.show(mainPanel, "routineplanner"));
        timerItem.addActionListener(e -> cardLayout.show(mainPanel, "timertracker"));
        homeItem.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));

        menu.add(homeItem);
        menu.add(todoItem);
        menu.add(moodItem);
        menu.add(routineItem);
        menu.add(timerItem);

        menuBar.add(menu);
        setJMenuBar(menuBar);
    }

    // Helper to allow panels to go back to welcome page
    public void showWelcome() {
        cardLayout.show(mainPanel, "welcome");
    }

    // Welcome Panel
    static class WelcomePanel extends JPanel {
        private transient List<SectionListener> listeners = new ArrayList<>();
        public WelcomePanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(196, 223, 255));
            JLabel label = new JLabel("Welcome to Study Planner", JLabel.CENTER);
            label.setFont(new Font("Times New Roman", Font.BOLD, 32));
            label.setForeground(new Color(46, 61, 107));
            add(label, BorderLayout.NORTH);

            JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
            buttonPanel.setOpaque(false);

            String[] sections = {
                "To-Do List", "Mood-Based Playlist",
                "Routine Planner", "Time Tracker"
            };

            for (String section : sections) {
                JButton btn = new JButton(section);
                btn.setFont(new Font("Times New Roman", Font.BOLD, 20));
                btn.setBackground(new Color(240, 248, 255));
                btn.setForeground(new Color(46, 61, 107));
                btn.setFocusPainted(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.addActionListener(e -> fireMenuSelected(section));
                buttonPanel.add(btn);
            }
            add(buttonPanel, BorderLayout.CENTER);
        }
        public void addMenuListener(SectionListener l) {
            listeners.add(l);
        }
        private void fireMenuSelected(String section) {
            for (SectionListener l : listeners) l.sectionSelected(section);
        }
        public interface SectionListener { void sectionSelected(String section); }
    }

    // To-Do List Panel (styled like the standalone ToDoList sample)
    static class ToDoListPanel extends JPanel {
        JTextField taskField;
        DefaultListModel<Task> taskModel;
        JList<Task> taskList;

        public ToDoListPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(new Color(220, 240, 255)); // light blue

            // Input Panel
            JPanel inputPanel = new JPanel(new FlowLayout());
            inputPanel.setBackground(new Color(220, 240, 255)); // light blue
            JLabel label = new JLabel("Enter Task:");
            taskField = new JTextField(20);
            JButton addButton = new JButton("Add Task");
            inputPanel.add(label);
            inputPanel.add(taskField);
            inputPanel.add(addButton);
            add(inputPanel, BorderLayout.NORTH);

            // Task list model and JList
            taskModel = new DefaultListModel<>();
            taskList = new JList<>(taskModel);
            taskList.setCellRenderer(new TaskCellRenderer());

            // Make it colored and wrapped in a scroll pane
            JScrollPane scrollPane = new JScrollPane(taskList);
            scrollPane.getViewport().setBackground(new Color(245, 255, 245)); // light green
            add(scrollPane, BorderLayout.CENTER);

            // Remove Button
            JButton removeButton = new JButton("Remove Selected");
            add(removeButton, BorderLayout.SOUTH);

            // Add Task button listener
            addButton.addActionListener(e -> {
                String taskText = taskField.getText().trim();
                if (!taskText.isEmpty()) {
                    taskModel.addElement(new Task(taskText));
                    taskField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "Please enter a task.");
                }
            });

            // Remove Task button listener
            removeButton.addActionListener(e -> {
                int[] selectedIndices = taskList.getSelectedIndices();
                if (selectedIndices.length == 0) {
                    JOptionPane.showMessageDialog(null, "No task selected.");
                    return;
                }
                for (int i = selectedIndices.length - 1; i >= 0; i--) {
                    taskModel.removeElementAt(selectedIndices[i]);
                }
            });

            // Toggle checkbox on click
            taskList.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int index = taskList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        Task task = taskModel.get(index);
                        task.toggleCompleted();
                        taskList.repaint(); // update the view
                    }
                }
            });
        }

        // Task class to store data
        static class Task {
            String text;
            boolean isCompleted;

            Task(String text) {
                this.text = text;
                this.isCompleted = false;
            }

            void toggleCompleted() {
                this.isCompleted = !this.isCompleted;
            }

            public String toString() {
                return text;
            }
        }

        // Custom renderer to show checkbox and strikethrough
        static class TaskCellRenderer extends JCheckBox implements ListCellRenderer<Task> {
            public Component getListCellRendererComponent(JList<? extends Task> list, Task value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                setEnabled(list.isEnabled());
                setSelected(value.isCompleted);
                setFont(list.getFont());
                setBackground(isSelected ? Color.LIGHT_GRAY : new Color(245, 255, 245));
                setForeground(Color.BLACK);

                if (value.isCompleted) {
                    setText("<html><strike>" + value.text + "</strike></html>");
                } else {
                    setText(value.text);
                }

                return this;
            }
        }
    }

    // Mood Playlist Panel (with back button)
    static class MoodPlaylistPanel extends JPanel {
        private JComboBox<String> modeComboBox;
        private JList<String> songList;
        private DefaultListModel<String> listModel;
        private JPanel topPanel, buttonPanel;
        private final Map<String, List<String>> playlists;
        private final Map<String, Color> bgColors;
        private final Map<String, Color> textColors;
        private Clip currentClip;
        private String currentSong;

        public MoodPlaylistPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            JButton backButton = new JButton("Back to Home");
            backButton.setFont(new Font("Times New Roman", Font.PLAIN, 13));
            backButton.setBackground(new Color(200, 200, 255));
            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(Color.WHITE);
            titlePanel.add(backButton, BorderLayout.WEST);

            JLabel title = new JLabel("Mood-Based Playlist", JLabel.CENTER);
            title.setFont(new Font("Times New Roman", Font.BOLD, 26));
            titlePanel.add(title, BorderLayout.CENTER);
            add(titlePanel, BorderLayout.NORTH);

            playlists = new HashMap<>();
            playlists.put("Happy", Arrays.asList("Happy - Pharrell Williams", "Can't Stop the Feeling - Justin Timberlake", "Walking on Sunshine - Katrina & The Waves"));
            playlists.put("Sad", Arrays.asList("Someone Like You - Adele", "Let Her Go - Passenger", "Fix You - Coldplay"));
            playlists.put("Relax", Arrays.asList("Weightless - Marconi Union", "Clair de Lune - Debussy", "Bloom - ODESZA"));
            playlists.put("Party", Arrays.asList("Uptown Funk - Bruno Mars", "Party Rock Anthem - LMFAO", "Don't Start Now - Dua Lipa"));

            bgColors = new HashMap<>();
            bgColors.put("Happy", Color.decode("#FFF9C4"));
            bgColors.put("Sad", Color.decode("#D1C4E9"));
            bgColors.put("Relax", Color.decode("#B2EBF2"));
            bgColors.put("Party", Color.decode("#F8BBD0"));

            textColors = new HashMap<>();
            textColors.put("Happy", Color.decode("#5D4037"));
            textColors.put("Sad", Color.decode("#311B92"));
            textColors.put("Relax", Color.decode("#004D40"));
            textColors.put("Party", Color.decode("#880E4F"));

            topPanel = new JPanel();
            JLabel modeLabel = new JLabel("Select Mode:");
            modeComboBox = new JComboBox<>(new String[]{"Happy", "Sad", "Relax", "Party"});
            JButton showButton = new JButton("Show Playlist");

            topPanel.add(modeLabel);
            topPanel.add(modeComboBox);
            topPanel.add(showButton);
            add(topPanel, BorderLayout.NORTH);

            listModel = new DefaultListModel<>();
            songList = new JList<>(listModel);
            songList.setFont(new Font("Times New Roman", Font.PLAIN, 16));
            songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane scrollPane = new JScrollPane(songList);
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            add(scrollPane, BorderLayout.CENTER);

            buttonPanel = new JPanel();
            JButton startButton = new JButton("Start");
            JButton stopButton = new JButton("Stop");
            buttonPanel.add(startButton);
            buttonPanel.add(stopButton);
            add(buttonPanel, BorderLayout.SOUTH);

            showButton.addActionListener(e -> {
                String selectedMode = (String) modeComboBox.getSelectedItem();
                updateTheme(selectedMode);
                loadPlaylist(selectedMode);
            });

            songList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        int index = songList.locationToIndex(e.getPoint());
                        if (index >= 0) {
                            String selectedSong = listModel.getElementAt(index);
                            playSong(selectedSong);
                        }
                    }
                }
            });

            startButton.addActionListener(e -> {
                int index = songList.getSelectedIndex();
                if (index >= 0) {
                    String selectedSong = listModel.getElementAt(index);
                    playSong(selectedSong);
                } else {
                    JOptionPane.showMessageDialog(this, "Select a song to play.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            });

            stopButton.addActionListener(e -> stopSong());

            // Default
            updateTheme("Happy");
            loadPlaylist("Happy");

            backButton.addActionListener(e -> {
                Container parent = getParent();
                while (parent != null && !(parent instanceof StudyPlanner)) parent = parent.getParent();
                if (parent instanceof StudyPlanner) {
                    ((StudyPlanner) parent).showWelcome();
                }
            });
        }

        private void loadPlaylist(String mode) {
            listModel.clear();
            List<String> songs = playlists.getOrDefault(mode, new ArrayList<>());
            for (String song : songs) listModel.addElement(song);
        }

        private void updateTheme(String mode) {
            Color bg = bgColors.getOrDefault(mode, Color.LIGHT_GRAY);
            Color fg = textColors.getOrDefault(mode, Color.BLACK);

            setBackground(bg);
            topPanel.setBackground(bg);
            songList.setBackground(bg);
            songList.setForeground(fg);
            buttonPanel.setBackground(bg);

            for (Component c : topPanel.getComponents()) {
                if (c instanceof JLabel || c instanceof JButton || c instanceof JComboBox) {
                    c.setBackground(bg);
                    c.setForeground(fg);
                }
            }
            for (Component c : buttonPanel.getComponents()) {
                if (c instanceof JButton) {
                    c.setBackground(bg);
                    c.setForeground(fg);
                }
            }
        }

        private void playSong(String song) {
            stopSong();
            String filename = extractFilenameFromSong(song);
            currentSong = song;
            try {
                // Change to your .wav directory if needed.
                File audioFile = new File("D:/Playlist/" + filename);
                if (!audioFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Audio file not found: " + audioFile.getAbsolutePath(), "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
                currentClip = AudioSystem.getClip();
                currentClip.open(audioStream);
                currentClip.start();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Could not play audio: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void stopSong() {
            if (currentClip != null) {
                currentClip.stop();
                currentClip.close();
                currentClip = null;
                currentSong = null;
            }
        }

        private String extractFilenameFromSong(String song) {
            String[] parts = song.split(" - ");
            String mainTitle = parts[0].trim();
            mainTitle = mainTitle.replaceAll("\\s+", "");
            return mainTitle + ".wav";
        }
    }

    // Routine Planner Panel (with back button)
    static class RoutinePlannerPanel extends JPanel {
        private JTextField timeField, activityField;
        private DefaultListModel<String> routineModel;
        private JList<String> routineList;

        public RoutinePlannerPanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(200, 162, 200));

            JButton backButton = new JButton("Back to Home");
            backButton.setFont(new Font("Times New Roman", Font.PLAIN, 13));
            backButton.setBackground(new Color(200, 200, 255));
            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(new Color(200, 162, 200));
            titlePanel.add(backButton, BorderLayout.WEST);

            JLabel title = new JLabel(" Daily Routine Planner", JLabel.CENTER);
            title.setFont(new Font("Times New Roman", Font.BOLD, 26));
            titlePanel.add(title, BorderLayout.CENTER);
            add(titlePanel, BorderLayout.NORTH);

            Font font = new Font("Times New Roman", Font.PLAIN, 16);

            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            inputPanel.setOpaque(false);
            inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
            JLabel timeLabel = new JLabel("Time:");
            timeLabel.setFont(font);
            timeField = new JTextField();
            timeField.setFont(font);

            JLabel activityLabel = new JLabel("Activity:");
            activityLabel.setFont(font);
            activityField = new JTextField();
            activityField.setFont(font);

            JButton addButton = new JButton(" Add to Routine");
            addButton.setFont(font);
            addButton.setBackground(new Color(120, 180, 255));
            addButton.setForeground(Color.WHITE);
            addButton.setFocusPainted(false);
            addButton.setBorder(BorderFactory.createLineBorder(new Color(80, 140, 200), 2));
            addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            inputPanel.add(timeLabel);
            inputPanel.add(timeField);
            inputPanel.add(activityLabel);
            inputPanel.add(activityField);
            inputPanel.add(new JLabel());
            inputPanel.add(addButton);

            routineModel = new DefaultListModel<>();
            routineList = new JList<>(routineModel);
            routineList.setFont(font);
            routineList.setBackground(new Color(255, 255, 255));
            routineList.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 255)));

            JScrollPane scrollPane = new JScrollPane(routineList);
            scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 255)), " Today's Routine"));

            addButton.addActionListener(e -> {
                String time = timeField.getText().trim();
                String activity = activityField.getText().trim();
                if (!time.isEmpty() && !activity.isEmpty()) {
                    routineModel.addElement("⏰ " + time + " - " + activity);
                    timeField.setText("");
                    activityField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Please enter both time and activity.",
                            "Missing Info", JOptionPane.WARNING_MESSAGE);
                }
            });

            add(inputPanel, BorderLayout.CENTER);
            add(scrollPane, BorderLayout.SOUTH);

            backButton.addActionListener(e -> {
                Container parent = getParent();
                while (parent != null && !(parent instanceof StudyPlanner)) parent = parent.getParent();
                if (parent instanceof StudyPlanner) {
                    ((StudyPlanner) parent).showWelcome();
                }
            });
        }
    }

    // Timer Tracker Panel (with back button)
    static class TimerTrackerPanel extends JPanel {
        private JLabel timeLabel;
        private JButton startButton, stopButton, resetButton;
        private javax.swing.Timer timer;
        private int seconds = 0;

        private JTextArea dailyReportArea;
        private JTextArea weeklyReportArea;
        private JTextArea monthlyReportArea;
        private JTabbedPane tabbedPane;

        private Map<LocalDate, Integer> dailyUsage = new HashMap<>();

        public TimerTrackerPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            JButton backButton = new JButton("Back to Home");
            backButton.setFont(new Font("Times New Roman", Font.PLAIN, 13));
            backButton.setBackground(new Color(200, 200, 255));
            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(Color.WHITE);
            titlePanel.add(backButton, BorderLayout.WEST);

            JLabel title = new JLabel("Timer Tracker", JLabel.CENTER);
            title.setFont(new Font("Times New Roman", Font.BOLD, 26));
            titlePanel.add(title, BorderLayout.CENTER);
            add(titlePanel, BorderLayout.NORTH);

            timeLabel = new JLabel("00:00:00", JLabel.CENTER);
            timeLabel.setFont(new Font("Times New Roman", Font.BOLD, 48));
            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(timeLabel, BorderLayout.CENTER);
            add(centerPanel, BorderLayout.CENTER);

            timer = new javax.swing.Timer(1000, e -> {
                seconds++;
                timeLabel.setText(formatTime(seconds));
            });

            startButton = new JButton("Start");
            stopButton = new JButton("Stop");
            resetButton = new JButton("Reset");

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(startButton);
            buttonPanel.add(stopButton);
            buttonPanel.add(resetButton);
            add(buttonPanel, BorderLayout.SOUTH);

            tabbedPane = new JTabbedPane();

            dailyReportArea = new JTextArea(10, 30);
            dailyReportArea.setEditable(false);
            dailyReportArea.setBackground(new Color(255, 246, 196));
            dailyReportArea.setForeground(new Color(43, 87, 154));
            dailyReportArea.setFont(new Font("Times New Roman", Font.BOLD, 14));

            weeklyReportArea = new JTextArea("Weekly report coming soon...");
            weeklyReportArea.setEditable(false);
            weeklyReportArea.setBackground(new Color(196, 255, 217));
            weeklyReportArea.setForeground(new Color(0, 102, 51));
            weeklyReportArea.setFont(new Font("Times New Roman", Font.ITALIC, 14));

            monthlyReportArea = new JTextArea("Monthly report coming soon...");
            monthlyReportArea.setEditable(false);
            monthlyReportArea.setBackground(new Color(255, 210, 210));
            monthlyReportArea.setForeground(new Color(173, 26, 47));
            monthlyReportArea.setFont(new Font("Times New Roman", Font.ITALIC, 14));

            tabbedPane.add("Daily", new JScrollPane(dailyReportArea));
            tabbedPane.add("Weekly", new JScrollPane(weeklyReportArea));
            tabbedPane.add("Monthly", new JScrollPane(monthlyReportArea));
            add(tabbedPane, BorderLayout.EAST);

            startButton.addActionListener(e -> timer.start());

            stopButton.addActionListener(e -> {
                timer.stop();
                saveUsage(seconds);
                updateReport();
            });

            resetButton.addActionListener(e -> {
                timer.stop();
                seconds = 0;
                timeLabel.setText("00:00:00");
            });

            backButton.addActionListener(e -> {
                Container parent = getParent();
                while (parent != null && !(parent instanceof StudyPlanner)) parent = parent.getParent();
                if (parent instanceof StudyPlanner) {
                    ((StudyPlanner) parent).showWelcome();
                }
            });
        }

        private String formatTime(int totalSeconds) {
            int hrs = totalSeconds / 3600;
            int mins = (totalSeconds % 3600) / 60;
            int secs = totalSeconds % 60;
            return String.format("%02d:%02d:%02d", hrs, mins, secs);
        }

        private void saveUsage(int sessionSeconds) {
            LocalDate today = LocalDate.now();
            dailyUsage.put(today, dailyUsage.getOrDefault(today, 0) + sessionSeconds);
        }

        private void updateReport() {
            StringBuilder sb = new StringBuilder("Daily Usage:\n");
            for (Map.Entry<LocalDate, Integer> entry : dailyUsage.entrySet()) {
                sb.append(entry.getKey())
                  .append(": ")
                  .append(formatTime(entry.getValue()))
                  .append("\n");
            }
            dailyReportArea.setText(sb.toString());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new StudyPlanner().setVisible(true));
    }
}
