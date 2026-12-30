# FYP-Showcase

**A digital gallery where final-year students pitch their projects to lecturers and industry partners**

**Group TryToCode:** Aiman, Airiel, Aleef, Khairul, and Adam

## About the project

FYP-Showcase is our group project for final-year students who want their Final Year Project to be seen, not just graded. Students upload a project portfolio. Lecturers review it and give marks, and the admin decides which projects go public. Industry partners and guests can browse the published projects without logging in.

Each project is marked on three criteria: a working prototype (40%), the report (30%) and the presentation (30%). The system combines these into one final FYP score.

## Features

| Role | What they can do |
|------|------------------|
| Guest / industry partner | Search and filter the gallery, open published projects and reports, bookmark a project or register interest |
| Student | Register, log in, submit a portfolio with a PDF report, edit or delete PENDING projects |
| Lecturer | Grade projects, edit or delete their own grades, open reports |
| Admin | Publish, hide or delete projects, view the dashboard, export projects to CSV, create lecturer accounts |
| All signed-in users | View their account and change their name, email and password |

## How FYP-Showcase works

1. **Submit.** A student adds the title, technology domain, description, links and report. New projects start as PENDING.
2. **Grade.** A lecturer marks the prototype, report and presentation, each out of 100. Final score = 40% + 30% + 30%. The project page averages all lecturers' scores.
3. **Publish.** The admin changes the status to PUBLISHED or HIDDEN. Only published projects appear in the gallery.
4. **Browse.** Guests and industry partners search the gallery and open project pages.
5. **Track.** The dashboard shows pending work, project statistics, top projects and industry engagement.

## Team members and modules

| Member | Module |
|--------|--------|
| KHAIRUL AIMAN BIN MD ARIFIN | Login and student portfolio (create and delete) |
| AIRIEL SYAQIER | Home page, project gallery, search and filter |
| MUHAMMAD ALEEF AIMAN BIN MOHD RIZAL | Project detail and lecturer grading (weighted scoring) |
| MOHAMAD KHAIRUL ZAINAL BIN JOHNNY FOO TAU FEN @ MOHD ZAIN | Admin publication status and project deletion |
| MUHAMMAD ADAM SYAMIL BIN MOHD KHAIRIN AKMAL | Dashboard and documentation |

## Page addresses

| Page | Address | Access |
|------|---------|--------|
| Home | `/home` | Everyone |
| Gallery | `/gallery` | Everyone |
| Project detail | `/project?id=1` | Published: everyone |
| Login, register | `/login`, `/register` | Everyone (register creates students only) |
| My Account | `/account` | Signed in |
| Student portfolio | `/student/portfolio` | Student |
| Grading | `/lecturer/grade` | Lecturer |
| Publication | `/admin/publication` | Admin |
| Dashboard | `/admin/dashboard` | Admin |
| Lecturer accounts | `/admin/users` | Admin |

## Set up (every member, once)

Requirements: NetBeans IDE 8.2, JDK 8, GlassFish 4.1.1 and [GitHub Desktop](https://desktop.github.com).

1. Send your GitHub username to the group leader and accept the invitation.
2. Open GitHub Desktop and sign in.
3. Choose **File > Clone repository**, pick `FYP-Showcase-System` (or paste its address on the **URL** tab), choose a folder and click **Clone**.
4. In NetBeans, open that folder with **File > Open Project**. If NetBeans reports a missing server, right-click the project, choose **Properties > Run** and select your GlassFish server.
5. In the **Services** tab, right-click **Databases > Java DB** and choose **Start Server**.
6. Right-click **Java DB** again, choose **Create Database**, and enter name `fypshowcase`, user `app`, password `app`.
7. Open `database/fypshowcase.sql`, select that connection in the toolbar above the editor, and click **Run SQL**.
8. Right-click the project's **Libraries > Add Library > Java DB Driver** (skip if it is already listed).
9. Press **F6**.

## Sample logins

All sample accounts use the password `changeme`. Choose the matching role on the login page.

| Role | Email |
|------|-------|
| Admin | `admin@example.com` |
| Lecturer | `lim@example.com` |
| Student | `faiz@student.example.com` |

Passwords are converted to a salted PBKDF2 hash at the first successful login. New accounts are hashed straight away.

## Good to know

- Uploaded reports (PDF, up to 10 MB) are saved in the `fyp-uploads` folder in the server user's home folder, **not** in the database. They are not shared through GitHub.
- Industry partner details are not verified, and "I'm interested" records the interest without sending an email.
- If **Clean and Build** cannot delete `derby.jar`, stop GlassFish and try again.
- NetBeans 8.2 may underline newer CSS. Check the result in the browser.
