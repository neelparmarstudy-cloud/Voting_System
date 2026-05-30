# Voting System

An interactive desktop-based Electronic Voting System built in Java using the Swing framework. The application provides separate portals for voters and administrators, implementing real-time data tracking, automated age restrictions, secure programmatic multi-factor authentication (MFA), and cryptographic password security.

## 🚀 Key Features

### 🔒 Security Framework
* **SHA-256 Password Hashing:** Utilizes the Java `MessageDigest` library to hash passwords into standard 64-character hexadecimal strings before storing them in memory, ensuring user credentials are encrypted.
* **Two-Factor Authentication (OTP):** Generates a random, secure 6-digit One-Time Password (OTP) upon user registration, required alongside passwords to complete terminal logins successfully.
* **Double Voting Prevention:** Tracks voter state configurations programmatically (`hasVoted` flags) to ensure each account can only cast a single ballot.

### 👥 Role-Based Portals

#### 1. Voter Workflow (`voter` role)
* **Age Gateway:** Validates birth metrics during registration; users under 18 are blocked from registering.
* **Ballot Station:** Displays available political parties and operational candidates dynamically via a graphical selection interface.
* **Real-time Status Filters:** Locks the interface and notifies users if they have already voted, or if the election cycle is closed.

#### 2. Administrator Panel (`admin` role)
* **Election Controller:** Starts and ends the voting session on demand, establishing automated 24-hour election expiration boundaries using `java.time.LocalDateTime`.
* **Inventory Control:** Adds new political party definitions (ID, Party Name, Candidate Name) into the live running roster.
* **Audit Registry:** Compiles and prints active voter metrics, listing user ages, optional Voter ID values, and individual voting completion states.
* **Live Analytics Board:** Computes live vote allocations, displays individual party tallies, and dynamically declares the winning candidate.

---

## 📁 Repository Structure
📁 Secure-Voting-System/
│
├── 📄 VotingSystem.java      # Core application source code containing UI panels and security workflows
├── 📄 .gitignore             # Excludes compiled bytecode and project configuration settings
├── 📄 LICENSE                # MIT License open-source terms
└── 📄 README.md              # Comprehensive project overview and documentation
🛠️ Tech Stack
Language: Java (JDK 8 or higher required for java.time and lambda expressions)

GUI Framework: Java Swing & AWT (Abstract Window Toolkit)

Cryptographic Standards: SHA-256 (Secure Hash Algorithm) via java.security.MessageDigest

⚙️ Compilation & Execution Guide
To compile and run this Java desktop client from your system workstation terminal:

1. Clone the Repository
Bash
git clone [https://github.com/neelparmarstudy-cloud/Voting_System.git](https://github.com/neelparmarstudy-cloud/Voting_System.git)
cd Voting_System

3. Compile the Source Code
Compile the code using the standard Java compiler (javac):
Bash
javac VotingSystem.java

3. Run the Application
Launch the compiled bytecode application class:
Bash
java VotingSystem

💡 Quick Start Simulation Steps
Click Register on the landing login layout.
Enter a new user profile. To create an Admin Account, set your username exactly to admin. For standard voters, enter any alternative username.
Click Register. Copy the generated 6-digit OTP displayed in the success alert box.
Paste your credentials and OTP into the login terminal view to access your designated interface.
