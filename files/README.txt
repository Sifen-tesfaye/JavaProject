======================================================================
  JAVA NOTEPAD APPLICATION
  A Desktop App with Swing GUI, File Handling & Socket Networking
======================================================================

----------------------------------------------------------------------
PROJECT STRUCTURE
----------------------------------------------------------------------

JavaNotepad/
│
├── src/
│   ├── client/
│   │     └── NotepadClientGUI.java   ← Main GUI application
│   │
│   ├── server/
│   │     └── Server.java             ← Socket server
│   │
│   └── utils/
│         └── FileHandler.java        ← File read/write utility
│
├── notes.txt                         ← Local notes storage
└── README.txt                        ← This file


----------------------------------------------------------------------
CONCEPTS DEMONSTRATED
----------------------------------------------------------------------

1. JAVA SWING (GUI)
   - JFrame          : The main application window
   - JTextArea       : Multi-line text editor for writing notes
   - JScrollPane     : Makes the text area scrollable
   - JButton         : Clickable toolbar buttons
   - JMenuBar/JMenu  : Top menu bar with File and Help menus
   - JOptionPane     : Pop-up dialogs for messages
   - SwingWorker     : Background thread for network calls

2. FILE HANDLING (FileHandler.java)
   - FileWriter      : Writes text content to a file
   - FileReader      : Opens a file for reading
   - BufferedReader  : Reads lines efficiently from a file
   - Save notes to   : notes.txt (local)
   - Server saves to : received_note.txt (server side)

3. SOCKET NETWORKING
   - ServerSocket    : Server listens on port 5000
   - Socket          : Client connects to server
   - PrintWriter     : Client sends text to server
   - BufferedReader  : Both sides read text messages
   - End marker      : "END_OF_NOTE" signals end of transmission


----------------------------------------------------------------------
STEP 1 — PREREQUISITES
----------------------------------------------------------------------

You need Java JDK 11 or later installed.

To check: open Terminal and type:
  java --version
  javac --version

If not installed, download from:
  https://adoptium.net


----------------------------------------------------------------------
STEP 2 — HOW TO COMPILE (Terminal / Command Prompt)
----------------------------------------------------------------------

Navigate into the project folder:
  cd path/to/JavaNotepad

Compile ALL Java files at once with this single command:

  javac -d out src/utils/FileHandler.java src/server/Server.java src/client/NotepadClientGUI.java

This creates compiled .class files inside the "out/" folder.

If you get "javac: command not found", make sure your JDK is in PATH.


----------------------------------------------------------------------
STEP 3 — HOW TO RUN
----------------------------------------------------------------------

⚠ IMPORTANT: You must run the SERVER first, then the CLIENT.
   Use TWO separate terminal windows.

--- Terminal Window 1: Start the Server ---

  java -cp out server.Server

You should see:
  ======================================
    Java Notepad Server
    Listening on port 5000...
  ======================================
  [Server] Waiting for a client to connect...

Leave this terminal open!

--- Terminal Window 2: Start the Client ---

  java -cp out client.NotepadClientGUI

The Notepad GUI window will open.


----------------------------------------------------------------------
STEP 4 — HOW TO USE THE APPLICATION
----------------------------------------------------------------------

Button: New
  → Clears the text area to start a fresh note.
  → Asks for confirmation if there are unsaved changes.

Button: Open
  → Loads the content of notes.txt into the text area.
  → Great for continuing a previously saved note.

Button: Save
  → Saves the current text area content to notes.txt locally.
  → No server needed for this.

Button: Send to Server
  → Sends the note to the running server over a TCP socket.
  → Server receives it, saves it to received_note.txt, and replies.
  → A pop-up dialog shows the server's confirmation message.

Menu → File → New/Open/Save/Exit
  → Same functions available from the top menu bar.
  → Keyboard shortcuts: Ctrl+N, Ctrl+O, Ctrl+S

Menu → Help → About
  → Shows app info and server connection details.


