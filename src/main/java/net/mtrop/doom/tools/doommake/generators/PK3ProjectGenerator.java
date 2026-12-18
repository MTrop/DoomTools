/*******************************************************************************
 * Copyright (c) 2020-2024 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.doommake.generators;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import net.mtrop.doom.tools.doommake.ProjectGenerator;
import net.mtrop.doom.tools.doommake.ProjectModule;
import net.mtrop.doom.tools.doommake.ProjectModuleDescriptor;
import net.mtrop.doom.tools.doommake.ProjectTemplate;
import net.mtrop.doom.tools.doommake.ProjectTokenReplacer;
import net.mtrop.doom.tools.doommake.ProjectTokenReplacer.GUIHint;
import net.mtrop.doom.tools.exception.UtilityException;

import static net.mtrop.doom.tools.doommake.ProjectTemplate.template;

import static net.mtrop.doom.tools.doommake.ProjectModule.module;

import static net.mtrop.doom.tools.doommake.ProjectModuleDescriptor.descriptor;
import static net.mtrop.doom.tools.doommake.ProjectModuleDescriptor.dir;
import static net.mtrop.doom.tools.doommake.ProjectModuleDescriptor.file;
import static net.mtrop.doom.tools.doommake.ProjectModuleDescriptor.fileAppend;
import static net.mtrop.doom.tools.doommake.ProjectModuleDescriptor.fileContentAppend;


/**
 * Class used for generating project structures.
 * Mostly for moving this out of the main class.
 * @author Matthew Tropiano
 */
public class PK3ProjectGenerator extends ProjectGenerator
{
	public static final String CATEGORY_ASSETS = "Assets";
	public static final String CATEGORY_MAPS = "Maps";
	public static final String CATEGORY_TEXTURES = "Textures";
	public static final String CATEGORY_REPOSITORY = "Repositories";
	public static final String CATEGORY_EXECUTION = "Execution";

	public static final String TEMPLATE_BASE = "base";
	public static final String TEMPLATE_GIT = "git";
	public static final String TEMPLATE_MERCURIAL = "hg";
	public static final String TEMPLATE_ASSETS = "assets";
	public static final String TEMPLATE_MAPS = "maps";
	public static final String TEMPLATE_TEXTURES = "textures";
	public static final String TEMPLATE_RUN = "run";

	private static final String MODULE_GIT = "git";
	private static final String MODULE_MERCURIAL = "hg";
	private static final String MODULE_INIT = "init";
	private static final String MODULE_BASE = "bare";
	private static final String MODULE_MAPS = "maps";
	private static final String MODULE_ASSETS = "assets";
	private static final String MODULE_TEXTURES = "textures";
	private static final String MODULE_RUN = "run";

	/** The main categories. */
	private static final SortedMap<String, Set<ProjectTemplate>> CATEGORIES;
	/** The main templates. */
	private static final SortedMap<String, ProjectTemplate> TEMPLATES;
	/** The main modules. */
	private static final Map<String, ProjectModule> MODULES;

	/** Project name replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_NAME = ProjectTokenReplacer.create(
		"PROJECT_NAME", "What is your project's WAD name (blank for \"PROJECT\")?", "PROJECT"
	);
	
	/** IWAD path replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_IWAD = ProjectTokenReplacer.create(
		"PROJECT_IWAD", "Path to project IWAD (blank to skip)?", "", GUIHint.FILE, (path) -> {
			return path.replace("\\", "/");
		}, (path) -> {
			if (path == null)
				return null;
			if (path.trim().length() == 0)
				return null;
			if (!new File(path).exists())
				return "IWAD path not found!";
			return null;
		}
	);

	/** EXE path replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_RUN_EXE_PATH = ProjectTokenReplacer.create(
		"PROJECT_EXE_PATH", "EXE path for testing (blank to skip)?", "", GUIHint.FILE, (path) -> {
			return path.replace("\\", "/");
		}, (path) -> {
			if (path.trim().length() == 0)
				return null;
			if (!new File(path).exists())
				return "EXE path not found!";
			return null;
		}
	);

	/** EXE working directory replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_RUN_EXE_WORKDIR = ProjectTokenReplacer.create(
		"PROJECT_EXE_WORKDIR", "EXE working directory (blank to use EXE dir)?", "", GUIHint.FILE, (path) -> {
			return path.replace("\\", "/");
		}, (path) -> {
			if (path.trim().length() == 0)
				return null;
			if (!new File(path).isDirectory())
				return "Path not found, or is not a directory.";
			return null;
		}
	);

	/** EXE IWAD switch replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_RUN_SWITCH_IWAD = ProjectTokenReplacer.create(
		"PROJECT_EXE_SWITCH_IWAD", "EXE IWAD switch (blank to use \"-iwad\")?", ""
	);

	/** EXE file switch replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_RUN_SWITCH_FILE = ProjectTokenReplacer.create(
		"PROJECT_EXE_SWITCH_FILE", "EXE file switch (blank to use \"-file\")?", ""
	);

	/** EXE DEH switch replacer. */
	private static final ProjectTokenReplacer REPLACER_PROJECT_RUN_SWITCH_DEH = ProjectTokenReplacer.create(
		"PROJECT_EXE_SWITCH_DEH", "EXE DEH file switch (blank to use \"-deh\")?", ""
	);


