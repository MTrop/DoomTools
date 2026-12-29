package net.mtrop.doom.tools.ztexport;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import net.mtrop.doom.object.TextObject;

public final class AnimDefsTest 
{
	@SuppressWarnings("unused")
	public static void main(String[] args) throws IOException
	{
		AnimDefs ad = TextObject.read(AnimDefs.class, new File(args[0]));
		ad.writeText(new PrintWriter(System.out, true));
		System.out.println();
	}
}
