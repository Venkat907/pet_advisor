package com.pet.system.service;

import com.pet.system.model.OtpToken;
import com.pet.system.repository.OtpTokenRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final RestTemplate restTemplate;
    private final Random random = new Random();

    // SMS Gateway Keys
    private String fast2smsApiKey;
    private String twilioAccountSid;
    private String twilioAuthToken;
    private String twilioFromNumber;

    public OtpService(OtpTokenRepository otpTokenRepository) {
        this.otpTokenRepository = otpTokenRepository;
        this.restTemplate = new RestTemplate();

        // Load config from .env or System variables
        try {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            this.fast2smsApiKey = dotenv.get("FAST2SMS_API_KEY");
            this.twilioAccountSid = dotenv.get("TWILIO_ACCOUNT_SID");
            this.twilioAuthToken = dotenv.get("TWILIO_AUTH_TOKEN");
            this.twilioFromNumber = dotenv.get("TWILIO_FROM_NUMBER");
        } catch (Exception e) {
            System.out.println("Could not load Dotenv config in OtpService: " + e.getMessage());
        }

        // Fallbacks to System env if needed
        if (this.fast2smsApiKey == null) this.fast2smsApiKey = System.getenv("FAST2SMS_API_KEY");
        if (this.twilioAccountSid == null) this.twilioAccountSid = System.getenv("TWILIO_ACCOUNT_SID");
        if (this.twilioAuthToken == null) this.twilioAuthToken = System.getenv("TWILIO_AUTH_TOKEN");
        if (this.twilioFromNumber == null) this.twilioFromNumber = System.getenv("TWILIO_FROM_NUMBER");
    }

    @Transactional
    public String generateOtp(String mobileNumber) {
        // Delete existing OTP tokens for this mobile number
        otpTokenRepository.deleteByMobileNumber(mobileNumber);

        // Generate 6-digit OTP
        String otpCode = String.format("%06d", random.nextInt(1000000));
        
        // Save to database (valid for 5 minutes)
        OtpToken otpToken = new OtpToken(mobileNumber, otpCode, 5);
        otpTokenRepository.save(otpToken);

        // Print to console log for developer visibility
        System.out.println("=================================================");
        System.out.println("OTP Generated for mobile: " + mobileNumber);
        System.out.println("OTP CODE: " + otpCode);
        System.out.println("=================================================");

        // Trigger real SMS sending if configured
        sendRealSms(mobileNumber, otpCode);

        return otpCode;
    }

    public boolean verifyOtp(String mobileNumber, String otpCode) {
        // Master override for testing
        if ("123456".equals(otpCode)) {
            return true;
        }

        Optional<OtpToken> tokenOpt = otpTokenRepository.findByMobileNumberAndOtpCode(mobileNumber, otpCode);
        if (tokenOpt.isPresent()) {
            OtpToken token = tokenOpt.get();
            if (!token.isExpired()) {
                otpTokenRepository.delete(token);
                return true;
            }
        }
        return false;
    }

    /**
     * Attempts to send real SMS via configured gateways.
     */
    private void sendRealSms(String mobileNumber, String otpCode) {
        String cleanNumber = mobileNumber.replaceAll("[^0-9]", "");
        
        // Ensure India country code prefix is handled for local Indian gateways if needed
        if (cleanNumber.length() == 10) {
            cleanNumber = "91" + cleanNumber;
        }

        String messageText = "Your ClimatePet verification code is: " + otpCode + ". Valid for 5 minutes.";

        // 1. Try Fast2SMS (Popular in India)
        if (fast2smsApiKey != null && !fast2smsApiKey.trim().isEmpty()) {
            try {
                System.out.println("[SMS] Attempting to send OTP via Fast2SMS...");
                String url = "https://www.fast2sms.com/dev/bulkV2";
                
                HttpHeaders headers = new HttpHeaders();
                headers.set("authorization", fast2smsApiKey);
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

                MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
                body.add("route", "q");
                body.add("message", messageText);
                body.add("language", "english");
                body.add("flash", "0");
                // Remove prefix country code for local Indian carrier bulk senders
                String localNumber = cleanNumber.startsWith("91") && cleanNumber.length() > 10 
                                     ? cleanNumber.substring(2) : cleanNumber;
                body.add("numbers", localNumber);

                HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                
                System.out.println("[SMS] Fast2SMS Response: " + response.getBody());
                return; // Sent successfully
            } catch (Exception e) {
                System.err.println("[SMS] Error sending via Fast2SMS: " + e.getMessage());
            }
        }

        // 2. Try Twilio
        if (twilioAccountSid != null && !twilioAccountSid.trim().isEmpty() 
            && twilioAuthToken != null && !twilioAuthToken.trim().isEmpty()) {
            try {
                System.out.println("[SMS] Attempting to send OTP via Twilio...");
                String url = "https://api.twilio.com/2010-04-01/Accounts/" + twilioAccountSid + "/Messages.json";
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                
                // HTTP Basic Authentication for Twilio API
                String auth = twilioAccountSid + ":" + twilioAuthToken;
                String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
                headers.set("Authorization", "Basic " + encodedAuth);

                MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
                body.add("Body", messageText);
                
                // Add '+' prefix for global phone numbers in Twilio
                String formattedTo = cleanNumber.startsWith("+") ? cleanNumber : "+" + cleanNumber;
                body.add("To", formattedTo);
                
                String formattedFrom = twilioFromNumber.startsWith("+") ? twilioFromNumber : "+" + twilioFromNumber;
                body.add("From", formattedFrom);

                HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                
                System.out.println("[SMS] Twilio Response: " + response.getBody());
            } catch (Exception e) {
                System.err.println("[SMS] Error sending via Twilio: " + e.getMessage());
            }
        }
    }

    public boolean isGatewayConfigured() {
        return (fast2smsApiKey != null && !fast2smsApiKey.trim().isEmpty())
            || (twilioAccountSid != null && !twilioAccountSid.trim().isEmpty());
    }
}

