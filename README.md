\# MiniGit – Java-Based Version Control System



MiniGit is a Git-inspired command-line version control system built from scratch using Java 17. It allows users to manage file versions, track changes, create commits, work with branches, and merge changes through a custom content-addressable storage system.



\## Features



\- Repository Initialization: Create and manage MiniGit repositories.

\- Content-Addressable Storage: Store file contents using SHA-1 hashing.

\- Staging Area: Track changes before committing.

\- Commit Management: Create snapshots and maintain commit history.

\- Working Tree Status: Identify staged, modified, deleted, and untracked files.

\- Branch Management: Create and switch between branches.

\- Merging: Support fast-forward and three-way merging with common-ancestor detection and file-level conflict detection.

\- File Restoration: Restore previous versions of files.

\- Diff: Compare working files with committed versions.

\- File Removal: Stage file deletions.



\## Tech Stack



\- Java 17

\- Maven

\- Java NIO

\- SHA-1 Hashing

\- Object-Oriented Programming

\- PowerShell CLI



\## Project Structure



```text

MiniGit/

├── src/

│   └── main/

│       └── java/

│           └── com/minigit/

│               ├── Main.java

│               ├── Repository.java

│               └── ObjectStore.java

├── pom.xml

├── .gitignore

└── README.md

```



\## Getting Started



\### Prerequisites



\- Java 17 or later

\- Apache Maven

\- PowerShell (for the optional shortcut)



\### Clone the Repository



```bash

git clone https://github.com/kavyashreegbhat/MiniGit.git

cd MiniGit

```



\### Build the Project



```bash

mvn clean compile

```



\## Running MiniGit



\### Option 1: Using Java



Run commands from the directory where you want to manage a MiniGit repository:



```powershell

java -cp "C:\\path\\to\\MiniGit\\target\\classes" com.minigit.Main init

```



Replace the path with your actual MiniGit project directory.



\### Option 2: PowerShell Shortcut (Optional)



Define the following function in PowerShell:



```powershell

function mg {

&#x20;   java -cp "C:\\path\\to\\MiniGit\\target\\classes" com.minigit.Main $args

}

```



Replace `C:\\path\\to\\MiniGit` with your actual project directory.



Now you can use:



```powershell

mg init

mg status

mg add test.txt

mg commit "Initial commit"

```



To make the shortcut available in future PowerShell sessions, add the function to your PowerShell profile.



\## Supported Commands



| Command | Description |

|---|---|

| `init` | Initialize a repository |

| `add` | Stage file changes |

| `commit` | Create a commit snapshot |

| `status` | Display working-tree status |

| `log` | View commit history |

| `branch` | Create and list branches |

| `checkout` | Switch between branches |

| `merge` | Merge branches |

| `diff` | Compare file changes |

| `restore` | Restore previous file versions |

| `rm` | Remove and stage file deletion |



\## How It Works



MiniGit uses a custom object-storage approach to manage file versions.



1\. File contents are converted into SHA-1-based object identifiers.

2\. Objects are stored in a dedicated repository object directory.

3\. Changes are tracked through a staging index.

4\. Commits save snapshots and parent commit references.

5\. Branch references point to commit identifiers.

6\. Merging compares branch snapshots against a common ancestor.



\## Learning Outcomes



\- Implemented SHA-1-based content-addressable storage.

\- Developed custom staging and commit management.

\- Applied version tracking and snapshot-based storage.

\- Implemented branch checkout and merge workflows.

\- Worked with Java file-system APIs and command-line application design.



\## Future Improvements



\- Line-level diff and merge support.

\- Improved merge conflict resolution.

\- Automated unit and integration testing.

\- Executable JAR packaging.



\## Author



Kavyashree Ganapati Bhat



\- GitHub: https://github.com/kavyashreegbhat

\- LinkedIn: https://www.linkedin.com/in/kavyashree-bhat/

