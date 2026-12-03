<div align="center">

# 🎓 Student Profile Management System

**CSC584 – Individual Assignment 2**

![Java](https://img.shields.io/badge/Java-8-orange?logo=openjdk&logoColor=white)
![Servlet](https://img.shields.io/badge/Servlet-JSP-blue)
![JDBC](https://img.shields.io/badge/JDBC-Derby-green)
![Server](https://img.shields.io/badge/Server-GlassFish_4.1.1-yellow)
![IDE](https://img.shields.io/badge/IDE-NetBeans-1B6AC6?logo=apachenetbeanside&logoColor=white)

</div>

---

## 👤 Student Information

| | |
|---|---|
| **Name** | MUHAMMAD IQMAL SYAKIMI BIN IBRAHIM |
| **Student ID** | 2026138741 |
| **Course** | CSC584 |
| **Assignment** | Individual Assignment 2 |

---

## 📖 Project Description

The Student Profile Management System is a Java web application that lets users create, store, view and search student profiles. Data is saved in a Derby database through JDBC, and the application follows the **MVC (Model–View–Controller)** pattern.

| Component | Role | File |
|---|---|---|
| **Model** | JavaBean holding profile data | `ProfileBean.java` |
| **View** | JSP and HTML pages | `index.html`, `profile.jsp`, `viewProfiles.jsp` |
| **Controller** | Servlet handling requests and JDBC | `ProfileServlet.java` |

---

## ✨ Features

- ✅ **Create Profile**: submit a profile through an HTML form (HTTP POST)
- ✅ **Save to Database**: profile data is stored using JDBC
- ✅ **Profile Details Page**: shows the submitted profile after it is saved
- ✅ **View All Profiles**: displays every record in a neat table
- ✅ **Search Profile** (Option A): search by Student ID or Name
- ✅ **Edit Profile** (Option B): update an existing profile
- ✅ **Delete Profile** (Option C): remove a profile, with a confirmation popup
- ✅ **Filter Profiles** (Option D): filter by Programme and Hobbies
- ✅ **Duplicate ID Handling**: friendly message if the Student ID already exists
- ✅ **Safe Output**: user input is HTML-escaped

-----

## 🛠️ Technologies Used

- Java (JDK 1.8)
- Java Servlet
- JSP (JavaServer Pages)
- JavaBean
- JDBC
- Apache Derby (Java DB)
- HTML5 and CSS3
- GlassFish Server 4.1.1
- NetBeans IDE

---

## 📁 Project Structure

```
PersonalProfile
├── Web Pages
│   ├── index.html          # Create profile form
│   ├── profile.jsp         # Profile details after saving
│   └── viewProfiles.jsp    # All profiles + search
├── Source Packages
│   └── com.profile
│       ├── ProfileBean.java      # Model
│       └── ProfileServlet.java   # Controller
├── database.sql            # Database script
└── README.md
```

---

## 🗄️ Database Setup

1. Open NetBeans → **Services** tab → **Databases** → **Java DB**.
2. Create a database named **`StudentProfilesDB`**.
3. Connect to it and run the script in `database.sql`:

```sql
CREATE TABLE APP.PROFILE (
    studentID    VARCHAR(20)  NOT NULL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    programme    VARCHAR(100),
    email        VARCHAR(100),
    hobbies      VARCHAR(255),
    introduction VARCHAR(500)
);
```

4. In GlassFish, create a **JDBC Connection Pool** that points to `StudentProfilesDB`.
5. Create a **JDBC Resource** named **`jdbc/ProfileDB`** that uses that pool. The servlet looks up this exact name.

---

## ▶️ How to Run

1. Open **NetBeans IDE**.
2. Go to **File → Open Project** and select the project folder.
3. Make sure **GlassFish Server 4.1.1** is added under the **Services** tab.
4. Start the Java DB server and connect to `StudentProfilesDB`.
5. Right-click the project and choose **Clean and Build**.
6. Right-click the project and choose **Run**.
7. The app opens in your browser at:

```
http://localhost:8080/PersonalProfile/
```

> The URL name depends on your project name in NetBeans.

---

## 🖼️ Screenshots

### Create Profile
![Create Profile](screenshots/Screenshot%202026-12-03%20160706.png)

### Profile Details
![Profile Details](screenshots/Screenshot%202026-12-03%20160713.png)

### View All Profiles
![View All Profiles](screenshots/Screenshot%202026-12-03%20160720.png)

### Search Result
![Search Result](screenshots/Screenshot%202026-12-03%20160735.png)

---

## 📌 Notes

- Student ID is the primary key, so each ID can only be saved once.
- The search is case-insensitive and matches part of the text.

---

<div align="center">

Made for **CSC584** by MUHAMMAD IQMAL SYAKIMI BIN IBRAHIM

</div>
