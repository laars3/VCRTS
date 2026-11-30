package storage;

import entity.User;
import entity.Vehicle;


import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import security.AccessControl;
import validation.InputValidator;

public final class VehicleStore {
    private final UserStore users;
    private final HashMap<String, Vehicle> vehicles =
            new HashMap<String, Vehicle>();


    public VehicleStore(UserStore users) {
        if (users == null) {
            throw new IllegalArgumentException(
                    "An account store is required.");
        }
        this.users = users;
        loadVehicles();
    }
    private void loadVehicles() {
        // Load every saved vehicle from the database into memory
        String sql = "SELECT * FROM vehicles";

        try (Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

                while(rs.next()) {
                    String vehicleId = rs.getString("vehicle_id");

                    Vehicle v = new Vehicle(
                            rs.getString("make"),
                            rs.getString("model"),
                            rs.getInt("year"),
                            vehicleId,
                            rs.getDouble("computation_power"),
                            rs.getString("owner"),
                            rs.getDouble("residency")
                    );

                    v.setVehicleId(vehicleId);
                    v.setAvailability(true);
                    vehicles.put(key(vehicleId), v);
                }
        } catch (SQLException e){
                System.err.println("Error loading vehicles: " + e.getMessage());
        }
    }

    private boolean saveVehicle(Vehicle v) {
        String sql = "INSERT INTO vehicles "
                + "(vehicle_id, make, model, year, computation_power, owner, residency) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, v.getVehicleId());
            ps.setString(2, v.getMake());
            ps.setString(3, v.getModel());
            ps.setInt(4, v.getYear());
            ps.setDouble(5, v.getComputationPower());
            ps.setString(6, v.getOwnerId());
            ps.setDouble(7, v.getResidency());

            ps.executeUpdate();
            return true;
        } catch (SQLException e){
            System.err.println("Error saving vehicle. " + e.getMessage());
            return false;

        }
    }

        private String key(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }

    public boolean registerVehicle(User user, String id,
            String make, String model, String year,
            String power, String residency) {

        if (!users.isAuthenticated(user)
                || !AccessControl.canRegisterVehicle(user)
                || !InputValidator.validVehicle(
                        id, make, model, year, power, residency)) {
            return false;
        }

        if (vehicles.containsKey(key(id))) return false;

        // Create a real Vehicle instance owned by the logged-in user.
        Vehicle vehicle = new Vehicle(
                make.trim(),
                model.trim(),
                Integer.parseInt(year.trim()),
                id.trim(),
                Double.parseDouble(power.trim()),
                user.getUsername(),
                Double.parseDouble(residency.trim())
        );

        vehicle.setVehicleId(id.trim());
        vehicle.setAvailability(true);

        if (!saveVehicle(vehicle)) return false;

        vehicles.put(key(id), vehicle);
        return true;
    }

    public boolean updateVehicle(User user, String id,
            String make, String model, String year,
            String power, String residency) {

        if (!users.isAuthenticated(user)
                || !InputValidator.validVehicle(
                        id, make, model, year, power, residency)) {
            return false;
        }

        Vehicle old = vehicles.get(key(id));

        if (!AccessControl.canModifyVehicle(user, old)) {
            return false;
        }

        Vehicle replacement = new Vehicle(
                make.trim(),
                model.trim(),
                Integer.parseInt(year.trim()),
                old.getLicensePlate(),
                Double.parseDouble(power.trim()),
                old.getOwnerId(),
                Double.parseDouble(residency.trim())
        );

        replacement.setVehicleId(old.getVehicleId());
        replacement.setAvailability(old.isAvailable());
        replacement.setScheduleKnown(old.isScheduleKnown());
        replacement.setArrivalTime(old.getArrivalTime());
        replacement.setDepartureTime(old.getDepartureTime());

        if (!saveVehicle(replacement)) return false;

        vehicles.put(key(id), replacement);
        return true;
    }

    public Vehicle getVehicle(User user, String id) {
        if (!users.isAuthenticated(user)
                || !InputValidator.hasText(id)) {
            return null;
        }

        Vehicle vehicle = vehicles.get(key(id));

        return AccessControl.canViewVehicle(user, vehicle)
                ? vehicle : null;
    }

    public ArrayList<Vehicle> getVisibleVehicles(User user) {
        ArrayList<Vehicle> visible = new ArrayList<Vehicle>();

        if (!users.isAuthenticated(user)) return visible;

        for (Vehicle vehicle : vehicles.values()) {
            if (AccessControl.canViewVehicle(user, vehicle)) {
                visible.add(vehicle);
            }
        }

        return visible;
    }

    public ArrayList<Vehicle> getAllVehicles(User user) {
        if (!users.isAuthenticated(user)
                || !AccessControl.canViewAllRecords(user)) {
            return new ArrayList<Vehicle>();
        }

        return getVisibleVehicles(user);
    }
}
