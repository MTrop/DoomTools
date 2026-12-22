WadTex
------

### Changed for 1.5.8

* `Added` [GUI-TextureEditor] Filter addable patches by name substring (Enh. #173).
* `Added` [GUI-TextureEditor] Patch column is resizable (Enh. #173).
* `Added` [GUI-TextureEditor] Viewpoint panning via middle mouse button (Enh. #173).


### Changed for 1.5.7

* `Fixed` [GUI-TextureEditor] Sometimes the first patch of a texture would not be "current", even if selected by default. (Issue #204)


### Changed for 1.5.6

* `Added` [GUI-TextureEditor] Patch copy/paste between textures (or same texture) (Enh. #173).
* `Added` [GUI-TextureEditor] Clicking on a patch in the texture canvas will select it (Enh. #173).
* `Added` [GUI-TextureEditor] Canvas export of texture (Enh. #173).


### Changed for 1.5.5

* `Added` [GUI-TextureEditor] Multi-patch selection (and clone).
* `Added` [GUI-TextureEditor] Multi-patch remove from texture.


### Changed for 1.5.4

* `Added` [GUI-TextureEditor] Add clone patch function (Enh. #173).
* `Added` [GUI-TextureEditor] Auto-select the most recently added patch on add (Enh. #173).
* `Added` [GUI-TextureEditor] Text editor view for texture information (Enh. #173).
* `Added` [GUI-TextureEditor] Other palette layout support for palette read (Enh. #173).
* `Added` [GUI-TextureEditor] Rename patch (Enh. #173).
* `Changed` [GUI-TextureEditor] Patch pixels outside texture area are faded (Enh. #173).


### Changed for 1.5.3

* `Added` [GUI-TextureEditor] Add copy texture function (Enh. #170).
* `Added` [GUI-TextureEditor] Add rename texture function (Enh. #170).
* `Added` [GUI-TextureEditor] Add multi-patch add (Enh. #170).
* `Added` [GUI-TextureEditor] Refresh commands for textures and patch lists (Enh. #170).
* `Added` [GUI-TextureEditor] Better save file handling.


### Changed for 1.5.2

* `Fixed` [GUI-TextureEditor] Patch previewer can now be zoomed with +, -, and mousewheel. (Enh. #166).
* `Fixed` [GUI-TextureEditor] Patch directories in a project are now searched recursively. (Enh. #167).
* `Fixed` [GUI-TextureEditor] Patches, when loaded are now coerced into viable patch names. (Issue #168).


### Changed for 1.5.1

* `Fixed` [GUI-TextureEditor] Added a patch previewer (Enh. #166).
* `Fixed` [GUI-TextureEditor] Added additional directory sources for patches in a project (Enh. #167).


### Changed for 1.5.0

* `Fixed` [GUI-TextureEditor] Added an interactive texture editor.
* `Fixed` [GUI] Fixed rare circumstances where a DEUTex file from WAD would not be fully imported.


### Changed for 1.4.1

* `Fixed` [GUI] Bring texture entry pattern to parity with patch (entry) names.


### Changed for 1.4.0

* `Fixed` PNAMES lumps with duplicate entries would have caused an exception on export.


### Changed for 1.3.1

* `Fixed` [GUI] Editor would error out on workspace load with no files open.


### Changed for 1.3.0

* `Fixed` Texture file export wasn't working. (Issue #86)


### Changed for 1.2.0

* `Added` The GUI version of WadTex.
* `Added` Entry name override for texture entry lump.


### Changed for 1.1.0

* `Fixed` Handling of PNAMES for multiple TEXTURE entry import.


### Changed for 1.0.0

* Initial Release.

