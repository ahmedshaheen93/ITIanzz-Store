package eg.gov.iti.jets.service.impl;

import eg.gov.iti.jets.model.ScratchCard;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.MailService;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MailServiceImpl implements MailService {
    private static final Logger logger = Logger.getLogger(MailServiceImpl.class.getName());
    private static MailServiceImpl instance;

    protected MailServiceImpl() {
    }

    // response card number
    @Override
    public boolean sendScratchCardMail(UserDto user, ScratchCard scratchCard, String baseUrl) {

        // Recipient's email ID needs to be mentioned.
        String to = user.getEmail();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("welcome our Dear " + user.getFirstName() + " " + user.getLastName() + "\n");
        stringBuilder.append("you have requested amount of money to be add to your balance \n");
        stringBuilder.append("as you send us a money using Bee service \n");
        stringBuilder.append("this link is valid for one time and will add amount of " + scratchCard.getCardAmount() + "$" + " \n");
        stringBuilder.append("to your account \n");
        String messageBody = baseUrl + "/scratchCard?number=" + scratchCard.getCardNumber();
        stringBuilder.append(messageBody);
        String subject = "you have a new scratchCard";
        try {
            return send(to, subject, stringBuilder.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public boolean sendPasswordResetMail(UserDto user, String resetLink) {
        String to = user.getEmail();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("welcome our Dear " + user.getFirstName() + " " + user.getLastName() + "\n");
        stringBuilder.append("you have requested a new password \n");
        stringBuilder.append("open this link within one hour to choose a new password \n");
        stringBuilder.append(resetLink + " \n");
        stringBuilder.append("if you did not request this, ignore this email; your password is unchanged \n");
        String subject = "Reset Password";
        try {
            return send(to, subject, stringBuilder.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static MailServiceImpl getInstance() {
        return instance = Objects.requireNonNullElseGet(instance, MailServiceImpl::new);
    }

    /** value of the environment variable, else the system property, else null */
    private static String setting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = System.getProperty(name);
        }
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    /**
     * Sends a plain text mail through the SMTP server configured with
     * ITI_STORE_SMTP_HOST, ITI_STORE_SMTP_PORT (default 587), ITI_STORE_SMTP_USER,
     * ITI_STORE_SMTP_PASSWORD, ITI_STORE_SMTP_STARTTLS (default true) and
     * ITI_STORE_MAIL_FROM (default: the SMTP user). Authentication is used only
     * when a user is set, so a local catcher such as Mailpit needs just the host.
     * <p>
     * Without ITI_STORE_SMTP_HOST the original setup is used: Yahoo SMTP with the
     * password read from ~/iti-store/credential.
     */
    private boolean send(String to, String subject, String msg) throws IOException {
        String host = setting("ITI_STORE_SMTP_HOST");
        String user = setting("ITI_STORE_SMTP_USER");
        String password = setting("ITI_STORE_SMTP_PASSWORD");
        String from = setting("ITI_STORE_MAIL_FROM");
        int port = 587;
        String portSetting = setting("ITI_STORE_SMTP_PORT");
        if (portSetting != null) {
            try {
                port = Integer.parseInt(portSetting);
            } catch (NumberFormatException e) {
                throw new IOException("ITI_STORE_SMTP_PORT is not a number: " + portSetting);
            }
        }
        boolean startTls = !"false".equalsIgnoreCase(setting("ITI_STORE_SMTP_STARTTLS"));

        if (host == null) {
            // legacy configuration
            host = "smtp.mail.yahoo.com";
            user = "ahmedshaheen93@yahoo.com";
            String credential = System.getProperty("user.home") + "/iti-store/credential";
            password = new String(Files.readAllBytes(Paths.get(credential))).trim();
        }
        if (from == null) {
            from = user;
        }
        if (from == null) {
            throw new IOException("set ITI_STORE_MAIL_FROM (or ITI_STORE_SMTP_USER) to send mail");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", String.valueOf(port));
        properties.put("mail.smtp.starttls.enable", String.valueOf(startTls));
        properties.put("mail.smtp.auth", String.valueOf(user != null));
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        if (port == 465) {
            // implicit TLS port
            properties.put("mail.smtp.ssl.enable", "true");
        }

        // a private session; Session.getDefaultInstance would share (and keep)
        // the first configuration for the whole JVM
        Session session = Session.getInstance(properties);
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            message.setSubject(subject, "UTF-8");
            message.setText(msg, "UTF-8");
            Transport transport = session.getTransport("smtp");
            try {
                if (user != null) {
                    transport.connect(host, port, user, password);
                } else {
                    transport.connect();
                }
                transport.sendMessage(message, message.getAllRecipients());
            } finally {
                transport.close();
            }
            logger.info("Sent \"" + subject + "\" mail through " + host + ":" + port);
            return true;
        } catch (MessagingException mex) {
            logger.log(Level.WARNING, "Could not send mail through " + host + ":" + port, mex);
        }
        return false;
    }
}
