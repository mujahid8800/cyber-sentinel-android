# CYBER SENTINEL

Free Android DNS protection starter app by BLACK CYBER SECURITY BANGLADESH TEAM.

## Current MVP scope
- Local Android VPN-based DNS filtering prototype.
- DNS queries are forwarded to AdGuard Family DNS (94.140.14.15).
- The resolver provides filtering according to its current policies.
- No account is required; this app does not intentionally store browsing history.

## Important limitations
- This is an experimental MVP, not a finished security product.
- DNS filtering cannot block every in-app ad. Apps using their own encrypted DNS or another VPN may bypass it.
- Phishing/malware protection depends on upstream resolver threat intelligence; no filter catches every threat.
- This prototype handles IPv4 UDP DNS only. TCP DNS, IPv6 DNS, local blocklist management, per-domain warning screens and block-count dashboard are not implemented.
- VPN packet handling has not yet been validated across Android devices. Do not distribute as a production security app until tested.

## Build
Open this project in Android Studio and build the app module. Minimum Android version: 8.0 (API 26).

## Privacy
DNS requests are forwarded to the configured DNS provider. That provider may process domain lookups under its own privacy policy. The app itself does not save domain history.
