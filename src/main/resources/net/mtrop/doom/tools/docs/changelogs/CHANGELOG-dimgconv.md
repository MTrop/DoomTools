DImgConv
--------

### Changed for 1.8.0

* `Added` Offsets export command-line option (Enh. #161).


### Changed for 1.7.2

* `Fixed` DImgConv will now skip known OS folder files like `Desktop.ini`/`thumbs.db` (Issue #186).


### Changed for 1.7.1

* `Added` [Offsetter] Accepts more palette types for reading (Enh. #173).


### Changed for 1.7.0

* `Added` [Offsetter] Import/export DIMGCONV graphic offsets (Enh. #161).


### Changed for 1.6.3

* `Fixed` DImgConv will error out on directories that it cannot read.


### Changed for 1.6.2

* `Added` [Offsetter] Import/export graphic offsets (Enh. #150).
* `Added` [Offsetter] Copy/paste graphic offsets (Enh. #150).
* `Changed` [Offsetter] Changed max zoom factor to up to 8x.


### Changed for 1.6.1

* `Fixed` [Offsetter] Resizing the window would not force a canvas redraw.
* `Fixed` [Offsetter] Switching directories with something selected could have resulted in an NPE.
* `Added` [Offsetter] HUD guide line for the status bar.
* `Added` [Offsetter] Auto-align and bulk-auto-align options (Enh. #150).
* `Added` [Offsetter] Offset Adjust and bulk-offset-adjust options (Enh. #150).
* `Added` [Offsetter] Sort by name and frame options (Enh. #150).
* `Added` [Offsetter] "Onion Skin" option for comparing previous frames (Enh. #150).


### Changed for 1.6.0

* `Fixed` Palette index 255 is considered for color matching again on Pictures. Error was in DoomStruct library.


### Changed for 1.5.2

* `Fixed` DIMGConv would not error out completely if a bad file was encountered.


### Changed for 1.5.1

* `Added` [GUI] A status bar and an auto-save switch.


### Changed for 1.5.0

* `Added` [GUI] A graphics offsetter for bulk offsetting a directory of patches. Accessible via GUI or in DoomMake Studio.


### Changed for 1.4.1

* `Fixed` Unrecognized image formats will no longer NullPointerException out.


### Changed for 1.4.0

* `Fixed` Palette index 255 was considered for color matching. This is incorrect on patches/graphics (but correct on flats).


### Changed for 1.3.2

* `Changed` Patches are not split at the first 128 pixels anymore.


### Changed for 1.3.1

* `Fixed` Tall patches not being exported/converted correctly.


### Changed for 1.3.0

* `Fixed` The recursive option now creates recursive directories properly. (Issue #100)
* `Fixed` [GUI] Some blank fields would NPE on workspace export.


### Changed for 1.2.0

* `Added` The GUI version of DImgConv.


### Changed for 1.1.0

* `Fixed` DImgConv would crash if no palette was provided but "palettes" default mode was set and a metadata file tried to change the mode for a file.


### Changed for 1.0.1

* `Fixed` DImgConv did not properly rename files to ".lmp" on convert if both source and destination were directories. (Issue #39)


### Changed for 1.0.0

* Initial Release.

