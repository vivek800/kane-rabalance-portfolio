package kane.rebalance.assig.notification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;
import java.io.File;

@Component
@Async
public class Email implements Notification {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void send(String to, String message) {

        try {
            
        	MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true);

            helper.setTo(to);
            helper.setSubject("Job Application");
            helper.setText(message);

           

            mailSender.send(mimeMessage);

        } catch (Exception e) {
            throw new RuntimeException("Email sending failed", e);
        }
    }
}
