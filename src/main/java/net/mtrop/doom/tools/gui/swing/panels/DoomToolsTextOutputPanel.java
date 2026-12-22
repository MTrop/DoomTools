/*******************************************************************************
 * Copyright (c) 2020-2026 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.gui.swing.panels;

import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Deque;
import java.util.LinkedList;

import javax.swing.JTextArea;

import net.mtrop.doom.tools.gui.managers.DoomToolsLogger;
import net.mtrop.doom.tools.struct.LoggingFactory.Logger;
import net.mtrop.doom.tools.struct.util.FileUtils;
import net.mtrop.doom.tools.struct.util.IOUtils;

/**
 * Text output panel.
 * This panel also provides two streams for writing to the text panel like a console or to an optional log file.
 * Both streams are synchronized such that output does not step on each other.
 * @author Matthew Tropiano
 */
public class DoomToolsTextOutputPanel extends JTextArea
{
	private static final long serialVersionUID = -1405465151452714437L;

	/** Logger. */
	private static final Logger LOG = DoomToolsLogger.getLogger(DoomToolsTextOutputPanel.class); 

	private static final Font DEFAULT_FONT = new Font("Monospaced", Font.PLAIN, 12);
	
	private Object printMutex;
	private Writer logFileWriter;
	private Deque<byte[]> outQueue;
	private Deque<byte[]> errQueue;
	private volatile PrinterThread thread;
	
	/**
	 * Creates a new output panel.
	 */
	public DoomToolsTextOutputPanel()
	{
		super(25, 84);
		this.printMutex = new Object();
		this.logFileWriter = null;
		this.outQueue = new LinkedList<>();
		this.errQueue = new LinkedList<>();
		setFont(DEFAULT_FONT);
		setEditable(false);
	}

	/**
	 * Creates a new output panel.
	 * @param logFile the file to log the output to.
	 */
	public DoomToolsTextOutputPanel(File logFile)
	{
		this();
		this.logFileWriter = null;
		try {
			if (FileUtils.createPathForFile(logFile))
				this.logFileWriter = new OutputStreamWriter(new FileOutputStream(logFile));
		} catch (FileNotFoundException e) {
			LOG.error(e, "Could not open log file.");
		}
	}

	/**
	 * Writes a character to this panel.
	 * @param c the character.
	 */
	public void writeChar(char c)
	{
		synchronized (printMutex) 
		{
			append(String.valueOf(c));
			setCaretPosition(getDocument().getLength());
		}
	}
	
	/**
	 * Writes a string to this panel.
	 * @param str the string.
	 */
	public void writeString(String str)
	{
		synchronized (printMutex) 
		{
			append(str);
			setCaretPosition(getDocument().getLength());
		}
	}
	
	/**
	 * @return an output stream to use for printing to the text area.
	 */
	public OutputStream getOutputStream()
	{
		return new Printer(outQueue);
	}
	
	/**
	 * @return an error stream to use for printing to the text area.
	 */
	public OutputStream getErrorStream()
	{
		return new Printer(errQueue);
	}
	
	/**
	 * @return a print stream to use for printing to the text area.
	 */
	public PrintStream getPrintStream()
	{
		return new PrintStream(new Printer(outQueue)); // do not enable flush - Printer auto-flushes.
	}
	
	/**
	 * @return a print stream to use for printing to the text area (error stream).
	 */
	public PrintStream getErrorPrintStream()
	{
		return new PrintStream(new Printer(errQueue)); // do not enable flush - Printer auto-flushes.
	}
	
	private void activateThread()
	{
		if (thread != null)
			return;
		
		thread = new PrinterThread();
		thread.start();
	}
	
	private void deactivateThread()
	{
		thread.interrupt();
		thread = null;
	}
	
	private class Printer extends OutputStream
	{
		private ByteArrayOutputStream buffer;
		private Deque<byte[]> targetQueue;

		public Printer(Deque<byte[]> targetQueue)
		{
			this.buffer = new ByteArrayOutputStream(512);
			this.targetQueue = targetQueue;
		}
		
		@Override
		public void close() throws IOException
		{
			flush();
		}
		
		@Override
		public void flush() throws IOException 
		{
			if (buffer.size() == 0)
				return;

			synchronized (targetQueue) 
			{
				targetQueue.add(buffer.toByteArray());
			}
			
			buffer.reset();
			activateThread();
		}
		
		@Override
		public void write(int b) throws IOException 
		{
			buffer.write(b);
			if (b == '\n')
				flush();
		}
		
	}
	
	private class PrinterThread extends Thread
	{
		private StringWriter charBuffer;

		private PrinterThread()
		{
			super("DoomToolsTextPrinterThread");
			setDaemon(true);
			this.charBuffer = new StringWriter(512);
		}
		
		private void dumpText(byte[] data)
		{
			try (Reader reader = new StringReader(new String(data)))
			{
				charBuffer.getBuffer().delete(0, charBuffer.getBuffer().length());
				IOUtils.relay(reader, charBuffer);
				if (logFileWriter != null)
				{
					logFileWriter.append(charBuffer.toString());
					logFileWriter.flush();
				}
			} 
			catch (IOException e) 
			{
				// Should not happen.
			}
			writeString(charBuffer.toString());
		}
		
		@Override
		public void run() 
		{
			// attempt to cluster together streams on output
			try {
				while (!outQueue.isEmpty() || !errQueue.isEmpty())
				{
					while (!outQueue.isEmpty())
					{
						synchronized (outQueue) 
						{
							while (!outQueue.isEmpty())
								dumpText(outQueue.pollFirst());
						}
						sleep(50);
					}
					while (!errQueue.isEmpty())
					{
						synchronized (errQueue) 
						{
							while (!errQueue.isEmpty())
								dumpText(errQueue.pollFirst());
						}
						sleep(50);
					}
				}
			} catch (InterruptedException e) {
				// quit
			}
			deactivateThread();
		}
		
	}
	
}