----------------------------------------------------------------------
NETWORKING EXPLANATION (for assignment)
----------------------------------------------------------------------

HOW THE SOCKET CONNECTION WORKS:

  CLIENT (NotepadClientGUI.java)          SERVER (Server.java)
  ─────────────────────────────           ────────────────────
  Socket connects to localhost:5000  ───► ServerSocket listens on 5000
                                          .accept() waits for client
  PrintWriter sends note lines       ───► BufferedReader reads lines
  Sends "END_OF_NOTE" marker         ───► Server detects end of note
                                          Saves note to file
  BufferedReader waits for reply     ◄─── PrintWriter sends "SUCCESS"
  JOptionPane shows reply

KEY CLASSES USED:
  ServerSocket(5000)         → Opens a listening socket on port 5000
  socket.accept()            → Waits for and accepts a client connection
  Socket("localhost", 5000)  → Client connects to the server
  socket.getOutputStream()   → Stream to send data TO the other side
  socket.getInputStream()    → Stream to RECEIVE data from the other side
  PrintWriter(out, true)     → Sends text lines (autoFlush = true)
  BufferedReader(in)         → Reads incoming text lines

WHY SwingWorker?
  Network operations can be slow (connecting, waiting for reply).
  If we run them on the main thread, the entire GUI would FREEZE.
  SwingWorker runs the network code in a background thread,
  keeping the GUI responsive while the note is being sent.


----------------------------------------------------------------------
FILE HANDLING EXPLANATION (for assignment)
----------------------------------------------------------------------

FileHandler.java provides two simple static methods:

  saveToFile(String text)
    → Creates/overwrites notes.txt using FileWriter
    → false parameter means OVERWRITE (not append)
    → Writes all the text, then closes the writer

  readFromFile()
    → Opens notes.txt using FileReader
    → Wraps it in BufferedReader for efficient line-by-line reading
    → Collects all lines into a StringBuilder
    → Returns the full content as a String

The server does its own file writing (received_note.txt) using
FileWriter directly in Server.java for simplicity.


----------------------------------------------------------------------
VS CODE SETUP INSTRUCTIONS
----------------------------------------------------------------------

1. Install VS Code: https://code.visualstudio.com

2. Install the Extension Pack for Java:
   → Open VS Code → Extensions (Ctrl+Shift+X)
   → Search: "Extension Pack for Java" by Microsoft
   → Install it

3. Open the project:
   → File → Open Folder → select the JavaNotepad folder

4. VS Code will auto-detect Java files and set up the project.

5. To run Server.java:
   → Open src/server/Server.java
   → Click the ▶ "Run" button above the main() method
   OR use the integrated terminal:
   → Terminal → New Terminal
   → javac -d out src/utils/FileHandler.java src/server/Server.java
   → java -cp out server.Server

6. To run NotepadClientGUI.java:
   → Open a second terminal in VS Code
   → javac -d out src/client/NotepadClientGUI.java
   → java -cp out client.NotepadClientGUI

TIP: In VS Code, use Terminal → Split Terminal to show two
     terminals side by side — one for the server, one for the client.


----------------------------------------------------------------------
TROUBLESHOOTING
----------------------------------------------------------------------

Problem: "Port 5000 already in use"
Fix: Change the port number to 5001 or 6000 in BOTH Server.java
     and NotepadClientGUI.java (SERVER_PORT constant).

Problem: GUI shows "Connection failed. Is the server running?"
Fix: Make sure you started Server.java in a separate terminal first.

Problem: "Cannot find symbol: utils.FileHandler"
Fix: Make sure you compile FileHandler.java first (or compile all at once
     as shown in Step 2).

Problem: notes.txt not found when clicking Open
Fix: Click "Save" first to create the file, then try Open.

Problem: Font "JetBrains Mono" not showing
Fix: This is fine — Java will fall back to a default monospace font.
     Optionally install JetBrains Mono from: https://jetbrains.com/mono


======================================================================
  END OF README
======================================================================
