package storage;

import entity.User;
import entity.Job;
import entity.JobOwner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import security.AccessControl;
import validation.InputValidator;

// holds submitted job while app runs
public final class JobStore {
    private final UserStore users;

    // job id -> job
    // linked so jobs come back in arrival order, priority ties depend on it
    private final HashMap<String, Job> jobs = new LinkedHashMap<String, Job>();

    public JobStore(UserStore users) {
        if (users == null) {
            throw new IllegalArgumentException("An account store is required.");
        }
        this.users = users;
        loadJobs();
    }

    // same id with different case or spaces counts as the same job
    private String key(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }

    // adds a new pending job owned by the logged in user
    public boolean submitJob(User user, String id, String type, String duration, String deadline, int priority) {
        if (!users.isAuthenticated(user)) {
            return false;
        }
        if (!AccessControl.canSubmitJob(user)) {
            return false;
        }
        if (!InputValidator.validJob(id, type, duration, deadline)) {
            return false;
        }
        if (jobs.containsKey(key(id))) {
            return false;
        }

        double hours = Double.parseDouble(duration.trim());
        JobOwner owner = (JobOwner) user;
        if (!InputValidator.hasText(owner.getClientId())
                || !users.ownsJob(user, owner.getClientId())) {
            return false;
        }

        Job job = new Job(id.trim(), owner.getClientId(), type, hours,
                deadline, priority, "Pending");
        if (!saveJob(job)) return false;

        jobs.put(key(id), job);
        return true;
    }

    // Load jobs from the database.
    private void loadJobs() {
        String sql = "SELECT * FROM jobs";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                String id = results.getString("id");
                String owner = results.getString("owner");
                String type = results.getString("type");
                double duration = results.getDouble("duration");
                String deadline = results.getString("deadline");
                int priority = results.getInt("priority");
                String status = results.getString("status");

                Job job = new Job(id, owner, type, duration, deadline,
                        priority, status);
                jobs.put(key(id), job);
            }
        } catch (SQLException e) {
            System.err.println("Error loading jobs from database: "
                    + e.getMessage());
        }
    }

    // Add a job to the database.
    private boolean saveJob(Job job) {
        String sql = "INSERT INTO jobs "
                + "(id, owner, type, duration, deadline, priority, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, job.getId());
            statement.setString(2, job.getOwnerId());
            statement.setString(3, job.getType());
            statement.setDouble(4, job.getDuration());
            statement.setString(5, job.getDeadline());
            statement.setInt(6, job.getPriority());
            statement.setString(7, job.getStatus());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                System.err.println("Job ID already exists in database: "
                        + job.getId());
            } else {
                System.err.println("Error saving job to database: "
                        + e.getMessage());
            }
            return false;
        }
    }

    // owner can edit a job only while it is still pending
    public boolean updateJob(User user, String id, String type, String duration, String deadline) {
        if (!users.isAuthenticated(user)) {
            return false;
        }
        if (!InputValidator.validJob(id, type, duration, deadline)) {
            return false;
        }

        Job old = jobs.get(key(id));
        if (!canModifyJob(user, old)) {
            return false;
        }
        if (!"Pending".equals(old.getStatus())) {
            return false;
        }

        double hours = Double.parseDouble(duration.trim());
        Job updated = new Job(old.getId(), old.getOwnerId(), type, hours, deadline,
                old.getPriority(), old.getStatus());
        if (!updateJob(updated)) return false;

        jobs.put(key(id), updated);
        return true;
    }

    // Update the editable fields of an existing pending job.
    private boolean updateJob(Job job) {
        String sql = "UPDATE jobs SET type = ?, duration = ?, deadline = ? "
                + "WHERE id = ? AND owner = ? AND status = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, job.getType());
            statement.setDouble(2, job.getDuration());
            statement.setString(3, job.getDeadline());
            statement.setString(4, job.getId());
            statement.setString(5, job.getOwnerId());
            statement.setString(6, job.getStatus());

            if (statement.executeUpdate() == 1) {
                return true;
            }

            System.err.println("Job was not updated in database: "
                    + job.getId());
            return false;
        } catch (SQLException e) {
            System.err.println("Error updating job in database: "
                    + e.getMessage());
            return false;
        }
    }

    // finds one job, null if not found or the user can't see it
    public Job getJob(User user, String id) {
        if (!users.isAuthenticated(user)) {
            return null;
        }
        if (!InputValidator.hasText(id)) {
            return null;
        }

        Job job = jobs.get(key(id));
        if (!canViewJob(user, job)) {
            return null;
        }
        return job;
    }

    // vcc sees every job, a job owner only sees their own
    public ArrayList<Job> getVisibleJobs(User user) {
        ArrayList<Job> visible = new ArrayList<Job>();
        if (!users.isAuthenticated(user)) {
            return visible;
        }

        for (Job job : jobs.values()) {
            if (canViewJob(user, job)) {
                visible.add(job);
            }
        }
        return visible;
    }

    // every job, vcc only
    public ArrayList<Job> getAllJobs(User user) {
        if (!users.isAuthenticated(user)) {
            return new ArrayList<Job>();
        }
        if (!AccessControl.canViewAllRecords(user)) {
            return new ArrayList<Job>();
        }
        return getVisibleJobs(user);
    }

    private boolean canModifyJob(User user, Job job) {
        return AccessControl.canModifyJob(user, job)
                && users.ownsJob(user, job.getOwnerId());
    }

    private boolean canViewJob(User user, Job job) {
        if (job == null) return false;
        if (AccessControl.canViewAllRecords(user)) return true;
        return canModifyJob(user, job);
    }
}
