/*******************************************************************************
 * Copyright (c) 2026 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.ztexport;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.List;
import java.util.Map;

import net.mtrop.doom.object.TextObject;
import net.mtrop.doom.struct.Lexer;


/**
 * ANIMated DEFinitionS for ZDoom Family ports.
 * @author Matthew Tropiano
 */
public class AnimDefs implements TextObject
{

	/**
	 * Merges an AnimDefs object into this one.
	 * @param animdefs the AnimDefs object to merge.
	 */
	public void mergeFrom(AnimDefs animdefs)
	{
		// TODO Auto-generated method stub
	}
	
	@Override
	public void readText(Reader reader) throws IOException
	{
		// TODO Auto-generated method stub
	}

	@Override
	public void writeText(Writer writer) throws IOException
	{
		// TODO Auto-generated method stub
	}
	
	public enum TextureType
	{
		TEXTURE,
		FLAT;
	}

	public enum RenderType
	{
		CANVAS,
		CAMERA;
	}	
	
	public enum DurationType
	{
		TICS,
		RANDOM;
	}

	public enum WarpType
	{
		WARP,
		WARP2;
	}

	public enum AnimationType
	{
		NORMAL,
		OSCILLATE,
		RANDOM,
		DOOR;
	}

	public static class Animation
	{
		private TextureType type;
		private boolean optional;
		private List<Picture> pics;
		
		// TODO: Finish this.
		
	}
	
	public static class Picture
	{
		// TODO: Finish this.
	}
	
	// Lexer kernel for TEXTURES entry.
	private static class Kernel extends Lexer.Kernel
	{
		private static final int TYPE_OPTIONAL = 0;
		private static final int TYPE_TEXTURE = 1;
		private static final int TYPE_FLAT = 2;
		
		private static final int TYPE_PIC = 5;
		private static final int TYPE_TICS = 6;
		private static final int TYPE_RAND = 7;
		private static final int TYPE_OSCILLATE = 8;
		private static final int TYPE_ALLOWDECALS = 9;
		private static final int TYPE_SOUND = 10;
		private static final int TYPE_ON = 11;
		private static final int TYPE_OFF = 12;
		private static final int TYPE_NOTRIM = 13;
	
		private static final int TYPE_WARP = 20;
		private static final int TYPE_WARP2 = 21;

		private static final int TYPE_ANIMATEDDOOR = 25;
		private static final int TYPE_OPENSOUND = 26;
		private static final int TYPE_CLOSESOUND = 27;

		private static final int TYPE_CAMERATEXTURE = 30;
		private static final int TYPE_CANVASTEXTURE = 31;
		private static final int TYPE_FIRETEXTURE = 32;

		private static final int TYPE_PALETTE = 35;
		private static final int TYPE_COLOR = 36;

		private Kernel()
		{
			setDecimalSeparator('.');
			
			addCommentDelimiter("/*", "*/");
			addCommentLineDelimiter("//");
			
			addCaseInsensitiveKeyword("optional", TYPE_OPTIONAL);
			addCaseInsensitiveKeyword("texture", TYPE_TEXTURE);
			addCaseInsensitiveKeyword("flat", TYPE_FLAT);
			
			addCaseInsensitiveKeyword("pic", TYPE_PIC);
			addCaseInsensitiveKeyword("tics", TYPE_TICS);
			addCaseInsensitiveKeyword("rand", TYPE_RAND);
			addCaseInsensitiveKeyword("oscillate", TYPE_OSCILLATE);
			addCaseInsensitiveKeyword("allowdecals", TYPE_ALLOWDECALS);
			addCaseInsensitiveKeyword("sound", TYPE_SOUND);
			addCaseInsensitiveKeyword("on", TYPE_ON);
			addCaseInsensitiveKeyword("off", TYPE_OFF);
			addCaseInsensitiveKeyword("notrim", TYPE_NOTRIM);
		
			addCaseInsensitiveKeyword("warp", TYPE_WARP);
			addCaseInsensitiveKeyword("warp2", TYPE_WARP2);

			addCaseInsensitiveKeyword("animateddoor", TYPE_ANIMATEDDOOR);
			addCaseInsensitiveKeyword("opensound", TYPE_OPENSOUND);
			addCaseInsensitiveKeyword("closesound", TYPE_CLOSESOUND);

			addCaseInsensitiveKeyword("cameratexture", TYPE_CAMERATEXTURE);
			addCaseInsensitiveKeyword("canvastexture", TYPE_CANVASTEXTURE);
			addCaseInsensitiveKeyword("firetexture", TYPE_FIRETEXTURE);

			addCaseInsensitiveKeyword("palette", TYPE_PALETTE);
			addCaseInsensitiveKeyword("color", TYPE_COLOR);
		}
	}

	// Parser for TEXTURES entry.
	private static class Parser extends Lexer.Parser
	{
		private static final Kernel KERNEL = new Kernel();
		
		private Textures textures;
		
		private Parser(Textures textures, Reader reader)
		{
			super(new Lexer(KERNEL, reader));
			this.textures = textures;
		}
		
		public void startParse()
		{
			nextToken();
			while (currentToken() != null)
				parseEntry();
		}
		
		private void parseEntry()
		{
		}
			
		private Float matchFloat()
		{
			if (currentType(Kernel.TYPE_NUMBER))
			{
				String out = currentLexeme();
				nextToken();
				return Float.parseFloat(out);
			}
			return null;
		}
	
		private Integer matchInteger()
		{
			if (currentType(Kernel.TYPE_NUMBER))
			{
				String out = currentLexeme();
				nextToken();
				return Integer.parseInt(out);
			}
			return null;
		}
	
		private String matchName()
		{
			if (currentType(Kernel.TYPE_STRING, Kernel.TYPE_IDENTIFIER))
			{
				String out = currentLexeme();
				nextToken();
				return out;
			}
			return null;
		}
		
	}

}
