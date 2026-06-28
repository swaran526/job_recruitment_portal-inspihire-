package in.inspihire.portal.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendInterviewMail(String toEmail,
                                  String candidateName,
                                  String jobTitle,
                                  String date,
                                  String time,
                                  String mode,
                                  String meetingLink) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Interview Scheduled - InspiHire");

        message.setText(
                "Hello " + candidateName + ",\n\n" +
                "Your interview has been scheduled successfully.\n\n" +
                "Job Role: " + jobTitle + "\n" +
                "Date: " + date + "\n" +
                "Time: " + time + "\n" +
                "Mode: " + mode + "\n" +
                "Meeting Link / Location: " + meetingLink + "\n\n" +
                "Please be available on time.\n\n" +
                "Regards,\n" +
                "InspiHire Recruitment Team"
        );

        mailSender.send(message);
    }
}