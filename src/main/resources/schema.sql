CREATE TABLE IF NOT EXISTS accounts (
    username VARCHAR(40) PRIMARY KEY,
    password_hash VARCHAR(180) NOT NULL,
    full_name VARCHAR(80) NOT NULL,
    user_role VARCHAR(10) NOT NULL
);
CREATE TABLE IF NOT EXISTS trainers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(80) NOT NULL,
    phone VARCHAR(10) UNIQUE NOT NULL,
    specialty VARCHAR(80) NOT NULL,
    work_schedule VARCHAR(120) NOT NULL,
    salary BIGINT NOT NULL,
    working BOOLEAN NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(80) NOT NULL,
    phone VARCHAR(10) UNIQUE NOT NULL,
    trainer_id INT,
    expiry DATE,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (trainer_id) REFERENCES trainers(id)
);
CREATE TABLE IF NOT EXISTS plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plan_name VARCHAR(80) NOT NULL UNIQUE,
    months_count INT NOT NULL,
    price BIGINT NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS invoices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    plan_id INT NOT NULL,
    member_name VARCHAR(80) NOT NULL,
    plan_name VARCHAR(80) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    amount BIGINT NOT NULL,
    method VARCHAR(30) NOT NULL,
    transfer_ref VARCHAR(40) UNIQUE,
    paid_at DATETIME NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(id),
    FOREIGN KEY (plan_id) REFERENCES plans(id)
);
CREATE TABLE IF NOT EXISTS visits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    entered DATETIME NOT NULL,
    exited DATETIME,
    active_member INT UNIQUE,
    FOREIGN KEY (member_id) REFERENCES members(id)
);
CREATE TABLE IF NOT EXISTS account_links (
    username VARCHAR(40) PRIMARY KEY,
    member_id INT UNIQUE,
    trainer_id INT UNIQUE,
    FOREIGN KEY (username) REFERENCES accounts(username),
    FOREIGN KEY (member_id) REFERENCES members(id),
    FOREIGN KEY (trainer_id) REFERENCES trainers(id)
);
CREATE TABLE IF NOT EXISTS fitness_profiles (
    member_id INT PRIMARY KEY,
    goal VARCHAR(100) NOT NULL,
    experience VARCHAR(60) NOT NULL,
    preferences VARCHAR(250) NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(id)
);
CREATE TABLE IF NOT EXISTS workouts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    trainer_id INT NOT NULL,
    scheduled_at DATETIME NOT NULL,
    exercise VARCHAR(100) NOT NULL,
    volume_text VARCHAR(80) NOT NULL,
    guidance VARCHAR(250) NOT NULL,
    feedback VARCHAR(250),
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    cancelled BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (member_id) REFERENCES members(id),
    FOREIGN KEY (trainer_id) REFERENCES trainers(id)
);
