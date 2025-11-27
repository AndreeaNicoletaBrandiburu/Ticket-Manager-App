@echo off
echo Starting TicketManager with Mailtrap configuration...

set MAIL_HOST=sandbox.smtp.mailtrap.io
set MAIL_PORT=2525
set MAIL_USERNAME=ffd8cc510cc20c
set MAIL_PASSWORD=e79dd920285844
set EMAIL_ENABLED=true
set APP_BASE_URL=http://localhost:8080

echo.
echo Email configuration:
echo Host: %MAIL_HOST%
echo Port: %MAIL_PORT%
echo Username: %MAIL_USERNAME%
echo Password: [HIDDEN]
echo Email Enabled: %EMAIL_ENABLED%
echo.

mvn spring-boot:run
