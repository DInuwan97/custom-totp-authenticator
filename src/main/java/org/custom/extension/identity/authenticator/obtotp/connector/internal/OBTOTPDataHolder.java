package org.custom.extension.identity.authenticator.obtotp.connector.internal;

import org.wso2.carbon.identity.event.services.IdentityEventService;
import org.wso2.carbon.identity.governance.IdentityGovernanceService;
import org.wso2.carbon.identity.handler.event.account.lock.service.AccountLockService;
import org.wso2.carbon.user.core.service.RealmService;
import org.wso2.carbon.utils.ConfigurationContextService;

public class OBTOTPDataHolder {

    private static OBTOTPDataHolder instance = new OBTOTPDataHolder();
    private RealmService realmService;
    private ConfigurationContextService configurationContextService;
    private IdentityEventService identityEventService;
    private AccountLockService accountLockService;
    private IdentityGovernanceService identityGovernanceService;

    /**
     * Returns the DataHolder instance.
     *
     * @return The DataHolder instance
     */
    public static OBTOTPDataHolder getInstance() {return instance;}

    /**
     * Returns the Realm service.
     *
     * @return Realm service
     */
    public RealmService getRealmService() {
        return realmService;
    }

    public void setRealmService(RealmService realmService) {
        this.realmService = realmService;
    }

    public ConfigurationContextService getConfigurationContextService() {
        return configurationContextService;
    }

    public void setConfigurationContextService(
            ConfigurationContextService configurationContextService) {
        this.configurationContextService = configurationContextService;
    }

    public IdentityEventService getIdentityEventService() {

        return identityEventService;
    }

    public void setIdentityEventService(IdentityEventService identityEventService) {

        this.identityEventService = identityEventService;
    }

    public IdentityGovernanceService getIdentityGovernanceService() {

        if (identityGovernanceService == null) {
            throw new RuntimeException("IdentityGovernanceService not available. Component is not started properly.");
        }
        return identityGovernanceService;
    }

    public void setIdentityGovernanceService(IdentityGovernanceService identityGovernanceService) {

        this.identityGovernanceService = identityGovernanceService;
    }

    /**
     * Get the AccountLock service.
     *
     * @return AccountLock service.
     */
    public AccountLockService getAccountLockService() {

        return accountLockService;
    }

    /**
     * Set the AccountLock service.
     *
     * @param accountLockService The AccountLock service.
     */
    public void setAccountLockService(AccountLockService accountLockService) {

        this.accountLockService = accountLockService;
    }
}
