package org.custom.extension.identity.authenticator.obtotp.connector;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.wso2.carbon.extension.identity.helper.FederatedAuthenticatorUtil;
import org.wso2.carbon.identity.application.authentication.framework.AuthenticatorFlowStatus;
import org.wso2.carbon.identity.application.authentication.framework.LocalApplicationAuthenticator;
import org.wso2.carbon.identity.application.authentication.framework.config.model.StepConfig;
import org.wso2.carbon.identity.application.authentication.framework.context.AuthenticationContext;
import org.wso2.carbon.identity.application.authentication.framework.exception.AuthenticationFailedException;
import org.wso2.carbon.identity.application.authentication.framework.exception.LogoutFailedException;
import org.wso2.carbon.identity.application.authentication.framework.model.AuthenticatedUser;
import org.wso2.carbon.identity.application.authenticator.totp.TOTPAuthenticator;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Authenticator of OBTOTP.
 */
public class OBTOTPAuthenticator extends TOTPAuthenticator {

    private static final Log log = LogFactory.getLog(OBTOTPAuthenticator.class);

    /**
     * This method is overridden to check additional condition like whether request is having ENABLE_TOTP as false
     *
     * @param request  Http servlet request
     * @param response Http servlet response
     * @param context  AuthenticationContext
     * @return AuthenticatorFlowStatus
     * @throws AuthenticationFailedException User tenant domain mismatch
     * @throws LogoutFailedException         Error while checking logout request
     */
    @Override
    public AuthenticatorFlowStatus process(HttpServletRequest request, HttpServletResponse response,
                                           AuthenticationContext context)
            throws AuthenticationFailedException, LogoutFailedException {

        if(StringUtils.isNotEmpty(request.getParameter(OBTOTPAuthenticatorConstants.ENABLE_TOTP)) &&
                !Boolean.parseBoolean(request.getParameter(OBTOTPAuthenticatorConstants.ENABLE_TOTP))){
            if (log.isDebugEnabled()) {
                log.debug("TOTP Onboarding Cancel flow initiated for user : "
                        +context.getLastAuthenticatedUser().getUserName());
            }
            skipTOTPSetup(context);
            return AuthenticatorFlowStatus.SUCCESS_COMPLETED;
        } else {
            return super.process(request, response, context);
        }
    }

    /**
     * Skip the TOTP Authenticator
     *
     */
    private void skipTOTPSetup(AuthenticationContext context) throws AuthenticationFailedException {

        if (log.isDebugEnabled()) {
            log.debug("Skipping TOTP Onboarding");
        }
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) context.getProperty
                (OBTOTPAuthenticatorConstants.AUTHENTICATED_USER);
        if(authenticatedUser == null){
            throw new AuthenticationFailedException("Authenticated user is null while skipping TOTP onboarding");
        }
        if (context.getSequenceConfig() == null || context.getSequenceConfig().getStepMap() == null) {
            throw new AuthenticationFailedException("Sequence configuration is not properly initialized");
        }

        StepConfig stepConfig = context.getSequenceConfig().getStepMap().get(context.getCurrentStep() - 1);
        if (stepConfig == null) {
            throw new AuthenticationFailedException("StepConfig is null for step: " + (context.getCurrentStep() - 1));
        }

        if (stepConfig.getAuthenticatedAutenticator().getApplicationAuthenticator() instanceof
                LocalApplicationAuthenticator) {
            if (log.isDebugEnabled()) {
                log.debug("Found local authenticator in previous step. Hence setting a local user");
            }
            FederatedAuthenticatorUtil.updateLocalAuthenticatedUserInStepConfig(context, authenticatedUser);
            context.setProperty(OBTOTPAuthenticatorConstants.AUTHENTICATION, OBTOTPAuthenticatorConstants.BASIC);
        } else {
            if (log.isDebugEnabled()) {
                log.debug("Found federated authenticator in previous step. Hence setting a local user");
            }
            FederatedAuthenticatorUtil.updateAuthenticatedUserInStepConfig(context, authenticatedUser);
            context.setProperty(OBTOTPAuthenticatorConstants.AUTHENTICATION, OBTOTPAuthenticatorConstants.FEDERETOR);
        }
    }

    /**
     * Get friendly name.
     *
     * @return Authenticator friendly name
     */
    @Override
    public String getFriendlyName() {
        return OBTOTPAuthenticatorConstants.AUTHENTICATOR_FRIENDLY_NAME;
    }

    /**
     * Get authenticator name.
     *
     * @return Authenticator name
     */
    @Override
    public String getName() {
        return OBTOTPAuthenticatorConstants.AUTHENTICATOR_NAME;
    }
}
