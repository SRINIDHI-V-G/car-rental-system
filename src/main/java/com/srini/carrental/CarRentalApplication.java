package com.srini.carrental;

import com.srini.carrental.model.BookingReceipt;
import com.srini.carrental.model.Vehicle;
import com.srini.carrental.service.AdminService;
import com.srini.carrental.service.AuthService;
import com.srini.carrental.service.CustomerService;
import com.srini.carrental.ui.Console;
import java.sql.SQLException;

/** Command-line entry point for the car-rental application. */
public final class CarRentalApplication {
    private final AuthService auth = new AuthService();
    private final CustomerService customers = new CustomerService();
    private final AdminService admins = new AdminService();

    public static void main(String[] args) {
        try (Console console = new Console()) { new CarRentalApplication().run(console); }
    }

    private void run(Console console) {
        try { auth.createInitialAdminIfNeeded(); }
        catch (Exception exception) { console.message("Database setup error: " + exception.getMessage()); return; }

        boolean running = true;
        while (running) {
            console.message("\nCar Rental Service\n1. Customer\n2. Administrator\n3. Exit");
            try {
                switch (console.readInt("Choose an option: ")) {
                    case 1: customerGateway(console); break;
                    case 2: adminGateway(console); break;
                    case 3: running = false; break;
                    default: console.message("Choose 1, 2, or 3.");
                }
            } catch (Exception exception) { console.printInputError(exception); }
        }
        console.message("Goodbye.");
    }

    private void customerGateway(Console console) throws SQLException {
        console.message("\n1. Register\n2. Login\n3. Back");
        int option = console.readInt("Choose an option: ");
        if (option == 1) {
            auth.registerCustomer(console.read("Name: "), console.read("Email: "), console.read("Phone: "), console.read("Address: "), console.read("Password (8+ characters): "));
            console.message("Registration complete. You can now log in.");
        } else if (option == 2) {
            String email = console.read("Email: ").toLowerCase();
            if (auth.customerLogin(email, console.read("Password: "))) customerMenu(console, email);
            else console.message("Invalid email or password.");
        }
    }

    private void customerMenu(Console console, String email) {
        boolean loggedIn = true;
        while (loggedIn) {
            console.message("\nCustomer menu\n1. List vehicles\n2. Find vehicle\n3. Book vehicle\n4. Extend booking\n5. Cancel booking\n6. File complaint\n7. Logout");
            try {
                switch (console.readInt("Choose an option: ")) {
                    case 1: printVehicles(console); break;
                    case 2: printVehicle(console, console.readLong("Vehicle ID: ")); break;
                    case 3: createBooking(console, email); break;
                    case 4: customers.extendBooking(email, console.readLong("Booking ID: "), console.readInt("Extra days: ")); console.message("Booking extended."); break;
                    case 5: customers.cancelBooking(email, console.readLong("Booking ID: ")); console.message("Booking cancelled and vehicle released."); break;
                    case 6: customers.fileComplaint(email, console.readLong("Vehicle ID: "), console.read("Complaint: ")); console.message("Complaint filed."); break;
                    case 7: loggedIn = false; break;
                    default: console.message("Choose an option from the menu.");
                }
            } catch (Exception exception) { console.printInputError(exception); }
        }
    }

    private void adminGateway(Console console) throws SQLException {
        String username = console.read("Admin username: ");
        if (auth.adminLogin(username, console.read("Password: "))) adminMenu(console);
        else console.message("Invalid username or password.");
    }

    private void adminMenu(Console console) {
        boolean loggedIn = true;
        while (loggedIn) {
            console.message("\nAdmin menu\n1. View customers\n2. View vehicles\n3. Add vehicle\n4. Remove vehicle\n5. View booking history\n6. View complaints\n7. View overdue customers\n8. Add offer\n9. Logout");
            try {
                switch (console.readInt("Choose an option: ")) {
                    case 1: console.printRows(admins.listCustomers()); break;
                    case 2: printVehicles(console); break;
                    case 3: admins.addVehicle(console.read("Model: "), console.read("Brand: "), console.readMoney("Rate per day: "), console.readDate("Service date (YYYY-MM-DD): ")); console.message("Vehicle added."); break;
                    case 4: admins.removeVehicle(console.readLong("Vehicle ID: ")); console.message("Vehicle removed."); break;
                    case 5: console.printRows(admins.bookingHistory()); break;
                    case 6: console.printRows(admins.complaints()); break;
                    case 7: console.printRows(admins.overdueCustomers()); break;
                    case 8: admins.addOffer(console.read("Offer details: "), console.readMoney("Discount percentage: "), console.read("Applicable days: ")); console.message("Offer added."); break;
                    case 9: loggedIn = false; break;
                    default: console.message("Choose an option from the menu.");
                }
            } catch (Exception exception) { console.printInputError(exception); }
        }
    }

    private void createBooking(Console console, String email) throws SQLException {
        BookingReceipt receipt = customers.book(email, console.readLong("Vehicle ID: "), console.readDate("Start date (YYYY-MM-DD): "), console.readDate("End date (YYYY-MM-DD): "));
        console.message("Booking #" + receipt.getBookingId() + " confirmed. Total: Rs. " + receipt.getTotalCost());
    }

    private void printVehicles(Console console) throws SQLException {
        for (Vehicle vehicle : customers.listVehicles()) printVehicle(console, vehicle);
    }

    private void printVehicle(Console console, long vehicleId) throws SQLException {
        Vehicle vehicle = customers.findVehicle(vehicleId);
        if (vehicle == null) console.message("Vehicle not found."); else printVehicle(console, vehicle);
    }

    private void printVehicle(Console console, Vehicle vehicle) {
        console.message("#" + vehicle.getId() + " | " + vehicle.getBrand() + " " + vehicle.getModel() + " | " + (vehicle.isAvailable() ? "available" : "unavailable") + " | Rs. " + vehicle.getRatePerDay() + "/day | service " + vehicle.getServiceDate());
    }
}
