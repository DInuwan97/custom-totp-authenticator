This authenticator handles the cancel button on QR code scan page to redirect to the application 
while skipping the current authentication step as TOTP Authenticator.

Following configuration are required to add the deployment.toml file
```
[authentication.authenticator.obtotp]
name = "obtotp"
enable = true
[authentication.authenticator.obtotp.parameters]
AllowSendingVerificationCodeByEmail = true
encodingMethod="Base32"
timeStepSize="50"
windowSize="3"
authenticationMandatory=true
enrolUserInAuthenticationFlow=true
usecase="local"
secondaryUserstore="primary"
TOTPAuthenticationEndpointURL="totpauthenticationendpoint/totp.jsp"
TOTPAuthenticationEndpointErrorPage="totpauthenticationendpoint/totpError.jsp"
TOTPAuthenticationEndpointEnableTOTPPage="totpauthenticationendpoint/enableTOTP.jsp"
Issuer="WSO2"
UseCommonIssuer=true
redirectToMultiOptionPageOnFailure=false
EnableAccountLockingForFailedAttempts = true
showAuthFailureReason = true
showAuthFailureReasonOnLoginPage = true
```