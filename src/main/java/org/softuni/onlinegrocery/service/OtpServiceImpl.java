package org.softuni.onlinegrocery.service;

import org.softuni.onlinegrocery.service.OtpService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OtpServiceImpl implements OtpService {
    private final JavaMailSender mailSender; // Inject your mail sender bean
    private final Map<String, String> otpStorage = new HashMap<>(); // Temporary storage for OTPs

    public OtpServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    
    
    
    @Override
    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // Generates a random 6-digit number
        return String.valueOf(otp);
    }

    @Override
    public void sendOtpEmail(String email, String otpCode) throws MessagingException {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP code is: " + generateOtp());
        mailSender.send(message);
    }

    @Override
    public void saveOtp(String email, String otpCode) {
        otpStorage.put(email, otpCode); // Store OTP in a temporary map (consider using a database for production)
    }

    @Override
    public boolean validateOtp(String email, String otpCode) {
        String storedOtp = otpStorage.get(email);
        return storedOtp != null && storedOtp.equals(otpCode);
    }
}
