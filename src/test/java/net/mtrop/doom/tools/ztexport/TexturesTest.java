package net.mtrop.doom.tools.ztexport;

import java.io.File;
import java.io.IOException;

import net.mtrop.doom.object.TextObject;

public final class TexturesTest 
{
	@SuppressWarnings("unused")
	public static void main(String[] args) throws IOException
	{
		Textures tex = TextObject.read(Textures.class, new File(args[0]));
		System.out.println();
	}
}
