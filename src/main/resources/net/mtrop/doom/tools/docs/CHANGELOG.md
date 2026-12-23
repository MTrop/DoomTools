DoomTools
=========

This log is for tracking changes that may not be pertinent to the individual tools.


Changes
-------

- **2026-12-23** Updated DoomStruct to `2.24.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.24.0-RELEASE)

- **2026-12-23** Made Desktop Pane in the main window scrollable/pannable.
- **2026-12-22** Clustered together out and err stream outputs in process modals (Issue #169).

- **2026-12-15** Updated DoomStruct to `2.23.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.23.0-RELEASE)
- **2026-12-10** Migrated internal resources under the main package name.
- **2026-11-28** Made some GUI modals resizable (and stretching properly).

- **2026-11-14** Installer can now be installed for current user only.

- **2026-10-16** Made process modals cancellable.
- **2026-10-10** Updated RookScript to `1.20.1`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.20.1-RELEASE)
- **2026-10-06** Fixes to potential file separators in XDG paths.

- **2026-09-07** Made some tweaks to file save detection in file editors.

- **2026-08-22** ACTUALLY fix documentation folder finding via DOOMTOOLS_DOCPATH in the GUI (Issue #200).

- **2026-07-25** Fix documentation folder finding via DOOMTOOLS_DOCPATH in the GUI (Issue #189).

- **2026-07-17** Fix editor change detection.
- **2026-07-16** [GUI] File fields can be copied/cut from (bugfix).
- **2026-07-12** DoomTools will error out if it can't find the documentation folder on open.

- **2026-07-11** Fix for optional DOOMTOOLS_DOCPATH envvar (Issue #183).

- **2026-07-11** DoomTools will recognize an optional DOOMTOOLS_DOCPATH envvar for locating where its documentation is stored (Issue #183).
- **2026-07-05** Added more editor themes.
- **2026-07-03** No more single-instance enforcement of the main GUI.
- **2026-07-03** All editors will detect changes outside of the editor and prompt the user to reload them.
- **2026-07-03** The ESCAPE key should close most, if not all modal dialogs (Enh. #180).

- **2026-06-14** Completion providers did not display templates with convertible HTML entities properly.

- **2026-06-06** Setting paths fixed for Linux XDG environments. (Issue #172)

- **2026-05-10** Settings will now respect Linux XDG environments. (Enh. #164)
- **2026-05-10** DoomMake preference drop-downs did not set the correct value for success/failure sounds when opened (but does on change).

- **2026-05-09** Fixes for File fields and copy-pasting.

- **2026-03-26** Better detection for if DoomTools GUI is already running (uses temp file channels instead of socket ports).
- **2026-03-07** Fixed preprocessors causing StackOverflowErrors by not catching recursive macro loops.
- **2026-03-01** Updated DoomStruct to `2.22.2`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.22.2-RELEASE)

- **2026-02-19** Updated RookScript to `1.19.0`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.19.0-RELEASE)

- **2026-02-11** Updated RookScript to `1.18.0`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.18.0-RELEASE)
- **2026-02-11** Updated DoomStruct to `2.22.1`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.22.1-RELEASE)

- **2026-02-07** Updated RookScript to `1.17.3`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.17.3-RELEASE)

- **2026-02-01** Updated DoomStruct to `2.22.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.22.0-RELEASE)

- **2026-01-15** Added more FlatLaf Themes.

- **2026-01-11** Updated DoomStruct to `2.21.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.21.0-RELEASE)
- **2025-12-26** [GUI] Fixed a setting modal title for selecting a directory.
- **2025-12-26** [GUI] Added extra themes.
- **2025-12-26** Updated Flatlaf to `3.7`.
- **2025-12-22** Refined shell scripts for DoomTools.
- **2025-12-22** [GUI] Added detecting for whether or not a Java Environment is headless.

- **2025-12-07** Updated RookScript to `1.17.1`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.17.1-RELEASE)

- **2025-08-31** File path input fields accept data from clipboard as well as drag-and-drop.

- **2025-08-13** The updater now reads GZIP'ed responses.

- **2025-08-02** [GUI] Fixed a bug in Rookscript-related script auto-complete auto-activation (WadScript, DoomMake).

- **2025-08-01** [GUI] Find/Replace fields do not auto-trim.
- **2025-08-01** [GUI] Made auto-complete smarter. (Issue #136).
- **2025-08-01** [GUI] Fixed auto-complete auto-activation not occurring (Issue #135).
- **2025-08-01** Updated DoomStruct to `2.19.5`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.19.5-RELEASE)
- **2025-07-31** Updated AutoComplete to `3.3.2`. [Changes here.](https://github.com/bobbylight/AutoComplete/releases/tag/3.3.2)
- **2025-07-31** Updated RSyntaxTextArea to `3.6.0`. [Changes here.](https://github.com/bobbylight/RSyntaxTextArea/releases/tag/3.6.0)

- **2025-07-30** Updated RookScript to `1.17.0`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.17.0-RELEASE)

- **2025-07-27** Updated RookScript to `1.16.1`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.16.1-RELEASE)

- **2025-07-26** Updated RookScript to `1.16.0`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.16.0-RELEASE)

