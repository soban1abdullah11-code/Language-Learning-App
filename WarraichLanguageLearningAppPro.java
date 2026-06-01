import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class WarraichLanguageLearningAppPro extends JFrame {

    // ==========================================
    // PROFILE CLASS
    // ==========================================
    static class Profile implements Serializable {
        private static final long serialVersionUID = 1L;

        String name;
        String language;
        int xp = 0;
        int hearts = 5;
        int streak = 0;
        int level = 1;
        String lastLoginDate = "";
        ArrayList<String> achievements = new ArrayList<>();
    }

    // ==========================================
    // VARIABLES
    // ==========================================
    private Profile profile;
    private JLabel profileInfo;
    private JProgressBar xpBar;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    public WarraichLanguageLearningAppPro() {
        loadProfile();

        if (profile == null)
            createProfile();

        checkDailyLogin();

        setTitle("Language Learning App");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        buildDashboard();
        updateDashboard();

        setVisible(true);
    }

    // ==========================================
    // PROFILE CREATION
    // ==========================================
    private void createProfile() {
        profile = new Profile();

        String name = JOptionPane.showInputDialog(this, "Enter your Name");

        if (name == null || name.isBlank())
            name = "Learner";

        profile.name = name;

        String[] languages = {
                "Spanish",
                "German",
                "Japanese"
        };

        profile.language = (String) JOptionPane.showInputDialog(
                this,
                "Choose Language",
                "Language",
                JOptionPane.PLAIN_MESSAGE,
                null,
                languages,
                languages[0]
        );

        if (profile.language == null)
            profile.language = "Spanish";
    }

    // ==========================================
    // DAILY LOGIN SYSTEM
    // ==========================================
    private void checkDailyLogin() {
        String today = LocalDate.now().toString();

        if (!today.equals(profile.lastLoginDate)) {
            profile.streak++;
            profile.lastLoginDate = today;
            addXP(10);
        }
    }

    // ==========================================
    // XP SYSTEM
    // ==========================================
    private void addXP(int amount) {
        profile.xp += amount;
        updateLevel();
        unlockAchievements();
        saveProfile();
    }

    // ==========================================
    // LEVEL SYSTEM
    // ==========================================
    private void updateLevel() {
        if (profile.xp >= 300)
            profile.level = 3;
        else if (profile.xp >= 100)
            profile.level = 2;
        else
            profile.level = 1;
    }

    // ==========================================
    // ACHIEVEMENTS
    // ==========================================
    private void unlockAchievements() {
        if (profile.xp >= 100)
            addAchievement("Reached Level 2");

        if (profile.xp >= 300)
            addAchievement("Reached Level 3");

        if (profile.streak >= 7)
            addAchievement("7 Day Streak");

        if (profile.xp >= 500)
            addAchievement("Language Master");
    }

    private void addAchievement(String achievement) {
        if (!profile.achievements.contains(achievement)) {
            profile.achievements.add(achievement);
        }
    }

    // ==========================================
    // SAVE PROFILE
    // ==========================================
    private void saveProfile() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("warraich_profile.dat"))) {
            out.writeObject(profile);
        } catch (Exception ignored) {
        }
    }

    // ==========================================
    // LOAD PROFILE
    // ==========================================
    private void loadProfile() {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream("warraich_profile.dat"))) {
            profile = (Profile) in.readObject();
        } catch (Exception e) {
            profile = null;
        }
    }

    // ==========================================
    // DASHBOARD UI
    // ==========================================
    private void buildDashboard() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("🌍 WARRAICH LANGUAGE LEARNING APP PRO", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setOpaque(true);
        title.setBackground(new Color(88, 204, 2));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        profileInfo = new JLabel("", SwingConstants.CENTER);
        profileInfo.setFont(new Font("Arial", Font.BOLD, 16));

        xpBar = new JProgressBar(0, 100);
        xpBar.setStringPainted(true);

        JPanel center = new JPanel();
        center.setLayout(new GridLayout(10, 1, 10, 10));

        center.add(profileInfo);
        center.add(xpBar);

        JButton flashcardBtn = new JButton("📚 Flashcards");
        JButton lessonBtn = new JButton("📅 Daily Lesson");
        JButton categoryBtn = new JButton("🧭 Categories");
        JButton grammarBtn = new JButton("📝 Grammar");
        JButton phrasesBtn = new JButton("🗣️ Phrases");
        JButton quizBtn = new JButton("❓ Quiz");
        JButton statsBtn = new JButton("📈 Statistics");
        JButton achievementsBtn = new JButton("🏆 Achievements");

        flashcardBtn.addActionListener(e -> openFlashcards());
        lessonBtn.addActionListener(e -> dailyLesson());
        categoryBtn.addActionListener(e -> openCategories());
        grammarBtn.addActionListener(e -> grammarLesson());
        phrasesBtn.addActionListener(e -> phrasesLesson());
        quizBtn.addActionListener(e -> startQuiz());
        statsBtn.addActionListener(e -> showStatistics());
        achievementsBtn.addActionListener(e -> showAchievements());

        center.add(flashcardBtn);
        center.add(lessonBtn);
        center.add(categoryBtn);
        center.add(grammarBtn);
        center.add(phrasesBtn);
        center.add(quizBtn);
        center.add(statsBtn);
        center.add(achievementsBtn);

        add(center, BorderLayout.CENTER);
    }

    // ==========================================
    // QUIZ SYSTEM
    // ==========================================
    private void startQuiz() {
        String[][] words = getCurrentData();
        int score = 0;

        for (int i = 0; i < words.length; i++) {
            String answer = JOptionPane.showInputDialog(this, "Translate:\n\n" + words[i][0]);

            if (answer == null)
                continue;

            if (answer.equalsIgnoreCase(words[i][1])) {
                score++;
                addXP(20);
            } else {
                profile.hearts--;
                JOptionPane.showMessageDialog(this,
                        "❌ Wrong!\n\nCorrect Answer: " + words[i][1]);

                if (profile.hearts <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "❤️ No Hearts Left!\n\nHearts Reset.");
                    profile.hearts = 5;
                    break;
                }
            }
        }

        JOptionPane.showMessageDialog(this,
                "🎯 QUIZ COMPLETED\n\nScore : " + score + " / " + words.length);

        updateDashboard();
        saveProfile();
    }

    // ==========================================
    // GRAMMAR LESSONS
    // ==========================================
    private void grammarLesson() {
        String lesson = "";

        switch (profile.language) {
            case "German":
                lesson = "Ich lerne = I learn\n\nIch esse = I eat\n\nIch spiele = I play";
                break;
            case "Japanese":
                lesson = "私は学びます = I learn\n\n私は食べます = I eat\n\n私は遊びます = I play";
                break;
            default:
                lesson = "Yo aprendo = I learn\n\nYo como = I eat\n\nYo juego = I play";
        }

        JOptionPane.showMessageDialog(this, lesson, "Grammar Lesson", JOptionPane.INFORMATION_MESSAGE);
        addXP(10);
        updateDashboard();
    }

    // ==========================================
    // PHRASES
    // ==========================================
    private void phrasesLesson() {
        String text = "";

        switch (profile.language) {
            case "German":
                text = "Guten Morgen = Good Morning\n\nWie geht's? = How are you?\n\nBis später = See you later";
                break;
            case "Japanese":
                text = "おはよう = Good Morning\n\n元気ですか = How are you?\n\nまた後で = See you later";
                break;
            default:
                text = "Buenos Dias = Good Morning\n\nComo Estas = How are you?\n\nHasta Luego = See you later";
        }

        JOptionPane.showMessageDialog(this, text, "Useful Phrases", JOptionPane.INFORMATION_MESSAGE);
        addXP(10);
        updateDashboard();
    }

    // ==========================================
    // STATISTICS
    // ==========================================
    private void showStatistics() {
        JOptionPane.showMessageDialog(this,
                "📊 USER STATISTICS\n\n"
                        + "Name : " + profile.name
                        + "\nLanguage : " + profile.language
                        + "\nLevel : " + profile.level
                        + "\nXP : " + profile.xp
                        + "\nHearts : " + profile.hearts
                        + "\nStreak : " + profile.streak
                        + "\nAchievements : " + profile.achievements.size()
        );
    }

    // ==========================================
    // ACHIEVEMENTS WINDOW
    // ==========================================
    private void showAchievements() {
        if (profile.achievements.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No achievements unlocked yet.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (String achievement : profile.achievements) {
            sb.append("🏆 ").append(achievement).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);

        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Achievements",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // CATEGORY MENU
    // ==========================================
    private void openCategories() {
        String[] options = {
                "Vocabulary",
                "Grammar",
                "Phrases",
                "Quiz"
        };

        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Choose Category",
                "Categories",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == null)
            return;

        switch (choice) {
            case "Vocabulary":
                openFlashcards();
                break;
            case "Grammar":
                grammarLesson();
                break;
            case "Phrases":
                phrasesLesson();
                break;
            case "Quiz":
                startQuiz();
                break;
        }
    }

    // ==========================================
    // UPDATE DASHBOARD
    // ==========================================
    private void updateDashboard() {
        profileInfo.setText(
                "👤 " + profile.name
                        + " | 🌍 " + profile.language
                        + " | ⭐ XP: " + profile.xp
                        + " | ❤️ Hearts: " + profile.hearts
                        + " | 🔥 Streak: " + profile.streak
                        + " | 🏆 Level: " + profile.level
        );

        xpBar.setValue(profile.xp % 100);
        xpBar.setString("Progress : " + (profile.xp % 100) + "%");
    }

    // ==========================================
    // LEVEL 1 VOCABULARY
    // ==========================================
    private static final String[][] LEVEL1_WORDS = {
            {"hola", "hello", "OH-LA"},
            {"adios", "goodbye", "AH-DEE-OS"},
            {"gato", "cat", "GA-TO"},
            {"perro", "dog", "PEH-RO"},
            {"gracias", "thank you", "GRA-SEE-AS"}
    };

    // ==========================================
    // LEVEL 2 VOCABULARY
    // ==========================================
    private static final String[][] LEVEL2_WORDS = {
            {"escuela", "school", "ES-CUE-LA"},
            {"familia", "family", "FA-MI-LIA"},
            {"ciudad", "city", "SEE-U-DAD"},
            {"comida", "food", "CO-MEE-DA"},
            {"amigo", "friend", "A-MEE-GO"}
    };

    // ==========================================
    // LEVEL 3 PHRASES
    // ==========================================
    private static final String[][] LEVEL3_WORDS = {
            {"Buenos dias", "Good Morning", "BWAY-NOS DEE-AS"},
            {"Como estas", "How are you", "CO-MO ES-TAS"},
            {"Mucho gusto", "Nice to meet you", "MOO-CHO GOOS-TO"},
            {"Hasta luego", "See you later", "AS-TA LWAY-GO"},
            {"Que hora es", "What time is it", "KAY ORA ES"}
    };

    // ==========================================
    // GET CURRENT LEVEL DATA
    // ==========================================
    private String[][] getCurrentData() {
        if (profile.level == 1)
            return LEVEL1_WORDS;
        if (profile.level == 2)
            return LEVEL2_WORDS;
        return LEVEL3_WORDS;
    }

    // ==========================================
    // FLASHCARDS
    // ==========================================
    private void openFlashcards() {
        String[][] words = getCurrentData();
        final int[] index = {0};
        final boolean[] flipped = {false};

        JDialog dialog = new JDialog(this, "Flashcards", true);
        dialog.setSize(500, 350);
        dialog.setLayout(new BorderLayout());

        JLabel card = new JLabel("", SwingConstants.CENTER);
        card.setFont(new Font("Arial", Font.BOLD, 26));

        JButton flip = new JButton("Flip Card");
        JButton next = new JButton("Next Card");

        Runnable updateCard = () -> {
            String[] word = words[index[0]];
            if (!flipped[0]) {
                card.setText("<html><center>" + word[0] + "<br><br>🔊 " + word[2] + "</center></html>");
            } else {
                card.setText("<html><center>" + word[1] + "</center></html>");
            }
        };

        flip.addActionListener(e -> {
            flipped[0] = !flipped[0];
            updateCard.run();
        });

        next.addActionListener(e -> {
            index[0]++;
            if (index[0] >= words.length) {
                index[0] = 0;
            }
            flipped[0] = false;
            addXP(5);
            updateCard.run();
            updateDashboard();
        });

        updateCard.run();

        JPanel buttons = new JPanel();
        buttons.add(flip);
        buttons.add(next);

        dialog.add(card, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==========================================
    // DAILY LESSON
    // ==========================================
    private void dailyLesson() {
        String[][] words = getCurrentData();
        Random random = new Random();
        String[] lesson = words[random.nextInt(words.length)];

        JOptionPane.showMessageDialog(this,
                "📅 DAILY LESSON\n\n"
                        + "Word: " + lesson[0]
                        + "\nMeaning: " + lesson[1]
                        + "\nPronunciation: " + lesson[2]
        );

        addXP(15);
        updateDashboard();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WarraichLanguageLearningAppPro::new);
    }
}