// package cybertel.fieldproject.backend.services;

// import cybertel.fieldproject.backend.DTOs.LoginRequest;
// import cybertel.fieldproject.backend.DTOs.LoginResponse;
// import cybertel.fieldproject.backend.entities.Admin;
// import cybertel.fieldproject.backend.entities.Customer;
// import cybertel.fieldproject.backend.entities.UserRole;
// import cybertel.fieldproject.backend.repository.AdminRepository;
// import cybertel.fieldproject.backend.repository.CustomerRepository;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// @Service
// public class AuthenticationService {

//     private final AdminRepository adminRepository;
//     private final CustomerRepository customerRepository;
//     private final PasswordEncoder passwordEncoder;

//     public AuthenticationService(AdminRepository adminRepository,
//                                  CustomerRepository customerRepository,
//                                  PasswordEncoder passwordEncoder) {
//         this.adminRepository = adminRepository;
//         this.customerRepository = customerRepository;
//         this.passwordEncoder = passwordEncoder;
//     }

//     public LoginResponse login(LoginRequest request) {
//         return adminRepository.findByContractNumber(request.contractNumber())
//                 .map(admin -> verifyPassword(admin, request.password(), UserRole.ADMIN))
//                 .orElseGet(() -> customerRepository.findByContractNumber(request.contractNumber())
//                         .map(customer -> verifyPassword(customer, request.password(), UserRole.CUSTOMER))
//                         .orElse(LoginResponse.failure("Invalid contract number or password")));
//     }

//     private LoginResponse verifyPassword(Admin admin, String rawPassword, UserRole role) {
//         return passwordsMatch(rawPassword, admin.getPassword())
//                 ? buildSuccess(admin.getContractNumber(), admin.getName(), admin.getSurname(), role)
//                 : LoginResponse.failure("Invalid contract number or password");
//     }

//     private LoginResponse verifyPassword(Customer customer, String rawPassword, UserRole role) {
//         return passwordsMatch(rawPassword, customer.getPassword())
//                 ? buildSuccess(customer.getContractNumber(), customer.getName(), customer.getSurname(), role)
//                 : LoginResponse.failure("Invalid contract number or password");
//     }

//     private LoginResponse buildSuccess(String contractNumber, String name, String surname, UserRole role) {
//         LoginResponse.UserSummary userSummary = new LoginResponse.UserSummary(contractNumber, name, surname, role);
//         return LoginResponse.success(userSummary);
//     }

//     private boolean passwordsMatch(String rawPassword, String storedPassword) {
//         if (storedPassword == null) {
//             return false;
//         }
//         if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
//             return passwordEncoder.matches(rawPassword, storedPassword);
//         }
//         return storedPassword.equals(rawPassword);
//     }
// }
