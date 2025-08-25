package medic_appointment_app.security;

import com.clinic.medic_appointment_app.model.Role;
import com.clinic.medic_appointment_app.user.UserDO;
import com.clinic.medic_appointment_app.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "error", required = false) String error,
                            org.springframework.ui.Model model) {
        if (logout != null) {
            model.addAttribute("message", "Te-ai deconectat cu succes!");
        }
        if (error != null) {
            model.addAttribute("error", "Date de autentificare invalide!");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register-form")
    public String registerForm(@RequestParam String firstName,
                               @RequestParam String lastName,
                               @RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               RedirectAttributes redirectAttributes) {
        try {
            UserDO user = UserDO.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .role(Role.PATIENT)
                    .build();
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("success", "Cont creat cu succes! Te poți loga.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "A apărut o eroare la înregistrare.");
            return "redirect:/auth/register";
        }
    }

    @PostMapping("/register")
    @ResponseBody
    public String registerApi(@RequestBody RegisterRequest request) {
        UserDO user = UserDO.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();
        userService.createUser(user);
        return "User registered successfully!";
    }

    @PostMapping("/login")
    @ResponseBody
    public AuthResponse loginApi(@RequestBody AuthRequest request) {
        UserDO user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token);
    }
}