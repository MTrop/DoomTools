DoomMake
--------

### Changed for 0.41.2

* `Fixed` A loophole in "appending" to a Zip.


### Changed for 0.41.1

* `Fixed` PK3/PKE projects not building properly. (Issue #212)


### Changed for 0.41.0

* `Fixed` Zipping functions didn't obey the "compressed" flag.
* `Added` Host function `ZIPSET()`.
* `Added` Host function `ZIPZIPS()`.
* `Added` A PK3 project builder.
* `Added` A PKE project builder.
* `Added` Mountain utility git/hgignore entries for new projects.
* `Added` [GUI-Studio] Markdown preview pop-up item for Markdown files.
* `Changed` For `ZIPDIR()` and `ZIPSET()`: Regex will operate on file name, not path.
* `Changed` Host function `ZIPDIR()`: added recursing as optional.


### Changed for 0.40.0

* `Added` [GUI-Studio] Some better context menu choices for certain file types.
* `Added` New projects will detect if a palette change happened and will rebuild convert-able graphics. (Enh. #209)


### Changed for 0.39.0

* `Fixed` [GUI-Studio] Daemon threads get a chance to terminate gracefully on close.
* `Added` Auto-build now can take a target with args instead of just calling `make`.


### Changed for 0.38.0

* `Added` A way to output all of DoomMake's functions and scopes as JSON with the `--function-help-json` switch.
* `Added` [GUI-Studio] A Map Browser tab for quick-finding maps (Enh. #205).
* `Changed` [GUI-Studio] A slight change to pop-up menu layouts for single selected files.
* `Changed` [GUI-Studio] More efficient handling for file system changes and responses.


### Changed for 0.37.1

* `Fixed` Attempting to make an empty project will no longer cause a crash (Issue #198).


### Changed for 0.37.0

* `Fixed` Doing a `clean` on a new project when files are not deleted will result in an error condition and list the files not deleted.
* `Fixed` Running an `editor` target on a new project will now attempt to build the project before checking if things were built.


### Changed for 0.36.1

* `Fixed` [GUI-Studio] Opening the Texture Editor without a file no longer NPEs.


### Changed for 0.36.0

* `Fixed` WAD Exploder will explode texture projects missing a TEXTURE1 entry (looking at you, OTEX!).
* `Fixed` WAD Exploder will not output flats (or some other lump types) as TXT when it's known to be binary data (Issue #185).
* `Added` [GUI-Studio] Opening DEUTex texture files in Texture Editor (Enh. #181).
* `Added` [GUI-Studio] Output build log to an actual file (`build/build.log`) (Enh. #177).
* `Changed` [GUI-Studio] Scripts that start with "doommake-" are considered DoomMake scripts by default.
* `Changed` New projects will factor in the WADINFO and CREDITS file changes for rebuilding the release (Issue #184).
* `Changed` New projects will clean a build convert folder before it does conversion (Issue #187).


### Changed for 0.35.4

* `Changed` WAD Explosion errors are a little more informative.


### Changed for 0.35.3

* `Fixed` `doommake --list-templates` works again (Issue #174).
* `Changed` New DoomMake projects will check for changes to the flat/patch convert builds for building textures. (Issue #175).


### Changed for 0.35.2

* `Changed` New DoomMake projects will not delete the "Editor WAD" on rebuild as that has issues with UDB. (Issue #171).


### Changed for 0.35.1

* `Added` [GUI-Studio] Quotes were not escaped in commit messages to Git or Mercurial.
* `Added` [GUI-Studio] Added Texture Editor hooks, changed some menu options.


### Changed for 0.35.0

* `Added` [GUI] The ability to make DoomMake play a sound on successful or failed builds (Enh. #162).


### Changed for 0.34.3

* `Fixed` MAPINFO scanning functions will not mis-parse comma-separated numbers in certain locales.
* `Fixed` Preprocessor directives in comment blocks now will not get processed.


### Changed for 0.34.2

* `Fixed` Some functions that work on directories will error out if the directory cannot be read.


### Changed for 0.34.1

* `Fixed` Some projects setups would throw `BadPath` if palette directories did not exist in a project.
* `Changed` New projects will build and organize converted sounds into subdirectories, if laid out that way in source.


### Changed for 0.34.0

* `Added` [GUI-Studio] Added a line to log output when a DoomMake target is executed (for finding the start of a build).
* `Added` [GUI] Added the WAD Exploder as a GUI application.
* `FIxed` WAD Exploder is more tolerant of mismatched header namespaces.


### Changed for 0.33.0

* `Added` The `assets` module now adds directories for palettes and primary colormaps (and conversion) for new projects.
* `Added` The `assets` module now adds directories for ACS libraries for new projects.
* `Added` The textures modules will all add `src/wads/textures` directories to the project root for new projects.
* `Added` An `assets` template for Texture WAD projects (for texture projects that contain other assets).
* `Added` A way for users to explode a WAD into a new project scaffolding.


### Changed for 0.32.0

* `Fixed` [GUI-Studio] Better handling of automatic repository refreshes and project watching.
* `Fixed` [GUI-Studio] Better searching and initializing of project search function.
* `Changed` [GUI-Studio] Graphics Offsetter will use whatever is specified as an IWAD or a PLAYPAL lump in the project.


### Changed for 0.31.1

* `Fixed` DoomMake would create an empty `build` directory erroneously on unrelated functions.


### Changed for 0.31.0

* `Fixed` A comment in project PROPS.txt files that was misleading.
* `Added` Map host function `ISMAP()`.
* `Added` List host function `ISLIST()`.
* `Added` Buffer host function `ISBUFFER()`.
* `Added` Misc host functions: `ISBOOLEAN()` `ISINT()` `ISFLOAT()` `ISSTRING()`, `ISOBJECT()`.
* `Added` Math host functions: `ISNAN()` `ISINFINITE()`, `ISNUMERIC()`.
* `Added` Host function library `MapInfoFunctions`.
* `Added` DoomMake function `TOUCHFILE()`.


### Changed for 0.30.0

* `Added` `editor` target for building editor-friendly resource WADs (in new projects).


### Changed for 0.29.0

* `Fixed` Some function documentation wording.
* `Added` String host function `STRBYTES()`.
* `Added` String host function `STRENCODINGS()`.
* `Added` Digest host function `DIGESTALGORITHMS()`.
* `Added` Host function library `RandomFunctions`.


### Changed for 0.28.0

* `Fixed` [GUI-Studio] Fixed multi-line commit message logging.
* `Added` DoomMake function SEARCHDIR(...).
* `Added` DoomMake function HASHFILES(...).
* `Changed` New projects will now scan the assets WAD for MAPINFO data for texture extraction (after assets are assembled).
* `Changed` New projects will search for the PLAYPAL lump in src instead of in specific places.


### Changed for 0.27.1

* `Added` [GUI-Studio] Added DImgConv graphics offsetter to directory context menu.


### Changed for 0.27.0

* `Fixed` Updated Preprocessor - some directives were not ignored on false code blocks when they should have been.


### Changed for 0.26.2

* `Fixed` Fixed a typo in utility-created `doommake-lib.script` files.
* `Added` An output line for telling the user what IWAD it is grabbing textures from for `rebuildtextures` target (in new projects).


### Changed for 0.26.1

* `Fixed` Fixed a typo in utility-created `doommake.properties` files.


### Changed for 0.26.0

* `Added` DoomMake will check to see if it is already embedded in a project if `--embed` is used.
* `Added` Code in base projects for specifying a "library" IWAD file for CI builds.
* `Changed` New projects that convert assets and textures will build them into the project build directory, and merged from there.
* `Changed` Fixed documentation/comments in the created build scripts.


### Changed for 0.25.1

* `Fixed` [GUI-Studio] Fixed a potential NPE on the file watch service.
* `Fixed` [GUI-Studio] Fix WAD detection on opened files.
* `Fixed` [GUI-Studio] Studio will no longer try to open binary files as text.


### Changed for 0.25.0

* `Changed` Added Doom Builder autosave ignores to Git and Mercurial ignore files.


### Changed for 0.24.0

* `Added` COPYWITHREPLACE function added to DoomMake.


### Changed for 0.23.1

* `Fixed` Corrected an IOError message for reopening a zip file.
* `Fixed` Potential NPE in ZIPDIR function if the source directory did not exist.
* `Fixed` Problems when appending to an existing Zip in ZIPFILES/ZIPDIR.


### Changed for 0.23.0

* `Changed` [GUI-Studio] Auto-build output now appears in the main log. (Enhancement #102)


### Changed for 0.22.0

* `Fixed` [GUI] DoomMake did not output `TODO.md` in new projects.
* `Fixed` [GUI] "Do Nothing" option after project creation did not close the dialog (it *literally* did nothing).
* `Added` DoomMake now outputs property usage into the project with documentation. (Enhancement #94)


### Changed for 0.21.1

* `Changed` TOOL::DOOMFETCH documentation to reflect new parameters.


### Changed for 0.21.0

* `Added` TOOL::DOOMFETCH function.


### Changed for 0.20.1

* `Changed` [GUI-Studio] "Type unrecognized" on file open message: do not say "unrecognized" if we knew it was a WAD file.
* `Changed` [GUI-Studio] "Run DoomMake" menu entries to clarify function.


### Changed for 0.20.0

* `Fixed` [GUI] Repository managers attempted to call CMD on non-Windows OSes.
* `Fixed` [GUI] Opening a Terminal on macOS now works as intended.
* `Added` [GUI-Studio] Project search.


### Changed for 0.19.0

* `Added` A Texture WAD project type for new projects.


### Changed for 0.18.1

* `Fixed` [GUI] The Git repo manager did not pick up untracked changes.
* `Added` [GUI] The Beta version of the Mercurial repo manager.


### Changed for 0.18.0

* `Added` A "Studio" mode only runnable as a Desktop App.


### Changed for 0.17.0

* `Added` The `TOOL::WADTEX(...)` function was changed to support entry name override.
* `Added` The `TOOL::WSWANTBL(...)` function was changed to support source import.
* `Added` The `TOOL::WADMERGE(...)` function was changed to support alternate input charset encoding.
* `Added` The `TOOL::WADSCRIPT(...)` function was changed to support alternate input charset encoding.
* `Added` The `TOOL::DECOHACK(...)` function was changed to support alternate input charset encoding.
* `Added` Support for project-wide text encoding setting.
* `Changed` Default DECOHack source code output file was changed from `dehsrc.dh` to `decohack.dh`. More to the point.


### Changed for 0.16.0

* `Fixed` (GUI) GUI still checked for DoomMake on PATH in order to run. This was unnecessary. (Issue #69)
* `Added` The `TOOL::DECOHACK(...)` function was changed to support reading DECOHack source from STDIN.


### Changed for 0.15.0

* `Added` DoomMake Agent for listening for project changes. See help for more info!
* `Added` DoomMake GUI for individual projects and creating new ones.
* `Added` A `justrun` target for new projects using the `run` template to execute the project without building it.


### Changed for 0.14.0

* `Added` A switch for printing the targets for a project.
* `Changed` The conversion function in graphics conversions now looks for (and prioritizes) loose palette assets for source palettes (in asset global folder) (new projects).
* `Changed` Some WadMerge scripts for some templates to make use of the `FILECHARSUB` command for asset directory imports (new projects).


### Changed for 0.13.1

* `Fixed` The `texturewads` template added script lines that duped the extracted textures on export.


### Changed for 0.13.0

* `Added` `infiles` as a valid option field for `TOOL::DECOHACK`.
* `Changed` Improved HTML documentation output.
* `Changed` Single-patch texture generation added to the `textures` and `texturesboom` templates (new projects). (Enhancement #58)


### Changed for 0.12.0

* `Added` Some texture template types for Vanilla and Boom.
* `Changed` Template ordering and setup for other texture templates (new projects).
* `Changed` Some tweaks to default `.gitattributes` on Git template (new projects).
* `Changed` The project "TODO" list is now a Markdown file.
* `Changed` (Internal) Project Generator organization changes. (Issue #36)


### Changed for 0.11.0

* `Fixed` Some generated script documentation.
* `Changed` Attempting to reduce map textures without any texture WADs errors out (new projects).
* `Changed` Assets are now a separate template category.


### Changed for 0.10.0

* `Added` A patch source module for patches made in "not DECOHack".
* `Changed` `doClean()` will clean the build directory and distribution directories (new projects).
* `Changed` More informational output (new projects).


### Changed for 0.9.0

* `Added` `dsdhacked` as a valid DECOHack patch type.


### Changed for 0.8.0

* `Added` The ability to embed DoomMake into a project (`--embed` switch).


### Changed for 0.7.0

* `Added` The options for `TOOL::DOOMTOOLS`.
* `Added` Added including the DECOHack source in the result to DECOHack projects.
* `Added` A switch for dumping documentation as HTML. (Enhancement #45)
* `Fixed` Some tweaks to auto-detecting changes to projects.
* `Fixed` "Textures" template: Converting patches used the wrong default mode.
* `Changed` The options for `TOOL::DECOHACK` to include the source export.
* `Changed` Project TODO text file is now generated in uppercase: `TODO.txt`.
* `Changed` Repository "ignore" files changed slightly.


### Changed for 0.6.0

* `Added` HASHDIR() host function for detecting folder changes.
* `Added` Modules added for asset and texture auto-conversion of graphics and sound assets.
* `Added` The "--disassemble" switch. Not many people will use this.
* `Changed` New projects now auto-detect project changes on build.
* `Changed` The "TODO" list that gets printed at the end is now added to the project.


### Changed for 0.5.0

* `Added` Relocation of `src` directory via project property. (Enhancement #38)
* `Changed` The run module checks for default files generated and runs them automatically.


### Changed for 0.4.0

* `Added` A wizard during project creation.
* `Added` "TODOs" afterward when a project is made.
* `Added` A target for texture projects that can rebuild the TEXTUREx definition lists.


### Changed for 0.3.0

* `Added` All scripts can now make use of a global scope called `global`.


### Changed for 0.2.0

* `Added` Ability to invoke DImgConv.


### Changed for 0.1.1

* `Fixed` The `run` module did not write properly to the make script.
* `Fixed` Projects that are created without the init stubs do not try to append.
* `Added` Mercurial repository support (creates "ignore" file).


### Changed for 0.1.0

* Initial release.

