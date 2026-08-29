package com.translink.api.seeder;

import com.translink.api.model.*;
import com.translink.api.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TenantRepository tenantRepository;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final VehicleOwnerRepository ownerRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleDriverRepository vehicleDriverRepository;
    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;
    private final WalletRequestRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(TenantRepository tenantRepository,
                      PermissionRepository permissionRepository,
                      RoleRepository roleRepository,
                      UserRepository userRepository,
                      VehicleOwnerRepository ownerRepository,
                      DriverRepository driverRepository,
                      VehicleRepository vehicleRepository,
                      VehicleDriverRepository vehicleDriverRepository,
                      TripRepository tripRepository,
                      ExpenseRepository expenseRepository,
                      WalletRequestRepository walletRepository,
                      PasswordEncoder passwordEncoder) {
        this.tenantRepository = tenantRepository;
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.ownerRepository = ownerRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.vehicleDriverRepository = vehicleDriverRepository;
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking & seeding default Translink data...");

        // 1) Tenant
        Tenant tenant = tenantRepository.findByCode("DEFAULT").orElseGet(() -> {
            Tenant t = new Tenant("default", "Default Organization", "DEFAULT");
            return tenantRepository.save(t);
        });

        // 2) Permissions
        Map<String, String> permsMap = Map.ofEntries(
            Map.entry("auth:login", "Log in and obtain access tokens"),
            Map.entry("user:manage", "Manage system users and access"),
            Map.entry("system:admin", "Full system administrator access"),
            Map.entry("owner:read", "View vehicle owner master data"),
            Map.entry("owner:write", "Create and update vehicle owner master data"),
            Map.entry("owner:delete", "Delete vehicle owner master records"),
            Map.entry("driver:read", "View driver master records and documents"),
            Map.entry("driver:write", "Create and update driver master records"),
            Map.entry("driver:delete", "Delete driver master records"),
            Map.entry("vehicle:read", "View vehicle master records, docs, maintenance"),
            Map.entry("vehicle:write", "Create and update vehicle records"),
            Map.entry("vehicle:delete", "Delete vehicle records"),
            Map.entry("trip:read", "View trips and history"),
            Map.entry("trip:request", "Submit new trip requests"),
            Map.entry("trip:approve", "Approve or reject trip requests"),
            Map.entry("trip:assign", "Assign vehicle and driver to approved trips"),
            Map.entry("trip:execute", "Start, complete, and update trip progress"),
            Map.entry("trip:cancel", "Cancel trips"),
            Map.entry("expense:read", "View expenses and receipts"),
            Map.entry("expense:submit", "Create and submit expenses"),
            Map.entry("expense:approve", "Approve or reject expenses"),
            Map.entry("expense:settle", "Process and settle approved expenses"),
            Map.entry("wallet:read", "View internal advance requests and ledgers"),
            Map.entry("wallet:request", "Request internal advance funds"),
            Map.entry("wallet:approve", "Approve internal advance requests"),
            Map.entry("wallet:settle", "Close and reconcile internal advances"),
            Map.entry("report:read", "View dashboard KPIs and reports"),
            Map.entry("audit:read", "View audit trail and system activity logs")
        );

        Map<String, Permission> savedPerms = new HashMap<>();
        for (Map.Entry<String, String> entry : permsMap.entrySet()) {
            Permission p = permissionRepository.findByCode(entry.getKey()).orElseGet(() -> {
                Permission newP = new Permission(entry.getKey(), entry.getValue());
                return permissionRepository.save(newP);
            });
            savedPerms.put(entry.getKey(), p);
        }

        // 3) System Roles
        Role adminRole = roleRepository.findByTenantIdAndName(tenant.getId(), "System Admin").orElseGet(() -> {
            Role r = new Role(tenant.getId(), "System Admin", "Full system administrator access", true);
            r.setPermissions(new HashSet<>(savedPerms.values()));
            return roleRepository.save(r);
        });

        Role managerRole = roleRepository.findByTenantIdAndName(tenant.getId(), "Fleet Manager").orElseGet(() -> {
            Role r = new Role(tenant.getId(), "Fleet Manager", "Fleet operations manager", true);
            Set<Permission> mPerms = new HashSet<>();
            savedPerms.forEach((k, v) -> {
                if (!k.equals("system:admin") && !k.equals("user:manage")) mPerms.add(v);
            });
            r.setPermissions(mPerms);
            return roleRepository.save(r);
        });

        Role driverRole = roleRepository.findByTenantIdAndName(tenant.getId(), "Driver").orElseGet(() -> {
            Role r = new Role(tenant.getId(), "Driver", "Field driver role", true);
            Set<Permission> dPerms = new HashSet<>();
            for (String code : List.of("vehicle:read", "driver:read", "trip:read", "trip:execute", "expense:submit")) {
                if (savedPerms.containsKey(code)) dPerms.add(savedPerms.get(code));
            }
            r.setPermissions(dPerms);
            return roleRepository.save(r);
        });

        Role ownerRole = roleRepository.findByTenantIdAndName(tenant.getId(), "Owner").orElseGet(() -> {
            Role r = new Role(tenant.getId(), "Owner", "Vehicle owner portal (read-only)", true);
            Set<Permission> oPerms = new HashSet<>();
            // Read-only by design: the owner portal never writes.
            // No report:read: /reports/kpis aggregates the whole tenant and is not
            // owner-scoped, so granting it would leak other owners' figures.
            for (String code : List.of("vehicle:read", "trip:read", "expense:read")) {
                if (savedPerms.containsKey(code)) oPerms.add(savedPerms.get(code));
            }
            r.setPermissions(oPerms);
            return roleRepository.save(r);
        });

        // 4) Admin user
        String adminEmail = "admin@fleet.local";
        User adminUser = userRepository.findByTenantIdAndEmail(tenant.getId(), adminEmail).orElseGet(() -> {
            User u = new User(tenant.getId(), adminEmail, "System Admin", "+919000000000", passwordEncoder.encode("Admin@123"));
            u.setRoles(Set.of(adminRole));
            return userRepository.save(u);
        });

        // 5) Sample Masters: Owner
        VehicleOwner owner = ownerRepository.findByTenantIdAndOwnerCode(tenant.getId(), "OWN-0001").orElseGet(() -> {
            VehicleOwner o = new VehicleOwner();
            o.setTenantId(tenant.getId());
            o.setOwnerCode("OWN-0001");
            o.setName("Singanallur Fleet Co.");
            o.setOwnerType("ORGANIZATION");
            o.setOwnershipType("OWNED");
            o.setContactPerson("Ramesh");
            o.setEmail("ops@singanallurfleet.in");
            o.setPhone("+919111111111");
            o.setGstin("33ABCDE1234F1Z5");
            return ownerRepository.save(o);
        });

        // Sample Drivers
        Driver drv1 = driverRepository.findByTenantIdAndDriverCode(tenant.getId(), "DRV-0001").orElseGet(() -> {
            Driver d = new Driver();
            d.setTenantId(tenant.getId());
            d.setDriverCode("DRV-0001");
            d.setFirstName("Arun");
            d.setLastName("Kumar");
            d.setMobile("+919222222221");
            d.setLicenceNumber("TN0120250001234");
            d.setLicenceExpiryDate(LocalDate.of(2029, 6, 30));
            d.setLicenceClass("LMV");
            d.setStatus("AVAILABLE");
            return driverRepository.save(d);
        });

        Driver drv2 = driverRepository.findByTenantIdAndDriverCode(tenant.getId(), "DRV-0002").orElseGet(() -> {
            Driver d = new Driver();
            d.setTenantId(tenant.getId());
            d.setDriverCode("DRV-0002");
            d.setFirstName("Bala");
            d.setLastName("Murthy");
            d.setMobile("+919222222222");
            d.setLicenceNumber("TN0120250005678");
            d.setLicenceExpiryDate(LocalDate.of(2028, 2, 28));
            d.setLicenceClass("HMV");
            d.setStatus("AVAILABLE");
            return driverRepository.save(d);
        });

        // Sample Vehicles
        Vehicle veh1 = vehicleRepository.findByTenantIdAndVehicleCode(tenant.getId(), "VEH-0001").orElseGet(() -> {
            Vehicle v = new Vehicle();
            v.setTenantId(tenant.getId());
            v.setOwner(owner);
            v.setVehicleCode("VEH-0001");
            v.setRegistrationNumber("TN37AB1234");
            v.setType("SUV");
            v.setMake("Toyota");
            v.setModel("Innova");
            v.setYear(2023);
            v.setFuelType("DIESEL");
            v.setSeatingCapacity(7);
            v.setCurrentOdometer(15420);
            v.setStatus("AVAILABLE");
            v.setDepot("Peelamedu Depot");
            v.setLatitude(11.0296);
            v.setLongitude(77.0068);
            return vehicleRepository.save(v);
        });

        Vehicle veh2 = vehicleRepository.findByTenantIdAndVehicleCode(tenant.getId(), "VEH-0002").orElseGet(() -> {
            Vehicle v = new Vehicle();
            v.setTenantId(tenant.getId());
            v.setOwner(owner);
            v.setVehicleCode("VEH-0002");
            v.setRegistrationNumber("TN37CD5678");
            v.setType("TRUCK");
            v.setMake("Eicher");
            v.setModel("Pro 2049");
            v.setYear(2022);
            v.setFuelType("DIESEL");
            v.setSeatingCapacity(3);
            v.setPayloadCapacity(new BigDecimal("4500"));
            v.setCurrentOdometer(42100);
            v.setStatus("AVAILABLE");
            v.setDepot("Singanallur Yard");
            v.setLatitude(11.0018);
            v.setLongitude(77.0286);
            return vehicleRepository.save(v);
        });

        // Vehicles seeded before the map feature existed have no position, so the
        // orElseGet blocks above never run for them. Backfill once so the sample
        // fleet is visible on the trip request map.
        for (Vehicle v : List.of(veh1, veh2)) {
            if (v.getLatitude() == null || v.getLongitude() == null) {
                boolean first = "VEH-0001".equals(v.getVehicleCode());
                v.setLatitude(first ? 11.0296 : 11.0018);
                v.setLongitude(first ? 77.0068 : 77.0286);
                if (v.getDepot() == null) v.setDepot(first ? "Peelamedu Depot" : "Singanallur Yard");
                vehicleRepository.save(v);
            }
        }

        // Link primary drivers
        if (vehicleDriverRepository.findByVehicleIdAndDriverId(veh1.getId(), drv1.getId()).isEmpty()) {
            vehicleDriverRepository.save(new VehicleDriver(tenant.getId(), veh1, drv1, true, adminUser.getId()));
        }
        if (vehicleDriverRepository.findByVehicleIdAndDriverId(veh2.getId(), drv2.getId()).isEmpty()) {
            vehicleDriverRepository.save(new VehicleDriver(tenant.getId(), veh2, drv2, true, adminUser.getId()));
        }

        // Portal accounts: a driver and an owner, each linked to their master record.
        // Linkage is what scopes their data — see PortalScope.
        String driverEmail = "driver@fleet.local";
        User driverUser = userRepository.findByTenantIdAndEmail(tenant.getId(), driverEmail).orElseGet(() -> {
            User u = new User(tenant.getId(), driverEmail, "Arun Kumar", drv1.getMobile(), passwordEncoder.encode("Driver@123"));
            u.setRoles(Set.of(driverRole));
            return userRepository.save(u);
        });
        if (drv1.getLinkedUserId() == null) {
            drv1.setLinkedUserId(driverUser.getId());
            driverRepository.save(drv1);
        }

        String ownerEmail = "owner@fleet.local";
        User ownerUser = userRepository.findByTenantIdAndEmail(tenant.getId(), ownerEmail).orElseGet(() -> {
            User u = new User(tenant.getId(), ownerEmail, owner.getName(), owner.getPhone(), passwordEncoder.encode("Owner@123"));
            u.setRoles(Set.of(ownerRole));
            return userRepository.save(u);
        });
        if (owner.getLinkedUserId() == null) {
            owner.setLinkedUserId(ownerUser.getId());
            ownerRepository.save(owner);
        }

        // Sample Trips
        if (tripRepository.countByTenantId(tenant.getId()) == 0) {
            Trip trip1 = new Trip();
            trip1.setTenantId(tenant.getId());
            trip1.setTripCode("TRP-0001");
            trip1.setRequesterUserId(adminUser.getId());
            trip1.setPurpose("Executive airport transfer");
            trip1.setSource("Coimbatore Main Office");
            trip1.setDestination("CJB Airport");
            trip1.setPickupAt(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0));
            trip1.setRequiredVehicleType("SUV");
            trip1.setStatus("ASSIGNED");
            trip1.setVehicleId(veh1.getId());
            trip1.setVehicle(veh1);
            trip1.setDriverId(drv1.getId());
            trip1.setDriver(drv1);
            tripRepository.save(trip1);
        }

        log.info("Translink data seeder completed successfully. Admin login: {} / Admin@123", adminEmail);
    }
}
