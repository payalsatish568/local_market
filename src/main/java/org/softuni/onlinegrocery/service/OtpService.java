package org.softuni.onlinegrocery.service;



import javax.mail.MessagingException;

public interface OtpService {

    // Generate a random 6-digit OTP
    String generateOtp();

    // Send OTP email
    void sendOtpEmail(String email, String otpCode) throws MessagingException;

    // Save OTP to the database
    void saveOtp(String email, String otpCode);

    // Validate OTP
    boolean validateOtp(String email, String otpCode);
}
