package elite.intel.mobilehud;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.jmdns.JmDNS;
import javax.jmdns.ServiceInfo;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tells the network where the phone server is, over mDNS (DNS-SD service {@value #SERVICE_TYPE}), so a paired phone
 * finds the PC again when its address changed: a new DHCP lease, a new router. The phone knows it is the same PC by
 * the certificate fingerprint in the TXT record {@code f}, which it pinned at pairing; nothing else is trusted.
 * <p>
 * One responder per home subnet, on that subnet's best address (wired before Wi-Fi, as {@link LanAddresses} orders
 * them): a PC on the same network twice, by cable and by Wi-Fi, would otherwise answer twice under two names.
 * <p>
 * Starting and closing a responder blocks for a second or more (it probes and says goodbye), so all of it runs on its
 * own thread, never the caller's. A PC that cannot advertise is still reachable at the addresses in the QR code.
 */
final class MobileHudAdvertiser {

    private static final Logger log = LogManager.getLogger(MobileHudAdvertiser.class);

    static final String SERVICE_TYPE = "_eliteintel-hud._tcp.local.";

    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "mobile-hud-mdns");
        thread.setDaemon(true);
        return thread;
    });

    /** By the address each responder is bound to. Touched only on {@link #worker}. */
    private final Map<String, JmDNS> responders = new HashMap<>();

    private int port;
    private String fingerprint;
    private String pcName;

    /** The addresses answered on, for the support bundle, which reads it from another thread. */
    private volatile List<String> advertised = List.of();

    /** Starts advertising, or follows a change of address; the same addresses again change nothing. */
    void advertise(List<String> addresses, int port, String fingerprint, String pcName) {
        List<String> chosen = onePerSubnet(addresses);
        worker.execute(() -> apply(chosen, port, fingerprint, pcName));
    }

    /** Says goodbye on every subnet and stops. Returns at once; the goodbyes go out on the worker. */
    void stop() {
        worker.execute(() -> apply(List.of(), port, fingerprint, pcName));
    }

    private void apply(List<String> wanted, int newPort, String newFingerprint, String newName) {
        boolean sameService = newPort == port && newFingerprint != null && newFingerprint.equals(fingerprint)
                && newName != null && newName.equals(pcName);
        // A different port or certificate means every record is stale: start over on every subnet.
        for (String address : new ArrayList<>(responders.keySet())) {
            if (!sameService || !wanted.contains(address)) close(address);
        }
        port = newPort;
        fingerprint = newFingerprint;
        pcName = newName;
        for (String address : wanted) {
            if (!responders.containsKey(address)) open(address);
        }
        advertised = List.copyOf(responders.keySet());
    }

    /** The addresses a responder runs on now: those it could open, which may be fewer than it was asked for. */
    List<String> advertised() {
        return advertised;
    }

    private void open(String address) {
        try {
            JmDNS responder = JmDNS.create(InetAddress.getByName(address), hostName(pcName));
            responder.registerService(ServiceInfo.create(SERVICE_TYPE, pcName, port, 0, 0,
                    txt(fingerprint)));
            responders.put(address, responder);
            log.info("Phone HUD advertised on {}", address);
        } catch (IOException | RuntimeException e) {
            // Deliberate: discovery is a convenience; the phone still has the QR code's addresses.
            log.warn("Phone HUD could not advertise on {}: {}", address, e.toString());
        }
    }

    private void close(String address) {
        JmDNS responder = responders.remove(address);
        if (responder == null) return;
        try {
            responder.unregisterAllServices();
            responder.close();
        } catch (IOException | RuntimeException e) {
            log.warn("Phone HUD mDNS on {} did not close cleanly: {}", address, e.toString());
        }
    }

    /** The TXT record: the certificate's fingerprint, and the protocol version so a phone can tell before connecting. */
    static Map<String, String> txt(String fingerprint) {
        return Map.of("f", fingerprint, "v", String.valueOf(MobileHudMessages.VERSION));
    }

    /**
     * The IPv4 addresses to answer on, the first of each /24 in the order given. {@link LanAddresses} gives only IPv4
     * now; anything else is skipped here all the same.
     */
    static List<String> onePerSubnet(List<String> addresses) {
        Set<String> subnets = new LinkedHashSet<>();
        List<String> chosen = new ArrayList<>();
        for (String address : addresses) {
            if (address.startsWith("[")) continue;
            try {
                if (!(InetAddress.getByName(address) instanceof Inet4Address)) continue;
            } catch (UnknownHostException e) {
                continue;
            }
            String subnet = address.substring(0, address.lastIndexOf('.'));
            if (subnets.add(subnet)) chosen.add(address);
        }
        return chosen;
    }

    /** mDNS host names are one DNS label: letters, digits and hyphens. */
    static String hostName(String pcName) {
        String label = pcName == null ? "" : pcName.replaceAll("[^A-Za-z0-9-]", "-").replaceAll("^-+|-+$", "");
        if (label.isEmpty()) label = "elite-intel";
        return label.length() <= 63 ? label : label.substring(0, 63);
    }
}
