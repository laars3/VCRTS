
-- Creates the VCRTS database and tables for Milestone 6
-- Stores jobs and vehicles using MySQL instead of CSV files

CREATE DATABASE IF NOT EXISTS vcrts;
USE vcrts;

-- Stores accepted jobs
-- Uses id as the primary key to prevent duplicate job IDs
CREATE TABLE IF NOT EXISTS jobs (
    id VARCHAR(50) PRIMARY KEY,
    owner VARCHAR(100) NOT NULL,
    type VARCHAR(100) NOT NULL,
    duration DOUBLE NOT NULL,
    deadline VARCHAR(20) NOT NULL,
    priority INT NOT NULL,
    status VARCHAR(30) NOT NULL,

    -- Automatically records the date and time
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Stores registered vehicles
-- Uses vehicle_id as the primary key to prevent duplicate vehicles
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id VARCHAR(50) PRIMARY KEY,
    make VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year INT NOT NULL,
    computation_power DOUBLE NOT NULL,
    owner VARCHAR(100) NOT NULL,
    residency DOUBLE NOT NULL,

    -- Automatically records the date and time
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Display all jobs, newest submissions first
SELECT *
FROM jobs
ORDER BY submitted_at DESC;

-- Display all vehicles, newest registrations first
SELECT *
FROM vehicles
ORDER BY submitted_at DESC;
