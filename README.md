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
| Login and student portfolio | Not added yet |
| Project detail and lecturer grading | (project, lecturer/grade) Done |
| Admin publication status and project deletion | (admin/publication) Done |
| Dashboard | Not added yet |

The Login and View buttons show "404 Not Found" until those modules are added. The home and gallery pages already link to these addresses, so use them:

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

Requirements: NetBeans IDE 8.2, JDK 8 and GlassFish 4.1.1.

1. Clone this repository: **Team > Git > Clone**.
2. Open the project: **File > Open Project**. If NetBeans reports a missing server, right-click the project, choose **Properties > Run** and select your GlassFish server.
3. In the **Services** tab, right-click **Databases > Java DB** and choose **Start Server**.
4. Right-click **Java DB** again, choose **Create Database**, and enter name `fypshowcase`, user `app`, password `app`.
5. Open `database/fypshowcase.sql`, select that connection in the toolbar above the editor, and click **Run SQL**.
6. Right-click the project's **Libraries > Add Library > Java DB Driver** (skip if it is already listed).
7. Press **F6**.
