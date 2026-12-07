package elite.intel.mobilehud;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The PC's addresses a phone on the same network might reach, in the order a phone should try them.
 * <p>
 * A PC often has several: wired and Wi-Fi, a VPN, and the bridges Docker and virtual machines make. The QR code
 * carries all the plausible ones, best first, and the phone takes the first that answers. Bridges that only lead
 * into this PC's own virtual machines are left out, since no phone is ever on them.
 * <p>
 * IPv4 only. Every home network still gives a phone an IPv4 address, and an IPv6 one in the QR code only makes it
 * denser and gives the phone one more address to wait on (decided 2026-12-06). A phone still reads bracketed IPv6,
 * so it can come back if home networks change.
 */
final class LanAddresses {

    private static final Logger log = LogManager.getLogger(LanAddresses.class);

    /**
     * Interface name prefixes of bridges into this PC's own containers and virtual machines.
     */
    private static final Set<String> VIRTUAL_PREFIXES = Set.of("docker", "veth", "br-", "virbr", "vmnet", "vboxnet",
            "lxcbr", "lxdbr", "podman", "cni", "flannel", "vethernet");

    private LanAddresses() {
    }

    /**
     * One address of one network interface, as {@link #order} needs it.
     *
     * @param name        the interface's short name ({@code eth0}, {@code wlan0}, {@code docker0})
     * @param displayName its long name, which is where Windows says what it is ({@code vEthernet (WSL)})
     */
    record Candidate(String name, String displayName, InetAddress address) {
    }

    /**
     * The IPv4 addresses of this PC's interfaces that are up, best first, as text.
     */
    static List<String> find() {
        List<Candidate> candidates = new ArrayList<>();
        try {
            for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nic.isUp() || nic.isLoopback() || nic.isVirtual()) continue;
                for (InetAddress address : Collections.list(nic.getInetAddresses())) {
                    candidates.add(new Candidate(nic.getName(), nic.getDisplayName(), address));
                }
            }
        } catch (SocketException e) {
            log.warn("Could not list the network interfaces for the phone HUD: {}", e.getMessage());
        }
        return order(candidates);
    }

    /**
     * Private addresses first (a home network), wired before Wi-Fi, then the other IPv4 ones. IPv6, loopback,
     * link-local and the virtual bridges are dropped. Pure, so it can be tested without this PC's interfaces.
     * <p>
     * WHY wired first: a PC with both is usually on the cable for a reason, and a phone that tries the steadier
     * address first connects at once.
     */
    static List<String> order(List<Candidate> candidates) {
        return candidates.stream()
                .filter(c -> c.address() instanceof Inet4Address)
                .filter(c -> !c.address().isLoopbackAddress() && !c.address().isLinkLocalAddress())
                .filter(c -> !isVirtualBridge(c.name()) && !isVirtualBridge(c.displayName()))
                .sorted(Comparator.comparingInt(LanAddresses::rank))
                .map(c -> c.address().getHostAddress())
                .distinct()
                .toList();
    }

    private static boolean isVirtualBridge(String interfaceName) {
        if (interfaceName == null) return false;
        String name = interfaceName.toLowerCase(Locale.ROOT);
        return VIRTUAL_PREFIXES.stream().anyMatch(name::startsWith);
    }

    private static int rank(Candidate candidate) {
        if (!candidate.address().isSiteLocalAddress()) return 2;
        return isWireless(candidate) ? 1 : 0;
    }

    /**
     * Linux names Wi-Fi interfaces {@code wl...}; Windows says so in the display name.
     */
    private static boolean isWireless(Candidate candidate) {
        String name = candidate.name() == null ? "" : candidate.name().toLowerCase(Locale.ROOT);
        String display = candidate.displayName() == null ? "" : candidate.displayName().toLowerCase(Locale.ROOT);
        return name.startsWith("wl") || display.contains("wi-fi") || display.contains("wireless")
                || display.contains("wlan") || display.contains("802.11");
    }
}
