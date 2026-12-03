-- Creates the VCTRS database and tables for Milestone 6 (replaces local .CSV files from prev milestones)
CREATE DATABASE IF NOT EXISTS vcrts;
USE vcrts;

-- Stores accepted jobs; uses id as the primary key to prevent duplicate job IDs
CREATE TABLE IF NOT EXISTS jobs (
    id VARCHAR(50) PRIMARY KEY,            -- job ID
    owner VARCHAR(100) NOT NULL,           -- client/job owner username
    type VARCHAR(100) NOT NULL,            -- type of computing task
    duration DOUBLE NOT NULL,              -- estimated hours needed
    deadline VARCHAR(20) NOT NULL,         -- due date (MM/dd/yyyy)
    priority INT NOT NULL,                 -- priority level (1 = highest)
    status VARCHAR(30) NOT NULL,           -- approval status (e.g., Accepted)
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP  -- filled in by mysql when the row is inserted
    );

-- Stores registered vehicles; uses vehicle_id as the primary key to prevent duplicate vehicles
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id VARCHAR(50) PRIMARY KEY,    -- vehicle ID
    make VARCHAR(100) NOT NULL,            -- manufacturer
    model VARCHAR(100) NOT NULL,           -- vehicle model
    year INT NOT NULL,                     -- model year
    computation_power DOUBLE NOT NULL,     -- available computing power
    owner VARCHAR(100) NOT NULL,           -- vehicle owner username
    residency DOUBLE NOT NULL,             -- available hours in the cloud
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP  -- filled in by mysql when the row is inserted
);