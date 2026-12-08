# CS157A-team7

## Setup Instructions

Follow the steps below in order to get the project running
> **DO NOT create a new Dynamic Web Project.** Clone this repo and import it as described below. Project settings are already in the repo
- MySQL must be running on localhost:3306, and the app connects as root
- Password for root can't have spaces (Starter reads only up to the first space)
- Answering yes to reset drops all tables before recreating them
- Answering yes to repopulate empties all tables before repopulating them

### 1. Installation

1. Install JDK 21 or newer (version 25.0.5.1 recommended)
2. Go to https://www.eclipse.org/downloads/packages/ and download Eclipse IDE for Enterprise Java and Web Developers
3. Go to https://tomcat.apache.org/ and download Tomcat 10.1 or 11 (10.0 and older will not work)
4. Install MySQL 8.4 or newer (version 26.7.0 recommended)
5. Install MySQL Workbench (our team used version 8.0)

### 2. Setup

1. Run `CREATE SCHEMA recipegenie` on the workbench or the MySQL command line
2. Go to Window -> Preferences (Mac: Eclipse -> Settings) -> Java -> Installed JREs
3. Add and check the installed version of your JRE, apply and close
4. Go to Window -> Preferences (Mac: Eclipse -> Settings) -> Server -> Runtime Environments
5. Click Add -> Choose the installed Apache Tomcat version -> Click Next
6. Set name to `RecipeGenie Tomcat`, select the Tomcat folder from your directory, apply and close

### 3. Clone and import (one time)

1. Go to File -> Import -> Git -> Projects from Git → Click Next -> Select Clone URI -> Click Next
2. Paste `https://github.com/davidNguyen4321/CS157A-team7.git` into the URI -> Click Next
4. Select the `main` branch -> Click Next -> Select a folder to clone into -> Click Next
5. Import existing Eclipse projects -> Click Next -> Tick the project -> Click Finish

### 4. Create and fill the tables (one time)

1. Right-click seed/Starter.java and choose Run As → Java Application
2. In the Console, enter your MySQL root password
3. Answer yes to both questions (reset and repopulate)

### 5. Create the server and set the environment variables

1. Go to Window → Show View → Other → Server → Servers
2. Right-click in the Servers view and choose New → Server
3. Pick your Apache Tomcat version and the RecipeGenie Tomcat runtime -> click Finish
4. Double-click the new server, then click Open launch configuration
5. On the Environment tab, click Add (or New) for each variable:

| Name | Value |
|---|---|
| `RG_DB_PASSWORD` | Your MySQL root password |
| `GEMINI_API_KEY` | A Gemini API key from https://aistudio.google.com/apikey |

6. Click Apply, then OK

### 6. Run

1. Right-click the project and choose Run As → Run on Server, then select the server you created
2. If the browser does not open, go to http://localhost:8080/RecipeGenie/
3. Log in with a sample account or create your own. New accounts are always regular users, for security

| Username | Role | Password |
|---|---|---|
| `Jeremy Lin` | Admin | JeremyLin |
| `Grill Boss` | User | GrillBoss |
