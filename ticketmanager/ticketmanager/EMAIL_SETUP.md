# Email Configuration for Password Reset

## Setup Instructions

### 1. Mailtrap Configuration (Recommended for Development)

1. Go to [Mailtrap.io](https://mailtrap.io) and create a free account
2. Create a new inbox for testing
3. Copy the SMTP credentials from your inbox settings

### 2. Environment Variables

Set these environment variables or add them to your IDE run configuration:

```bash
# Mailtrap Configuration
MAIL_HOST=sandbox.smtp.mailtrap.io
MAIL_PORT=2525
MAIL_USERNAME=your-mailtrap-username
MAIL_PASSWORD=your-mailtrap-password

# Application Configuration
APP_BASE_URL=http://localhost:8080
EMAIL_ENABLED=true
```

### 3. Alternative: Mailpit (Local SMTP Server)

If you prefer a local SMTP server:

1. Install Mailpit: `npm install -g mailpit`
2. Start Mailpit: `mailpit`
3. Access the web interface at: http://localhost:8025
4. Configure:
   ```bash
   MAIL_HOST=localhost
   MAIL_PORT=1025
   MAIL_USERNAME=
   MAIL_PASSWORD=
   ```

### 4. Testing the Password Reset Flow

1. Start the application: `mvn spring-boot:run`
2. Go to: http://localhost:8080/forgot-password
3. Enter an existing user email (e.g., `admin@tm.local`)
4. Check your Mailtrap inbox or Mailpit interface
5. Click the reset link in the email
6. Set a new password

### 5. Demo Users

Use these existing demo users for testing:
- `admin@tm.local` (password: `admin`)
- `agent@tm.local` (password: `agent`)
- `user@tm.local` (password: `user`)

## Features

- ✅ Token-based password reset with 30-minute expiration
- ✅ Automatic invalidation of old tokens when requesting new ones
- ✅ Secure token generation using UUID
- ✅ Email templates with proper styling
- ✅ Fallback to console output when email is disabled
- ✅ Integration with existing authentication system
- ✅ Audit logging for security events

## Security Notes

- Tokens expire after 30 minutes
- Tokens are single-use (marked as used after successful reset)
- Old tokens are automatically invalidated when requesting new ones
- Passwords are hashed using BCrypt
- No sensitive information is logged

