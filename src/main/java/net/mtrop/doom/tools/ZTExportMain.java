/*******************************************************************************
 * Copyright (c) 2020-2024 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipOutputStream;

import net.mtrop.doom.DoomPK3;
import net.mtrop.doom.Wad;
import net.mtrop.doom.WadEntry;
import net.mtrop.doom.WadFile;
import net.mtrop.doom.exception.TextureException;
import net.mtrop.doom.exception.WadException;
import net.mtrop.doom.object.BinaryObject;
import net.mtrop.doom.object.TextObject;
import net.mtrop.doom.struct.trie.CaseInsensitiveTrieMap;
import net.mtrop.doom.texture.Animated;
import net.mtrop.doom.texture.CommonTextureList;
import net.mtrop.doom.texture.PatchNames;
import net.mtrop.doom.texture.Switches;
import net.mtrop.doom.texture.TextureSet;
import net.mtrop.doom.tools.common.Utility;
import net.mtrop.doom.tools.exception.OptionParseException;
import net.mtrop.doom.tools.gui.DoomToolsGUIMain;
import net.mtrop.doom.tools.gui.DoomToolsGUIMain.ApplicationNames;
import net.mtrop.doom.tools.struct.util.FileUtils;
import net.mtrop.doom.tools.struct.util.IOUtils;
import net.mtrop.doom.tools.struct.util.ObjectUtils;
import net.mtrop.doom.tools.ztexport.AnimDefs;
import net.mtrop.doom.tools.ztexport.Textures;
import net.mtrop.doom.util.TextureUtils;

/**
 * Main class for ZTEXport.
 * @author Matthew Tropiano
 */
public final class ZTExportMain
{
	private static final int ERROR_NONE = 0;
	private static final int ERROR_BAD_FILE = 1;
	private static final int ERROR_NO_FILES = 2;
	private static final int ERROR_IOERROR = 3;
	private static final int ERROR_BAD_OPTIONS = 4;
	private static final int ERROR_UNKNOWN = -1;

	private static final Pattern PATCH_MARKER = Pattern.compile("P[0-9]*_(START|END)");
	private static final Pattern FLAT_MARKER = Pattern.compile("F[0-9]*_(START|END)");

	public static final String SWITCH_CHANGELOG = "--changelog";
	public static final String SWITCH_GUI = "--gui";
	public static final String SWITCH_GUI2 = "--gui-wtexscan";
	public static final String SWITCH_HELP1 = "--help";
	public static final String SWITCH_HELP2 = "-h";
	public static final String SWITCH_VERSION = "--version";
	public static final String SWITCH_BASE1 = "--base-source";
	public static final String SWITCH_BASE2 = "-b";
	public static final String SWITCH_OUTPUT1 = "--output";
	public static final String SWITCH_OUTPUT2 = "-o";
	public static final String SWITCH_CREATE1 = "--create";
	public static final String SWITCH_CREATE2 = "-c";
	public static final String SWITCH_ADDITIVE1 = "--add";
	public static final String SWITCH_ADDITIVE2 = "-a";
	public static final String SWITCH_NOANIMATED = "--no-animated";
	public static final String SWITCH_NOSWITCH = "--no-switches";

	/**
	 * Context.
	 */
	public static class Options
	{
		private PrintStream stdout;
		private PrintStream stderr;
		private InputStream stdin;
		
		private boolean help;
		private boolean version;
		private boolean changelog;
		private boolean gui;
		private boolean wtexscan;
		private boolean quiet;

		/** Path to base WAD/IPK3. */
		private File baseSource;
		/** Path to output PK3. */
		private File outPK3;
		/** No animated. */
		private boolean noAnimated;
		/** No switches. */
		private boolean noSwitches;
		/** Additive output? */
		private Boolean additive;
		/** File List. */
		private List<String> filePaths;
		/** List of texture names. */
		private List<String> extractTextureList; 
		/** List of flat names. */
		private List<String> extractFlatList; 

		private Options()
		{
			this.stdout = null;
			this.stderr = null;
			this.stdin = null;
			
			this.help = false;
			this.version = false;
			this.gui = false;
			this.changelog = false;
			this.wtexscan = false; 
			this.quiet = false;
			
			this.baseSource = null;
			this.outPK3 = null;
			this.noAnimated = false;
			this.noSwitches = false;
			this.additive = null;
			this.filePaths = new ArrayList<>();
			this.extractTextureList = new ArrayList<>();
			this.extractFlatList = new ArrayList<>();
		}
		
		void println(Object msg)
		{
			if (!quiet)
				stdout.println(msg);
		}
		
		void printf(String fmt, Object... args)
		{
			if (!quiet)
				stdout.printf(fmt, args);
		}

		void errln(Object msg)
		{
			if (!quiet)
				stderr.println(msg);
		}
		
		void errf(String fmt, Object... args)
		{
			if (!quiet)
				stderr.printf(fmt, args);
		}

		char readChar() throws IOException
		{
			return (char)stdin.read();
		}
		
		public Options setStdout(OutputStream out) 
		{
			this.stdout = new PrintStream(out, true);;
			return this;
		}
		
		public Options setStderr(OutputStream err) 
		{
			this.stderr = new PrintStream(err, true);
			return this;
		}

		public Options setStdin(InputStream stdin) 
		{
			this.stdin = stdin;
			return this;
		}

		public Options setBaseSource(File baseWad) 
		{
			this.baseSource = baseWad;
			return this;
		}
		
		public Options setOutWad(File outWad) 
		{
			this.outPK3 = outWad;
			return this;
		}
		
		public Options setNoAnimated(boolean noAnimated) 
		{
			this.noAnimated = noAnimated;
			return this;
		}
		
		public Options setNoSwitches(boolean noSwitches) 
		{
			this.noSwitches = noSwitches;
			return this;
		}
		
		public Options setAdditive(Boolean additive) 
		{
			this.additive = additive;
			return this;
		}
		
		public Options addFilePath(String path)
		{
			filePaths.add(path);
			return this;
		}
	
		public Options addTexture(String name)
		{
			extractTextureList.add(name.toUpperCase());
			return this;
		}

		public Options addFlat(String name)
		{
			extractFlatList.add(name.toUpperCase());
			return this;
		}
	}