	static
	{
		CATEGORIES = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		TEMPLATES = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		MODULES = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

		// ................................................................

		MODULES.put(MODULE_GIT, module(200)
			.base(descriptor(
				file(".gitignore", 
					"doommake/pk3/git/gitignore.txt"),
				file(".gitattributes", 
					"doommake/pk3/git/gitattributes.txt")
			))
			.todos("Open `.gitignore` and verify what you want ignored in the project.")
		);

		// ................................................................

		// Adds files for Mercurial repository support.
		MODULES.put(MODULE_MERCURIAL, module(200)
			.base(descriptor(
				file(".hgignore", 
					"doommake/pk3/hg/hgignore.txt")
			))
			.todos("Open `.hgignore` and verify what you want ignored in the project.")
		);

		// ................................................................

		MODULES.put(MODULE_INIT, module(0)
			.base(descriptor(
				dir("build"),
				dir("dist"),
				file("src/wadinfo.txt", 
					"doommake/pk3/common/wadinfo.txt"),
				file("src/credits.txt", 
					"doommake/pk3/common/credits.txt"),
				file("doommake.script",
					"doommake/pk3/doommake.script"),
				file("scripts/doommake-init.script",
					"doommake/pk3/doommake-init.script"),
				file("scripts/doommake-lib.script",
					"doommake/pk3/doommake-lib.script"),
				file("doommake.properties",
					"doommake/pk3/doommake.properties"),
				file("PROPS.txt",
					"doommake/pk3/props.txt"),
				file("doommake.project.properties",
					"doommake/pk3/doommake.project.properties"),
				file("README.md",
					"doommake/pk3/README.md")
			))
			.postRelease(descriptor(
				fileAppend("doommake.script",
					"doommake/pk3/doommake-target.script"
				)
			))
			.replacers(
				REPLACER_PROJECT_NAME, 
				REPLACER_PROJECT_IWAD
			)
			.todos(
				"Modify `README.md` and describe your project."
				,"Modify `src/wadinfo.txt`, especially the license section. It will become your text file."
				,"Add extended credits to `src/credits.txt`."
			)
		);
		
		// ................................................................

		MODULES.put(MODULE_BASE, module(100)
			.todos(
				"Add targets to the doommake.script script, if any."
			)
		);

		// ................................................................

		// A module that builds non-texture assets together.
		MODULES.put(MODULE_ASSETS, module(5)
			.base(descriptor(
				dir("src/acs"),
				dir("src/colormaps"),
				dir("src/filter"),
				dir("src/graphics"),
				dir("src/music"),
				dir("src/sounds"),
				dir("src/sprites"),
				dir("src/voices"),
				dir("src/voxels"),
				dir("src/zscript"),
				fileAppend("doommake.properties", 
					"doommake/pk3/common/assets/doommake.properties"),
				fileAppend("PROPS.txt",
					"doommake/pk3/common/assets/props.txt"),
				fileAppend("doommake.script",
					"doommake/pk3/common/assets/doommake.script"),
				fileAppend("README.md",
					"doommake/pk3/common/assets/README.md")
			))
			.releaseScript(descriptor(
				fileContentAppend("doommake.script",
					"\tdoAssets();"
				)
			))
			.postRelease(descriptor(
				fileAppend("doommake.script",
					"doommake/pk3/common/assets/doommake-target.script"
				)
			))
			.todos(
				"Add assets to `src` into the appropriate folders."
			)
		);

		// ................................................................

		// A module that builds texture WADs.
		// If this is used, do NOT use the "texturewads" module.
		MODULES.put(MODULE_TEXTURES, module(10)
			.base(descriptor(
				dir("src/flats"),
				dir("src/patches"),
				dir("src/textures"),
				dir("src/hires"),
				file("src/textures.txt", 
					"doommake/pk3/common/textures/textures.txt"),
				file("src/animdefs.txt", 
					"doommake/pk3/common/textures/animdefs.txt"),
				fileAppend("doommake.properties", 
					"doommake/pk3/common/textures/doommake.properties"),
				fileAppend("PROPS.txt",
					"doommake/pk3/common/textures/props.txt"),
				fileAppend("doommake.script", 
					"doommake/pk3/common/textures/doommake.script"),
				fileAppend("README.md",
					"doommake/pk3/common/textures/README.md")
			))
			.releaseScript(descriptor(
				fileContentAppend("doommake.script",
					"\tdoTextures();"
				)
			))
			.postRelease(descriptor(
				fileAppend("doommake.script",
					"doommake/pk3/common/textures/doommake-target.script"
				)
			))
			.todos(
				"Add flats to `src/flats`."
				,"Add patches to `src/patches`."
				,"Add textures to `src/textures`."
				,"Add texture entries to `src/textures.txt`."
				,"Add animated texture entries to `src/animdefs.txt`."
			)
		);
		
		// ................................................................

		// A module that builds a set of maps.
		MODULES.put(MODULE_MAPS, module(18)
			.base(descriptor(
				dir("src/maps"),
				fileAppend("doommake.properties",
					"doommake/pk3/common/maps/doommake.properties"),
				fileAppend("PROPS.txt",
					"doommake/pk3/common/maps/props.txt"),
				fileAppend("doommake.script", 
					"doommake/pk3/common/maps/doommake.script"),
				fileAppend("README.md",
					"doommake/pk3/common/maps/README.md")
			))
			.releaseScript(descriptor(
				fileContentAppend("doommake.script",
					"\tdoMaps();"
				)
			))
			.postRelease(descriptor(
				fileAppend("doommake.script",
					"doommake/pk3/common/maps/doommake-target.script"
				)
			))
			.todos(
				"Add maps to `src/maps`."
			)
		);

		// ................................................................

		// A module that allows running this project.
		// Stub for validity.
		MODULES.put(MODULE_RUN, module(20)
			.base(descriptor(
				fileAppend("doommake.properties",
					"doommake/pk3/run/doommake.properties"),
				fileAppend("PROPS.txt",
					"doommake/pk3/run/props.txt"),
				fileAppend("doommake.script",
					"doommake/pk3/run/doommake.script"),
				fileAppend("README.md",
					"doommake/pk3/run/README.md")
			))
			.postRelease(descriptor(
				fileAppend("doommake.script",
					"doommake/pk3/run/doommake-target.script"
				)
			))
			.replacers(
				REPLACER_PROJECT_RUN_EXE_PATH, 
				REPLACER_PROJECT_RUN_EXE_WORKDIR, 
				REPLACER_PROJECT_RUN_SWITCH_IWAD, 
				REPLACER_PROJECT_RUN_SWITCH_FILE, 
				REPLACER_PROJECT_RUN_SWITCH_DEH
			)
			.todos(
				"Open `doommake.script`, search for `entry run`, and double-check the files added for the run script."
			)
		);

		// ................................................................

		// Hidden base template.
		TEMPLATES.put(TEMPLATE_BASE, template(
			TEMPLATE_BASE, CATEGORY_ASSETS, "An empty base project.", true,
			MODULE_INIT, MODULE_BASE
		));
		
		TEMPLATES.put(TEMPLATE_GIT, template(
			TEMPLATE_GIT, CATEGORY_REPOSITORY, "Adds Git repository ignores/attributes to the project.",
			MODULE_INIT, MODULE_GIT
		));
		
		TEMPLATES.put(TEMPLATE_MERCURIAL, template(
			TEMPLATE_MERCURIAL, CATEGORY_REPOSITORY, "Adds Mercurial repository ignores to the project.",
			MODULE_INIT, MODULE_MERCURIAL
		));
		
		TEMPLATES.put(TEMPLATE_RUN, template(
			TEMPLATE_RUN, CATEGORY_EXECUTION, "Adds the ability to run this project from DoomMake.",
			MODULE_INIT, MODULE_RUN
		));
			
		TEMPLATES.put(TEMPLATE_ASSETS, template(
			TEMPLATE_ASSETS, CATEGORY_ASSETS, "Adds non-texture assets.",
			MODULE_INIT, MODULE_ASSETS
		));
		
		TEMPLATES.put(TEMPLATE_TEXTURES, template(
			TEMPLATE_TEXTURES, CATEGORY_TEXTURES, "Adds the ability to merge a texture WAD together as the project's texture pool.",
			MODULE_INIT, MODULE_TEXTURES
		));

		TEMPLATES.put(TEMPLATE_MAPS, template(
			TEMPLATE_MAPS, CATEGORY_MAPS, "Adds the ability to merge maps together.",
			MODULE_INIT, MODULE_MAPS
		));
	
		for (Map.Entry<String, ProjectTemplate> templateEntry : TEMPLATES.entrySet())
		{
			ProjectTemplate template = templateEntry.getValue();
			Set<ProjectTemplate> templateSet;
			if ((templateSet = CATEGORIES.get(template.getCategory())) == null)
				CATEGORIES.put(template.getCategory(), templateSet = new TreeSet<>());
			templateSet.add(template);
		}
	}
	
