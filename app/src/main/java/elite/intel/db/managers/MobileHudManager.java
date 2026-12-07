package elite.intel.db.managers;

import elite.intel.db.dao.MobileHudDao;
import elite.intel.db.dao.MobileHudDao.Device;
import elite.intel.db.util.Database;

import java.util.List;
import java.util.Optional;

/**
 * The phone HUD's stored state: whether it is switched on, the PC's certificate, and the paired phones (see
 * {@link MobileHudDao}). Tokens are never stored, only their hashes - see {@code elite.intel.mobilehud.DeviceTokens}.
 */
public final class MobileHudManager {

    private static final MobileHudManager INSTANCE = new MobileHudManager();

    private MobileHudManager() {
    }

    public static MobileHudManager getInstance() {
        return INSTANCE;
    }

    public boolean isEnabled() {
        return Database.withDao(MobileHudDao.class, MobileHudDao::isEnabled);
    }

    public void setEnabled(boolean enabled) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.setEnabled(enabled);
            return null;
        });
    }

    /**
     * The PC's certificate and private key as a PKCS12 keystore, or empty before the switch was first turned on.
     */
    public Optional<byte[]> identity() {
        return Database.withDao(MobileHudDao.class, MobileHudDao::identity);
    }

    public void setIdentity(byte[] keystore) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.setIdentity(keystore);
            return null;
        });
    }

    /**
     * The paired phones, oldest first.
     */
    public List<Device> devices() {
        return Database.withDao(MobileHudDao.class, MobileHudDao::devices);
    }

    public Optional<Device> device(String tokenHash) {
        return Database.withDao(MobileHudDao.class, dao -> dao.device(tokenHash));
    }

    public void addDevice(String tokenHash, String name, long pairedAt) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.addDevice(tokenHash, name, pairedAt);
            return null;
        });
    }

    public void seen(String tokenHash, long seenAt) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.seen(tokenHash, seenAt);
            return null;
        });
    }

    /**
     * What a phone said about itself as it connected, as JSON, kept for the support bundle.
     */
    public void setDiagnostics(String tokenHash, String diagnostics) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.setDiagnostics(tokenHash, diagnostics);
            return null;
        });
    }

    public void forget(String tokenHash) {
        Database.withDao(MobileHudDao.class, dao -> {
            dao.forget(tokenHash);
            return null;
        });
    }
}
