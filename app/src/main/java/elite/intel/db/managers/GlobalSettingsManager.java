package elite.intel.db.managers;

import elite.intel.community.MassacreSetSharingChangedEvent;
import elite.intel.db.dao.GlobalSettingsDao;
import elite.intel.db.util.Database;
import elite.intel.eventbus.GameEventBus;

public class GlobalSettingsManager {
    private static volatile GlobalSettingsManager instance;

    private GlobalSettingsManager() {
        // Private constructor to prevent instantiation
    }

    public static GlobalSettingsManager getInstance() {
        if (instance == null) {
            synchronized (GlobalSettingsManager.class) {
                if (instance == null) {
                    instance = new GlobalSettingsManager();
                }
            }
        }
        return instance;
    }

    public void setAutoSpeedUpForFtl(boolean autoSpeedUpForFtl) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoSpeedUpForFtl(autoSpeedUpForFtl);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoSpeedUpForFtl() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoSpeedUpForFtl());
    }

    public void setAutoLightsForFtl(boolean autoLightsForFtl) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoLightsForFtl(autoLightsForFtl);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoLightsForFtl() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoLightsForFtl());
    }

    public void setAutoNightVisionOffForSrv(boolean autoNightVisionOffForSrv) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoNightVisionOff(autoNightVisionOffForSrv);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoNightVisionOff() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoNightVisionOff());
    }

    public void setAutoCargoScoopRetractForFtl(boolean autoCargoScoopRetractForFtl) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoCargoScoopRetractForFtl(autoCargoScoopRetractForFtl);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoCargoScoopRetractForFtl() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoCargoScoopRetractForFtl());
    }

    public void setAutoLandingGearUpForFtl(boolean autoLandingGearUpForFtl) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoLandingGearUpForFtl(autoLandingGearUpForFtl);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoLandingGearUpForFtl() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoLandingGearUpForFtl());
    }

    public void setAutoHardpointsRetractForFtl(boolean autoHardpointsRetractForFtl) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoHardpointsRetractForFtl(autoHardpointsRetractForFtl);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoHardpointsRetractForFtl() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoHardpointsRetractForFtl());
    }

    public void setAutoGearUpOnTakeOff(boolean autoGearUpOnTakeOff) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoGearUpOnTakeOff(autoGearUpOnTakeOff);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoGearUpOnTakeOff() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoGearUpOnTakeOff());
    }

    public void setAutoLightsOffForSrvDeployment(boolean autoLightsOffForSrvDeployment) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoLightsOffForSrvDeployment(autoLightsOffForSrvDeployment);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoLightsOffForSrvDeployment() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoLightsOffForSrvDeployment());
    }

    public void setAutoPlotNextNeutronJump(boolean autoPlotNextNeutronJump) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAutoPlotNextNeutronJump(autoPlotNextNeutronJump);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAutoPlotNextNeutronJump() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAutoPlotNextNeutronJump());
    }

    public void setAnnounceJumpRoute(boolean announceJumpRoute) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceJumpRoute(announceJumpRoute);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceJumpRoute() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceJumpRoute());
    }

    public void setAnnounceJumpTraffic(boolean announceJumpTraffic) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceJumpTraffic(announceJumpTraffic);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceJumpTraffic() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceJumpTraffic());
    }

    public void setAnnounceJumpDeaths(boolean announceJumpDeaths) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceJumpDeaths(announceJumpDeaths);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceJumpDeaths() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceJumpDeaths());
    }

    public void setAnnounceRemainingJumps(boolean announceRemainingJumps) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceRemainingJumps(announceRemainingJumps);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceRemainingJumps() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceRemainingJumps());
    }

    public void setAnnounceArrival(boolean announceArrival) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceArrival(announceArrival);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceArrival() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceArrival());
    }

    public void setAnnounceFuelAvailable(boolean announceFuelAvailable) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAnnounceFuelAvailable(announceFuelAvailable);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAnnounceFuelAvailable() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAnnounceFuelAvailable());
    }

    public void setAiRespondsToPirateScan(boolean aiRespondsToPirateScan) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAiRespondsToPirateScan(aiRespondsToPirateScan);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAiRespondsToPirateScan() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAiRespondsToPirateScan());
    }

    public void setAiBountyKillGloat(boolean aiBountyKillGloat) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setAiBountyKillGloat(aiBountyKillGloat);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getAiBountyKillGloat() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isAiBountyKillGloat());
    }

    /**
     * Turns sharing of massacre sets on or off, and tells the community sync so it uploads or withdraws the
     * report straight away.
     */
    public void setShareMassacreSets(boolean share) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setShareMassacreSets(share);
            dao.save(settings);
            return Void.TYPE;
        });
        GameEventBus.publish(new MassacreSetSharingChangedEvent(share));
    }

    public boolean getShareMassacreSets() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isShareMassacreSets());
    }

    /**
     * Whether the supercruise and hyperspace commands both press the game's Toggle Frame Shift Drive, leaving the
     * game to pick which of the two happens, rather than each pressing its own control. See {@code FsdControls}.
     */
    public void setUseFsdToggle(boolean useFsdToggle) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setUseFsdToggle(useFsdToggle);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getUseFsdToggle() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isUseFsdToggle());
    }

    public void setHudHideInMap(boolean hide) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setHudHideInMap(hide);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getHudHideInMap() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isHudHideInMap());
    }

    public void setHudHideInStationServices(boolean hide) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setHudHideInStationServices(hide);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getHudHideInStationServices() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isHudHideInStationServices());
    }

    public void setHudHideWhenGameUnfocused(boolean hide) {
        Database.withDao(GlobalSettingsDao.class, dao -> {
            GlobalSettingsDao.GlobalSettings settings = dao.get();
            settings.setHudHideWhenGameUnfocused(hide);
            dao.save(settings);
            return Void.TYPE;
        });
    }

    public boolean getHudHideWhenGameUnfocused() {
        return Database.withDao(GlobalSettingsDao.class, dao -> dao.get().isHudHideWhenGameUnfocused());
    }
}
