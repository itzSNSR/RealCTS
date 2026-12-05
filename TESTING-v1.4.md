# RealCTS 1.4 manual test record

Record model, firmware, Android and Google app versions, assistant, navigation mode, exact APK/variant, installation source, payment app versions and other enabled accessibility services. Keep personal identifiers, balances, PINs and payment screenshots out of reports. Record observed results separately for each app. A transfer or purchase is unnecessary for the initial compatibility check.

| Check | Procedure and expected observation | Result |
|---|---|---|
| Baseline | Before enabling RealCTS accessibility, open Google Pay and Paytm separately. Record the first screen or security message and whether you can reach your usual payment flow. | Pending |
| Consent and direct settings | Decline in-app consent. Attempt to enable RealCTS Search screen directly in Android. Verify it returns to off. Without accessibility try the tile or dashboard and record the native route and actual UI. | Pending |
| Assistant and long-press Home | Select Google as assistant and Automatic. Accept disclosure, enable Android accessibility and the panel shortcut. From a non-sensitive app, invoke the assistant gesture or hold on-screen Home. Record the Google panel, actual selection overlay, selected text and Back destination. Check default assistant afterward. | Pending |
| Accessibility enabled | Repeat the baseline for each payment app. Record exact warning or reachable screen. Also try with panel shortcut off but service still enabled. | Pending |
| Payment Mode | Turn it on from the dashboard. Open Android Accessibility and verify the RealCTS service is OFF. Try the tile, assistant gesture and app shortcut. RealCTS should not trigger. The ordinary Google assistant or OEM feature may still open. Repeat both payment-app checks individually. | Pending |
| Restore | Leave Payment Mode. Confirm the service stays off. Use Accessibility setup, decline once, then agree and manually enable the service. Repeat panel/Home and native text-selection tests. | Pending |
| Restart and interrupted work | Reboot with Payment Mode on and verify it stays on and accessibility off. Reboot after restoring and retest. Activate Payment Mode during a delayed trigger. Check for unwanted launches and repeated callbacks. | Pending |
| Existing modes | Exercise Automatic, active-Google VIS, CSHelper and SearchScreen on eligible devices. On the advanced test build separately exercise explicit VIS switching, interruption/recovery and optional CSService/module helper. Check the original assistant afterward and mark missing prerequisites as untested. | Pending |
| Battery and memory | On the same phone, compare equal idle periods and repeated invocations with accessibility off, on, and in Payment Mode. Record duration, screen state, Android battery stats and memory from Developer options if available. Note any persistent service or growing memory. | Pending |

Earlier Galaxy M21 and Vivo V2437 observations apply to v1.3. Banking compatibility, resource usage and all v1.4 device results require fresh manual evidence. [Earlier compatibility matrix](COMPATIBILITY.md)
