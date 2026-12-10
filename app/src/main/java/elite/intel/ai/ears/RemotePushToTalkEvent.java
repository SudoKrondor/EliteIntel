package elite.intel.ai.ears;

/**
 * A push-to-talk button that is not on this PC - the phone HUD's - went down or up.
 * <p>
 * Its own event rather than a {@link elite.intel.devices.events.DeviceButtonEvent} from a made-up device: those are
 * read by BindForge and the input monitor too, which must never see a phone as a controller. Published on the
 * {@link elite.intel.eventbus.DeviceBus}, so {@link PushToTalkService} handles it on the same thread, and with the
 * same timing, as the controller and mouse buttons.
 *
 * @param held the button is down
 */
public record RemotePushToTalkEvent(boolean held) {
}
