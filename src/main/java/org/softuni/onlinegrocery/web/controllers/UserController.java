package org.softuni.onlinegrocery.web.controllers;

import org.modelmapper.ModelMapper;
import org.softuni.onlinegrocery.domain.models.binding.UserRegisterBindingModel;
import org.softuni.onlinegrocery.domain.models.service.UserServiceModel;
import org.softuni.onlinegrocery.domain.models.view.UsersViewModel;
import org.softuni.onlinegrocery.service.OtpService;
import org.softuni.onlinegrocery.service.UserService;
import org.softuni.onlinegrocery.web.annotations.PageTitle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import javax.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import static org.softuni.onlinegrocery.util.constants.AppConstants.*;

@Controller
public class UserController extends BaseController {

    private final UserService userService;
    private final OtpService otpService;
    private final ModelMapper modelMapper;

    @Autowired
    public UserController(UserService userService, OtpService otpService, ModelMapper modelMapper) {
        this.userService = userService;
        this.otpService = otpService;
        this.modelMapper = modelMapper;
    }

    // Render the registration page
    @GetMapping("/register")
    @PreAuthorize("isAnonymous()")
    @PageTitle(REGISTER)
    public ModelAndView renderRegister(@ModelAttribute(name = MODEL) UserRegisterBindingModel model,
                                       ModelAndView modelAndView) {
        modelAndView.addObject(MODEL, model);
        return view("register", modelAndView);
    }

    // Handle registration and OTP generation
    @PostMapping("/register")
    public ModelAndView register(@Valid @ModelAttribute(name = MODEL) UserRegisterBindingModel model,
                                 BindingResult bindingResult, ModelAndView modelAndView) {
        if (!model.getPassword().equals(model.getConfirmPassword()) || bindingResult.hasErrors()) {
            modelAndView.addObject(MODEL, model);
            return view("register", modelAndView);
        }

        UserServiceModel userServiceModel = this.modelMapper.map(model, UserServiceModel.class);
        if (this.userService.register(userServiceModel) == null) {
            modelAndView.addObject(MODEL, model);
            return view("register", modelAndView);
        }

        // Generate OTP and send to user email
        String otpCode = otpService.generateOtp();
        try {
            otpService.sendOtpEmail(userServiceModel.getEmail(), otpCode);
        } catch (MessagingException e) {
            e.printStackTrace();
            modelAndView.addObject("error", "Failed to send OTP. Please try again.");
            return view("register", modelAndView);
        }

        // Redirect to OTP verification page
        modelAndView.addObject("email", userServiceModel.getEmail());
        return redirect("/verify-otp");
    }

    // Render the login page
    @GetMapping("/login")
    @PreAuthorize("isAnonymous()")
    @PageTitle(LOGIN)
    public ModelAndView login(@RequestParam(required = false) String error, ModelAndView modelAndView) {
        if (error != null) {
            modelAndView.addObject(ERROR, "Invalid login credentials.");
        }
        return view("login", modelAndView);
    }

    // Render the OTP verification page
    @GetMapping("/verify-otp")
    @PreAuthorize("isAnonymous()")
    public ModelAndView renderOtpVerification(ModelAndView modelAndView) {
        return view("verify-otp", modelAndView);
    }

    // Handle OTP verification
    @PostMapping("/verify-otp")
    public ModelAndView verifyOtp(@RequestParam("otp") String otpCode,
                                  @RequestParam("email") String email, ModelAndView modelAndView) {
        if (otpService.validateOtp(email, otpCode)) {
            return redirect("/login");
        } else {
            modelAndView.addObject("error", "Invalid OTP. Please try again.");
            return view("verify-otp", modelAndView);
        }
    }

    // Render profile page
    @GetMapping("/user/profile/{username}")
    @PreAuthorize("isAuthenticated()")
    @PageTitle(USER_PROFILE)
    public ModelAndView renderProfilePageByUsername(@PathVariable("username") String username,
                                                    ModelAndView modelAndView) {
        UserServiceModel userServiceModel = this.userService.findByUsername(username);
        UsersViewModel usersViewModel = this.modelMapper.map(userServiceModel, UsersViewModel.class);
        modelAndView.addObject(VIEW_MODEL, usersViewModel);
        return view("profile", modelAndView);
    }

    // Update user role
    @PostMapping("/users/edit/role/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ModelAndView updateUserRole(@PathVariable("id") String id, String role, Principal principal) {
        UserServiceModel currentLoggedUser = this.userService.findByUsername(principal.getName());
        UserServiceModel targetUser = userService.findById(id);

        if (role == null || currentLoggedUser.getId().equals(id)) {
            return redirect("/user/profile/" + currentLoggedUser.getUsername());
        }

        try {
            this.userService.updateRole(id, role);
        } catch (IllegalArgumentException iae) {
            iae.printStackTrace();
        }
        return redirect("/user/profile/" + targetUser.getUsername());
    }

    // API to fetch all users
    @GetMapping("/admin/users")
    @ResponseBody
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<UsersViewModel> allUsers() {
        return this.userService.findAllUsers()
                .stream()
                .map(serviceModel -> this.modelMapper.map(serviceModel, UsersViewModel.class))
                .collect(Collectors.toList());
    }
}