	private static class Context implements Callable<Integer>
	{
		/** Options. */
		private Options options;

		/** Base Unit. */
		private Unit baseUnit;
		/** WAD priority queue. */
		private List<Unit> unitPriority;

		/** List of texture names (need this list because order matters). */
		private List<String> textureList; 
		/** List of flat names (need this list because order matters). */
		private List<String> flatList; 
		/** Set of texture names (dupe test). */
		private Set<String> textureSet; 
		/** Set of flat names (dupe test). */
		private Set<String> flatSet; 

		private Context(Options options)
		{
			this.options = options;
			this.unitPriority = new LinkedList<>();
			this.textureSet = new HashSet<>();
			this.flatSet = new HashSet<>();
			this.textureList = new ArrayList<>();
			this.flatList = new ArrayList<>();
		}

		private boolean scanFile(File sourceFile, boolean isBase)
		{
			try {
				if (Wad.isWAD(sourceFile))
					return scanWAD(sourceFile, isBase);
				else if (sourceFile.isDirectory())
					return scanDir(sourceFile, isBase);
				else if (FileUtils.getFileExtension(sourceFile).equalsIgnoreCase("pk3"))
					return scanPK3(sourceFile, isBase);
				else
				{
					options.errf("ERROR: %s: Not a valid source.\n", sourceFile.getPath());
					return false;
				}
			} catch (IOException e) {
				options.errf("ERROR: Could not open %s.\n", sourceFile.getPath());
				return false;
			}
		}

		/**
		 * Scans a WAD.
		 * @return true if good, false if not.
		 */
		private boolean scanWAD(File sourceFile, boolean isBase)
		{
			options.printf("Scanning %s...\n", sourceFile.getPath());
			WadFile wf = openWadFile(sourceFile);
			if (wf == null)
				return false;
			
			WadUnit unit = new WadUnit(wf);
			
			try {
				options.println("    Scanning TEXTUREx/PNAMES...");
				TextureSet textureSet = TextureUtils.importTextureSet(wf);
				unit.textures.mergeFrom(textureSet);
				for (TextureSet.Texture t : textureSet)
				{
					unit.textureList.add(t.getName());
					unit.textureNames.add(t.getName());
				}
				options.printf("        %d texture entries found.\n", textureSet.size());
			} catch (TextureException e) {
				options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				return false;
			} catch (WadException e) {
				options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				return false;
			} catch (IOException e) {
				options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				return false;
			}

			options.println("    Scanning patch entries...");
			if (!scanWADNamespace("P", "PP", PATCH_MARKER, unit, wf, unit.patchNamespaceEntries, null))
				return false;
			if (!scanWADNamespace("PP", "P", null, unit, wf, unit.patchNamespaceEntries, null))
				return false;
			options.printf("        %d patches.\n", unit.patchNamespaceEntries.size());
			options.println("    Scanning flat entries...");
			if (!scanWADNamespace("F", "FF", FLAT_MARKER, unit, wf, unit.flatNamespaceEntries, unit.flatList))
				return false;
			if (!scanWADNamespace("FF", "F", null, unit, wf, unit.flatNamespaceEntries, unit.flatList))
				return false;
			options.printf("        %d flats.\n", unit.flatNamespaceEntries.size());
			options.println("    Scanning texture namespace entries...");
			if (!scanWADNamespace("TX", null, null, unit, wf, unit.textureNamespaceEntries, unit.textureList))
				return false;
			options.printf("        %d namespace textures.\n", unit.textureNamespaceEntries.size());
			options.println("    Scanning hi-res entries...");
			if (!scanWADNamespace("HI", null, null, unit, wf, unit.hiResNamespaceEntries, null))
				return false;
			options.printf("        %d hi-res textures.\n", unit.textureNamespaceEntries.size());
			
			WadEntry[] entries;

			entries = wf.getAllEntries("TEXTURES");
			if (entries.length > 0)
				options.printf("    Scanning %d TEXTURES entries...\n", entries.length);
			for (int i = 0; i < entries.length; i++)
			{
				try {
					Textures tx = wf.getTextDataAs(entries[i], StandardCharsets.UTF_8, Textures.class);
					options.printf("        Scanned TEXTURES.\n");
					unit.textures.mergeFrom(tx);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				}
			}
			
			entries = wf.getAllEntries("ANIMDEFS");
			if (entries.length > 0)
				options.printf("    Scanning %d ANIMDEFS entries...\n", entries.length);
			for (int i = 0; i < entries.length; i++)
			{
				try {
					AnimDefs ad = wf.getTextDataAs(entries[i], StandardCharsets.UTF_8, AnimDefs.class);
					options.printf("        Scanned ANIMDEFS.\n");
					unit.animdefs.mergeFrom(ad);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				}
			}
			
			entries = wf.getAllEntries("ANIMATED");
			if (entries.length > 0)
				options.printf("    Scanning %d ANIMATED entries...\n", entries.length);
			for (int i = 0; i < entries.length; i++)
			{
				try {
					Animated an = wf.getDataAs(entries[i], Animated.class);
					options.printf("        Scanned ANIMATED.\n");
					unit.animdefs.mergeFrom(an);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				}
			}
			
			entries = wf.getAllEntries("SWITCHES");
			if (entries.length > 0)
				options.printf("    Scanning %d SWITCHES entries...\n", entries.length);
			for (int i = 0; i < entries.length; i++)
			{
				try {
					Switches sw = wf.getDataAs(entries[i], Switches.class);
					options.printf("        Scanned SWITCHES.\n");
					unit.animdefs.mergeFrom(sw);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", wf.getFilePath(), e.getMessage());
				}
			}
			
			return true;
		}