- **2025-07-24** Updated DoomStruct to `2.19.3`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.19.3-RELEASE)

- **2025-07-21** Fixed error code propagation for PowerShell users.
- **2025-07-20** [GUI] Text Transformation shortcuts added to editors.

- **2025-07-15** [GUI] You can now set the default folder for file path browsing, if other apps do not.

- **2025-04-26** Updated JSON to `1.4.1`. [Changes here.](https://github.com/BlackRookSoftware/JSON/releases/tag/1.4.1-RELEASE)
- **2025-04-25** Moved `DECOHack Constants.txt`to Docs.
- **2025-04-25** Added `--update-docs` switch to DoomTools.

- **2025-02-18** Updated DoomStruct to `2.18.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.18.0-RELEASE)

- **2025-02-16** Updated RookScript to `1.15.1`. [Changes here.](https://github.com/BlackRookSoftware/RookScript/releases/tag/1.15.1-RELEASE)

- **2025-01-25** Added additional helpful info to DoomTools switches.

- **2024-10-19** Added `--java` switch to DoomTools (and About Java dialog to GUI).

- **2024-10-03** Updated DoomStruct to `2.17.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.17.0-RELEASE)

- **2024-09-05** Updated DoomStruct to `2.16.0`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.16.0-RELEASE)

- **2024-05-19** Updated DoomStruct to `2.15.8`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.8-RELEASE)

- **2024-03-12** Updated DoomStruct to `2.15.6`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.6-RELEASE)

- **2024-02-19** Updated DoomStruct to `2.15.5`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.5-RELEASE)

- **2024-02-13** Updated DoomStruct to `2.15.4`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.4-RELEASE)

- **2024-01-05** Added an uncaught exception modal.

- **2023-12-31** Increased maximum memory allocation for shell scripts to 4 GB.

- **2023-11-22** Made all file-browse fields drag-and-drop with files/strings.
- **2023-11-22** Updated DoomStruct to `2.15.3`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.3-RELEASE)
- **2023-11-22** Updated DoomStruct to `2.15.2`. [Changes here.](https://github.com/MTrop/DoomStruct/releases/tag/2.15.2-RELEASE)

- **2023-11-19** Editors will now load file contents from disk on workspace load if the file contents are newer than what's in the buffer. (Correction #108)
- **2023-11-19** Workspaces now remember the last directory used for saving. (Issue #107)

- **2023-11-18** The "About" dialog now has a button to copy all version numbers to the clipboard. (Enhancement #105)
- **2023-11-18** Applications will now ask the user to close to avoid accidental close. (Enhancement #106)

- **2023-01-25** Updated Black Rook JSON to `1.3.0`. [Changes here.](https://github.com/BlackRookSoftware/JSON/releases/tag/1.3.0-RELEASE)
- **2023-01-25** Updated AutoComplete to `3.3.1`. [Changes here.](https://github.com/bobbylight/AutoComplete/releases/tag/3.3.1)

- **2023-01-16** Changed WadMerge file filter to include TXT files.
- **2023-01-16** Changed WadScript file filter to include SCRIPT files.

- **2023-01-14** Updated RSyntaxTextArea to `3.3.2`. [Changes here.](https://github.com/bobbylight/RSyntaxTextArea/releases/tag/3.3.2)

- **2023-01-11** Updated RSyntaxTextArea to `3.3.1`. [Changes here.](https://github.com/bobbylight/RSyntaxTextArea/releases/tag/3.3.1)
- **2023-01-11** Categorized "other languages" in editors into alphabetical divisions.

- **2022-09-29** Updated RSyntaxTextArea and AutoComplete to `3.3.0`.

- **2022-08-23** New Folders get "new folder" names on directory trees.

- **2022-08-08** Markdown is rendered out in Help dialogs.

- **2022-08-04** Added `--changelog` switches to all utilities.
- **2022-08-01** Changed GUI to use top menu bar on OSX.

- **2022-07-27** Some GUI graphics cleanup and changes.

- **2022-07-18** Fixed syntax highlighting for strings on RookScript-based languages (WadScript, DoomMake).

- **2022-07-05** Imported the `jdk.charsets` module for the embedded JRE.
- **2022-07-04** Fixed a small updater display bug on command prompt.
- **2022-06-30** Updated RookScript to `1.15.0`. (Includer encoding).

- **2022-04-15** Changed DoomTools's update system to pull the JAR ZIP for the update.
- **2022-04-05** Updated DoomStruct to `2.14.2`. (Entry/Texture name fixes).

- **2022-03-14** GUI uses the FlatLaf Look and Feel.

- **2022-03-06** DoomTools has a GUI now!
- **2022-03-06** Cygwin pathing fixes (thanks, @dmcmahill).

- **2022-01-09** Rookscript updated to `1.14.1` (Fixes to LIST function).

- **2022-01-08** Ability to open the platform settings folder.
- **2022-01-08** DoomStruct updated to `2.14.1` (UDMF parser locale fix).
- **2022-01-08** Rookscript updated to `1.14.0` (Fixes to EXEC function).
