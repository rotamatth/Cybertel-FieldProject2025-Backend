// package cybertel.fieldproject.backend.controllers;

// import cybertel.fieldproject.backend.DTOs.LoginRequest;
// import cybertel.fieldproject.backend.DTOs.LoginResponse;
// import cybertel.fieldproject.backend.services.AuthenticationService;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// @RestController
// @RequestMapping("/api/auth")
// public class AuthenticationController {

//     private final AuthenticationService authenticationService;

//     public AuthenticationController(AuthenticationService authenticationService) {
//         this.authenticationService = authenticationService;
//     }

//     @PostMapping("/login")
//     public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
//         LoginResponse response = authenticationService.login(request);
//         return response.success()
//                 ? ResponseEntity.ok(response)
//                 : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//     }
// }