		/**
		 * Scans namespace entries.
		 * @param name the actual namespace prefix.
		 * @param equivName an equivalent namespace prefix.
		 * @param ignorePattern a RegEx pattern for what entries to ignore on scan.
		 * @param unit associated the WAD unit.
		 * @param wf the WadFile to scan.
		 * @param outputMap the output mapping of entry name to WAD entry index.
		 * @param outputList the output list of entry names (no duplicates).
		 * @return true if successful, false if a scan error occurs.
		 */
		private boolean scanWADNamespace(String name, String equivName, Pattern ignorePattern, WadUnit unit, WadFile wf, HashMap<String, Integer> outputMap, List<String> outputList)
		{
			// scan patch namespace
			int start = wf.indexOf(name+"_START");
			if (start < 0)
				start = wf.indexOf(equivName+"_START");
			
			if (start >= 0)
			{
				int end = wf.indexOf(name+"_END");
				if (end < 0)
					end = wf.indexOf(equivName+"_END");
				
				if (end >= 0)
				{
					for (int i = start + 1; i < end; i++)
					{
						String ename = wf.getEntry(i).getName();
						if (ignorePattern != null && ignorePattern.matcher(ename).matches())
							continue;
						if (!outputMap.containsKey(ename))
						{
							outputMap.put(ename, i);
							if (outputList != null)
								outputList.add(ename);
						}
					}
				}
				else
				{
					options.printf("ERROR: %s: %s_START without %s_END!\n", unit.wadFile, name.toUpperCase(), name.toUpperCase());
					return false;
				}
			}		
			
			return true;
		}

		private boolean scanPK3(File sourceFile, boolean isBase)
		{
			options.printf("Scanning %s...\n", sourceFile.getPath());
			DoomPK3 pk3 = openPK3File(sourceFile);
			if (pk3 == null)
				return false;
			
			PK3Unit unit = new PK3Unit(pk3);
			
			options.println("    Scanning patch entries...");
			if (!scanPK3Path("patches/", pk3, unit.patchNamespaceEntries, null))
				return false;
			options.printf("        %d patches.\n", unit.patchNamespaceEntries.size());
			options.println("    Scanning flat entries...");
			if (!scanPK3Path("flats/", pk3, unit.flatNamespaceEntries, unit.flatList))
				return false;
			options.printf("        %d flats.\n", unit.flatNamespaceEntries.size());
			options.println("    Scanning texture namespace entries...");
			if (!scanPK3Path("textures/", pk3, unit.textureNamespaceEntries, unit.textureList))
				return false;
			options.printf("        %d namespace textures.\n", unit.textureNamespaceEntries.size());
			options.println("    Scanning hi-res entries...");
			if (!scanPK3Path("hires/", pk3, unit.hiResNamespaceEntries, null))
				return false;
			options.printf("        %d hi-res textures.\n", unit.textureNamespaceEntries.size());
			
			List<String> entries;

			entries = pk3.getEntriesStartingWith("TEXTURES.");
			if (entries.size() > 0)
				options.printf("    Scanning %d TEXTURES entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Textures tx = pk3.getTextDataAs(entries.get(i), StandardCharsets.UTF_8, Textures.class);
					options.printf("        Scanned TEXTURES.\n");
					unit.textures.mergeFrom(tx);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", pk3.getFilePath(), e.getMessage());
				}
			}
			
			entries = pk3.getEntriesStartingWith("ANIMDEFS.");
			if (entries.size() > 0)
				options.printf("    Scanning %d ANIMDEFS entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					AnimDefs ad = pk3.getTextDataAs(entries.get(i), StandardCharsets.UTF_8, AnimDefs.class);
					options.printf("        Scanned ANIMDEFS.\n");
					unit.animdefs.mergeFrom(ad);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", pk3.getFilePath(), e.getMessage());
				}
			}
			
