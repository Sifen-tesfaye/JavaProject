# 💬 RealChat — Real-Time Multi-User Chat Application

A complete, modern chat application built with **Java Swing**, **Socket Programming**, and **Multithreading**.

---

## 📁 Project Folder Structure

```
JavaChatApp/
│
├── src/                        ← All Java source files
│   ├── Message.java            ← Data model for messages (Serializable)
│   ├── UserManager.java        ← User registration, login, file storage
│   ├── ChatStorage.java        ← Chat history save/load (file handling)
│   ├── Server.java             ← Multi-threaded server + ClientHandler
│   ├── Client.java             ← Network layer for the client app
│   ├── LoginGUI.java           ← Login/Register window (Swing)
│   ├── ChatGUI.java            ← Main chat window (Swing) + MessageBubble
│   └── ClientLauncher.java     ← Entry point for client app
│
├── out/                        ← Compiled .class files go here (auto-created)
│
├── data/                       ← Persistent data (auto-created on first run)
│   ├── users/
│   │   └── users.txt           ← Registered users (username:sha256hash)
│   └── chats/
│       ├── group.txt           ← Group chat history
│       └── alice_bob.txt       ← Private chat history (sorted usernames)
│
├── .vscode/
│   └── tasks.json              ← VS Code tasks for compile + run
│
├── compile_and_run.sh          ← Linux/macOS quick-start script
├── compile_and_run.bat         ← Windows quick-start script
└── README.md                   ← This file
```

---

## 🚀 How to Run in VS Code

### Prerequisites
- Java JDK 11 or later installed
- VS Code with the **Extension Pack for Java** installed
  (Publisher: Microsoft — search "Extension Pack for Java")

---

### Step 1 — Open the Project

```
File → Open Folder → select the JavaChatApp folder
```

---

### Step 2 — Create Required Directories

Open the VS Code terminal (`Ctrl + \``) and run:

```bash
# Linux / macOS
mkdir -p out data/users data/chats

# Windows (Command Prompt)
mkdir out
mkdir data\users
mkdir data\chats
```

---

### Step 3 — Compile All Java Files

In the terminal:

```bash
# Linux / macOS / Windows (from the JavaChatApp folder)
javac -d out src/*.java
```

You should see no errors. All `.class` files appear in the `out/` folder.

---

### Step 4 — Start the Server (Terminal 1)

```bash
cd out
java -cp . Server
```

You should see:
```
╔══════════════════════════════════╗
║     RealChat Server v1.0         ║
╚══════════════════════════════════╝
✓ Server is running! Waiting for clients...
```

**Keep this terminal open!** The server must stay running.

---

### Step 5 — Start Client(s) (Terminal 2, 3, ...)

Open a **new terminal** in VS Code (`+` button in terminal panel):

```bash
cd out
java -cp . ClientLauncher
```

A **Login window** appears. Register a new account or log in.

Open **another terminal** and run the same command for a second user — now you can chat between them!

---

### Using VS Code Tasks (Alternative Method)

1. Press `Ctrl+Shift+P` → type **"Tasks: Run Task"**
2. Select **"1. Compile All"** first
3. Then run **"2. Run Server"** in one panel
4. Then run **"3. Run Client"** in another panel (repeat for more clients)

---

## 🔌 How Socket Communication Works

```
┌─────────────┐    TCP Socket    ┌───────────────────────────────────────┐
│  Client A   │◄────────────────►│                                       │
│ (ChatGUI)   │                  │          Server (port 5000)           │
└─────────────┘                  │                                       │
                                 │  ┌──────────────┐                    │
┌─────────────┐                  │  │ClientHandler │ Thread per client  │
│  Client B   │◄────────────────►│  │ClientHandler │                    │
│ (ChatGUI)   │    TCP Socket    │  │ClientHandler │                    │
└─────────────┘                  │  └──────────────┘                    │
                                 └───────────────────────────────────────┘
```

### Communication Flow:

1. **Client connects** → `new Socket("localhost", 5000)`
2. **Server accepts** → `serverSocket.accept()` returns a new socket
3. **Server spawns a thread** → `new Thread(new ClientHandler(socket)).start()`
4. **Messages are Java objects** → `Message` implements `Serializable`
5. **Sent via** → `ObjectOutputStream.writeObject(message)`
6. **Received via** → `(Message) ObjectInputStream.readObject()`
7. **Server routes** → broadcast to all, or forward to specific user
8. **Client listener thread** → background daemon thread reads incoming messages and updates GUI via `SwingUtilities.invokeLater()`

### Message Types:
| Type | Purpose |
|------|---------|
| `CHAT` | Group chat message |
| `PRIVATE` | Direct message between two users |
| `SYSTEM` | Server notifications (login OK, errors) |
| `TYPING` / `STOP_TYPE` | Typing indicators |
| `USER_LIST` | Online user list |
| `EDIT` | Edit an existing message |
| `DELETE` | Delete a message |
| `LOGIN` | Login or register request |
| `LOGOUT` | Graceful disconnect |

---

## ✨ Features

| Feature | Details |
|---------|---------|
| 🔐 Login / Register | Accounts saved with SHA-256 hashed passwords |
| 💬 Group Chat | All online users in one room |
| 🔒 Private Chat | Click any username in the sidebar |
| ⌨️ Typing Indicator | See when someone is typing |
| 🟢 Online Status | Green dot = online, grey = offline |
| ✏️ Edit Messages | Right-click your message → Edit |
| 🗑 Delete Messages | Right-click your message → Delete |
| 📋 Copy Messages | Right-click any message → Copy |
| 🔍 Search Users | Filter the user list sidebar |
| 😊 Emoji Picker | Click the emoji button in the input area |
| 🗑 Clear Chat | Local view clear (trash icon) |
| 💾 Chat History | Group chat saved and reloaded on login |
| 🌙 Dark Mode | Full dark theme throughout |
| 🔔 Sound | System beep on new message |

---

## 🏗 Architecture & Design Patterns

- **MVC-inspired**: `Message` = Model, `ChatGUI`/`LoginGUI` = View, `Client`/`Server` = Controller
- **Observer pattern**: Client notifies ChatGUI via a `Consumer<Message>` callback
- **Thread-per-client**: Server spawns one `ClientHandler` thread per connection
- **Thread safety**: `ConcurrentHashMap` for connected clients; `synchronized` send methods
- **Serialization**: `Message` implements `Serializable` for socket transport

---

## 🛠 Troubleshooting

| Problem | Solution |
|---------|---------|
| "Cannot connect to server" | Make sure the Server is running first |
| "Port already in use" | Another app uses port 5000. Change `PORT` in `Server.java` and `Client.java` |
| Compilation errors | Ensure JDK 11+ is installed: `java --version` |
| No GUI appears | Run from a system with a display (not SSH without X forwarding) |
| Multi-machine chat | Change `HOST = "localhost"` in `Client.java` to the server's IP address |

---

## 🔧 Customization

- **Change port**: Edit `PORT` in `Server.java` and `Client.java` (must match)
- **LAN chat**: Change `HOST` in `Client.java` to the server machine's IP
- **Message history limit**: Edit `MAX_HISTORY` in `ChatStorage.java`
- **Colors/theme**: Edit the color constants at the top of `LoginGUI.java` and `ChatGUI.java`

---

*Built with ❤ using pure Java — no external libraries required.*
