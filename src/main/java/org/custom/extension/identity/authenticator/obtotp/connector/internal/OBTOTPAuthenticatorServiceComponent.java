package org.custom.extension.identity.authenticator.obtotp.connector.internal;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.*;
import org.custom.extension.identity.authenticator.obtotp.connector.OBTOTPAuthenticator;
import org.wso2.carbon.identity.application.authentication.framework.ApplicationAuthenticator;
import org.wso2.carbon.user.core.service.RealmService;

@Component(
        name = "org.custom.extension.identity.authenticator.obtotp.connector.component",
        immediate = true
)
public class OBTOTPAuthenticatorServiceComponent {

    private static final Log LOG = LogFactory.getLog(OBTOTPAuthenticatorServiceComponent.class);
    private static RealmService realmService;

    @Activate
    protected void activate(ComponentContext ctxt) {
        try {
            OBTOTPAuthenticator authenticator = new OBTOTPAuthenticator();
            ctxt.getBundleContext().registerService(ApplicationAuthenticator.class.getName(), authenticator, null);
            LOG.info("OBTOTPAuthenticatorServiceComponent is activated");
        } catch (Throwable e) {
            LOG.error("OBTOTPAuthenticatorServiceComponent bundle activation failed." , e);
        }
    }

    @Deactivate
    protected void deactivate(ComponentContext ctxt) {
        LOG.info("OBTOTPAuthenticatorServiceComponent bundle is deactivated");
    }

    public static RealmService getRealmService() {
        return realmService;
    }

    @Reference(name = "realm.service",
            service = org.wso2.carbon.user.core.service.RealmService.class,
            cardinality = ReferenceCardinality.MANDATORY,
            policy = ReferencePolicy.DYNAMIC,
            unbind = "unsetRealmService")
    protected void setRealmService(RealmService realmService) {

        LOG.info("Setting the Realm Service");
        OBTOTPAuthenticatorServiceComponent.realmService = realmService;
    }

    protected void unsetRealmService(RealmService realmService) {

        LOG.debug("UnSetting the Realm Service");
        OBTOTPAuthenticatorServiceComponent.realmService = null;
    }
}
