package com.daka.rocher.config;

import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.enums.ModuleName;
import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import com.daka.rocher.models.Client;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.WkReport;
import com.daka.rocher.repository.ClientRepository;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.WkReportRepository;
import com.daka.rocher.security.models.*;
import com.daka.rocher.security.models.Module;
import com.daka.rocher.security.repository.ModuleRepository;
import com.daka.rocher.security.repository.PrivilegeRepository;
import com.daka.rocher.security.repository.RoleRepository;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.utils.DataLookup;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(RoleRepository roleRepository,
                                   UserRepository userRepository,
                                   PrivilegeRepository privilegeRepository,
                                   ModuleRepository moduleRepository,
                                   ClientRepository clientRepository,
                                   ProjectRepository projectRepository,
                                   WkReportRepository wkReportRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // Initialize modules if empty
            if (moduleRepository.count() == 0) {
                initializeModules(moduleRepository);
            }

            // Initialize roles if empty
            if (roleRepository.count() == 0) {
                initializeRoles(roleRepository);
            }

            // Initialize privileges if empty
            if (privilegeRepository.count() == 0) {
                initializePrivileges(privilegeRepository, roleRepository, moduleRepository);
            }

            // Initialize users if empty
            if (userRepository.count() == 0) {
                initializeUsers(roleRepository, userRepository, passwordEncoder);
            }

            // Initialize clients if empty
            if (clientRepository.count() == 0) {
                initializeClients(clientRepository);
            }

            // Initialize projects if empty
            if (projectRepository.count() == 0) {
                initializeProjects(projectRepository, clientRepository, userRepository);
            }

            // Initialize report wk if empty
//            if (wkReportRepository.count() == 0) {
//                initializeWkReport(wkReportRepository, projectRepository);
//            }
        };
    }

    public void initializeProjects(ProjectRepository projectRepository, ClientRepository clientRepository, UserRepository userRepository) {
        // Initialize with realistic project data
        createProjectIfClientExists(
                clientRepository,
                projectRepository,
                1L, // Client ID
                "Libramiento Elevado de Puebla",
                "Tramo #1",
                "Libramiento Elevado de Puebla", // highwayRoad
                "Carpeta Asfáltica", // inspectionType
                "Caseta Alta Izquierda",
                0,
                150,// laneType
                5.0, // maxCrackOpening
                "Superficie de rodamiento",
                "Rocher Ingeniería S.A. de C.V.",
                "CPS76-1ROCHER-LEP2025",
                userRepository.findRandomUser().orElseGet(User::new).getUsername(),
                LocalDateTime.now().minusDays(10)
        );

        createProjectIfClientExists(
                clientRepository,
                projectRepository,
                2L, // Client ID
                "Autopista Perote",
                "Tramo #2",
                "Autopista Federal", // highwayRoad
                "Carpeta Asfáltica", // inspectionType
                "Caseta Alta Izquierda",
                0,
                530,// laneType
                3.0, // maxCrackOpening
                "Superficie de rodamiento",
                "Rocher Ingeniería S.A. de C.V.",
                "CPS76-2ROCHER-LEP2025",
                userRepository.findRandomUser().orElseGet(User::new).getUsername(),
                LocalDateTime.now().minusDays(5)
        );
    }

    private void createProjectIfClientExists(ClientRepository clientRepository,
                                             ProjectRepository projectRepository,
                                             Long clientId,
                                             String work,
                                             String section,
                                             String highwayRoad,
                                             String inspectionType,
                                             String laneType,
                                             Integer kmStart,
                                             Integer kmEnd,
                                             Double maxCrackOpening,
                                             String analyzedLayer,
                                             String executor,
                                             String contract,
                                             String username,
                                             LocalDateTime calculationDate) {
        clientRepository.findById(clientId).ifPresent(client -> {
            Project project = Project.builder()
                    .client(client)
                    .work(work)
                    .section(section)
                    .highwayRoad(highwayRoad)
                    .inspectionType(inspectionType)
                    .lane(laneType)
                    .kmStart(kmStart)
                    .kmEnd(kmEnd)
                    .maximumCrackOpening(maxCrackOpening)
                    .analyzedLayer(analyzedLayer)
                    .executor(executor)
                    .contract(contract)
                    .calculationDate(calculationDate)
                    .measuresToBeEvaluated("Parametros de evaluacion estandar")
                    .dimensioning("Acotamiento Vial")
                    .direction("1")
                    .width(0.0)
                    .laneWidth(3.5)
                    .sectioning(List.of(10, 100, 1000))
                    .createdBy(username)
                    .updatedBy(username)
                    .build();

            projectRepository.save(project);
        });
    }

    private void initializeClients(ClientRepository clientRepository) {
        Client aleatica = Client.builder()
                .identifier("ALEATICA")
                .name("ALEATICA")
                .rfc("ALEA998877F66")
                .city("EDOMEX")
                .address("CALLE #10")
                .state(State.ACTIVE)
                .comments("SIN COMENTARIOS")
                .build();

        Client capufe = Client.builder()
                .identifier("CAPUFE")
                .name("CAPUFE")
                .rfc("CAPU554433F22")
                .city("EDOMEX")
                .address("CALLE #11")
                .state(State.ACTIVE)
                .comments("SIN COMENTARIOS")
                .build();

        clientRepository.save(aleatica);
        clientRepository.save(capufe);
    }

    private void initializeModules(ModuleRepository moduleRepository) {
        Module userManagementModule = Module
                .builder()
                .name(ModuleName.USERS_MANAGEMENT_MODULE.getDisplayName())
                .route("/users")
                .description(ModuleName.USERS_MANAGEMENT_MODULE.getDescription())
                .state(State.ACTIVE)
                .build();

        Module mediaModule = Module
                .builder()
                .name(ModuleName.MEDIA_MANAGEMENT_MODULE.getDisplayName())
                .route("/media")
                .description(ModuleName.MEDIA_MANAGEMENT_MODULE.getDescription())
                .state(State.ACTIVE)
                .build();

        Module reportsModule = Module
                .builder()
                .name(ModuleName.REPORTS_MANAGEMENT_MODULE.getDisplayName())
                .route("/reports")
                .description(ModuleName.REPORTS_MANAGEMENT_MODULE.getDescription())
                .state(State.ACTIVE)
                .build();

        Module projectsModule = Module
                .builder()
                .name(ModuleName.PROJECTS_MANAGEMENT_MODULE.getDisplayName())
                .route("/projects")
                .description(ModuleName.PROJECTS_MANAGEMENT_MODULE.getDescription())
                .state(State.ACTIVE)
                .build();

        Module clientsModule = Module
                .builder()
                .name(ModuleName.CLIENTS_MANAGEMENT_MODULE.getDisplayName())
                .route("/clients")
                .description(ModuleName.CLIENTS_MANAGEMENT_MODULE.getDescription())
                .state(State.ACTIVE)
                .build();

        // Save the modules
        moduleRepository.save(userManagementModule);
        moduleRepository.save(mediaModule);
        moduleRepository.save(reportsModule);
        moduleRepository.save(projectsModule);
        moduleRepository.save(clientsModule);
    }

    private void initializeRoles(RoleRepository roleRepository) {
        Arrays.stream(RoleName.values()).forEach(roleName -> {
            Role role = Role.builder()
                    .name(roleName)
                    .description(roleName.getDescription())
                    .state(State.ACTIVE) // ACTIVE
                    .build();
            roleRepository.save(role);
        });
    }

    private void initializePrivileges(PrivilegeRepository privilegeRepository,
                                      RoleRepository roleRepository, ModuleRepository moduleRepository) {
        /*
        RETRIEVE FIRST ALL MODULES
         */
        // MODULE USER MANAGEMENT
        Optional<Module> optionalUsersModule = moduleRepository.findByName(ModuleName.USERS_MANAGEMENT_MODULE.getDisplayName());

        // MODULE MEDIA MANAGEMENT
        Optional<Module> optionalMediaModule = moduleRepository.findByName(ModuleName.MEDIA_MANAGEMENT_MODULE.getDisplayName());

        // REPORTS MANAGEMENT
        Optional<Module> optionalReportsModule = moduleRepository.findByName(ModuleName.REPORTS_MANAGEMENT_MODULE.getDisplayName());

        // PROJECTS MANAGEMENT
        Optional<Module> optionalProjectsModule = moduleRepository.findByName(ModuleName.PROJECTS_MANAGEMENT_MODULE.getDisplayName());

        // CLIENTS MANAGEMENT
        Optional<Module> optionalClientsModule = moduleRepository.findByName(ModuleName.CLIENTS_MANAGEMENT_MODULE.getDisplayName());

        // PRIVILEGES FOR SUPERUSER - FULL ACCESS
        Optional<Role> optionalSuperUser = roleRepository.findByName(RoleName.ROLE_SUPERUSER);
        if (optionalSuperUser.isPresent()) {
            Role superUser = optionalSuperUser.get();

            // PRIVILEGES FOR USER MANAGEMENT
            if (optionalUsersModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(superUser)
                        .module(optionalUsersModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR MEDIA MANAGEMENT
            if (optionalMediaModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(superUser)
                        .module(optionalMediaModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR REPORTS MANAGEMENT
            if (optionalReportsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(superUser)
                        .module(optionalReportsModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR PROJECTS MANAGEMENT
            if (optionalProjectsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(superUser)
                        .module(optionalProjectsModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR CLIENTS MANAGEMENT
            if (optionalClientsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(superUser)
                        .module(optionalClientsModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }
        }

        // PRIVILEGES FOR ADMIN
        Optional<Role> optionalAdmin = roleRepository.findByName(RoleName.ROLE_ADMIN);
        if (optionalAdmin.isPresent()) {
            Role admin = optionalAdmin.get();

            // PRIVILEGES FOR USER MANAGEMENT
            if (optionalUsersModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(admin)
                        .module(optionalUsersModule.get())
                        .isCreatable(false)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR MEDIA MANAGEMENT
            if (optionalMediaModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(admin)
                        .module(optionalMediaModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR REPORTS MANAGEMENT
            if (optionalReportsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(admin)
                        .module(optionalReportsModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR PROJECTS MANAGEMENT
            if (optionalProjectsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(admin)
                        .module(optionalProjectsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR CLIENTS MANAGEMENT
            if (optionalClientsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(admin)
                        .module(optionalClientsModule.get())
                        .isCreatable(true)
                        .isReadable(true)
                        .isUpdatable(true)
                        .isDeletable(true)
                        .build();

                privilegeRepository.save(privilege);
            }
        }

        // PRIVILEGES FOR SUPERVISOR
        Optional<Role> optionalSupervisor = roleRepository.findByName(RoleName.ROLE_SUPERVISOR);
        if (optionalSupervisor.isPresent()) {
            Role supervisor = optionalSupervisor.get();

            // PRIVILEGES FOR USER MANAGEMENT
            if (optionalUsersModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(supervisor)
                        .module(optionalUsersModule.get())
                        .isCreatable(false)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR MEDIA MANAGEMENT
            if (optionalMediaModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(supervisor)
                        .module(optionalMediaModule.get())
                        .isCreatable(true)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR REPORTS MANAGEMENT
            if (optionalReportsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(supervisor)
                        .module(optionalReportsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR PROJECTS MANAGEMENT
            if (optionalProjectsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(supervisor)
                        .module(optionalProjectsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR CLIENTS MANAGEMENT
            if (optionalClientsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(supervisor)
                        .module(optionalClientsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }
        }

        // PRIVILEGES FOR USER
        Optional<Role> optionalUser = roleRepository.findByName(RoleName.ROLE_USER);
        if (optionalUser.isPresent()) {
            Role user = optionalUser.get();

            // PRIVILEGES FOR USER MANAGEMENT
            if (optionalUsersModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(user)
                        .module(optionalUsersModule.get())
                        .isCreatable(false)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR MEDIA MANAGEMENT
            if (optionalMediaModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(user)
                        .module(optionalMediaModule.get())
                        .isCreatable(false)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR REPORTS MANAGEMENT
            if (optionalReportsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(user)
                        .module(optionalReportsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR PROJECTS MANAGEMENT
            if (optionalProjectsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(user)
                        .module(optionalProjectsModule.get())
                        .isCreatable(false)
                        .isReadable(true)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }

            // PRIVILEGES FOR CLIENTS MANAGEMENT
            if (optionalClientsModule.isPresent()) {
                Privilege privilege = Privilege
                        .builder()
                        .role(user)
                        .module(optionalClientsModule.get())
                        .isCreatable(false)
                        .isReadable(false)
                        .isUpdatable(false)
                        .isDeletable(false)
                        .build();

                privilegeRepository.save(privilege);
            }
        }
    }

    private void initializeUsers(RoleRepository roleRepository,
                                 UserRepository userRepository,
                                 PasswordEncoder passwordEncoder) {
        // Get all available roles
        Role superUserRole = roleRepository.findByName(RoleName.ROLE_SUPERUSER)
                .orElseThrow(() -> new RuntimeException("Super user role not found"));
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Admin role not found"));
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("User role not found"));
        Role supervisorRole = roleRepository.findByName(RoleName.ROLE_SUPERVISOR)
                .orElseThrow(() -> new RuntimeException("Supervisor role not found"));

        // Create superuser users
        List<User> superUsers = Arrays.asList(
                createUser(
                    "Rocher",
                    "Auscultacion",
                    "Ingenieria",
                    "rocher.auscultacion@rocher.cloud",
                    "+529999999999",
                    "rocher.auscultacion",
                    "SuperUser@123",
                    superUserRole, State.ACTIVE, passwordEncoder),
                createUser(
                    "José Luis",
                    "Rocher",
                    "Pérez",
                    "jlrocher@rocheringenieria.com",
                    "+529999999998",
                    "joseluis.rocher.auscultacion",
                    "joseluis.perez@rocher",
                    superUserRole, State.ACTIVE, passwordEncoder),
                createUser(
                    "Claudia",
                    "San Román",
                    "",
                    "csanroman@rocheringenieria.com",
                    "+529999999998",
                    "claudia.rocher.auscultacion",
                    "claudias.s.romnan@rocher",
                    superUserRole, State.ACTIVE, passwordEncoder),
                createUser(
                    "Sandy Mayra",
                    "Hernández",
                    "Salgado",
                    "sandy@rocheringenieria.com",
                    "+529999999998",
                    "sandy.rocher.auscultacion",
                    "sandy.mayra.salgado@rocher",
                    superUserRole, State.ACTIVE, passwordEncoder)
        );

        // Create admin users
        List<User> adminUsers = Arrays.asList(
                createUser("Daniel", "Kennedy", "Garcia", "daniel.kennedy@rocher.cloud",
                        "+525555555555", "daniel.kennedy", "Admin@123", adminRole, State.ACTIVE, passwordEncoder),
                createUser("Sarah", "Johnson", "Smith", "sarah.johnson@rocher.cloud",
                        "+525555550101", "sarah.johnson", "Admin@456", adminRole, State.ACTIVE, passwordEncoder)
        );

        // Create supervisor users
        List<User> supervisorUsers = Arrays.asList(
                createUser("Alex", "Matos", "Salazar", "alex.matos@rocher.cloud",
                        "+527777777777", "alex.matos", "Super@123", supervisorRole, State.ACTIVE, passwordEncoder),
                createUser("Michael", "Brown", "Wilson", "michael.brown@rocher.cloud",
                        "+527777770202", "michael.brown", "Super@456", supervisorRole, State.BLOCKED, passwordEncoder),
                createUser("Emily", "Davis", "Taylor", "emily.davis@rocher.cloud",
                        "+527777770303", "emily.davis", "Super@789", supervisorRole, State.INACTIVE, passwordEncoder)
        );

        // Create regular users with varied states
        List<User> regularUsers = Arrays.asList(
                createUser("Andrea", "Borges", "Monsreal", "andrea.monsreal@rocher.cloud",
                        "+526666666666", "andrea.monsreal", "User@123", userRole, State.ACTIVE, passwordEncoder),
                createUser("John", "Williams", "Jones", "john.williams@rocher.cloud",
                        "+526666660101", "john.williams", "User@456", userRole, State.ACTIVE, passwordEncoder),
                createUser("Jessica", "Miller", "Anderson", "jessica.miller@rocher.cloud",
                        "+526666660202", "jessica.miller", "User@789", userRole, State.ACTIVE, passwordEncoder),
                createUser("David", "Martinez", "Garcia", "david.martinez@rocher.cloud",
                        "+526666660303", "david.martinez", "User@012", userRole, State.INACTIVE, passwordEncoder),
                createUser("Jennifer", "Rodriguez", "Hernandez", "jennifer.rodriguez@rocher.cloud",
                        "+526666660404", "jennifer.rodriguez", "User@345", userRole, State.BLOCKED, passwordEncoder),
                createUser("Robert", "Lopez", "Gonzalez", "robert.lopez@rocher.cloud",
                        "+526666660505", "robert.lopez", "User@678", userRole, State.ACTIVE, passwordEncoder),
                createUser("Maria", "Gomez", "Perez", "maria.gomez@rocher.cloud",
                        "+526666660606", "maria.gomez", "User@901", userRole, State.INACTIVE, passwordEncoder),
                createUser("James", "Lee", "Kim", "james.lee@rocher.cloud",
                        "+526666660707", "james.lee", "User@234", userRole, State.ACTIVE, passwordEncoder),
                createUser("Linda", "Nguyen", "Tran", "linda.nguyen@rocher.cloud",
                        "+526666660808", "linda.nguyen", "User@567", userRole, State.BLOCKED, passwordEncoder),
                createUser("Thomas", "Chen", "Wang", "thomas.chen@rocher.cloud",
                        "+526666660909", "thomas.chen", "User@890", userRole, State.ACTIVE, passwordEncoder),
                createUser("Patricia", "Wilson", "Moore", "patricia.wilson@rocher.cloud",
                        "+526666661010", "patricia.wilson", "User@113", userRole, State.INACTIVE, passwordEncoder),
                createUser("Christopher", "Taylor", "Thomas", "christopher.taylor@rocher.cloud",
                        "+526666661111", "christopher.taylor", "User@246", userRole, State.ACTIVE, passwordEncoder),
                createUser("Elizabeth", "Anderson", "Jackson", "elizabeth.anderson@rocher.cloud",
                        "+526666661212", "elizabeth.anderson", "User@359", userRole, State.BLOCKED, passwordEncoder),
                createUser("Matthew", "White", "Harris", "matthew.white@rocher.cloud",
                        "+526666661313", "matthew.white", "User@482", userRole, State.ACTIVE, passwordEncoder),
                createUser("Amanda", "Martin", "Thompson", "amanda.martin@rocher.cloud",
                        "+526666661414", "amanda.martin", "User@505", userRole, State.INACTIVE, passwordEncoder)
        );

        // Save all users
        userRepository.saveAll(superUsers);
        userRepository.saveAll(adminUsers);
        userRepository.saveAll(supervisorUsers);
        userRepository.saveAll(regularUsers);
    }

    private User createUser(String firstName, String paternalLastName, String maternalLastName,
                            String email, String phone, String username, String password,
                            Role role, State state, PasswordEncoder passwordEncoder) {
        return User.builder()
                .firstName(firstName)
                .paternalLastName(paternalLastName)
                .maternalLastName(maternalLastName)
                .email(email)
                .phone(phone)
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .state(state)
                .build();
    }

//    private void initializeWkReport(WkReportRepository wkReportRepository, ProjectRepository projectRepository) {
//        Optional<Project> optionalProject = projectRepository.findById(1L);
//
//        if (optionalProject.isPresent()) {
//            Project project = optionalProject.get();
//            List<WkReport> dtos = Objects.requireNonNull(DataLookup.getAll("src/main/resources/coordenadas.txt")).stream().peek(wkReport -> wkReport.setProject(project)).toList();
//            wkReportRepository.saveAll(dtos);
//        }
//    }
}