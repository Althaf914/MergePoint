-- 1. Users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT uk_users_email
        UNIQUE (email)
) ENGINE=InnoDB;


-- 2. Projects
CREATE TABLE projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    visibility VARCHAR(20) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_projects_created_by
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT chk_project_visibility
        CHECK (visibility IN ('PUBLIC', 'PRIVATE'))
) ENGINE=InnoDB;


-- 3. Project Members
CREATE TABLE project_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_members_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id),

    CONSTRAINT fk_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uk_project_member
        UNIQUE (project_id, user_id),

    CONSTRAINT chk_member_role
        CHECK (
            role IN (
                'OWNER',
                'MAINTAINER',
                'REVIEWER',
                'CONTRIBUTOR'
            )
        )
) ENGINE=InnoDB;


-- 4. Issues
CREATE TABLE issues (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    expected_outcome TEXT NOT NULL,
    accepted_version_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6) NULL,

    CONSTRAINT fk_issues_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id),

    CONSTRAINT fk_issues_created_by
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT uk_issues_accepted_version
        UNIQUE (accepted_version_id),

    CONSTRAINT chk_issue_priority
        CHECK (
            priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')
        ),

    CONSTRAINT chk_issue_status
        CHECK (
            status IN ('OPEN', 'IN_REVIEW', 'RESOLVED')
        )
) ENGINE=InnoDB;


-- 5. Acceptance Criteria
CREATE TABLE acceptance_criteria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    issue_id BIGINT NOT NULL,
    description VARCHAR(500) NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT NOT NULL,

    CONSTRAINT fk_criteria_issue
        FOREIGN KEY (issue_id)
        REFERENCES issues(id),

    CONSTRAINT chk_criteria_display_order
        CHECK (display_order >= 1)
) ENGINE=InnoDB;


-- 6. Solutions
CREATE TABLE solutions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    issue_id BIGINT NOT NULL,
    contributor_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_solutions_issue
        FOREIGN KEY (issue_id)
        REFERENCES issues(id),

    CONSTRAINT fk_solutions_contributor
        FOREIGN KEY (contributor_id)
        REFERENCES users(id),

    CONSTRAINT uk_issue_contributor
        UNIQUE (issue_id, contributor_id)
) ENGINE=InnoDB;


-- 7. Solution Versions
CREATE TABLE solution_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solution_id BIGINT NOT NULL,
    version_number INT NOT NULL,
    description TEXT NOT NULL,
    code_snippet MEDIUMTEXT NOT NULL,
    testing_evidence TEXT NULL,
    change_summary TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_versions_solution
        FOREIGN KEY (solution_id)
        REFERENCES solutions(id),

    CONSTRAINT uk_solution_version
        UNIQUE (solution_id, version_number),

    CONSTRAINT chk_version_number
        CHECK (version_number >= 1)
) ENGINE=InnoDB;


-- Add the accepted solution version foreign key
-- after solution_versions has been created.

ALTER TABLE issues
ADD CONSTRAINT fk_issues_accepted_version
    FOREIGN KEY (accepted_version_id)
    REFERENCES solution_versions(id);


-- 8. Solution Reviews
CREATE TABLE solution_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solution_version_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    verdict VARCHAR(30) NOT NULL,
    feedback TEXT NOT NULL,
    reviewed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_reviews_version
        FOREIGN KEY (solution_version_id)
        REFERENCES solution_versions(id),

    CONSTRAINT fk_reviews_reviewer
        FOREIGN KEY (reviewer_id)
        REFERENCES users(id),

    CONSTRAINT uk_review_version
        UNIQUE (solution_version_id),

    CONSTRAINT chk_review_verdict
        CHECK (
            verdict IN ('APPROVED', 'CHANGES_REQUESTED')
        )
) ENGINE=InnoDB;


-- 9. Review Criteria Results
CREATE TABLE review_criteria_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    review_id BIGINT NOT NULL,
    criteria_id BIGINT NOT NULL,
    result VARCHAR(10) NOT NULL,
    feedback VARCHAR(500) NULL,

    CONSTRAINT fk_results_review
        FOREIGN KEY (review_id)
        REFERENCES solution_reviews(id),

    CONSTRAINT fk_results_criteria
        FOREIGN KEY (criteria_id)
        REFERENCES acceptance_criteria(id),

    CONSTRAINT uk_review_criterion
        UNIQUE (review_id, criteria_id),

    CONSTRAINT chk_criterion_result
        CHECK (result IN ('PASS', 'FAIL'))
) ENGINE=InnoDB;


-- Indexes for frequently accessed queries

CREATE INDEX idx_issues_project_status
ON issues(project_id, status);

CREATE INDEX idx_criteria_issue_order
ON acceptance_criteria(issue_id, display_order);

CREATE INDEX idx_projects_visibility
ON projects(visibility);