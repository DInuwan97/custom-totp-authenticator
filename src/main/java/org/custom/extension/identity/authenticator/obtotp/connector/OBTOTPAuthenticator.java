/*
 * Copyright (c) 2017, WSO2 Inc. (http://www.wso2.org) All Rights Reserved.
 *
 * WSO2 Inc. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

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
 * Authenticator of TOTP.
 *
 * @since 2.0.3
 */
public class OBTOTPAuthenticator extends TOTPAuthenticator {

    private static final long serialVersionUID = 2009231028659744926L;
    private static final Log log = LogFactory.getLog(OBTOTPAuthenticator.class);

    /**
     * Check whether token or action are in request.
     *
     * @param request The http servlet request
     * @return true, if token or action are not null
     */
    @Override
    public boolean canHandle(HttpServletRequest request) {
        String enableTOTP = request.getParameter(OBTOTPAuthenticatorConstants.ENABLE_TOTP);
        return (enableTOTP != null && enableTOTP.equals("false"));
    }

    /**
     * This method is overridden to check additional condition like whether request is having ENABLE_TOTP as false
     *
     * @param request  Http servlet request
     * @param response Http servlet response
     * @param context  AuthenticationContext
     * @return AuthenticatorFlowStatus
     * @throws AuthenticationFailedException User tenant domain mismatch
     */
    @Override
    public AuthenticatorFlowStatus process(HttpServletRequest request, HttpServletResponse response,
                                           AuthenticationContext context)
            throws AuthenticationFailedException, LogoutFailedException {

        if(StringUtils.isNotEmpty(request.getParameter(OBTOTPAuthenticatorConstants.ENABLE_TOTP))
                && request.getParameter(OBTOTPAuthenticatorConstants.ENABLE_TOTP).equals("false")){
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
    private void skipTOTPSetup(AuthenticationContext context){
        AuthenticatedUser authenticatedUser = (AuthenticatedUser)
                context.getProperty(OBTOTPAuthenticatorConstants.AUTHENTICATED_USER);
        if (log.isDebugEnabled()) {
            log.debug("Skipping TOTP Onboarding");
        }
        StepConfig stepConfig = context.getSequenceConfig().getStepMap().get(context.getCurrentStep() - 1);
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
