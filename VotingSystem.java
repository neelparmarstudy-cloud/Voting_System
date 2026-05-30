import javax.swing.*;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Random;
import java.security.MessageDigest;
import java.time.LocalDateTime;

// Main Voting System class
public class VotingSystem {
    private static Map<String, User> users = new HashMap<>();
    private static java.util.List<Party> parties = new ArrayList<>();  // Fully qualified to avoid ambiguity
    private static boolean electionStarted = false;
    private static LocalDateTime electionEndTime;

    public static void main(String[] args) {
        // Initialize some default parties
        parties.add(new Party(1, "Party A", "Candidate A"));
        parties.add(new Party(2, "Party B", "Candidate B"));
        parties.add(new Party(3, "Party C", "Candidate C"));

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // User class with encryption
    static class User {
        private String username;
        private String passwordHash;
        private int age;
        private String voterId;
        private String role;
        private boolean hasVoted;
        private String otp;

        public User(String username, String password, int age, String voterId, String role) {
            this.username = username;
            this.passwordHash = encryptPassword(password);
            this.age = age;
            this.voterId = voterId;
            this.role = role;
            this.hasVoted = false;
            this.otp = generateOTP();
        }

        private String encryptPassword(String password) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] hash = md.digest(password.getBytes());
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) hexString.append('0');
                    hexString.append(hex);
                }
                return hexString.toString();
            } catch (Exception e) {
                return password; // Fallback
            }
        }

        private String generateOTP() {
            return String.valueOf(100000 + new Random().nextInt(900000));
        }

        // Getters and setters
        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public int getAge() { return age; }
        public String getVoterId() { return voterId; }
        public String getRole() { return role; }
        public boolean hasVoted() { return hasVoted; }
        public void setHasVoted(boolean hasVoted) { this.hasVoted = hasVoted; }
        public String getOtp() { return otp; }
    }

    // Party class
    static class Party {
        private int id;
        private String name;
        private String candidate;
        private int votes;

        public Party(int id, String name, String candidate) {
            this.id = id;
            this.name = name;
            this.candidate = candidate;
            this.votes = 0;
        }

        public void incrementVote() { votes++; }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getCandidate() { return candidate; }
        public int getVotes() { return votes; }
    }

    // Login Frame
    static class LoginFrame extends JFrame {
        private JTextField usernameField, otpField;
        private JPasswordField passwordField;

        public LoginFrame() {
            setTitle("Voting System - Login");
            setSize(400, 300);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            panel.add(new JLabel("Username:"));
            usernameField = new JTextField();
            panel.add(usernameField);

            panel.add(new JLabel("Password:"));
            passwordField = new JPasswordField();
            panel.add(passwordField);

            panel.add(new JLabel("OTP:"));
            otpField = new JTextField();
            panel.add(otpField);

            JButton loginButton = new JButton("Login");
            JButton registerButton = new JButton("Register");
            panel.add(loginButton);
            panel.add(registerButton);

            loginButton.addActionListener(e -> login());
            registerButton.addActionListener(e -> {
                new RegisterFrame().setVisible(true);
                dispose();
            });

            add(panel);
        }

        private void login() {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String otp = otpField.getText();

            User user = users.get(username);
            if (user != null && user.getPasswordHash().equals(user.encryptPassword(password)) && 
                user.getOtp().equals(otp)) {
                if (user.getRole().equals("admin")) {
                    new AdminFrame(user).setVisible(true);
                } else {
                    new VotingFrame(user).setVisible(true);
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or OTP!");
            }
        }
    }

    // Register Frame
    static class RegisterFrame extends JFrame {
        private JTextField usernameField, ageField, voterIdField;
        private JPasswordField passwordField;

        public RegisterFrame() {
            setTitle("Voting System - Register");
            setSize(400, 350);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            panel.add(new JLabel("Username:"));
            usernameField = new JTextField();
            panel.add(usernameField);

            panel.add(new JLabel("Password:"));
            passwordField = new JPasswordField();
            panel.add(passwordField);

            panel.add(new JLabel("Age:"));
            ageField = new JTextField();
            panel.add(ageField);

            panel.add(new JLabel("Voter ID (Optional):"));
            voterIdField = new JTextField();
            panel.add(voterIdField);

            JButton registerButton = new JButton("Register");
            JButton backButton = new JButton("Back");
            panel.add(registerButton);
            panel.add(backButton);

            registerButton.addActionListener(e -> register());
            backButton.addActionListener(e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });

            add(panel);
        }

        private void register() {
            try {
                int age = Integer.parseInt(ageField.getText());
                if (age < 18) {
                    JOptionPane.showMessageDialog(this, "You must be 18 or older to vote!");
                    return;
                }

                String username = usernameField.getText();
                if (users.containsKey(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists!");
                    return;
                }

                String role = (username.equals("admin")) ? "admin" : "voter";
                User user = new User(username, new String(passwordField.getPassword()), 
                                   age, voterIdField.getText(), role);
                users.put(username, user);
                
                JOptionPane.showMessageDialog(this, 
                    "Registration successful! Your OTP is: " + user.getOtp());
                new LoginFrame().setVisible(true);
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age!");
            }
        }
    }

    // Voting Frame
    static class VotingFrame extends JFrame {
        private User user;

        public VotingFrame(User user) {
            this.user = user;
            setTitle("Voting System - Vote");
            setSize(500, 400);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            if (!electionStarted) {
                panel.add(new JLabel("Election has not started yet!"));
            } else if (electionEndTime != null && LocalDateTime.now().isAfter(electionEndTime)) {
                panel.add(new JLabel("Election has ended!"));
            } else if (user.hasVoted()) {
                panel.add(new JLabel("You have already voted!"));
            } else {
                for (Party party : parties) {
                    JPanel partyPanel = new JPanel(new FlowLayout());
                    partyPanel.add(new JLabel(party.getName() + " - " + party.getCandidate()));
                    JButton voteButton = new JButton("Vote");
                    voteButton.addActionListener(e -> vote(party));
                    partyPanel.add(voteButton);
                    panel.add(partyPanel);
                }
            }

            JButton logoutButton = new JButton("Logout");
            logoutButton.addActionListener(e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            panel.add(logoutButton);

            add(new JScrollPane(panel));
        }

        private void vote(Party party) {
            if (!electionStarted) {
                JOptionPane.showMessageDialog(this, "Election has not started!");
                return;
            }
            if (electionEndTime != null && LocalDateTime.now().isAfter(electionEndTime)) {
                JOptionPane.showMessageDialog(this, "Election has ended!");
                return;
            }
            user.setHasVoted(true);
            party.incrementVote();
            JOptionPane.showMessageDialog(this, "Vote cast successfully!");
            refresh();
        }

        private void refresh() {
            new VotingFrame(user).setVisible(true);
            dispose();
        }
    }

    // Admin Frame
    static class AdminFrame extends JFrame {
        private User user;

        public AdminFrame(User user) {
            this.user = user;
            setTitle("Voting System - Admin Panel");
            setSize(600, 500);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            panel.add(new JLabel("Welcome, Admin " + user.getUsername()));
            
            JButton startElectionButton = new JButton("Start Election");
            JButton endElectionButton = new JButton("End Election");
            JButton addPartyButton = new JButton("Add Party");
            JButton viewVotersButton = new JButton("View Voters");
            JButton viewResultsButton = new JButton("View Results");
            JButton logoutButton = new JButton("Logout");

            panel.add(startElectionButton);
            panel.add(endElectionButton);
            panel.add(addPartyButton);
            panel.add(viewVotersButton);
            panel.add(viewResultsButton);
            panel.add(logoutButton);

            startElectionButton.addActionListener(e -> startElection());
            endElectionButton.addActionListener(e -> endElection());
            addPartyButton.addActionListener(e -> addParty());
            viewVotersButton.addActionListener(e -> viewVoters());
            viewResultsButton.addActionListener(e -> viewResults());
            logoutButton.addActionListener(e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });

            add(panel);
        }

        private void startElection() {
            if (!electionStarted) {
                electionStarted = true;
                electionEndTime = LocalDateTime.now().plusHours(24); // 24-hour election
                JOptionPane.showMessageDialog(this, "Election started! Ends at: " + electionEndTime);
            } else {
                JOptionPane.showMessageDialog(this, "Election already started!");
            }
        }

        private void endElection() {
            if (electionStarted) {
                electionStarted = false;
                electionEndTime = LocalDateTime.now();
                JOptionPane.showMessageDialog(this, "Election ended!");
            } else {
                JOptionPane.showMessageDialog(this, "Election hasn't started yet!");
            }
        }

        private void addParty() {
            String name = JOptionPane.showInputDialog("Enter party name:");
            String candidate = JOptionPane.showInputDialog("Enter candidate name:");
            if (name != null && candidate != null) {
                parties.add(new Party(parties.size() + 1, name, candidate));
                JOptionPane.showMessageDialog(this, "Party added successfully!");
            }
        }

        private void viewVoters() {
            StringBuilder voters = new StringBuilder("Registered Voters:\n");
            for (User u : users.values()) {
                voters.append("Username: ").append(u.getUsername())
                      .append(", Age: ").append(u.getAge())
                      .append(", Voter ID: ").append(u.getVoterId() != null ? u.getVoterId() : "N/A")
                      .append(", Has Voted: ").append(u.hasVoted() ? "Yes" : "No")
                      .append("\n");
            }
            JOptionPane.showMessageDialog(this, voters.toString());
        }

        private void viewResults() {
            StringBuilder results = new StringBuilder("Election Results:\n");
            Party winner = null;
            int maxVotes = -1;

            for (Party party : parties) {
                results.append(party.getName()).append(" (").append(party.getCandidate())
                       .append("): ").append(party.getVotes()).append(" votes\n");
                if (party.getVotes() > maxVotes) {
                    maxVotes = party.getVotes();
                    winner = party;
                }
            }

            if (winner != null) {
                results.append("\nWinner: ").append(winner.getName())
                       .append(" (").append(winner.getCandidate()).append(") with ")
                       .append(winner.getVotes()).append(" votes");
            }

            JOptionPane.showMessageDialog(this, results.toString());
        }
    }
}