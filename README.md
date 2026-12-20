![Fantasy Home Décor – Main Menu](assets/preview.gif)

# 🏡 Fantasy Home Décor

**A Store Management, Shopping, Auction & Competition System**

Fantasy Home Décor is a complete management and shopping system combining store administration, product transactions, dynamic pricing, live auctions, and player competitions. It is implemented as both a **Java console application** and a 🌐 **[Live Demo](https://mohanadgoda.github.io/Fantasy-Home-Decor/)**.

---

## Table of Contents

1. [Features](#features)
2. [Technologies Used](#technologies)
3. [Project Structure](#structure)
4. [How to Run](#run)
5. [Project Flow](#flow)
6. [Data Structures & Concepts](#concepts)

---

<a id="features"></a>

## 1. ✨ Features

### 👨‍💼 Admin

- **Show All Stores And Products** – View every store with its ID, product count, prices, and rating points.
- **Add / Update / Remove Store** – Manage stores (with safety checks preventing removal during an active auction).
- **Add / Update / Remove Product** – Manage store inventory and prices (with automatic refunding if a product is removed from players' sets).
- **Add User & Add Player** – Register new accounts and save them directly to the text files.
- **Start & Close Auction** – Launch an auction for a single product at a time and award it to the highest bidder upon closing.
- **Show All Transactions History** – View every `Buy`, `Sell`, and `Replace` transaction across all players with date and time.

### 👤 User

- **Show All Stores And Products** – Browse all available stores and products.
- **Show My Info** – View account ID, username, and password.
- **Add / Update / Remove Points** – Adjust product rating points (automatically recalculating each product's `currentPrice`, floored at 50% of its base price; points never go below `0`).

### 🛍️ Player

- **Show All Stores And Products** – Browse all stores and products.
- **Show My Info** – View account info, current budget (starting at `100,000`), total points, and decoration set.
- **Search Product** – Find a product by store ID and product name (case-insensitive).
- **Buy / Sell / Replace Product** – Manage your decoration set and budget dynamically.
- **Undo / Redo Last Transaction** – Reverse or reapply the last `Buy` or `Sell` transaction using a custom `Stack` implementation.
- **Show Player Transactions History** – Review your personal transaction log.
- **Show Auction & Place Bid** – View the active auction and place bids higher than the current highest bid within your budget.

### 🏆 Competition System

- Accessible directly from the Main Menu **without login**.
- Calculates each player's total points from their decoration set.
- Ranks players and displays the **Top 3 Players**.
- Awards a prize to the **first-place player** based on their score:
  - Over `100` points → `20,000`
  - `90` – `100` points → `10,000`
  - `70` – `89.99` points → `5,000`
  - Below `70` points → `2,000`

### 📊 Transaction Management

- Records `Buy`, `Sell`, and `Replace` operations with store, player, product, price, date (`dd-MM-yyyy`), and time (`hh:mm:ss a`).

---

<a id="technologies"></a>

## 2. 🛠️ Technologies Used

- **Java** – Core application logic, OOP, file I/O (`BufferedReader` / `BufferedWriter`), and date/time formatting.
- **HTML / CSS / JavaScript** – Self-contained single-file web app with embedded data and responsive UI.
- **File Handling** – Pipe-delimited (`|`) text files for persisting users, players, stores, and products.
- **Custom Data Structures** – `Node`, `SinglyLinkedList`, `Stack` (undo/redo state), and queue-based auction bids.

---

<a id="structure"></a>

## 3. 📁 Project Structure

```text
Fantasy Home Decor/
├── assets/
│   └── preview.gif
├── data/
│   ├── PlayersFile.txt
│   ├── ProductsFile.txt
│   ├── StoresFile.txt
│   └── UsersFile.txt
├── source code/
│   └── Main.java
└── index.html
```

---

<a id="run"></a>

## 4. 🚀 How to Run

### 🌐 Run from the Web Interface

**Requirements:**

- A modern web browser (Chrome, Edge, Firefox, etc.).

**Steps:**

1. Open the live version: https://mohanadgoda.github.io/Fantasy-Home-Decor/
2. Or open `index.html` directly in your browser.
3. All sample data is already embedded, so you can explore every menu immediately.

### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/vscode/vscode-original.svg" alt="VS Code" width="24" height="24" align="absmiddle"> Run from Visual Studio Code

**Requirements:**

- **Java JDK** installed on your system.
- **Visual Studio Code** with the **Extension Pack for Java** extension.

**Steps:**

1. Open the `source code` folder in Visual Studio Code (**File → Open Folder**).
2. Make sure the 4 data files (`UsersFile.txt`, `PlayersFile.txt`, `StoresFile.txt`, `ProductsFile.txt`) are in the opened working directory so `DataManagement.loadAllDataFromFiles()` can read and save them.
3. Open `Main.java` and click the **Run** button (▶) above the `main` method.

### ⌨️ Run from CMD / Terminal

**Requirements:**

- **Java JDK** installed and added to your system `PATH`.
- Git (optional, if cloning from GitHub).

**Steps:**

1. Clone the repository:

```bash
git clone https://github.com/MohanadGoda/Fantasy-Home-Decor.git
```

2. Navigate to the source code folder:

```bash
cd "Fantasy-Home-Decor/source code"
```

3. Compile and run the project:

```bash
javac Main.java
java Main
```

> **Note:** Keep `UsersFile.txt`, `PlayersFile.txt`, `StoresFile.txt`, and `ProductsFile.txt` in the same working directory where you run `java Main`.

### 🔑 Login Data

Each role logs in with a **username** and **password**:
> **Tip:** In the web version, each login screen has an **i** button that shows the Admin, User, and Player accounts you can log in with.

| Role | Where the account comes from |
| --- | --- |
| Admin | Fixed in the code: username `Admin`, password `00000` |
| User | Saved in `UsersFile.txt` |
| Player | Saved in `PlayersFile.txt` |
| Competition | No login needed |

**Account format** – every line in `UsersFile.txt` and `PlayersFile.txt` is:

```text
ID|Username|Password
```

For example: `1|sara|1234`

**How to get an account to log in with:**

1. Use any line already saved in the `data/` files.
2. Or log in as **Admin**, choose **Add User** or **Add Player**, and enter the new ID, username, and password. It is saved to the file immediately, so you can log in with it right after.

> **Note:** Usernames and passwords must be a single word (no spaces), and the login is case-sensitive.

---

<a id="flow"></a>

## 5. 🔄 Project Flow

```mermaid
%%{init: {"flowchart": {"nodeSpacing": 90, "rankSpacing": 110, "padding": 24}}}%%
flowchart TD
    subgraph SG_START["Startup"]
        direction LR
        DATA["<b>Data files</b><br/>Users, Players<br/>Stores, Products"] --> START["<b>Program start</b><br/>Loads these files"]
    end

    SG_START --> MM["<b>Main menu</b>"]

    MM --> EXIT["<b>Exit</b>"]
    MM --> ADMIN["<b>Admin</b><br/>Login, else retry"]
    MM --> USER["<b>User</b><br/>Login, else retry"]
    MM --> PLAYER["<b>Player</b><br/>Login, else retry"]
    MM --> COMP["<b>Competition</b><br/>No login needed"]

    ADMIN --> A_ACT["Store CRUD<br/>Product CRUD<br/>Add user / player<br/>Open / close auction<br/>All players<br/>transactions history"]
    USER --> U_ACT["Show stores<br/>Show my info<br/>Add points<br/>Update points<br/>Remove points"]
    PLAYER --> P_ACT["Search product<br/>Buy / sell / replace<br/>Undo / redo last<br/>transaction<br/>Show auction<br/>Place bid<br/>Player transactions<br/>history"]
    COMP --> C_ACT["Rank all players<br/>by points<br/>Show top 3<br/>1st place gets<br/>the prize"]

    A_ACT --> R_AUC["<b>Auction</b><br/>Bid, winner buys"]
    U_ACT --> R_PTS["<b>Points → price</b><br/>Price follows points"]
    P_ACT --> R_TRX["<b>Transactions</b><br/>Every trade logged"]
    C_ACT --> R_PRZ["<b>Prize</b><br/>Bonus for 1st place"]

    C_ACT -.-> MM

    classDef default fill:none,stroke:#888,stroke-width:1px
    style SG_START fill:none,stroke:#888,stroke-width:1px
```

> **Note:** On any invalid login, the system prompts **Retry (Y/N)** — choosing **Y** retries the login, and **N** returns to the **Main Menu**.
>
> Every menu also has a **Back To Previous Menu** option that returns to the **Main Menu**.

---

<a id="concepts"></a>

## 6. 🧠 Data Structures & Concepts

- Classes, Objects & Encapsulation
- Custom `SinglyLinkedList` & `Node`
- `Stack` (Undo / Redo transaction tracking)
- Queue-based linked nodes (`Auction` bids)
- File Handling (`|`-delimited text files)
- Searching & Selection Sort (player ranking)
- Transaction Logging with `LocalDate` & `LocalTime`

---

⭐ Enjoyed exploring Fantasy Home Décor? Give the repo a star, it really helps and means a lot! 🏡

💬 Found a bug or have an idea? Feel free to open an issue or share your feedback.
