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
| Dashboard | Not added yet |

Page addresses:

| Page | Address | Servlet mapping |
|------|---------|-----------------|
| Login | `/login` | `@WebServlet("/login")` |
| Project detail | `/project?id=1` | `@WebServlet("/project")` |
| Lecturer grading | `/lecturer/grade` (list), `/lecturer/grade?id=1` (form) | `@WebServlet("/lecturer/grade")` |

### Project detail and lecturer grading (Aleef)

- **Project detail** (`ProjectDetailServlet` → `WEB-INF/project.jsp`): guests see only PUBLISHED projects; lecturers and the admin see every project; a student also sees their own pending ones. Each browser session adds one view to `view_count`. The page shows the final FYP score (average of all lecturers' final scores). The mark breakdown and comments are shown only to the owner, lecturers and the admin.
- **Lecturer grading** (`GradeServlet` → `WEB-INF/lecturers/grade-list.jsp`, `grade.jsp`): LECTURER role only. Scores 0–100 with up to 2 decimals. One grade per lecturer per project: saving again updates it. A lecturer can delete only their own grade.
- **Scoring** (`util/ScoreCalculator`): final = prototype × 40% + report × 30% + presentation × 30%, calculated on the server with `BigDecimal` and rounded to 2 decimals. The form shows a live preview.
- Uses `ProjectDAO`, `GradeDAO` and model `Grade`. Added fields to `Project` (studentId, domainId, demoUrl, githubUrl, createdAt) and a **Grade Projects** link to `header.jspf` for lecturers.
- Test login: `lim@example.com` / `changeme` (LECTURER).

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

## Working together

Write and run code in NetBeans. Use GitHub Desktop to pull and push. Everyone works on the `main` branch.

1. In GitHub Desktop, click **Fetch origin**, then **Pull origin** if it appears.
2. Do your part in NetBeans and test it with **F6**.
3. In GitHub Desktop, check that only your own changes are ticked.
4. Type a short summary and click **Commit to main**.
5. Click **Fetch origin** again. If **Pull origin** appears, pull and test again.
6. Click **Push origin** and tell the group.

If GitHub Desktop reports a **conflict**, stop and ask the group before changing anything.

### Rules

- Put your code in your own files: servlets, DAOs and models under `src/java/com/fypshowcase`, pages under `web/WEB-INF`.
- Use `DBConnection.getConnection()` for the database.
- Never commit `build` or `nbproject/private`.
- Shared files (`style.css`, `header.jspf`, `web.xml`, the SQL script): tell the group before changing them.
