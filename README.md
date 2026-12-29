# FYP-Showcase

**A digital gallery where final-year students pitch their projects to lecturers and industry partners**

**Group TryToCode:** Aiman, Airiel, Aleef, Khairul, and Adam

## About the project

FYP-Showcase is our group project for final-year students who want their Final Year Project to be seen, not just graded. Students upload a project portfolio. Lecturers review it and give marks, and the admin decides which projects go public. Industry partners and guests can browse the published projects without logging in.

Each project is marked on three criteria: a working prototype (40%), the report (30%) and the presentation (30%). The system combines these into one final FYP score.

## How FYP-Showcase works

1. **Submit a portfolio.** A student adds the project title, technology domain, description, demo link and GitHub link. New projects start as PENDING.
2. **Grade the project.** A lecturer opens the project and enters the prototype, report and presentation marks. The final score is calculated automatically.
3. **Publish.** The admin changes the project status to PUBLISHED, or hides it. Only published projects appear in the public gallery.
4. **Browse and discover.** Guests and industry partners search the gallery, filter by technology domain and open the full project page.
5. **Track engagement.** The admin dashboard shows the most viewed projects, the number of projects per technology domain and industry engagement.

## Team members and modules

| Member | Module |
|--------|--------|
| KHAIRUL AIMAN BIN MD ARIFIN | Login and student portfolio (create and delete) |
| AIRIEL SYAQIER | Home page, project gallery, search and filter |
| MUHAMMAD ALEEF AIMAN BIN MOHD RIZAL | Project detail and lecturer grading (weighted scoring) |
| MOHAMAD KHAIRUL ZAINAL BIN JOHNNY FOO TAU FEN @ MOHD ZAIN | Admin publication status and project deletion |
| MUHAMMAD ADAM SYAMIL BIN MOHD KHAIRIN AKMAL | Dashboard and documentation |

## Current progress

| Module | State |
|--------|-------|
| Home page, gallery, search and filter | Done |
| Login and student portfolio | (login, student/portfolio) Done |
| Project detail and lecturer grading | (project, lecturer/grade) Done |
| Admin publication status and project deletion | (admin/publication) Done |
| Dashboard | Done |

Page addresses:

| Page | Address | Servlet mapping |
|------|---------|-----------------|
| Login | `/login` | `@WebServlet("/login")` |
| Student Portfolio | `/portfolio` | `@WebServlet("/student/portfolio")` |
| Project detail | `/project?id=1` | `@WebServlet("/project")` |
| Lecturer grading | `/lecturer/grade` (list), `/lecturer/grade?id=1` (form) | `@WebServlet("/lecturer/grade")` |
| Admin | `/admin/publication` (list), | `@WebServlet("/admin/publication")` |
| Dashboard | `/admin/dashboard` (list), | `@WebServlet("/admin/dashboard")` |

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
