/*******************************************************************************
 * Copyright (c) 2020-2024 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import java.util.zip.ZipException;
import java.util.zip.ZipOutputStream;

import net.mtrop.doom.DoomPK3;
import net.mtrop.doom.Wad;
import net.mtrop.doom.WadFile;
import net.mtrop.doom.exception.TextureException;
import net.mtrop.doom.exception.WadException;
import net.mtrop.doom.object.BinaryObject;
import net.mtrop.doom.struct.io.SerializerUtils;
import net.mtrop.doom.texture.Animated;
import net.mtrop.doom.texture.CommonTexture;
import net.mtrop.doom.texture.CommonTextureList;
import net.mtrop.doom.texture.DoomTextureList;
import net.mtrop.doom.texture.PatchNames;
import net.mtrop.doom.texture.StrifeTextureList;
import net.mtrop.doom.texture.Switches;
import net.mtrop.doom.texture.TextureSet;
import net.mtrop.doom.texture.TextureSet.Texture;
import net.mtrop.doom.tools.common.Utility;
import net.mtrop.doom.tools.exception.OptionParseException;
import net.mtrop.doom.tools.gui.DoomToolsGUIMain;
import net.mtrop.doom.tools.gui.DoomToolsGUIMain.ApplicationNames;
import net.mtrop.doom.tools.struct.util.FileUtils;
import net.mtrop.doom.tools.struct.util.IOUtils;
import net.mtrop.doom.tools.struct.util.ObjectUtils;
import net.mtrop.doom.tools.wtexport.TextureTables;
import net.mtrop.doom.util.NameUtils;
import net.mtrop.doom.util.TextureUtils;

/**
 * Main class for TexMove.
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

	public static final String SWITCH_CHANGELOG = "--changelog";
	public static final String SWITCH_GUI = "--gui";
	public static final String SWITCH_GUI2 = "--gui-wtexscan";
	public static final String SWITCH_HELP1 = "--help";
	public static final String SWITCH_HELP2 = "-h";
	public static final String SWITCH_VERSION = "--version";
	public static final String SWITCH_BASE1 = "--base-wad";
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

		private Context(Options options)
		{
			this.options = options;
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
		 * Attempts to open an existing WAD file.
		 * @param f the file path.
		 * @param create if true, create it if it does not exist.
		 * @return the created, open WadFile.
		 */
		private WadFile openWadFile(File f, boolean create)
		{
			try {
				if (f.exists())
					return new WadFile(f);
				else if (create)
					return WadFile.createWadFile(f);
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

			/* STEP 1 : Scan all incoming WADs/PK3s so we know where crap is. */
			
		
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
		private Set<String> patchHash;
		private Set<String> flatHash;
		private Set<String> textureHash;
		
		private TextureSet textureSet;
		private List<EntryData> patchData;
		private List<EntryData> flatData;
		private List<EntryData> textureData;
		private Animated animatedData;
		private Switches switchesData;
		
		public ExportSet()
		{
			this.flatHash = new HashSet<>();
			this.patchHash = new HashSet<>();
			this.textureHash = new HashSet<>();
			
			this.textureSet = null;
			this.patchData = new ArrayList<EntryData>();
			this.flatData = new ArrayList<EntryData>();
			this.textureData = new ArrayList<EntryData>();
			this.animatedData = new Animated();
			this.switchesData = new Switches();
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
	private static class Unit
	{
		/** File path. */
		File file; 

		/** Names in TEXTURE1/2. */
		Set<String> textureNames;
		
		/** Patch ENTRY indices. */
		HashMap<String, Integer> patchIndices; 		
		/** Flat ENTRY indices. */
		HashMap<String, Integer> flatIndices;
		/** Namespace texture ENTRY indices. */
		HashMap<String, Integer> textureIndices; 

		/** Animated texture map. */
		HashMap<String, String[]> animatedTexture;
		/** Animated texture map. */
		HashMap<String, String[]> animatedFlat;
		/** Switches map. */
		HashMap<String, String> switchMap;

		// NOTE: The following lists are NOT sorted for a reason.
		// In order to grab the correct textures between the indices of the Animated
		// textures, the order must be preserved ALWAYS!

		// In the future, there should maybe be a better type of check to speed some things
		// up, but I'm leaving it for now since I'm really f'in tired and it works. -MTrop
		
		/** Texture names. */
		List<String> textureList;
		/** Flat names. */
		List<String> flatList;
		
		Animated animated;
		Switches switches;

		private Unit()
		{
			this.textureNames = null;

			this.patchIndices = new HashMap<String, Integer>();
			this.flatIndices = new HashMap<String, Integer>();
			this.textureIndices = new HashMap<String, Integer>();
			
			this.animatedTexture = new HashMap<String, String[]>();
			this.animatedFlat = new HashMap<String, String[]>();
			this.switchMap = new HashMap<String, String>();
			
			this.textureList = new ArrayList<>();
			this.flatList = new ArrayList<>();
			this.animated = new Animated();
			this.switches = new Switches();
		}
		
		private static Unit create(WadFile file)
		{
			Unit out = new Unit();
			out.file = new File(file.getFilePath());
			return out;
		}
		
		private static Unit create(DoomPK3 file)
		{
			Unit out = new Unit();
			out.file = new File(file.getFilePath());
			return out;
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
		out.println("    <filenames>           A valid WAD file (that contains the textures to");
		out.println("                          extract). Accepts wildcards for multiple WAD files.");
		out.println();
		out.println("    --base-wad [base]     The WAD file to use for reference for extraction.");
		out.println("    -b [base]             Any texture resources found in this file are NOT");
		out.println("                          extracted, except for the TEXTUREx and PNAMES lumps");
		out.println("                          to use as a base. (Usually an IWAD)");
		out.println();
		out.println("    --output [wad]        The output WAD file.");
		out.println("    -o [wad]");
		out.println();
		out.println("    --create              If specified, the specified output WAD file is");
		out.println("    -c                    created, TEXTUREx and PNAMES lumps are overwritten, and the");
		out.println("                          extracted contents are APPENDED to it. If the output");
		out.println("                          file already exists, it is replaced COMPLETELY");
		out.println("                          (be careful)!");
		out.println();
		out.println("    --add                 If specified, if the output WAD exists, the target's");
		out.println("    -a                    TEXTUREx and PNAMES lumps are overwritten, and the");
		out.println("                          extracted contents are APPENDED to it. If the WAD");
		out.println("                          does not exist, it is created.");
		out.println();
		out.println("[switches]:");
		out.println("    --null-texture [tex]  If specified, the next argument is the null");
		out.println("                          texture that is always sorted first.");
		out.println();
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
