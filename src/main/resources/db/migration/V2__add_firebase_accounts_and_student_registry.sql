ALTER TABLE candidates ADD COLUMN firebase_uid VARCHAR(128) NULL;
CREATE UNIQUE INDEX uk_candidates_firebase_uid ON candidates (firebase_uid);
ALTER TABLE jobs ADD COLUMN created_by_firebase_uid VARCHAR(128) NULL;
CREATE INDEX idx_jobs_owner_created ON jobs (created_by_firebase_uid, created_at);
CREATE TABLE portal_users (
 id BIGINT NOT NULL AUTO_INCREMENT,
 firebase_uid VARCHAR(128) NOT NULL,
 email VARCHAR(180) NULL,
 display_name VARCHAR(120) NOT NULL,
 role VARCHAR(30) NOT NULL,
 company_name VARCHAR(160) NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME(6) NOT NULL,
 CONSTRAINT pk_portal_users PRIMARY KEY (id),
 CONSTRAINT uk_portal_users_firebase_uid UNIQUE (firebase_uid),
 INDEX idx_portal_users_email (email),
 INDEX idx_portal_users_role_active (role, active)
) ENGINE=InnoDB;
CREATE TABLE student_registry (
 id BIGINT NOT NULL AUTO_INCREMENT,
 student_number VARCHAR(40) NOT NULL,
 full_name VARCHAR(120) NOT NULL,
 university_email VARCHAR(180) NOT NULL,
 graduation_year INT NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 claimed_by_firebase_uid VARCHAR(128) NULL,
 created_at DATETIME(6) NOT NULL,
 CONSTRAINT pk_student_registry PRIMARY KEY (id),
 CONSTRAINT uk_student_registry_number UNIQUE (student_number),
 CONSTRAINT uk_student_registry_email UNIQUE (university_email),
 CONSTRAINT uk_student_registry_claimed_uid UNIQUE (claimed_by_firebase_uid),
 INDEX idx_student_registry_active_year (active, graduation_year)
) ENGINE=InnoDB;
