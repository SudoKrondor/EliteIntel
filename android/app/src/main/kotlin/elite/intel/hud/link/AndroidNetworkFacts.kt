package elite.intel.hud.link

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat
import java.net.Inet4Address

/**
 * Android 17's permission to reach devices on the local network. An app that targets 37 is refused the LAN without
 * it, and the refusal looks like a timeout, so it is checked before anything else is blamed.
 */
object LocalNetworkPermission {

    const val NAME = "android.permission.ACCESS_LOCAL_NETWORK"

    /** Android 17 is API level 37. */
    private const val SINCE_API = 37

    fun needed(): Boolean = Build.VERSION.SDK_INT >= SINCE_API

    fun granted(context: Context): Boolean =
        !needed() || ContextCompat.checkSelfPermission(context, NAME) == PackageManager.PERMISSION_GRANTED
}

/** What the phone can see of its own network, read when a connection has failed. */
fun readNetworkFacts(context: Context): NetworkFacts {
    val connectivity = context.getSystemService(ConnectivityManager::class.java)
    var onLocalNetwork = false
    val subnets = mutableListOf<Ipv4Subnet>()
    // WHY every network and not the active one: with a VPN up, the active network is the VPN, while the Wi-Fi under
    // it is still the way to the PC.
    @Suppress("DEPRECATION")
    for (network in connectivity.allNetworks) {
        val capabilities = connectivity.getNetworkCapabilities(network) ?: continue
        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        ) continue
        onLocalNetwork = true
        connectivity.getLinkProperties(network)?.linkAddresses?.forEach { link ->
            val address = link.address
            if (address is Inet4Address) subnets += Ipv4Subnet.of(address.address, link.prefixLength)
        }
    }
    return NetworkFacts(onLocalNetwork, LocalNetworkPermission.granted(context), subnets)
}

/**
 * The phone's side of `PhoneDiagnostics`: what it is and what network it is on now. Read when it says hello, so the
 * network is the one that got through.
 */
data class DeviceFacts(
    val model: String,
    val android: String,
    val sdk: Int,
    val screen: String,
    val network: List<String>,
    val localNetwork: Boolean,
)

fun readDeviceFacts(context: Context): DeviceFacts {
    val connectivity = context.getSystemService(ConnectivityManager::class.java)
    val kinds = sortedSetOf<String>()
    @Suppress("DEPRECATION")
    for (network in connectivity.allNetworks) {
        val capabilities = connectivity.getNetworkCapabilities(network) ?: continue
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) kinds += "wifi"
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) kinds += "ethernet"
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) kinds += "cellular"
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) kinds += "vpn"
    }
    val metrics = context.resources.displayMetrics
    return DeviceFacts(
        model = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
        android = Build.VERSION.RELEASE ?: "",
        sdk = Build.VERSION.SDK_INT,
        screen = "${metrics.widthPixels}x${metrics.heightPixels} ${metrics.densityDpi}dpi",
        network = kinds.toList(),
        localNetwork = LocalNetworkPermission.granted(context),
    )
}
