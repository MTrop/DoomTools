package net.mtrop.doom.tools.ztexport;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

import net.mtrop.doom.object.TextObject;
import net.mtrop.doom.struct.Lexer;

/**
 * A TEXTURES entry from ZDoom and ZDoom family ports.
 * @author Matthew Tropiano
 */
public class Textures implements TextObject 
{
	// TODO: Finish me.
	
	@Override
	public void readText(Reader reader) throws IOException
	{
		// TODO: Finish me.
	}

	@Override
	public void writeText(Writer writer) throws IOException
	{
		// TODO: Finish me.
	}
	
	public static class Component
	{
		public enum Type
		{
			PATCH,
			GRAPHIC,
			SPRITE;
		}
		
		public enum Style
		{
			ADD,
			COPY,
			COPYALPHA,
			COPYNEWALPHA,
			MODULATE,
			OVERLAY,
			REVERSESUBSTRACT,
			SUBTRACT,
			TRANSLUCENT;
		}
		
		// TODO: Finish this.
		
		private String name;
		private int originX;
		private int originY;
		
		
	}

	// Lexer kernel for TEXTURES entry.
	private static class Kernel extends Lexer.Kernel
	{
		private static final int TYPE_COMMA = 0;
		private static final int TYPE_LBRACE = 1;
		private static final int TYPE_RBRACE = 2;

		private static final int TYPE_OPTIONAL = 5;
		private static final int TYPE_TEXTURE = 6;
		private static final int TYPE_SPRITE = 7;
		private static final int TYPE_GRAPHIC = 8;
		private static final int TYPE_WALLTEXTURE = 9;
		private static final int TYPE_FLAT = 10;
		
		private static final int TYPE_XSCALE = 20;
		private static final int TYPE_YSCALE = 21;
		private static final int TYPE_OFFSET = 22;
		private static final int TYPE_WORLDPANNING = 23;
		private static final int TYPE_NULLTEXTURE = 24;
		private static final int TYPE_NOTRIM = 25;
		private static final int TYPE_NODECALS = 26;

		private static final int TYPE_PATCH = 30;
		private static final int TYPE_FLIPX = 31;
		private static final int TYPE_FLIPY = 32;
		private static final int TYPE_USEOFFSETS = 33;
		private static final int TYPE_ROTATE = 34;
		private static final int TYPE_TRANSLATION = 35;
		private static final int TYPE_BLEND = 36;
		private static final int TYPE_ALPHA = 37;
		private static final int TYPE_STYLE = 38;

		private static final int TYPE_DESATURATE = 40;
		private static final int TYPE_BLUE = 41;
		private static final int TYPE_GOLD = 42;
		private static final int TYPE_GREEN = 43;
		private static final int TYPE_ICE = 44;
		private static final int TYPE_INVERSE = 45;
		private static final int TYPE_RED = 46;

		private static final int TYPE_ADD = 50;
		private static final int TYPE_COPY = 51;
		private static final int TYPE_COPYALPHA = 52;
		private static final int TYPE_COPYNEWALPHA = 53;
		private static final int TYPE_MODULATE = 54;
		private static final int TYPE_OVERLAY = 55;
		private static final int TYPE_REVERSESUBSTRACT = 56;
		private static final int TYPE_SUBTRACT = 57;
		private static final int TYPE_TRANSLUCENT = 58;
		
		private Kernel()
		{
			setDecimalSeparator('.');
			
			addDelimiter(",", TYPE_COMMA);
			addDelimiter("{", TYPE_LBRACE);
			addDelimiter("}", TYPE_RBRACE);

			addCommentDelimiter("/*", "*/");
			addCommentLineDelimiter("//");
			
			addCaseInsensitiveKeyword("optional", TYPE_OPTIONAL);
			addCaseInsensitiveKeyword("texture", TYPE_TEXTURE);
			addCaseInsensitiveKeyword("sprite", TYPE_SPRITE);
			addCaseInsensitiveKeyword("graphic", TYPE_GRAPHIC);
			addCaseInsensitiveKeyword("walltexture", TYPE_WALLTEXTURE);
			addCaseInsensitiveKeyword("flat", TYPE_FLAT);
			
			addCaseInsensitiveKeyword("xscale", TYPE_XSCALE);
			addCaseInsensitiveKeyword("yscale", TYPE_YSCALE);
			addCaseInsensitiveKeyword("offset", TYPE_OFFSET);
			addCaseInsensitiveKeyword("worldpanning", TYPE_WORLDPANNING);
			addCaseInsensitiveKeyword("nulltexture", TYPE_NULLTEXTURE);
			addCaseInsensitiveKeyword("notrim", TYPE_NOTRIM);
			addCaseInsensitiveKeyword("nodecals", TYPE_NODECALS);

			addCaseInsensitiveKeyword("patch", TYPE_PATCH);
			addCaseInsensitiveKeyword("flipx", TYPE_FLIPX);
			addCaseInsensitiveKeyword("flipy", TYPE_FLIPY);
			addCaseInsensitiveKeyword("useoffsets", TYPE_USEOFFSETS);
			addCaseInsensitiveKeyword("rotate", TYPE_ROTATE);
			addCaseInsensitiveKeyword("translation", TYPE_TRANSLATION);
			addCaseInsensitiveKeyword("blend", TYPE_BLEND);
			addCaseInsensitiveKeyword("alpha", TYPE_ALPHA);
			addCaseInsensitiveKeyword("style", TYPE_STYLE);

			addCaseInsensitiveKeyword("desaturate", TYPE_DESATURATE);
			addCaseInsensitiveKeyword("blue", TYPE_BLUE);
			addCaseInsensitiveKeyword("gold", TYPE_GOLD);
			addCaseInsensitiveKeyword("green", TYPE_GREEN);
			addCaseInsensitiveKeyword("ice", TYPE_ICE);
			addCaseInsensitiveKeyword("inverse", TYPE_INVERSE);
			addCaseInsensitiveKeyword("red", TYPE_RED);

			addCaseInsensitiveKeyword("add", TYPE_ADD);
			addCaseInsensitiveKeyword("copy", TYPE_COPY);
			addCaseInsensitiveKeyword("copyalpha", TYPE_COPYALPHA);
			addCaseInsensitiveKeyword("copynewalpha", TYPE_COPYNEWALPHA);
			addCaseInsensitiveKeyword("modulate", TYPE_MODULATE);
			addCaseInsensitiveKeyword("overlay", TYPE_OVERLAY);
			addCaseInsensitiveKeyword("reversesubtract", TYPE_REVERSESUBSTRACT);
			addCaseInsensitiveKeyword("subtract", TYPE_SUBTRACT);
			addCaseInsensitiveKeyword("translucent", TYPE_TRANSLUCENT);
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
		
		private void startParse() throws Lexer.Parser.Exception
		{
			// TODO: Finish this.
		}
		
	}
	
}