			entries = pk3.getEntriesStartingWith("ANIMATED.");
			if (entries.size() > 0)
				options.printf("    Scanning %d ANIMATED entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Animated an = pk3.getDataAs(entries.get(i), Animated.class);
					options.printf("        Scanned ANIMATED.\n");
					unit.animdefs.mergeFrom(an);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", pk3.getFilePath(), e.getMessage());
				}
			}
			
			entries = pk3.getEntriesStartingWith("SWITCHES.");
			if (entries.size() > 0)
				options.printf("    Scanning %d SWITCHES entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Switches sw = pk3.getDataAs(entries.get(i), Switches.class);
					options.printf("        Scanned SWITCHES.\n");
					unit.animdefs.mergeFrom(sw);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", pk3.getFilePath(), e.getMessage());
				}
			}
			
			return true;
		}

		private boolean scanPK3Path(String prefix, DoomPK3 pk3, HashMap<String, String> entries, List<String> list)
		{
			List<String> pk3Entries = pk3.getEntriesStartingWith(prefix);
			for (String path : pk3Entries)
			{
				String e = DoomPK3.getEntryName(pk3.getEntry(path));
				if (!entries.containsKey(e))
				{
					entries.put(e, path);
					if (list != null)
						list.add(e);
				}
			}
			return true;
		}

		private boolean scanDir(File sourceFile, boolean isBase)
		{
			options.printf("Scanning %s...\n", sourceFile.getPath());
			DoomDirectory dir = openDirectory(sourceFile);
			if (dir == null)
				return false;
			
			DirectoryUnit unit = new DirectoryUnit(dir);
			
			options.println("    Scanning patch entries...");
			if (!scanDirPath("patches/", dir, unit.patchNamespaceEntries, null))
				return false;
			options.printf("        %d patches.\n", unit.patchNamespaceEntries.size());
			options.println("    Scanning flat entries...");
			if (!scanDirPath("flats/", dir, unit.flatNamespaceEntries, unit.flatList))
				return false;
			options.printf("        %d flats.\n", unit.flatNamespaceEntries.size());
			options.println("    Scanning texture namespace entries...");
			if (!scanDirPath("textures/", dir, unit.textureNamespaceEntries, unit.textureList))
				return false;
			options.printf("        %d namespace textures.\n", unit.textureNamespaceEntries.size());
			options.println("    Scanning hi-res entries...");
			if (!scanDirPath("hires/", dir, unit.hiResNamespaceEntries, null))
				return false;
			options.printf("        %d hi-res textures.\n", unit.textureNamespaceEntries.size());
			
			List<String> entries;

			entries = dir.getEntriesStartingWith("TEXTURES.");
			if (entries.size() > 0)
				options.printf("    Scanning %d TEXTURES entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Textures tx = dir.getTextDataAs(entries.get(i), StandardCharsets.UTF_8, Textures.class);
					options.printf("        Scanned TEXTURES.\n");
					unit.textures.mergeFrom(tx);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", dir.getFilePath(), e.getMessage());
				}
			}
			
			entries = dir.getEntriesStartingWith("ANIMDEFS.");
			if (entries.size() > 0)
				options.printf("    Scanning %d ANIMDEFS entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					AnimDefs ad = dir.getTextDataAs(entries.get(i), StandardCharsets.UTF_8, AnimDefs.class);
					options.printf("        Scanned ANIMDEFS.\n");
					unit.animdefs.mergeFrom(ad);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", dir.getFilePath(), e.getMessage());
				}
			}
			
			entries = dir.getEntriesStartingWith("ANIMATED.");
			if (entries.size() > 0)
				options.printf("    Scanning %d ANIMATED entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Animated an = dir.getDataAs(entries.get(i), Animated.class);
					options.printf("        Scanned ANIMATED.\n");
					unit.animdefs.mergeFrom(an);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", dir.getFilePath(), e.getMessage());
				}
			}
			
			entries = dir.getEntriesStartingWith("SWITCHES.");
			if (entries.size() > 0)
				options.printf("    Scanning %d SWITCHES entries...\n", entries.size());
			for (int i = 0; i < entries.size(); i++)
			{
				try {
					Switches sw = dir.getDataAs(entries.get(i), Switches.class);
					options.printf("        Scanned SWITCHES.\n");
					unit.animdefs.mergeFrom(sw);
				} catch (IOException e) {
					options.printf("ERROR: %s: %s\n", dir.getFilePath(), e.getMessage());
				}
			}
			
			return true;
		}

		private boolean scanDirPath(String prefix, DoomDirectory dir, HashMap<String, String> entries, List<String> list)
		{
			List<String> dirEntries = dir.getEntriesStartingWith(prefix);
			for (String path : dirEntries)
			{
				String e = DoomDirectory.getEntryName(dir.getEntry(path));
				if (!entries.containsKey(e))
				{
					entries.put(e, path);
					if (list != null)
						list.add(e);
				}
			}
			return true;
		}

		private void readAndAddTextures(String t)
		{
			// TODO Auto-generated method stub
			
		}

		private void readAndAddFlats(String f)
		{
			// TODO Auto-generated method stub
			
		}

		private boolean extractToOutputPK3()
		{
			// TODO Auto-generated method stub
			return false;
		}

		/** 
		 * Attempts to make a new PK3 for writing.
		 * @param f the file path.
		 * @return the created, open zip stream for writing.
		 */
		private ZipOutputStream newPK3Stream(File f)
		{
			try {
				return new ZipOutputStream(new FileOutputStream(f));
			} catch (SecurityException e) {
				options.printf("ERROR: \"%s\" could not be created. Access denied.\n", f.getPath());
				return null;
			} catch (IOException e) {
				options.printf("ERROR: \"%s\" could not be created.\n", f.getPath());
				return null;
			}
		}

		/** 
		 * Attempts to open an existing PK3 file for writing.
		 * @param f the file path.
		 * @param create if true, create it if it does not exist.
		 * @return the created, open zip stream for writing, or null if error.
		 */
		private ZipOutputStream openPK3Stream(File f, boolean create)
		{
			try 
			{
				if (f.exists())
					return Utility.reopenZipFile(f);
				else if (create)
					return newPK3Stream(f);
				else
				{
					options.printf("ERROR: \"%s\" could not be opened.\n", f.getPath());
					return null;
				}
			}
			catch (SecurityException e)
			{
				options.printf("ERROR: \"%s\" could not be read. Access denied.\n", f.getPath());
				return null;
			} 
			catch (FileNotFoundException e)
			{
				options.printf("ERROR: \"%s\" cannot be found.\n", f.getPath());
				return null;
			} 
			catch (ZipException e)
			{
				options.printf("ERROR: \"%s\" is not a PK3 file.\n", f.getPath());
				return null;
			} 
			catch (IOException e)
			{
				options.printf("ERROR: \"%s\" could not be read.\n", f.getPath());
				return null;
			}
		}

		/** 
		 * Attempts to open an existing directory.
		 * @param f the directory path.
		 * @return the open DoomPK3.
		 */
		private DoomDirectory openDirectory(File f)
		{
			try {
				if (f.exists())
					return new DoomDirectory(f);
				else
				{
					options.printf("ERROR: \"%s\" could not be opened.\n", f.getPath());
					return null;
				}
			} catch (SecurityException e) {
				options.printf("ERROR: \"%s\" could not be read. Access denied.\n", f.getPath());
				return null;
			}
		}
		
		/** 
		 * Attempts to open an existing PK3 file.
		 * @param f the file path.
		 * @return the open DoomPK3.
		 */
		private DoomPK3 openPK3File(File f)
		{
			try {
				if (f.exists())
					return new DoomPK3(f);
				else
				{
					options.printf("ERROR: \"%s\" could not be opened.\n", f.getPath());
					return null;
				}
			} catch (SecurityException e) {
				options.printf("ERROR: \"%s\" could not be read. Access denied.\n", f.getPath());
				return null;
			} catch (ZipException e) {
				options.printf("ERROR: \"%s\" is not a PK3 file.\n", f.getPath());
				return null;
			} catch (IOException e) {
				options.printf("ERROR: \"%s\" could not be read.\n", f.getPath());
				return null;
			}
		}
		
		/** 
		 * Attempts to open an existing WAD file.
		 * @param f the file path.
		 * @param create if true, create it if it does not exist.
		 * @return the open WadFile.
		 */
		private WadFile openWadFile(File f)
		{
			try {
				if (f.exists())
					return new WadFile(f);
				else
				{
					options.printf("ERROR: \"%s\" could not be opened.\n", f.getPath());
					return null;
				}
			} catch (SecurityException e) {
				options.printf("ERROR: \"%s\" could not be read. Access denied.\n", f.getPath());
				return null;
			} catch (WadException e) {
				options.printf("ERROR: \"%s\" is not a WAD file.\n", f.getPath());
				return null;
			} catch (IOException e) {
				options.printf("ERROR: \"%s\" could not be read.\n", f.getPath());
				return null;
			}
		}

		/**
		 * Reads the texture/flat list from the STDIN mapping on Options.
		 * @throws OptionParseException if the list is misordered or malformed.
		 * @throws IOException if a read error occurs.
		 */
		private void readList() throws OptionParseException, IOException
		{
			BufferedReader reader = new BufferedReader(new InputStreamReader(options.stdin));
			
			final String TEXTURES = ":textures";
			final String FLATS = ":flats";
			final String END = ":end";
			
			final int STATE_NONE = 0;
			final int STATE_TEXTURES = 1;
			final int STATE_FLATS = 2;
			
			String line = null;
			int state = STATE_NONE;
			boolean keepGoing = true;
			
			while (keepGoing && ((line = reader.readLine()) != null))
			{
				line = line.trim();
				// skip blank lines
				if (line.length() == 0)
					continue;
				// skip commented lines.
				if (line.charAt(0) == '#')
					continue;
				
				if (line.equalsIgnoreCase(TEXTURES))
				{
					state = STATE_TEXTURES;
					continue;
				}
				else if (line.equalsIgnoreCase(FLATS))
				{
					state = STATE_FLATS;
					continue;
				}
				else if (line.equalsIgnoreCase(END))
				{
					keepGoing = false;
					continue;
				}
				
				switch (state)
				{
					case STATE_NONE:
						reader.close();
						throw new OptionParseException("ERROR: Name before ':textures' or ':flats'.");
					case STATE_TEXTURES:
						options.addTexture(line);
						break;
					case STATE_FLATS:
						options.addFlat(line);
						break;
				}
			}
			
			reader.close();
		}

		@Override
		public Integer call() 
		{
			if (options.gui)
			{
				try {
					DoomToolsGUIMain.startGUIAppProcess(options.wtexscan ? ApplicationNames.WTEXSCAN_WTEXPORT : ApplicationNames.WTEXPORT);
				} catch (IOException e) {
					options.stderr.println("ERROR: Could not start WTExport GUI!");
					return ERROR_IOERROR;
				}
				return ERROR_NONE;
			}

			if (options.help)
			{
				splash(options.stdout);
				usage(options.stdout);
				options.stdout.println();
				help(options.stdout);
				return ERROR_NONE;
			}
			
			if (options.version)
			{
				splash(options.stdout);
				return ERROR_NONE;
			}
		
			if (options.changelog)
			{
				changelog(options.stdout, "wtexport");
				return ERROR_NONE;
			}
			
			if (options.filePaths == null || options.filePaths.isEmpty())
			{
				options.errln("ERROR: No input WAD(s) specified.");
				usage(options.stdout);
				return ERROR_NO_FILES;
			}
		
			if (ObjectUtils.isEmpty(options.baseSource))
			{
				options.errln("ERROR: No base source specified.");
				usage(options.stdout);
				return ERROR_NO_FILES;
			}
		
			if (ObjectUtils.isEmpty(options.outPK3))
			{
				options.errln("ERROR: No output PK3 specified.");
				usage(options.stdout);
				return ERROR_NO_FILES;
			}
		
			if (options.additive == null)
			{
				options.errln("ERROR: Must specify --create or --add for output.");
				usage(options.stdout);
				return ERROR_NO_FILES;
			}

			if (!options.help && !options.version && !options.filePaths.isEmpty() && !ObjectUtils.isEmpty(options.outPK3) && options.additive != null)
			{
				// Read list from Standard In		
				options.println("Read texture/flat list...");
				try {
					readList();
				} catch (OptionParseException e) {
					options.errln("ERROR: " + e.getLocalizedMessage());
					return ERROR_BAD_OPTIONS;
				} catch (IOException e) {
					options.errln("ERROR: " + e.getLocalizedMessage());
					return ERROR_BAD_OPTIONS;
				}
			}

			/* STEP 1 : Scan all incoming WADs/PK3s/Directories so we know where crap is. */
			
			// scan base.
			if (!scanFile(options.baseSource, true))
				return ERROR_BAD_FILE;
			
			// scan others. 
			for (String f : options.filePaths)
				if (!scanFile(new File(f), false))
					return ERROR_BAD_FILE;
		
			/* STEP 2 : Compile list of what we want. */
		
			for (String t : options.extractTextureList)
				readAndAddTextures(t);
			for (String f : options.extractFlatList)
				readAndAddFlats(f);
			
			/* STEP 3 : Extract the junk and put it in the output wad. */
		
			if (!extractToOutputPK3())
				return ERROR_BAD_FILE;
			
			options.println("Done!");
			return ERROR_NONE;
		}
		
	}
	
	private static class ExportSet
	{
		private Set<String> patchSet;
		private Set<String> flatSet;
		private Set<String> textureSet;
		
		private List<EntryData> patchData;
		private List<EntryData> flatData;
		private List<EntryData> textureData;
		private List<EntryData> hiDefData;
		
		private AnimDefs animDefs;
		private Textures textures;
		
		public ExportSet()
		{
			this.patchSet = new HashSet<>();
			this.flatSet = new HashSet<>();
			this.textureSet = new HashSet<>();
			
			this.patchData = new ArrayList<EntryData>();
			this.flatData = new ArrayList<EntryData>();
			this.textureData = new ArrayList<EntryData>();
			this.hiDefData = new ArrayList<EntryData>();
			
			this.animDefs = new AnimDefs();
			this.textures = new Textures();
		}
	}
	
	/** Pair for grouping WAD and entry index. */
	private static class EntryData implements Comparable<EntryData>
	{
		private String key;
		private byte[] value;
		
		EntryData(String key, byte[] value)
		{
			this.key = key;
			this.value = value;
		}
		
		@Override
		public int compareTo(EntryData o)
		{
			return key.compareTo(o.key);
		}
		
	}
	
	/**
	 * A WAD-Texture unit that is stored in a queue
	 * for figuring out from where textures should be extracted.
	 */
	private static abstract class Unit
	{
		/** File path. */
		protected File file; 

		/** Names in source. */
		protected Set<String> textureNames;
		
		/** AnimDefs accumulation. */
		protected AnimDefs animdefs;
		/** Textures accumulation. */
		protected Textures textures;

		/** Texture names. */
		protected List<String> textureList;
		/** Flat names. */
		protected List<String> flatList;
		
		Unit(String path)
		{
			this.file = new File(path);
			
			this.textureNames = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

			this.animdefs = new AnimDefs();
			this.textures = new Textures();
			
			this.textureList = new ArrayList<>();
			this.flatList = new ArrayList<>();
		}

		public abstract byte[] getPatchData(String name) throws IOException;

		public abstract byte[] getFlatData(String name) throws IOException;

		public abstract byte[] getTextureData(String name) throws IOException;

		public abstract byte[] getHiResData(String name) throws IOException;
	}
	
	public static class WadUnit extends Unit
	{
		protected WadFile wadFile;
		/** Patch entries. */
		protected HashMap<String, Integer> patchNamespaceEntries; 		
		/** Flat entries. */
		protected HashMap<String, Integer> flatNamespaceEntries;
		/** Texture entries. */
		protected HashMap<String, Integer> textureNamespaceEntries; 
		/** Hi-res texture entries. */
		protected HashMap<String, Integer> hiResNamespaceEntries; 

		WadUnit(WadFile file)
		{
			super(file.getFilePath());
			this.wadFile = file;
			this.patchNamespaceEntries = new HashMap<>();
			this.flatNamespaceEntries = new HashMap<>();
			this.textureNamespaceEntries = new HashMap<>();
			this.hiResNamespaceEntries = new HashMap<>();
		}

		@Override
		public byte[] getPatchData(String name) throws IOException
		{
			Integer index = patchNamespaceEntries.get(name);
			return index != null ? wadFile.getData(index) : null;
		}

		@Override
		public byte[] getFlatData(String name) throws IOException
		{
			Integer index = flatNamespaceEntries.get(name);
			return index != null ? wadFile.getData(index) : null;
		}

		@Override
		public byte[] getTextureData(String name) throws IOException
		{
			Integer index = textureNamespaceEntries.get(name);
			return index != null ? wadFile.getData(index) : null;
		}

		@Override
		public byte[] getHiResData(String name) throws IOException
		{
			Integer index = hiResNamespaceEntries.get(name);
			return index != null ? wadFile.getData(index) : null;
		}
		
	}

	public static class PK3Unit extends Unit
	{
		protected DoomPK3 pk3File;
		/** Patch entries. */
		protected HashMap<String, String> patchNamespaceEntries; 		
		/** Flat entries. */
		protected HashMap<String, String> flatNamespaceEntries;
		/** Texture entries. */
		protected HashMap<String, String> textureNamespaceEntries; 
		/** Hi-res texture entries. */
		protected HashMap<String, String> hiResNamespaceEntries; 

		PK3Unit(DoomPK3 file)
		{
			super(file.getFilePath());
			this.pk3File = file;
			this.patchNamespaceEntries = new HashMap<>();
			this.flatNamespaceEntries = new HashMap<>();
			this.textureNamespaceEntries = new HashMap<>();
			this.hiResNamespaceEntries = new HashMap<>();
		}

		@Override
		public byte[] getPatchData(String name) throws IOException
		{
			String entry = patchNamespaceEntries.get(name);
			return entry != null ? pk3File.getData(entry) : null;
		}

		@Override
		public byte[] getFlatData(String name) throws IOException
		{
			String entry = flatNamespaceEntries.get(name);
			return entry != null ? pk3File.getData(entry) : null;
		}

		@Override
		public byte[] getTextureData(String name) throws IOException
		{
			String entry = textureNamespaceEntries.get(name);
			return entry != null ? pk3File.getData(entry) : null;
		}

		@Override
		public byte[] getHiResData(String name) throws IOException
		{
			String entry = hiResNamespaceEntries.get(name);
			return entry != null ? pk3File.getData(entry) : null;
		}
		
	}

	public static class DirectoryUnit extends Unit
	{
		protected DoomDirectory doomDir;
		/** Patch entries. */
		protected HashMap<String, String> patchNamespaceEntries; 		
		/** Flat entries. */
		protected HashMap<String, String> flatNamespaceEntries;
		/** Texture entries. */
		protected HashMap<String, String> textureNamespaceEntries; 
		/** Hi-res texture entries. */
		protected HashMap<String, String> hiResNamespaceEntries; 

		DirectoryUnit(DoomDirectory file)
		{
			super(file.getFilePath());
			this.doomDir = file;
			this.patchNamespaceEntries = new HashMap<>();
			this.flatNamespaceEntries = new HashMap<>();
			this.textureNamespaceEntries = new HashMap<>();
			this.hiResNamespaceEntries = new HashMap<>();
		}

		@Override
		public byte[] getPatchData(String name) throws IOException
		{
			String path = patchNamespaceEntries.get(name);
			return path != null ? doomDir.getData(path) : null;
		}

		@Override
		public byte[] getFlatData(String name) throws IOException
		{
			String path = flatNamespaceEntries.get(name);
			return path != null ? doomDir.getData(path) : null;
		}

		@Override
		public byte[] getTextureData(String name) throws IOException
		{
			String path = textureNamespaceEntries.get(name);
			return path != null ? doomDir.getData(path) : null;
		}

		@Override
		public byte[] getHiResData(String name) throws IOException
		{
			String path = hiResNamespaceEntries.get(name);
			return path != null ? doomDir.getData(path) : null;
		}
		
	}

	/**
	 * An indexed directory.
	 */
	public static class DoomDirectory
	{
		/** File path. */
		private File directory;
		/** Map of directories and lists of internal files. */
		private CaseInsensitiveTrieMap<File> entryTable;
		
		public DoomDirectory(File dir)
		{
			this.directory = dir;
			refreshEntries();
		}

		/**
		 * Gets the "entry name" for a File, which is just the filename itself minus extension.
		 * @param entry the file to use.
		 * @return the "entry name" for this ZipEntry.
		 */
		public static String getEntryName(File entry)
		{
			String name = entry.getName();
			int pindex = name.lastIndexOf("/")+1;
			int eindex = name.lastIndexOf(".");
			if (eindex > -1)
				return name.substring(pindex, eindex);
			else
				return name.substring(pindex);
		}

		public String getFilePath()
		{
			return directory.getPath();
		}
		
		/**
		 * Refreshes the entry lists, if ZIP contents changed.
		 */
		public final void refreshEntries()
		{
			CaseInsensitiveTrieMap<File> entryList = new CaseInsensitiveTrieMap<>();
			
			File[] files = directory.listFiles();
			Deque<File> fileQueue = new LinkedList<>();
			for (int i = 0; i < files.length; i++)
				fileQueue.add(files[i]);
				
			while (!fileQueue.isEmpty())
			{
				File file = fileQueue.pollFirst();
				if (file.isDirectory())
					fileQueue.add(file);
				else
				{
					String path = file.getPath();
					entryList.put(path.substring(directory.getPath().length() + 1, path.length()).replace("\\", "/"), file);
				}
			}
			this.entryTable = entryList;
		}

		/**
		 * Returns a list of all entries that start with a type of key.
		 * This is treated case-insensitively.
		 * @param key the start of an entry.
		 * @return an array of entry names starting with the key string.  
		 */
		public List<String> getEntriesStartingWith(String key)
		{
			List<String> outList = new ArrayList<String>();
			entryTable.getKeysAfterKey(key, outList);
			return outList;
		}

		private File getEntry(String entryName)
		{
			return entryTable.get(entryName);
		}
		
		/**
		 * Checks if this Wad contains a particular entry.
		 * <p>The name is case-insensitive.
		 * @param entryName the name of the entry.
		 * @return true if so, false if not.
		 */
		public boolean contains(String entryName)
		{
			return getEntry(entryName) != null;
		}

		/**
		 * Gets the data in one entry in the PK3 by entry name (path and all).
		 * @param entryName the entry to extract and return as a byte array.
		 * @return a byte array of the entry's data, or null if the entry doesn't exist.
		 * @throws IOException if a read error occurs.
		 * @throws ZipException if a ZIP format error has occurred
		 * @throws IllegalStateException if the zip file has been closed 
		 */
		public byte[] getData(String entryName) throws IOException
		{
			File entry = getEntry(entryName);
			return entry != null ? IOUtils.getBinaryContents(entry) : null;
		}

		/**
		 * Gets the data in one entry in the PK3 as an input stream by entry name (path and all).
		 * @param entryName the entry to extract and return as a byte array.
		 * @return an InputStream of the entry's data, or null if the entry doesn't exist.
		 * @throws IOException if a read error occurs. 
		 * @throws ZipException if a ZIP format error has occurred
		 * @throws IllegalStateException if the zip file has been closed 
		 */
		public InputStream getInputStream(String entryName) throws IOException
		{
			File entry = getEntry(entryName);
			return entry != null ? new FileInputStream(entry) : null;
		}
		
		/**
		 * Retrieves a Reader for a particular entry as a decoded stream of characters.
		 * <p>The name is case-insensitive.
		 * @param entryName the name of the entry to find.
		 * @param charset the source charset.
		 * @return a Reader for reading the character stream, or null if the entry doesn't exist.
		 * @throws IOException if the data couldn't be retrieved.
		 * @throws ZipException if a ZIP format error has occurred
		 * @throws IllegalStateException if the zip file has been closed 
		 * @throws NullPointerException if <code>entryName</code> is <code>null</code>.
		 * @see BinaryObject#create(Class, byte[])
		 */
		public Reader getReader(String entryName, Charset charset) throws IOException
		{
			InputStream in = getInputStream(entryName);
			return in != null ? new BufferedReader(new InputStreamReader(in, charset)) : null;
		}

		/**
		 * Retrieves the data of the first occurrence of a particular entry as an interpreted text-originating object.
		 * <p>The name is case-insensitive.
		 * @param <TO> the result type.
		 * @param entryName the name of the entry to find.
		 * @param charset the source charset encoding.
		 * @param type the object type to convert the text data to.
		 * @return the data, decoded, or null if the entry doesn't exist.
		 * @throws IOException if the data couldn't be retrieved or the entry's offsets breach the file extents.
		 * @throws ZipException if a ZIP format error has occurred
		 * @throws IllegalStateException if the zip file has been closed 
		 * @throws NullPointerException if <code>entryName</code> is <code>null</code>.
		 * @see TextObject#read(Class, Reader)
		 */
		public <TO extends TextObject> TO getTextDataAs(String entryName, Charset charset, Class<TO> type) throws IOException
		{
			if (!contains(entryName))
				return null;
			
			try (Reader reader = getReader(entryName, charset))
			{
				return TextObject.read(type, reader);
			}
		}

		/**
		 * Retrieves the data for a particular entry as a deserialized lump.
		 * <p>The name is case-insensitive.
		 * @param <BO> a type that extends BinaryObject.
		 * @param entryName the name of the entry to find.
		 * @param type the class type to deserialize into.
		 * @return the data, deserialized, or null if the entry doesn't exist.
		 * @throws IOException if the data couldn't be retrieved.
		 * @throws ZipException if a ZIP format error has occurred
		 * @throws IllegalStateException if the zip file has been closed 
		 * @throws NullPointerException if <code>entryName</code> is <code>null</code>.
		 * @see BinaryObject#create(Class, byte[])
		 */
		public <BO extends BinaryObject> BO getDataAs(String entryName, Class<BO> type) throws IOException
		{
			byte[] data = getData(entryName);
			return data != null ? BinaryObject.create(type, data) : null;
		}

	}

	/**
	 * Reads command line arguments and sets options.
	 * @param out the standard output print stream.
	 * @param err the standard error print stream. 
	 * @param in the standard input buffered reader.
	 * @param args the arguments.
	 * @return the parsed options.
	 * @throws OptionParseException if an error happens parsing the arguments.
	 */
	public static Options options(PrintStream out, PrintStream err, InputStream in, String ... args) throws OptionParseException
	{
		Options options = new Options();
		options.stdout = out;
		options.stderr = err;
		options.stdin = in;
	
		final int STATE_INIT = 0;
		final int STATE_BASE = 1;
		final int STATE_OUT = 2;
		
		int state = STATE_INIT;
		int i = 0;
		while (i < args.length)
		{
			String arg = args[i];
			switch (state)
			{
				case STATE_INIT:
				{
					if (arg.equals(SWITCH_HELP1) || arg.equals(SWITCH_HELP2))
						options.help = true;
					else if (arg.equals(SWITCH_VERSION))
						options.version = true;
					else if (arg.equals(SWITCH_GUI))
						options.gui = true;
					else if (arg.equals(SWITCH_GUI2))
					{
						options.gui = true;
						options.wtexscan = true;
					}
					else if (arg.equalsIgnoreCase(SWITCH_CHANGELOG))
						options.changelog = true;
					else if (arg.equals(SWITCH_NOANIMATED))
						options.setNoAnimated(true);
					else if (arg.equals(SWITCH_NOSWITCH))
						options.setNoSwitches(true);
					else if (arg.equals(SWITCH_CREATE1) || arg.equals(SWITCH_CREATE2))
						options.setAdditive(false);
					else if (arg.equals(SWITCH_ADDITIVE1) || arg.equals(SWITCH_ADDITIVE2))
						options.setAdditive(true);
					else if (arg.equals(SWITCH_BASE1) || arg.equals(SWITCH_BASE2))
						state = STATE_BASE;
					else if (arg.equals(SWITCH_OUTPUT1) || arg.equals(SWITCH_OUTPUT2))
						state = STATE_OUT;
					else
						options.addFilePath(arg);
				}
				break;
			
				case STATE_BASE:
				{
					options.setBaseSource(new File(arg));
					state = STATE_INIT;
				}
				break;
				
				case STATE_OUT:
				{
					options.setOutWad(new File(arg));
					state = STATE_INIT;
				}
				break;
				
			}
			i++;
		}
		
		return options;
	}

	/**
	 * Calls the utility using a set of options.
	 * @param options the options to call with.
	 * @return the error code.
	 */
	public static int call(Options options)
	{
		try {
			return (int)(asCallable(options).call());
		} catch (Exception e) {
			e.printStackTrace(options.stderr);
			return ERROR_UNKNOWN;
		}
	}
	
	/**
	 * Creates a {@link Callable} for this utility.
	 * @param options the options to use.
	 * @return a Callable that returns the process error.
	 */
	public static Callable<Integer> asCallable(Options options)
	{
		return new Context(options);
	}
	
	public static void main(String[] args)
	{
		if (args.length == 0)
		{
			splash(System.out);
			usage(System.out);
			System.exit(-1);
			return;
		}
	
		try {
			System.exit(call(options(System.out, System.err, System.in, args)));
		} catch (OptionParseException e) {
			System.err.println(e.getMessage());
			System.exit(ERROR_BAD_OPTIONS);
		}
	}

	/**
	 * Prints the splash.
	 * @param out the print stream to print to.
	 */
	private static void splash(PrintStream out)
	{
		out.println("WTEXport v" + Version.WTEXPORT + " by Matt Tropiano (using DoomStruct v" + Version.DOOMSTRUCT + ")");
	}

	/**
	 * Prints the usage.
	 * @param out the print stream to print to.
	 */
	private static void usage(PrintStream out)
	{
		out.println("Usage: wtexport [--help | -h | --version]");
		out.println("                [files] --base-wad [base] --output [target] [--create | --add] [switches]");
	}

	/**
	 * Prints the changelog.
	 * @param out the print stream to print to.
	 */
	private static void changelog(PrintStream out, String name)
	{
		String line;
		int i = 0;
		try (BufferedReader br = IOUtils.openTextStream(Environment.getResource("docs/changelogs/CHANGELOG-" + name + ".md")))
		{
			while ((line = br.readLine()) != null)
			{
				if (i >= 3) // eat the first three lines
					out.println(line);
				i++;
			}
		} 
		catch (IOException e) 
		{
			out.println("****** ERROR: Cannot read CHANGELOG ******");
		}
	}
	
	// Prints the usage message.
	private static void help(PrintStream out)
	{
		out.println("    --help                Prints help and exits.");
		out.println("    -h");
		out.println();
		out.println("    --version             Prints version, and exits.");
		out.println();
		out.println("    --changelog           Prints the changelog, and exits.");
		out.println();
		out.println("    --gui                 Starts the GUI version of this program.");
		out.println();
		out.println("    --gui-wtexscan        Starts the GUI version of this program that also");
		out.println("                          uses WTexScan to generate the list.");
		out.println();
		out.println("[files]:");
		out.println("    <filenames>           A valid PK3 file or directory (that contains the");
		out.println("                          textures to extract). Accepts wildcards for multiple");
		out.println("                          PK3 files.");
		out.println();
		out.println("    --base-source [base]  The PK3/WAD file or directory to use for reference");
		out.println("    -b [base]             for extraction. Any texture resources found in this");
		out.println("                          file are NOT extracted.");
		out.println();
		out.println("    --output [wad]        The output PK3 file.");
		out.println("    -o [wad]");
		out.println();
		out.println("    --create              If specified, the specified output PK3 file is");
		out.println("    -c                    created. If the output file already exists, it");
		out.println("                          is replaced COMPLETELY (be careful)!");
		out.println();
		out.println("    --add                 If specified, if the output PK3 exists, the target");
		out.println("    -a                    is reopened, and the extracted contents are");
		out.println("                          APPENDED to it. If the PK3 does not exist, it is");
		out.println("                          created.");
		out.println();
		out.println("[switches]:");
		out.println("    --no-animated         If specified, do not include other textures in");
		out.println("                          a texture's animation sequence, and ignore ANIMATED");
		out.println("                          lumps.");
		out.println();
		out.println("    --no-switches         If specified, do not include other textures in");
		out.println("                          a texture's switch sequence, and ignore SWITCHES");
		out.println("                          lumps.");
		out.println();
		out.println("Input List");
		out.println("==========");
		out.println();
		out.println("The input list of textures and flats are a newline-separated list read from");
		out.println("STDIN, with the texture and flat list separated by \":textures\" and \":flats\"");
		out.println("entries, terminated by \":end\". Blank lines and lines prefixed with \"#\"");
		out.println("are ignored.");
		out.println();
		out.println("Example:");
		out.println();
		out.println(":textures");
		out.println("GRENWAL1");
		out.println("GRENWAL2");
		out.println("GRENWAL3");
		out.println("GRENWAL4");
		out.println("RAILING");
		out.println("XXMETL02");
		out.println("XXMETL03");
		out.println();
		out.println(":flats");
		out.println("# This is a comment.");
		out.println("ICHOR01");
		out.println("ICHOR02");
		out.println("ICHOR03");
		out.println("ICHOR04");
		out.println();
		out.println(":end");
		out.println();
		out.println("The utilities WTEXLIST and WTEXSCAN already produce a list formatted this way.");
	}

}
