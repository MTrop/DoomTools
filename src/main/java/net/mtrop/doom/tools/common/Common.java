/*******************************************************************************
 * Copyright (c) 2020-2024 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import net.mtrop.doom.tools.Environment;
import net.mtrop.doom.tools.struct.ProcessCallable;
import net.mtrop.doom.tools.struct.ReplacerReader;
import net.mtrop.doom.tools.struct.util.IOUtils;
import net.mtrop.doom.tools.struct.util.OSUtils;
import net.mtrop.doom.tools.struct.util.ObjectUtils;

/**
 * Common shared functions.
 * @author Matthew Tropiano
 */
public final class Common
{
	/** Version number map. */
	private static final Map<String, String> VERSION_MAP = new HashMap<>();
	
	private static final ThreadLocal<byte[]> BYTE_THRESHOLD = ThreadLocal.withInitial(() -> new byte[1024]);
	
	/**
	 * Gets the embedded version string for a tool name.
	 * If there is no embedded version, this returns "SNAPSHOT".
	 * @param name the name of the tool. 
	 * @return the version string or "SNAPSHOT"
	 */
	public static String getVersionString(String name)
	{
		if (VERSION_MAP.containsKey(name))
			return VERSION_MAP.get(name);
		
		String out = null;
		try (InputStream in = Environment.getResource("net/mtrop/doom/tools/" + name + ".version")) {
			if (in != null)
				VERSION_MAP.put(name, out = IOUtils.getTextualContents(in, "UTF-8").trim());
		} catch (IOException e) {
			/* Do nothing. */
		}
		
		return out != null ? out : "SNAPSHOT";
	}
	
	/**
	 * Gets the embedded "no update allowed" message.
	 * This is for packages that must be updated via a package manager.
	 * No message (<code>null</code>) means this can update the usual route.
	 * @return the message, or null for no message.
	 */
	public static String getNoUpdateString()
	{
		String out = null;
		try (InputStream in = Environment.getResource("net/mtrop/doom/tools/noupdate.message")) {
			if (in != null)
				out = IOUtils.getTextualContents(in, "UTF-8").trim();
		} catch (IOException e) {
			/* Do nothing. */
		}
		
		return out;
	}
	
	/**
	 * Opens an {@link InputStream} to a resource using the current thread's {@link ClassLoader}.
	 * Assumes platform default encoding.
	 * @param pathString the resource pathname.
	 * @return an open {@link InputStream} for reading the resource or null if not found.
	 * @see ClassLoader#getResourceAsStream(String)
	 */
	public static Reader openResourceReader(String pathString)
	{
		InputStream in = Environment.getResource(pathString);
		return in != null ? new InputStreamReader(in) : null;
	}

	/**
	 * Cleans a directory.
	 * @param directory the directory.
	 * @param deleteTop if true, delete the directory too.
	 * @return true if everything was deleted successfully, false otherwise.
	 */
	public static boolean cleanDirectory(File directory, boolean deleteTop)
	{
		boolean out = true;
		
		File[] dirFiles = directory.listFiles();
		if (dirFiles == null)
			return false;
		
		for (File f : directory.listFiles())
		{
			if (f.isDirectory())
				out = out && cleanDirectory(f, true);
			else
				out = out && f.delete();
		}
		if (deleteTop)
			out = out && directory.delete();
		return out;
	}
	
	/**
	 * Creates a new instance of a class from a class type.
	 * This essentially calls {@link Class#getDeclaredConstructor(Class...)} with no arguments 
	 * and {@link Class#newInstance()}, but wraps the call in a try/catch block that only throws an exception if something goes wrong.
	 * @param <T> the return object type.
	 * @param clazz the class type to instantiate.
	 * @return a new instance of an object.
	 * @throws RuntimeException if instantiation cannot happen, either due to
	 * a non-existent constructor or a non-visible constructor.
	 */
	public static <T> T create(Class<T> clazz)
	{
		Object out = null;
		try {
			out = clazz.getDeclaredConstructor().newInstance();
		} catch (SecurityException ex) {
			throw new RuntimeException(ex);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (InstantiationException e) {
			throw new RuntimeException(e);
		} catch (IllegalArgumentException e) {
			throw new RuntimeException(e);
		} catch (InvocationTargetException e) {
			throw new RuntimeException(e);
		} catch (NoSuchMethodException e) {
			throw new RuntimeException(e);
		}
		
		return clazz.cast(out);
	}
	
	/**
	 * Exports a shell script to a directory.
	 * @param resourceName the source resource to read from.
	 * @param mainClass the main class to invoke.
	 * @param options the JVM options.
	 * @param jarName the JAR file name to invoke, if embedded JAR script.
	 * @param javaexe the executable name.
	 * @param target the target file to write to.
	 * @throws IOException if the file could not be written.
	 * @throws SecurityException if file could not be created due to permissioning.
	 */
	public static void copyShellScript(String resourceName, Class<?> mainClass, String options, String jarName, String javaexe, File target) throws IOException
	{
		try (
			ReplacerReader reader = new ReplacerReader(Common.openResourceReader(resourceName), "{{", "}}");
			OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(target))
		){
			reader
				.replace("JAVA_OPTIONS", options)
				.replace("JAVA_EXENAME", javaexe)
				.replace("MAIN_CLASSNAME", mainClass.getCanonicalName())
				.replace("JAR_NAME", jarName)
			;
			
			IOUtils.relay(reader, writer);
		}
	}
	
