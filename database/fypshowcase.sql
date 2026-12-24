-- FYP-Showcase database for Java DB (Derby), based on the group ERD.
-- Run once while connected to the fypshowcase database in NetBeans.
-- USER is a reserved word, so the ERD's USER table is named APP_USER.

CREATE TABLE app_user (
    user_id    INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(10)  NOT NULL CHECK (role IN ('STUDENT','LECTURER','ADMIN')),
    matric_no  VARCHAR(20),
    staff_no   VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tech_domain (
    domain_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    domain_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE project (
    project_id  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id  INT NOT NULL REFERENCES app_user(user_id),
    domain_id   INT NOT NULL REFERENCES tech_domain(domain_id),
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    demo_url    VARCHAR(255),
    github_url  VARCHAR(255),
    status      VARCHAR(10) NOT NULL DEFAULT 'PENDING'
                CHECK (status IN ('PENDING','PUBLISHED','HIDDEN')),
    view_count  INT NOT NULL DEFAULT 0,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE grade (
    grade_id           INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id         INT NOT NULL REFERENCES project(project_id) ON DELETE CASCADE,
    lecturer_id        INT NOT NULL REFERENCES app_user(user_id),
    prototype_score    DECIMAL(5,2) NOT NULL CHECK (prototype_score BETWEEN 0 AND 100),
    report_score       DECIMAL(5,2) NOT NULL CHECK (report_score BETWEEN 0 AND 100),
    presentation_score DECIMAL(5,2) NOT NULL CHECK (presentation_score BETWEEN 0 AND 100),
    final_score        DECIMAL(5,2) NOT NULL,
    comments           VARCHAR(1000),
    graded_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, lecturer_id)
);

CREATE TABLE industry_partner (
    partner_id      INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_name    VARCHAR(100) NOT NULL,
    contact_email   VARCHAR(100),
    industry_sector VARCHAR(100)
);

CREATE TABLE industry_engagement (
    engagement_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    partner_id      INT NOT NULL REFERENCES industry_partner(partner_id),
    project_id      INT NOT NULL REFERENCES project(project_id) ON DELETE CASCADE,
    engagement_type VARCHAR(20) NOT NULL
                    CHECK (engagement_type IN ('VIEW','BOOKMARK','CONTACT')),
    engaged_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample data
INSERT INTO app_user (full_name, email, password, role, matric_no) VALUES
    ('Ahmad Faiz', 'faiz@student.example.com', 'changeme', 'STUDENT', 'S001'),
    ('Nur Aisyah', 'aisyah@student.example.com', 'changeme', 'STUDENT', 'S002'),
    ('Wei Jie', 'weijie@student.example.com', 'changeme', 'STUDENT', 'S003');
INSERT INTO app_user (full_name, email, password, role, staff_no) VALUES
    ('Dr. Lim', 'lim@example.com', 'changeme', 'LECTURER', 'L001'),
    ('Admin', 'admin@example.com', 'changeme', 'ADMIN', 'A001'),
    ('Dr. Tan', 'tan@example.com', 'changeme', 'LECTURER', 'L002'),
    ('Dr. Farah', 'farah@example.com', 'changeme', 'LECTURER', 'L003');

INSERT INTO tech_domain (domain_name, description) VALUES
    ('Web', 'Websites and web applications'),
    ('Mobile', 'Apps for phones and tablets'),
    ('AI / ML', 'Artificial intelligence and machine learning'),
    ('IoT', 'Connected devices and sensors');

INSERT INTO project (student_id, domain_id, title, description, demo_url, github_url, status, view_count) VALUES
    (1, 4, 'Smart Attendance System', 'RFID-based attendance tracking.',
     'https://demo.example.com/attendance', 'https://github.com/example/smart-attendance', 'PUBLISHED', 320),
    (2, 3, 'Campus Chatbot', 'Answers student enquiries 24/7.',
     'https://demo.example.com/chatbot', 'https://github.com/example/campus-chatbot', 'PUBLISHED', 275),
    (3, 2, 'Halal Food Finder', 'Locate halal restaurants nearby.',
     'https://demo.example.com/halalfinder', 'https://github.com/example/halal-food-finder', 'PUBLISHED', 198),
    (1, 1, 'Library Booking Portal', 'Book discussion rooms online.',
     'https://demo.example.com/library', 'https://github.com/example/library-booking', 'PENDING', 0);

-- final_score = prototype 40% + report 30% + presentation 30%
INSERT INTO grade (project_id, lecturer_id, prototype_score, report_score, presentation_score, final_score, comments) VALUES
    (1, 4, 80, 70, 90, 80.0, 'Working prototype. Report needs more testing detail.'),
    (2, 6, 90, 80, 85, 85.5, 'Strong demo.'),
    (3, 7, 75, 70, 70, 72.0, 'Good idea. Improve the presentation.');

INSERT INTO industry_partner (company_name, contact_email, industry_sector) VALUES
    ('TechCorp Sdn Bhd', 'hr@techcorp.example.com', 'Software'),
    ('InnoSoft', 'hello@innosoft.example.com', 'Software');

INSERT INTO industry_engagement (partner_id, project_id, engagement_type) VALUES
    (1, 1, 'VIEW'), (1, 1, 'BOOKMARK'), (1, 1, 'CONTACT'),
    (1, 2, 'VIEW'), (1, 2, 'BOOKMARK'), (1, 3, 'VIEW'),
    (2, 2, 'VIEW'), (2, 2, 'CONTACT'), (2, 3, 'VIEW'), (2, 3, 'BOOKMARK');
