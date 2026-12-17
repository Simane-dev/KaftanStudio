package com.kaftanstudio.util;

import javax.net.ssl.SSLSocket;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class EmailService {
    private EmailService() {}

    public static void envoyerCode(String destinataire, String code) throws Exception {
        String user = System.getenv("KAFTAN_MAIL_USER");
        String password = System.getenv("KAFTAN_MAIL_PASSWORD");
        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                "Configuration e-mail absente. Définissez KAFTAN_MAIL_USER et KAFTAN_MAIL_PASSWORD."
            );
        }

        try (SSLSocket socket = (SSLSocket) SSLSocketFactoryHolder.factory()
                .createSocket("smtp.gmail.com", 465);
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8))) {

            expect(in, 220);
            command(out, in, "EHLO kaftanstudio.local", 250);
            command(out, in, "AUTH LOGIN", 334);
            command(out, in, Base64.getEncoder().encodeToString(user.getBytes(StandardCharsets.UTF_8)), 334);
            command(out, in, Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8)), 235);
            command(out, in, "MAIL FROM:<" + user + ">", 250);
            command(out, in, "RCPT TO:<" + destinataire + ">", 250);
            command(out, in, "DATA", 354);

            String subject = "Votre code de réinitialisation Kaftan Studio";
            String body = "Bonjour,\r\n\r\nVotre code de vérification est : " + code
                    + "\r\nIl expire dans 10 minutes. Si vous n'avez pas demandé ce code, ignorez ce message.\r\n\r\nKaftan Studio";
            out.write("From: Kaftan Studio <" + user + ">\r\n");
            out.write("To: <" + destinataire + ">\r\n");
            out.write("Subject: " + subject + "\r\n");
            out.write("MIME-Version: 1.0\r\n");
            out.write("Content-Type: text/plain; charset=UTF-8\r\n");
            out.write("\r\n" + body.replace("\n", "\r\n") + "\r\n.\r\n");
            out.flush();
            expect(in, 250);
            command(out, in, "QUIT", 221);
        }
    }

    private static void command(BufferedWriter out, BufferedReader in, String value, int expected)
            throws IOException {
        out.write(value + "\r\n");
        out.flush();
        expect(in, expected);
    }

    private static void expect(BufferedReader in, int expected) throws IOException {
        String line = in.readLine();
        if (line == null || line.length() < 3
                || Integer.parseInt(line.substring(0, 3)) != expected) {
            throw new IOException("Réponse du serveur e-mail inattendue : " + line);
        }
        while (line.length() > 3 && line.charAt(3) == '-') {
            line = in.readLine();
            if (line == null) throw new IOException("Réponse SMTP incomplète.");
        }
    }

    private static final class SSLSocketFactoryHolder {
        static javax.net.ssl.SSLSocketFactory factory() {
            return (javax.net.ssl.SSLSocketFactory) javax.net.ssl.SSLSocketFactory.getDefault();
        }
    }
}
