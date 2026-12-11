**SmallLee ADB Toolkit** brings the most commonly used ADB (Android Debug Bridge) commands directly into
Android Studio as a menu under <b>Tools &gt; SmallLee ADB Toolkit</b>, so you never need to leave the IDE to run
shell commands.

<h2>Features</h2>

<h3>Devices</h3>
<ul>
  <li><b>List Connected Devices</b> — Show all devices and emulators currently attached via ADB</li>
  <li><b>Show Current App Package</b> — Detect the foreground app's package name and copy it to clipboard</li>
  <li><b>Reboot Device</b> — Reboot to normal, recovery, or bootloader mode</li>
</ul>

<h3>Application</h3>
<ul>
  <li><b>Install APK</b> — Pick an APK file from disk and install it on the selected device</li>
  <li><b>Uninstall App</b> — Enter a package name and uninstall it</li>
  <li><b>Clear App Data</b> — Run <code>adb shell pm clear &lt;package&gt;</code> to wipe app storage</li>
  <li><b>Reinstall Current App</b> — Auto-detect the foreground app, pull its APK, and reinstall it</li>
  <li><b>Uninstall Current App</b> — Auto-detect the foreground app and uninstall it with one click</li>
  <li><b>Clear Current App Data</b> — Auto-detect the foreground app and clear its data</li>
</ul>

<h3>Debugging</h3>
<ul>
  <li><b>Take Bug Report</b> — Run <code>adb bugreport</code> and save the output to a local file</li>
  <li><b>Set Debug App</b> — Run <code>adb shell am set-debug-app -w</code> so the app waits for a debugger on next launch</li>
  <li><b>Clear Debug App</b> — Remove the debug-app flag</li>
</ul>

<h3>Screen Capture</h3>
<ul>
  <li><b>Take Screenshot</b> — Capture the screen and save it as a PNG file</li>
  <li><b>Start Screen Recording</b> — Record the screen via <code>screenrecord</code>; stop via the notification action</li>
  <li><b>Dump UI Hierarchy</b> — Run <code>uiautomator dump</code> and save the XML node tree to a local file</li>
</ul>

<h3>Shell &amp; Server</h3>
<ul>
  <li><b>Show Top Activity</b> — Display the currently focused Activity</li>
  <li><b>Kill ADB Server</b> — Run <code>adb kill-server</code></li>
  <li><b>Restart ADB Server</b> — Run <code>adb kill-server &amp;&amp; adb start-server</code></li>
</ul>

<h2>Multi-device Support</h2>
<p>When more than one device or emulator is connected, a device chooser dialog appears automatically so you can target the right device every time.</p>

<h2>Requirements</h2>
<ul>
  <li>Android Studio Jellyfish (2023.3) or newer</li>
  <li>ADB must be available via <code>$ANDROID_HOME/platform-tools/adb</code> or on <code>PATH</code></li>
</ul>