	@Override
	public Set<String> getCategoryNames() 
	{
		return CATEGORIES.keySet();
	}

	@Override
	public Set<ProjectTemplate> getTemplatesByCategory(String name) 
	{
		return CATEGORIES.get(name);
	}

	@Override
	public Set<String> getTemplateNames() 
	{
		return TEMPLATES.keySet();
	}

	@Override
	public ProjectTemplate getTemplate(String name)
	{
		return TEMPLATES.get(name);
	}

	@Override
	public Set<String> getModuleNames() 
	{
		return MODULES.keySet();
	}

	@Override
	public ProjectModule getModule(String name) 
	{
		return MODULES.get(name);
	}

	@Override
	public SortedSet<ProjectModule> getSelectedModules(Collection<String> templateNameList) throws UtilityException 
	{
		// Ensure that the base project is selected.
		SortedSet<ProjectModule> out = super.getSelectedModules(templateNameList);
		if (out.isEmpty())
			out = getSelectedModules(Arrays.asList(TEMPLATE_BASE));
		return out;
	}
	
	@Override
	public void createProject(SortedSet<ProjectModule> selected, Map<String, String> replacerMap, File targetDirectory) throws IOException 
	{
		// Modules.
		for (ProjectModule module : selected)
			module.getDescriptor().createIn(targetDirectory, replacerMap);

		// Add release script header.
		descriptor(
			fileAppend("doommake.script",
				"doommake/pk3/projects/doommake-header.script")
		).createIn(targetDirectory, replacerMap);

		// Project Modules.
		for (ProjectModule module : selected)
		{
			ProjectModuleDescriptor found;
			if ((found = module.getReleaseScript()) != null)
				found.createIn(targetDirectory, replacerMap);
		}

		// Add release script footer.
		descriptor(
			fileAppend("doommake.script",
				"doommake/pk3/projects/doommake-footer.script")
		).createIn(targetDirectory, replacerMap);
		
		// Finish README
		descriptor(
			fileAppend("README.md",
				"doommake/pk3/projects/README.md")
		).createIn(targetDirectory, replacerMap);
		
		// ===============================================================
		
		for (ProjectModule module : selected)
		{
			ProjectModuleDescriptor found;
			if ((found = module.getPostRelease()) != null)
				found.createIn(targetDirectory, replacerMap);
		}

		// Add release targets.
		descriptor(
			fileAppend("doommake.script",
				"doommake/pk3/projects/doommake-target.script")
		).createIn(targetDirectory, replacerMap);
		
	}
	
}
