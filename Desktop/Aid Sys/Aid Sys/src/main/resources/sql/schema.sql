CREATE TABLE IF NOT EXISTS organization (
    org_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    contact_info VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL,
    org_id INT,
    CONSTRAINT fk_user_org FOREIGN KEY (org_id) REFERENCES organization(org_id)
);

CREATE TABLE IF NOT EXISTS family (
    family_id INT AUTO_INCREMENT PRIMARY KEY,
    household_name VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    location VARCHAR(255) NOT NULL,
    family_size INT NOT NULL,
    national_id VARCHAR(50) NOT NULL UNIQUE,
    vulnerability_level VARCHAR(20) NOT NULL,
    registration_date DATE NOT NULL,
    last_aid_date DATE
);

CREATE TABLE IF NOT EXISTS aid_distribution (
    distribution_id INT AUTO_INCREMENT PRIMARY KEY,
    family_id INT NOT NULL,
    org_id INT NOT NULL,
    distributed_by INT NOT NULL,
    distribution_date DATE NOT NULL,
    CONSTRAINT fk_dist_family FOREIGN KEY (family_id) REFERENCES family(family_id),
    CONSTRAINT fk_dist_org FOREIGN KEY (org_id) REFERENCES organization(org_id),
    CONSTRAINT fk_dist_user FOREIGN KEY (distributed_by) REFERENCES users(user_id)
);
