# ATM Simulator

A comprehensive, secure, and user-friendly command-line ATM simulator application built with Java. This project demonstrates core object-oriented programming principles, data persistence, and essential security practices in a familiar, real-world scenario.

## Features

*   **Secure User Authentication:** Login system with PINs that are securely stored using a **SHA-256 hash**, ensuring that plaintext passwords are never saved.
*   **Complete Account Management:**
    *   Users can **create** new, unique accounts.
    *   Users can **delete** their own accounts (pre-configured default accounts are protected from deletion).
*   **Robust Credential Recovery:**
    *   **Forgot Account Number?** Recover your account number securely using your registered email address and answering a security question.
    *   **Forgot PIN?** Reset your PIN by verifying your identity with a security question.
*   **Core ATM Functionality:**
    *   Check current account balance.
    *   Deposit funds into an account.
    *   Withdraw cash, with PIN verification for security.
*   **Transaction History:** View a "Mini Statement" that lists all recent transactions (deposits and withdrawals) with timestamps.
*   **Data Persistence:** All account and transaction data is saved to a local `accounts.json` file, managed seamlessly with the **Gson** library. The application gracefully handles file creation and data loading.
*   **Interactive & Robust UI:** A clean, menu-driven command-line interface that includes robust input validation to prevent crashes from invalid user input.

## How To Run

1.  **Prerequisites:**
    *   Java Development Kit (JDK) 8 or higher.
    *   Gson library (`.jar` file).

2.  **Clone the repository:**
    ```sh
    git clone <your-repository-url>
    cd <repository-folder>
    ```

3.  **Compile:**
    Place the Gson `.jar` file in the project's root directory. Then, compile the source files from the root directory:
    ```sh
    javac -cp ".:gson-2.10.1.jar" src/*.java
    ```
    *(Note: Replace `gson-2.10.1.jar` with the actual name of your Gson file.)*

4.  **Run the Application:**
    ```sh
    java -cp ".:gson-2.10.1.jar" App
    ```

## Technologies Used

*   **Language:** Java
*   **Library:** Google Gson for JSON serialization and deserialization.
*   **Security:** `java.security.MessageDigest` for SHA-256 hashing.