	/**
	 * Creates a Java process callable using some common Java options.
	 * @param mainClass the class.
	 * @return the new process callable.
	 */
	public static ProcessCallable spawnJava(Class<?> mainClass)
	{
		return ProcessCallable.java(mainClass, "-Xms64M", "-Xmx4G");
	}
	
	/**
	 * Opens the system explorer/finder to highlight a file.
	 * @param target the target file to open.
	 * @return true if the command succeeded, false if not.
	 */
	public static boolean openInSystemBrowser(File target)
	{
		ProcessCallable pc = 
			OSUtils.isWindows() ? ProcessCallable.create("explorer.exe", "/select,"+target.getAbsolutePath()) :
			OSUtils.isOSX() ? ProcessCallable.create("open", target.getAbsoluteFile().getParent()) :
			null;
		
		if (pc == null)
			return false;

		try {
			pc.exec();
		} catch (IOException e) {
			return false;
		}
		return true;
	}
	
	/**
	 * Opens the terminal at a specific directory.
	 * @param target the target directory to open.
	 * @return true if the command succeeded, false if not.
	 */
	public static boolean openTerminalAtDirectory(File target)
	{
		ProcessCallable pc = null;
		if (OSUtils.isWindows())
			pc = ProcessCallable.create("cmd.exe", "/k", "start").setWorkingDirectory(target);
		else if (OSUtils.isOSX())
			pc = ProcessCallable.create("open", "-a", "Terminal", target.getAbsolutePath()).setWorkingDirectory(target);
		// TODO: Need to test these on Linux.
		else if (OSUtils.onPath("xterm"))
			pc = ProcessCallable.create("xterm").setWorkingDirectory(target);
		else if (OSUtils.onPath("zsh"))
			pc = ProcessCallable.create("zsh").setWorkingDirectory(target);
		else if (OSUtils.onPath("sh"))
			pc = ProcessCallable.create("sh").setWorkingDirectory(target);
		
		if (pc == null)
			return false;

		try {
			pc.exec();
		} catch (IOException e) {
			return false;
		}
		return true;
	}

	/**
	 * Checks if a file is a binary file via a simple data test.
	 * @param file the file to inspect.
	 * @return true if so, false if not.
	 */
	public static boolean isBinaryFile(File file)
	{
		byte[] buffer = BYTE_THRESHOLD.get();
		try (RandomAccessFile raf = new RandomAccessFile(file, "r"))
		{
			int amt = raf.read(buffer);
			for (int i = 0; i < amt; i++)
			{
				int value = (buffer[i] & 0x0ff); 
				if (value > 127 || (value >= 0 && value <= 5))
					return true;
			}
			return false;
		} 
		catch (FileNotFoundException e) 
		{
			return false;
		} 
		catch (IOException e) 
		{
			return false;
		} 
		catch (SecurityException e) 
		{
			return false;
		}
		
	}

	/**
	 * Creates properties from a project's properties files.
	 * @param projectDirectory the project directory.
	 * @return the combined properties for a project.
	 * @throws IOException if the properties files could not be read.
	 */
	public static Properties createProjectProperties(File projectDirectory) throws IOException
	{
		Properties properties = new Properties();
		File projectPropertiesFile = new File(projectDirectory + File.separator + "doommake.project.properties");
		File propertiesFile = new File(projectDirectory + File.separator + "doommake.properties");
		if (projectPropertiesFile.exists())
			mergeProperties(properties, projectPropertiesFile);
		if (propertiesFile.exists())
			mergeProperties(properties, propertiesFile);
		return properties;
	}

	private static void mergeProperties(Properties properties, File projectPropertiesFile) throws IOException
	{
		try (FileInputStream fis = new FileInputStream(projectPropertiesFile)) 
		{
			properties.load(fis);
		} 
	}

	/**
	 * Gets a file path for a project's path that is in a project directory. 
	 * @param projectDirectory the project directory root.
	 * @param properties the properties to look into.
	 * @param property the property name.
	 * @param defaultValue the default value, if not found.
	 * @return the project path.
	 */
	public static File getProjectPropertyPath(File projectDirectory, Properties properties, String property, String defaultValue)
	{
		String path = properties.getProperty(property);
		if (ObjectUtils.isEmpty(path))
			path = defaultValue;
		return new File(projectDirectory.getPath() + File.separator + path);
	}

}
