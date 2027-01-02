/*******************************************************************************
 * Copyright (c) 2026 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.ztexport;

import java.awt.Color;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.blackrook.rookscript.struct.HashDequeMap;

import net.mtrop.doom.object.TextObject;
import net.mtrop.doom.struct.Lexer;
import net.mtrop.doom.texture.Animated;
import net.mtrop.doom.texture.Switches;
import net.mtrop.doom.tools.ztexport.AnimDefs.FireTexture.Step;


/**
 * ANIMated DEFinitionS for ZDoom Family ports.
 * @author Matthew Tropiano
 */
public class AnimDefs implements TextObject
{
	private Map<String, AnimatedTexture> animatedTextures;
	private Map<String, AnimatedDoor> animatedDoors;
	private Map<String, Switch> switches;
	private Map<String, RenderTexture> renderTextures;
	private Map<String, FireTexture> fireTextures;
	private Map<String, WarpTexture> warpTextures;
	
	private Set<String> noTrimTextures;
	
	// PIC lookup
	private HashDequeMap<String, TextureEntryType> textureEntryPicMap;
	
	/**
	 * Creates a new AnimDefs.
	 */
	public AnimDefs()
	{
		this.animatedTextures = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.animatedDoors = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.switches = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.renderTextures = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.fireTextures = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.warpTextures = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		
		this.noTrimTextures = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		
		this.textureEntryPicMap = new HashDequeMap<>();
	}
	
	public void mergeFrom(Animated animated)
	{
		for (Animated.Entry entry : animated)
		{
			AnimatedTexture texture;
			if (entry.isTexture())
				texture = createAnimatedTexture(TextureType.TEXTURE, entry.getFirstName());
			else
				texture = createAnimatedTexture(TextureType.FLAT, entry.getFirstName());
			
			Range range = new Range(entry.getLastName());
			range.setDuration(entry.getTicks());
			texture.setRange(range);
		}
	}
	
	public void mergeFrom(Switches switches)
	{
		for (Switches.Entry entry : switches)
		{
			Switch swit = createSwitch(entry.getOffName());
			Switch.Position on = new Switch.Position();
			on.setDuration(0);
			on.addPic(new Pic(entry.getOnName()));
			swit.setOn(on);
		}
	}
	
	/**
	 * Merges an AnimDefs object into this one.
	 * @param animdefs the AnimDefs object to merge.
	 */
	public void mergeFrom(AnimDefs animdefs)
	{
		for (Map.Entry<String, AnimatedTexture> entry : animdefs.animatedTextures.entrySet())
			animatedTextures.put(entry.getKey(), entry.getValue());
		for (Map.Entry<String, AnimatedDoor> entry : animdefs.animatedDoors.entrySet())
			animatedDoors.put(entry.getKey(), entry.getValue());
		for (Map.Entry<String, Switch> entry : animdefs.switches.entrySet())
			switches.put(entry.getKey(), entry.getValue());
		for (Map.Entry<String, RenderTexture> entry : animdefs.renderTextures.entrySet())
			renderTextures.put(entry.getKey(), entry.getValue());
		for (Map.Entry<String, FireTexture> entry : animdefs.fireTextures.entrySet())
			fireTextures.put(entry.getKey(), entry.getValue());
		for (Map.Entry<String, WarpTexture> entry : animdefs.warpTextures.entrySet())
			warpTextures.put(entry.getKey(), entry.getValue());
		for (String s : animdefs.noTrimTextures)
			noTrimTextures.add(s);
		recachePics();
	}
	
	/**
	 * Adds a texture entry to this ANIMDEFS.
	 * @param textureEntry the entry to add.
	 */
	public void addEntry(TextureEntryType textureEntry)
	{
		if (textureEntry instanceof AnimatedTexture)
			animatedTextures.put(textureEntry.getName(), (AnimatedTexture)textureEntry);
		else if (textureEntry instanceof AnimatedDoor)
			animatedDoors.put(textureEntry.getName(), (AnimatedDoor)textureEntry);
		else if (textureEntry instanceof Switch)
			switches.put(textureEntry.getName(), (Switch)textureEntry);
		else if (textureEntry instanceof RenderTexture)
			renderTextures.put(textureEntry.getName(), (RenderTexture)textureEntry);
		else if (textureEntry instanceof FireTexture)
			fireTextures.put(textureEntry.getName(), (FireTexture)textureEntry);
		else if (textureEntry instanceof WarpTexture)
			warpTextures.put(textureEntry.getName(), (WarpTexture)textureEntry);
	}
	
	/**
	 * Creates and adds a new animated texture.
	 * @param type the texture type.
	 * @param name the starting name of the texture.
	 * @return the created animated texture entry.
	 */
	public AnimatedTexture createAnimatedTexture(TextureType type, String name)
	{
		AnimatedTexture out = new AnimatedTexture(TextureType.TEXTURE, name);
		animatedTextures.put(name, out);
		return out;
	}
	
	/**
	 * Creates and adds a new animated door.
	 * @param name the starting name of the texture.
	 * @return the created animated door entry.
	 */
	public AnimatedDoor createAnimatedDoor(String name)
	{
		AnimatedDoor out = new AnimatedDoor(name);
		animatedDoors.put(name, out);
		return out;
	}
	
	/**
	 * Creates and adds a new switch.
	 * @param baseTexture the starting name of the texture.
	 * @return the created switch entry.
	 */
	public Switch createSwitch(String baseTexture)
	{
		Switch out = new Switch(baseTexture);
		switches.put(baseTexture, out);
		return out;
	}
	
	/**
	 * Creates and adds a new render texture.
	 * @param renderType the render type.
	 * @param name the name of the texture.
	 * @param width the texture width.
	 * @param height the texture height.
	 * @return the created texture entry.
	 */
	public RenderTexture createRenderTexture(RenderType renderType, String name, int width, int height)
	{
		RenderTexture out = new RenderTexture(renderType, name, width, height);
		renderTextures.put(name, out);
		return out;
	}
	
	/**
	 * Creates and adds a new fire texture.
	 * @param name the texture name.
	 * @param tics the tics in between each iteration.
	 * @return the created texture entry.
	 */
	public FireTexture createFireTexture(String name, int tics)
	{
		FireTexture out = new FireTexture(name, tics);
		fireTextures.put(name, out);
		return out;
	}
	
	/**
	 * Creates and adds a new warp texture.
	 * @param type the warp type.
	 * @param textureType the texture type.
	 * @param name the texture name.
	 * @return the created warp texture.
	 */
	public WarpTexture createWarpTexture(WarpType type, TextureType textureType, String name)
	{
		WarpTexture out = new WarpTexture(type, textureType, name);
		warpTextures.put(name, out);
		return out;
	}
	
	/**
	 * Adds a "no-trim" graphic to this.
	 * @param name the name of the graphic.
	 */
	public void addNoTrimGraphic(String name)
	{
		noTrimTextures.add(name);
	}

	/**
	 * Removes an animated texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public AnimatedTexture getAnimatedTexture(String name)
	{
		return animatedTextures.get(name);
	}
	
	/**
	 * Removes an animated door by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public AnimatedDoor getAnimatedDoor(String name)
	{
		return animatedDoors.get(name);
	}
	
	/**
	 * Removes a switch by name.
	 * @param baseTexture the name of the texture.
	 * @return true if removed, false if not.
	 */
	public Switch getSwitch(String baseTexture)
	{
		return switches.get(baseTexture);
	}
	
	/**
	 * Removes a render texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public RenderTexture getRenderTexture(String name)
	{
		return renderTextures.get(name);
	}
	
	/**
	 * Removes a fire texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public FireTexture getFireTexture(String name)
	{
		return fireTextures.get(name);
	}
	
	/**
	 * Removes a warp texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public WarpTexture getWarpTexture(String name)
	{
		return warpTextures.get(name);
	}
	
	/**
	 * Removes a "no-trim" graphic from this.
	 * @param name the name of the graphic.
	 * @return true if removed, false if not.
	 */
	public boolean containsNoTrimGraphic(String name)
	{
		return noTrimTextures.contains(name);
	}
	
	/**
	 * Removes an animated texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeAnimatedTexture(String name)
	{
		return animatedTextures.remove(name) != null;
	}
	
	/**
	 * Removes an animated door by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeAnimatedDoor(String name)
	{
		return animatedDoors.remove(name) != null;
	}
	
	/**
	 * Removes a switch by name.
	 * @param baseTexture the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeSwitch(String baseTexture)
	{
		return switches.remove(baseTexture) != null;
	}
	
	/**
	 * Removes a render texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeRenderTexture(String name)
	{
		return renderTextures.remove(name) != null;
	}
	
	/**
	 * Removes a fire texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeFireTexture(String name)
	{
		return fireTextures.remove(name) != null;
	}
	
	/**
	 * Removes a warp texture by name.
	 * @param name the name of the texture.
	 * @return true if removed, false if not.
	 */
	public boolean removeWarpTexture(String name)
	{
		return warpTextures.remove(name) != null;
	}
	
	/**
	 * Removes a "no-trim" graphic from this.
	 * @param name the name of the graphic.
	 * @return true if removed, false if not.
	 */
	public boolean removeNoTrimGraphic(String name)
	{
		return noTrimTextures.remove(name);
	}
	
	/**
	 * Clears all of the entries in this object.
	 */
	public void clear()
	{
		animatedTextures.clear();
		animatedDoors.clear();
		switches.clear();
		renderTextures.clear();
		fireTextures.clear();
		warpTextures.clear();
		noTrimTextures.clear();
	}
	
	/**
	 * Re-caches the pic map lookup from all of the texture types.
	 * Necessary for all pic lookup methods. If anything is added to this AnimDefs
	 * after reading from a file or lump, the this will need to be called.
	 * This does not include WarpTextures. 
	 */
	public void recachePics()
	{
		textureEntryPicMap.clear();
		
		for (Map.Entry<String, AnimatedTexture> entry : animatedTextures.entrySet())
			for (PicFrame frame : entry.getValue().getPics())
				if (frame.isName())
					textureEntryPicMap.add(frame.getName().toLowerCase(), entry.getValue());
		
		for (Map.Entry<String, AnimatedDoor> entry : animatedDoors.entrySet())
			for (Pic frame : entry.getValue().getPics())
				if (frame.isName())
					textureEntryPicMap.add(frame.getName().toLowerCase(), entry.getValue());
		
		for (Map.Entry<String, Switch> entry : switches.entrySet())
		{
			Switch.Position on = entry.getValue().getOn();
			Switch.Position off = entry.getValue().getOff();
			if (on != null) for (Pic frame : on.getPics())
				if (frame.isName())
					textureEntryPicMap.add(frame.getName().toLowerCase(), entry.getValue());
			if (off != null) for (Pic frame : off.getPics())
				if (frame.isName())
					textureEntryPicMap.add(frame.getName().toLowerCase(), entry.getValue());			
		}
		
		for (Map.Entry<String, RenderTexture> entry : renderTextures.entrySet())
			textureEntryPicMap.add(entry.getKey().toLowerCase(), entry.getValue());
		
		for (Map.Entry<String, FireTexture> entry : fireTextures.entrySet())
			textureEntryPicMap.add(entry.getKey().toLowerCase(), entry.getValue());
	}
	
	/**
	 * Gets a list of texture types from this AnimDefs that use a PIC or name.
	 * @param picname the pic name.
	 * @return an unmodifiable list of all matching types.
	 */
	public List<TextureEntryType> getEntriesByPicName(String picname)
	{
		List<TextureEntryType> out = new ArrayList<>(textureEntryPicMap.get(picname.toLowerCase()));
		return Collections.unmodifiableList(out);
	}
	
	@Override
	public void readText(Reader reader) throws IOException
	{
		clear();
		try {
			(new Parser(this, reader)).startParse();
		} catch (Exception e) {
			throw new IOException("A parsing error has occurred.", e);
		}
		recachePics();
	}

	@Override
	public void writeText(Writer writer) throws IOException
	{
		for (Map.Entry<?, AnimatedTexture> entry : animatedTextures.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (Map.Entry<?, AnimatedDoor> entry : animatedDoors.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (Map.Entry<?, Switch> entry : switches.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (Map.Entry<?, RenderTexture> entry : renderTextures.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (Map.Entry<?, FireTexture> entry : fireTextures.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (Map.Entry<?, WarpTexture> entry : warpTextures.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append('\n');
			writer.flush();
		}
		for (String s : noTrimTextures)
		{
			writer.append("texture").append(" ").append(s).append(" ").append("notrim");
			writer.append('\n');
			writer.flush();
		}
	}
	
	public enum TextureType
	{
		TEXTURE,
		FLAT;
	}

	public enum RenderType
	{
		CANVASTEXTURE,
		CAMERATEXTURE;
	}	
	
	public enum DurationType
	{
		TICS,
		RANDOM;
	}

	public enum GroupType
	{
		PICS,
		RANGE;
	}

	public enum WarpType
	{
		NONE,
		WARP,
		WARP2;
	}

	public enum AnimationType
	{
		NORMAL,
		OSCILLATE,
		RANDOM;
	}

	public interface TextureEntryType 
	{
		String getName();
		void writeTo(Writer writer) throws IOException;
	}
	
	public static class AnimatedTexture implements TextureEntryType
	{
		private TextureType type;
		private String name;
		private boolean optional;
		private AnimationType animationType;
		private boolean allowDecals;
		
		private GroupType groupType;
		private List<PicFrame> pics;
		private Range range;
		
		private AnimatedTexture(TextureType type, String name)
		{
			this.type = type;
			this.name = name;
			this.optional = false;
			this.animationType = AnimationType.NORMAL;
			this.allowDecals = false;

			this.groupType = GroupType.PICS;
			this.pics = null;
			this.range = null;
		}
		
		public AnimatedTexture copy()
		{
			AnimatedTexture out = new AnimatedTexture(type, name);
			out.optional = optional;
			out.animationType = animationType;
			out.allowDecals = allowDecals;
			out.groupType = groupType;
			if (groupType == GroupType.PICS)
			{
				out.pics = new ArrayList<>(pics.size());
				for (PicFrame pf : pics)
					out.pics.add(pf.copy());
				out.range = null;
			}
			else
			{
				out.pics = null;
				out.range = range.copy();
			}
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append(type.name().toLowerCase());
			if (optional)
				writer.append(" ").append("optional");
			writer.append(" ").append(name).append('\n');
			if (allowDecals)
				writer.append("\tallowdecals").append('\n');
			
			if (groupType == GroupType.PICS)
			{
				for (PicFrame pf : pics)
				{
					writer.append('\t').append("pic ");
					pf.writeTo(writer);
					writer.append('\n');
				}
			}
			else
			{
				writer.append("\trange").append(" ")
					.append(range.endName != null ? range.endName : String.valueOf(range.endAmount)).append(" ");
				if (range.durationType == DurationType.RANDOM)
					writer.append("rand").append(" ").append(String.valueOf(range.duration)).append(" ").append(String.valueOf(range.durationMax));
				else
					writer.append("tics").append(" ").append(String.valueOf(range.duration));
				writer.append('\n');
			}
			
			if (animationType == AnimationType.OSCILLATE)
				writer.append("\toscillate").append('\n');
			else if (animationType == AnimationType.RANDOM)
				writer.append("\trandom").append('\n');
		}
		
		public String getName()
		{
			return name;
		}
		
		public TextureType getType()
		{
			return type;
		}

		public void setType(TextureType type)
		{
			this.type = type;
		}

		public AnimationType getAnimationType()
		{
			return animationType;
		}

		public void setAnimationType(AnimationType animationType)
		{
			this.animationType = animationType;
		}

		public boolean isOptional()
		{
			return optional;
		}

		public void setOptional(boolean optional)
		{
			this.optional = optional;
		}

		public boolean isAllowDecals()
		{
			return allowDecals;
		}

		public void setAllowDecals(boolean allowDecals)
		{
			this.allowDecals = allowDecals;
		}

		public GroupType getGroupType()
		{
			return groupType;
		}

		public void addPic(PicFrame pic)
		{
			this.groupType = GroupType.PICS;
			if (this.pics == null)
				this.pics = new ArrayList<>(4);
			this.pics.add(pic);
		}
		
		public void setPics(Collection<PicFrame> pics)
		{
			this.groupType = GroupType.PICS;
			this.pics = new ArrayList<>(pics.size());
			this.pics.addAll(pics);
			this.range = null;
		}
		
		public void setRange(Range range)
		{
			this.groupType = GroupType.RANGE;
			this.pics = null;
			this.range = range;
		}
		
		public Range getRange()
		{
			return range;
		}
		
		public List<PicFrame> getPics()
		{
			if (groupType == GroupType.PICS)
			{
				return Collections.unmodifiableList(pics);
			}
			else
			{
				return null;
			}
		}
		
	}
	
	public static class Switch implements TextureEntryType
	{
		private String baseTexture;
		private String game;
		private Position on;
		private Position off;
		
		public static class Position
		{
			private String sound;
			private DurationType durationType;
			private int duration;
			private int durationMax;
			private List<Pic> pics;

			public Position()
			{
				this.sound = null;
				this.durationType = DurationType.TICS;
				this.duration = 0;
				this.durationMax = -1;
				this.pics = new ArrayList<>(4);
			}

			public Position copy()
			{
				Position out = new Position();
				out.sound = sound;
				out.durationType = durationType;
				out.duration = duration;
				out.durationMax = durationMax;
				for (Pic p : pics)
					out.pics.add(p);
				return out;
			}
			
			public void writeTo(Writer writer) throws IOException
			{
				if (sound != null)
					writer.append("sound").append(" ").append(sound).append(" ");
				if (durationType == DurationType.TICS)
					writer.append("tics").append(" ").append(String.valueOf(duration));
				else
					writer.append("rand").append(" ").append(String.valueOf(duration)).append(" ").append(String.valueOf(durationMax));
				writer.append('\n');
				
				for (Pic p : pics)
					writer.append("\tpic ").append(p.isName() ? p.getName() : String.valueOf(p.getNumber())).append('\n');
			}
			
			public void addPic(Pic pic)
			{
				pics.add(pic);
			}
			
			public void setPics(Collection<Pic> pics)
			{
				this.pics.clear();
				this.pics.addAll(pics);
			}
			
			public List<Pic> getPics()
			{
				return Collections.unmodifiableList(pics);
			}
			
			public String getSound()
			{
				return sound;
			}

			public void setSound(String sound)
			{
				this.sound = sound;
			}

			public DurationType getDurationType()
			{
				return durationType;
			}

			public int getDuration()
			{
				return duration;
			}

			public void setDuration(int duration)
			{
				this.durationType = DurationType.TICS;
				this.duration = duration;
				this.durationMax = -1;
			}

			public int getDurationMax()
			{
				return durationMax;
			}

			public void setDurationRand(int duration, int durationMax)
			{
				this.durationType = DurationType.RANDOM;
				this.duration = duration;
				this.durationMax = durationMax;
			}

		}
		
		private Switch(String baseTexture)
		{
			this.baseTexture = baseTexture;
			this.game = null;
			this.on = null;
			this.off = null;
		}
		
		public Switch copy()
		{
			Switch out = new Switch(baseTexture);
			out.game = game;
			out.on = on.copy();
			out.off = off.copy();
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append("switch");
			if (game != null)
				writer.append(" ").append(game);
			writer.append(" ").append(baseTexture).append('\n');
			if (on != null)
			{
				writer.append("\ton").append(" ");
				on.writeTo(writer);
			}
			if (off != null)
			{
				writer.append("\toff").append(" ");
				off.writeTo(writer);
			}
		}

		public String getName()
		{
			return baseTexture;
		}

		public void setBaseTexture(String baseTexture)
		{
			this.baseTexture = baseTexture;
		}

		public String getGame()
		{
			return game;
		}

		public void setGame(String game)
		{
			this.game = game;
		}

		public Position getOn()
		{
			return on;
		}

		public void setOn(Position on)
		{
			this.on = on;
		}

		public Position getOff()
		{
			return off;
		}

		public void setOff(Position off)
		{
			this.off = off;
		}
		
	}
	
	public static class AnimatedDoor implements TextureEntryType
	{
		private String name;
		private String openSound;
		private String closeSound;
		private boolean allowDecals;
		private List<Pic> pics;
		
		private AnimatedDoor(String name)
		{
			this.name = name;
			this.openSound = null;
			this.closeSound = null;
			this.allowDecals = false;
			this.pics = new ArrayList<>(4);
		}
		
		public AnimatedDoor copy()
		{
			AnimatedDoor out = new AnimatedDoor(name);
			out.openSound = openSound;
			out.closeSound = closeSound;
			out.allowDecals = allowDecals;
			for (Pic p : pics)
				out.pics.add(p);
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append("animateddoor ").append(name).append('\n');
			if (openSound != null)
				writer.append("\topensound ").append(openSound).append('\n');
			if (closeSound != null)
				writer.append("\tclosesound ").append(closeSound).append('\n');
			if (allowDecals)
				writer.append("\tallowDecals").append('\n');
			for (Pic p : pics)
				writer.append("\tpic ").append(p.isName() ? p.getName() : String.valueOf(p.getNumber())).append('\n');
		}
		
		public String getName()
		{
			return name;
		}
		
		public String getOpenSound()
		{
			return openSound;
		}

		public void setOpenSound(String openSound)
		{
			this.openSound = openSound;
		}

		public String getCloseSound()
		{
			return closeSound;
		}

		public void setCloseSound(String closeSound)
		{
			this.closeSound = closeSound;
		}

		public boolean isAllowDecals()
		{
			return allowDecals;
		}

		public void setAllowDecals(boolean allowDecals)
		{
			this.allowDecals = allowDecals;
		}

		public void addPic(Pic pic)
		{
			pics.add(pic);
		}
		
		public void setPics(Collection<Pic> pics)
		{
			this.pics.clear();
			this.pics.addAll(pics);
		}
		
		public List<Pic> getPics()
		{
			return Collections.unmodifiableList(pics);
		}
		
	}
	
	public static class RenderTexture implements TextureEntryType
	{
		private RenderType renderType; 
		private String name;
		private int width;
		private int height;
		private Integer fitWidth;
		private Integer fitHeight;
		private boolean worldPanning;
		
		private RenderTexture(RenderType renderType, String name, int width, int height)
		{
			this.renderType = renderType;
			this.name = name;
			this.width = width;
			this.height = height;
			this.fitWidth = null;
			this.fitHeight = null;
			this.worldPanning = false;
		}

		public RenderTexture copy()
		{
			RenderTexture out = new RenderTexture(renderType, name, width, height);
			out.fitWidth = fitWidth;
			out.fitHeight = fitHeight;
			out.worldPanning = worldPanning;
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append(renderType.name().toLowerCase()).append(" ").append(name).append(" ").append(String.valueOf(width)).append(" ").append(String.valueOf(height));
			if (fitWidth != null && fitHeight != null)
				writer.append(" ").append("fit").append(" ").append(String.valueOf(fitWidth)).append(" ").append(String.valueOf(fitHeight));
			if (worldPanning)
				writer.append(" ").append("worldpanning");
			writer.append('\n');
		}
		
		public RenderType getRenderType()
		{
			return renderType;
		}

		public void setRenderType(RenderType renderType)
		{
			this.renderType = renderType;
		}

		public String getName()
		{
			return name;
		}

		public int getWidth()
		{
			return width;
		}

		public void setWidth(int width)
		{
			this.width = width;
		}

		public int getHeight()
		{
			return height;
		}

		public void setHeight(int height)
		{
			this.height = height;
		}

		public void setFit(int width, int height)
		{
			fitWidth = width;
			fitHeight = height;
		}
		
		public Integer getFitWidth()
		{
			return fitWidth;
		}

		public Integer getFitHeight()
		{
			return fitHeight;
		}

		public boolean isWorldPanning()
		{
			return worldPanning;
		}

		public void setWorldPanning(boolean worldPanning)
		{
			this.worldPanning = worldPanning;
		}
		
	}
	
	public static class FireTexture implements TextureEntryType
	{
		private String name;
		private int tics;
		private boolean allowDecals;
		private List<Step> steps;
		
		public enum StepType
		{
			COLOR,
			PALETTE;
		}
		
		public static class Step
		{
			private StepType type;
			private Color color;
			private Integer paletteIndex;
			
			public Step(Color color)
			{
				this.type = StepType.COLOR;
				this.color = color;
				this.paletteIndex = null;
			}
			
			public Step(Integer index)
			{
				this.type = StepType.PALETTE;
				this.color = null;
				this.paletteIndex = index;
			}
			
			public Step copy()
			{
				if (type == StepType.COLOR)
					return new Step(color);
				else
					return new Step(paletteIndex);
			}
			
			public StepType getType()
			{
				return type;
			}
			
			public Color getColor()
			{
				return color;
			}
			
			public Integer getPaletteIndex()
			{
				return paletteIndex;
			}
			
		}
		
		private FireTexture(String name, int tics)
		{
			this.name = name;
			this.tics = tics;
			this.allowDecals = false;
			this.steps = new ArrayList<>(8);
		}
		
		public FireTexture copy()
		{
			FireTexture out = new FireTexture(name, tics);
			for (Step s : steps)
				out.addStep(s.copy());
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append("firetexture").append(" ").append(name).append(" ").append("tics").append(" ").append(String.valueOf(tics));
			if (allowDecals)
				writer.append(" ").append("allowdecals");
			writer.append('\n');
			for (Step s : steps)
			{
				if (s.getType() == StepType.COLOR)
				{
					writer.append("\tcolor");
					writer.append(" ").append(String.valueOf(s.getColor().getRed()));
					writer.append(" ").append(String.valueOf(s.getColor().getGreen()));
					writer.append(" ").append(String.valueOf(s.getColor().getBlue()));
					writer.append(" ").append(String.valueOf(s.getColor().getAlpha()));
					writer.append('\n');
				}
				else
				{
					writer.append("\tpalette");
					writer.append(" ").append(String.valueOf(s.getPaletteIndex()));
					writer.append('\n');
				}
			}
		}
		
		public String getName()
		{
			return name;
		}
		
		public int getTics()
		{
			return tics;
		}

		public void setAllowDecals(boolean allowDecals)
		{
			this.allowDecals = allowDecals;
		}
		
		public boolean isAllowDecals()
		{
			return allowDecals;
		}
		
		public void addStep(Step step)
		{
			steps.add(step);
		}
		
		public void setSteps(Collection<Step> steps)
		{
			this.steps.clear();
			this.steps.addAll(steps);
		}
		
		public List<Step> getSteps()
		{
			return Collections.unmodifiableList(steps);
		}
		
	}
	
	public static class WarpTexture
	{
		private WarpType type;
		private TextureType textureType;
		private String name;
		private Integer speed;
		private boolean allowDecals;
		
		private WarpTexture(WarpType type, TextureType textureType, String name)
		{
			this.type = type;
			this.textureType = textureType;
			this.name = name;
			this.speed = null;
			this.allowDecals = false;
		}
		
		public WarpTexture copy()
		{
			WarpTexture out = new WarpTexture(type, textureType, name);
			out.speed = speed;
			out.allowDecals = allowDecals;
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append(type.name().toLowerCase()).append(" ").append(textureType.name().toLowerCase()).append(" ").append(name);
			if (speed != null)
				writer.append(" ").append(String.valueOf(speed));
			if (allowDecals)
				writer.append(" ").append("allowdecals");
			writer.append('\n');
		}
		
		public WarpType getType()
		{
			return type;
		}
		
		public TextureType getTextureType()
		{
			return textureType;
		}
		
		public String getName()
		{
			return name;
		}
		
		public void setSpeed(Integer speed)
		{
			this.speed = speed;
		}
		
		public Integer getSpeed()
		{
			return speed;
		}
		
		public void setAllowDecals(boolean allowDecals)
		{
			this.allowDecals = allowDecals;
		}
		
		public boolean isAllowDecals()
		{
			return allowDecals;
		}
		
	}
	
	public static class Pic
	{
		private Integer number;
		private String name;
		
		public Pic(String name)
		{
			this.name = name;
			this.number = null;
		}
		
		public Pic(Integer number)
		{
			this.name = null;
			this.number = number;
		}
		
		public boolean isName()
		{
			return name != null;
		}
		
		public Integer getNumber()
		{
			return number;
		}
		
		public String getName()
		{
			return name;
		}
		
	}
	
	public static class Range
	{
		private String endName;
		private Integer endAmount;
		private DurationType durationType;
		private int duration;
		private int durationMax;
		
		public Range(String name)
		{
			this.endName = name;
			this.endAmount = null;
			this.durationType = DurationType.TICS;
			this.duration = 0;
			this.durationMax = -1;
		}
		
		public Range(Integer number)
		{
			this.endName = null;
			this.endAmount = number;
			this.durationType = DurationType.TICS;
			this.duration = 0;
			this.durationMax = -1;
		}
		
		public Range copy()
		{
			Range out;
			if (endName != null)
				out = new Range(endName);
			else
				out = new Range(endAmount);
			out.durationType = durationType;
			out.duration = duration;
			out.durationMax = durationMax;
			return out;
		}

		public String getEndName()
		{
			return endName;
		}
		
		public Integer getEndAmount()
		{
			return endAmount;
		}
		
		public DurationType getDurationType()
		{
			return durationType;
		}

		public int getDuration()
		{
			return duration;
		}

		public void setDuration(int duration)
		{
			this.durationType = DurationType.TICS;
			this.duration = duration;
			this.durationMax = -1;
		}

		public int getDurationMax()
		{
			return durationMax;
		}

		public void setDurationRand(int duration, int durationMax)
		{
			this.durationType = DurationType.RANDOM;
			this.duration = duration;
			this.durationMax = durationMax;
		}

	}
	
	public static class PicFrame
	{
		private Integer number;
		private String name;
		private DurationType durationType;
		private int duration;
		private int durationMax;
		
		public PicFrame(String name)
		{
			this.name = name;
			this.number = null;
			this.durationType = DurationType.TICS;
			this.duration = 0;
			this.durationMax = -1;
		}
		
		public PicFrame(Integer number)
		{
			this.name = null;
			this.number = number;
			this.durationType = DurationType.TICS;
			this.duration = 0;
			this.durationMax = -1;
		}
		
		public PicFrame copy()
		{
			PicFrame out;
			if (isName())
				out = new PicFrame(name);
			else
				out = new PicFrame(number);
			out.durationType = durationType;
			out.duration = duration;
			out.durationMax = durationMax;
			return out;
		}

		public void writeTo(Writer writer) throws IOException
		{
			writer.append(isName() ? name : String.valueOf(number)).append(" ");
			if (durationType == DurationType.TICS)
				writer.append("tics").append(" ").append(String.valueOf(duration));
			else
				writer.append("rand").append(" ").append(String.valueOf(duration)).append(" ").append(String.valueOf(durationMax));
		}

		public boolean isName()
		{
			return name != null;
		}
		
		public Integer getNumber()
		{
			return number;
		}
		
		public String getName()
		{
			return name;
		}

		public DurationType getDurationType()
		{
			return durationType;
		}

		public int getDuration()
		{
			return duration;
		}

		public void setDuration(int duration)
		{
			this.durationType = DurationType.TICS;
			this.duration = duration;
			this.durationMax = -1;
		}

		public int getDurationMax()
		{
			return durationMax;
		}

		public void setDurationRand(int duration, int durationMax)
		{
			this.durationType = DurationType.RANDOM;
			this.duration = duration;
			this.durationMax = durationMax;
		}

	}
	
	// Lexer kernel for TEXTURES entry.
	private static class Kernel extends Lexer.Kernel
	{
		private static final int TYPE_DASH = 0;

		private static final int TYPE_OPTIONAL = 1;
		private static final int TYPE_TEXTURE = 2;
		private static final int TYPE_FLAT = 3;
		
		private static final int TYPE_PIC = 5;
		private static final int TYPE_TICS = 6;
		private static final int TYPE_RAND = 7;
		private static final int TYPE_OSCILLATE = 8;
		private static final int TYPE_ALLOWDECALS = 9;
		private static final int TYPE_SOUND = 10;
		private static final int TYPE_NOTRIM = 11;
		private static final int TYPE_RANGE = 12;
		private static final int TYPE_RANDOM = 13;

		private static final int TYPE_SWITCH = 14;
		private static final int TYPE_ON = 15;
		private static final int TYPE_OFF = 16;
	
		private static final int TYPE_WARP = 20;
		private static final int TYPE_WARP2 = 21;

		private static final int TYPE_ANIMATEDDOOR = 25;
		private static final int TYPE_OPENSOUND = 26;
		private static final int TYPE_CLOSESOUND = 27;

		private static final int TYPE_CAMERATEXTURE = 30;
		private static final int TYPE_CANVASTEXTURE = 31;
		private static final int TYPE_FIT = 32;
		private static final int TYPE_WORLDPANNING = 33;
		private static final int TYPE_FIRETEXTURE = 34;

		private static final int TYPE_PALETTE = 35;
		private static final int TYPE_COLOR = 36;

		private Kernel()
		{
			setDecimalSeparator('.');
			
			addCommentDelimiter("/*", "*/");
			addCommentLineDelimiter("//");
			
			addDelimiter("-", TYPE_DASH);

			addCaseInsensitiveKeyword("optional", TYPE_OPTIONAL);
			addCaseInsensitiveKeyword("texture", TYPE_TEXTURE);
			addCaseInsensitiveKeyword("flat", TYPE_FLAT);
			
			addCaseInsensitiveKeyword("pic", TYPE_PIC);
			addCaseInsensitiveKeyword("tics", TYPE_TICS);
			addCaseInsensitiveKeyword("rand", TYPE_RAND);
			addCaseInsensitiveKeyword("oscillate", TYPE_OSCILLATE);
			addCaseInsensitiveKeyword("allowdecals", TYPE_ALLOWDECALS);
			addCaseInsensitiveKeyword("sound", TYPE_SOUND);
			addCaseInsensitiveKeyword("notrim", TYPE_NOTRIM);

			addCaseInsensitiveKeyword("switch", TYPE_SWITCH);
			addCaseInsensitiveKeyword("on", TYPE_ON);
			addCaseInsensitiveKeyword("off", TYPE_OFF);
		
			addCaseInsensitiveKeyword("warp", TYPE_WARP);
			addCaseInsensitiveKeyword("warp2", TYPE_WARP2);

			addCaseInsensitiveKeyword("animateddoor", TYPE_ANIMATEDDOOR);
			addCaseInsensitiveKeyword("opensound", TYPE_OPENSOUND);
			addCaseInsensitiveKeyword("closesound", TYPE_CLOSESOUND);

			addCaseInsensitiveKeyword("cameratexture", TYPE_CAMERATEXTURE);
			addCaseInsensitiveKeyword("canvastexture", TYPE_CANVASTEXTURE);
			addCaseInsensitiveKeyword("fit", TYPE_FIT);
			addCaseInsensitiveKeyword("worldpanning", TYPE_WORLDPANNING);
			addCaseInsensitiveKeyword("firetexture", TYPE_FIRETEXTURE);

			addCaseInsensitiveKeyword("palette", TYPE_PALETTE);
			addCaseInsensitiveKeyword("color", TYPE_COLOR);
		}
	}

	// Parser for TEXTURES entry.
	private static class Parser extends Lexer.Parser
	{
		private static final Kernel KERNEL = new Kernel();
		
		private AnimDefs animDefs;
		
		private Parser(AnimDefs animDefs, Reader reader)
		{
			super(new Lexer(KERNEL, reader));
			this.animDefs = animDefs;
		}
		
		public void startParse()
		{
			nextToken();
			while (currentToken() != null)
				parseEntry();
		}
		
		private void parseEntry()
		{
			if (matchType(Kernel.TYPE_TEXTURE))
			{
				String name;
				boolean optional = matchType(Kernel.TYPE_OPTIONAL);
				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected texture name."));
				
				if (!optional && matchType(Kernel.TYPE_NOTRIM))
				{
					animDefs.addNoTrimGraphic(name);
				}
				else
				{
					AnimatedTexture texture = animDefs.createAnimatedTexture(TextureType.TEXTURE, name);
					texture.setOptional(optional);
					parseTextureBody(texture);
				}
			}
			else if (matchType(Kernel.TYPE_FLAT))
			{
				String name;
				boolean optional = matchType(Kernel.TYPE_OPTIONAL);
				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected flat name."));
				
				AnimatedTexture texture = animDefs.createAnimatedTexture(TextureType.FLAT, name);
				texture.setOptional(optional);
				parseTextureBody(texture);
			}
			else if (matchType(Kernel.TYPE_ANIMATEDDOOR))
			{
				String name;
				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected animated door name."));
				
				AnimatedDoor animatedDoor = animDefs.createAnimatedDoor(name);
				parseAnimatedDoorBody(animatedDoor);
			}
			else if (matchType(Kernel.TYPE_SWITCH))
			{
				String s1;
				String s2;
				if ((s1 = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected switch game/base texture name."));
				
				if (currentType(Kernel.TYPE_ON, Kernel.TYPE_OFF))
				{
					Switch swit1 = animDefs.createSwitch(s1);
					parseSwitchBody(swit1);
				}
				else
				{
					if ((s2 = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected switch base texture name after game."));
					
					Switch swit = animDefs.createSwitch(s2);
					swit.setGame(s1);
					parseSwitchBody(swit);
				}
			}
			else if (matchType(Kernel.TYPE_CAMERATEXTURE))
			{
				String name;
				Integer width;
				Integer height;

				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected camera texture name."));
				if ((width = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected camera texture width."));
				if ((height = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected camera texture height."));

				RenderTexture renderTexture = animDefs.createRenderTexture(RenderType.CAMERATEXTURE, name, width, height);
				parseRenderTextureBody(renderTexture);
			}
			else if (matchType(Kernel.TYPE_CANVASTEXTURE))
			{
				String name;
				Integer width;
				Integer height;

				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected canvas texture name."));
				if ((width = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected canvas texture width."));
				if ((height = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected canvas texture height."));

				RenderTexture renderTexture = animDefs.createRenderTexture(RenderType.CANVASTEXTURE, name, width, height);
				parseRenderTextureBody(renderTexture);
			}
			else if (matchType(Kernel.TYPE_FIRETEXTURE))
			{
				String name;
				Integer tics;
				boolean allowDecals;

				if ((name = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected fire texture name."));
				
				if (!matchType(Kernel.TYPE_TICS))
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"tics\" after fire texture name."));

				if ((tics = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected tic duration after \"tics\"."));

				allowDecals = matchType(Kernel.TYPE_ALLOWDECALS);

				FireTexture fireTexture = animDefs.createFireTexture(name, tics);
				fireTexture.setAllowDecals(allowDecals);
				parseFireTextureBody(fireTexture);
			}
			else if (matchType(Kernel.TYPE_WARP))
			{
				if (matchType(Kernel.TYPE_TEXTURE))
				{
					String name;
					if ((name = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected warp texture name."));
					WarpTexture warpTexture = animDefs.createWarpTexture(WarpType.WARP, TextureType.TEXTURE, name);
					parseWarpTextureBody(warpTexture);
				}
				else if (matchType(Kernel.TYPE_FLAT))
				{
					String name;
					if ((name = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected warp flat name."));
					WarpTexture warpTexture = animDefs.createWarpTexture(WarpType.WARP, TextureType.FLAT, name);
					parseWarpTextureBody(warpTexture);
				}
				else
				{
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"texture\" or \"flat\" after \"warp\"."));
				}
			}
			else if (matchType(Kernel.TYPE_WARP2))
			{
				if (matchType(Kernel.TYPE_TEXTURE))
				{
					String name;
					if ((name = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected warp texture name."));
					WarpTexture warpTexture = animDefs.createWarpTexture(WarpType.WARP2, TextureType.TEXTURE, name);
					parseWarpTextureBody(warpTexture);
				}
				else if (matchType(Kernel.TYPE_FLAT))
				{
					String name;
					if ((name = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected warp flat name."));
					WarpTexture warpTexture = animDefs.createWarpTexture(WarpType.WARP2, TextureType.FLAT, name);
					parseWarpTextureBody(warpTexture);
				}
				else
				{
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"texture\" or \"flat\" after \"warp\"."));
				}
			}
			else
			{
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected top-level type (texture, flat, animateddoor, switch, cameratexture, canvastexture, firetexture, warp, warp2)."));
			}
		}
			
		private void parseTextureBody(AnimatedTexture texture)
		{
			while (currentType(Kernel.TYPE_PIC, Kernel.TYPE_ALLOWDECALS, Kernel.TYPE_RANGE, Kernel.TYPE_RANDOM, Kernel.TYPE_OSCILLATE))
			{
				if (matchType(Kernel.TYPE_PIC))
				{
					String name = null;
					Integer number = null;
					if ((name = matchName()) == null)
					{
						if ((number = matchPositiveInteger()) == null)
						{
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected pic name or number after \"pic\"."));
						}
					}
					
					PicFrame pic;
					if (name != null)
						pic = new PicFrame(name);
					else
						pic = new PicFrame(number);
					
					if (matchType(Kernel.TYPE_TICS))
					{
						Integer duration;
						if ((duration = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"tics\"."));
						
						pic.setDuration(duration);
					}
					else if (matchType(Kernel.TYPE_RAND))
					{
						Integer duration, durationMax;
						if ((duration = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"rand\"."));
						if ((durationMax = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected max duration tics after duration."));

						pic.setDurationRand(duration, durationMax);
					}
					else
					{
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"tics\" or \"rand\" after pic name/number."));
					}
					
					texture.addPic(pic);
				}
				else if (matchType(Kernel.TYPE_RANGE))
				{
					String name = null;
					Integer number = null;
					if ((name = matchName()) == null)
					{
						if ((number = matchPositiveInteger()) == null)
						{
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected pic name or number after \"pic\"."));
						}
					}
					
					Range range;
					if (name != null)
						range = new Range(name);
					else
						range = new Range(number);
					
					if (matchType(Kernel.TYPE_TICS))
					{
						Integer duration;
						if ((duration = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"tics\"."));
						
						range.setDuration(duration);
					}
					else if (matchType(Kernel.TYPE_RAND))
					{
						Integer duration, durationMax;
						if ((duration = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"rand\"."));
						if ((durationMax = matchPositiveInteger()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected max duration tics after duration."));

						range.setDurationRand(duration, durationMax);
					}
					else
					{
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"tics\" or \"rand\" after pic name/number."));
					}
					
					if (matchType(Kernel.TYPE_OSCILLATE))
						texture.setAnimationType(AnimationType.OSCILLATE);
					
					texture.setRange(range);
				}
				else if (matchType(Kernel.TYPE_ALLOWDECALS))
				{
					texture.setAllowDecals(true);
				}
				else if (matchType(Kernel.TYPE_OSCILLATE))
				{
					texture.setAnimationType(AnimationType.OSCILLATE);
				}
				else if (matchType(Kernel.TYPE_RANDOM))
				{
					texture.setAnimationType(AnimationType.RANDOM);
				}
			}
			
			// fall back
		}

		private void parseAnimatedDoorBody(AnimatedDoor animatedDoor)
		{
			while (currentType(Kernel.TYPE_PIC, Kernel.TYPE_ALLOWDECALS, Kernel.TYPE_OPENSOUND, Kernel.TYPE_CLOSESOUND))
			{
				if (matchType(Kernel.TYPE_OPENSOUND))
				{
					String sound;
					if ((sound = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected sound name after \"opensound\"."));
					animatedDoor.setOpenSound(sound);
				}
				else if (matchType(Kernel.TYPE_CLOSESOUND))
				{
					String sound;
					if ((sound = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected sound name after \"closesound\"."));
					animatedDoor.setCloseSound(sound);
				}
				else if (matchType(Kernel.TYPE_PIC))
				{
					String name = null;
					Integer number = null;
					if ((name = matchName()) == null)
					{
						if ((number = matchPositiveInteger()) == null)
						{
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected pic name or number after \"pic\"."));
						}
					}
					
					Pic pic;
					if (name != null)
						pic = new Pic(name);
					else
						pic = new Pic(number);
					
					animatedDoor.addPic(pic);
				}
				else if (matchType(Kernel.TYPE_ALLOWDECALS))
				{
					animatedDoor.setAllowDecals(true);
				}
			}

			// fall back
		}

		private void parseSwitchBody(Switch swit)
		{
			while (currentType(Kernel.TYPE_ON, Kernel.TYPE_OFF))
			{
				if (matchType(Kernel.TYPE_ON))
				{
					Switch.Position pos = new Switch.Position();
					parseSwitchPosition(pos);
					swit.setOn(pos);
				}
				else if (matchType(Kernel.TYPE_OFF))
				{
					Switch.Position pos = new Switch.Position();
					parseSwitchPosition(pos);
					swit.setOff(pos);
				}
			}
			
			// fall back
		}
		
		private void parseSwitchPosition(Switch.Position position)
		{
			while (currentType(Kernel.TYPE_PIC, Kernel.TYPE_SOUND, Kernel.TYPE_TICS, Kernel.TYPE_RAND))
			{
				if (matchType(Kernel.TYPE_PIC))
				{
					String name = null;
					Integer number = null;
					if ((name = matchName()) == null)
					{
						if ((number = matchPositiveInteger()) == null)
						{
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected pic name or number after \"pic\"."));
						}
					}
					
					Pic pic;
					if (name != null)
						pic = new Pic(name);
					else
						pic = new Pic(number);
					
					position.addPic(pic);
				}
				else if (matchType(Kernel.TYPE_SOUND))
				{
					String sound;
					if ((sound = matchName()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected sound name after \"sound\"."));
					position.setSound(sound);
				}
				else if (matchType(Kernel.TYPE_TICS))
				{
					Integer duration;
					if ((duration = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"tics\"."));
					
					position.setDuration(duration);
				}
				else if (matchType(Kernel.TYPE_RAND))
				{
					Integer duration, durationMax;
					if ((duration = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected duration tics after \"rand\"."));
					if ((durationMax = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected max duration tics after duration."));

					position.setDurationRand(duration, durationMax);
				}
			}
			
			// fall back
		}

		private void parseRenderTextureBody(RenderTexture renderTexture)
		{
			while (currentType(Kernel.TYPE_FIT))
			{
				if (matchType(Kernel.TYPE_FIT))
				{
					Integer width, height;
					if ((width = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected width after \"fit\"."));
					if ((height = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected height after width."));
					
					renderTexture.setFit(width, height);
					
					boolean worldPanning = matchType(Kernel.TYPE_WORLDPANNING);
					renderTexture.setWorldPanning(worldPanning);
				}
			}
			
			// fall back
		}

		private void parseFireTextureBody(FireTexture fireTexture)
		{
			while (currentType(Kernel.TYPE_PALETTE, Kernel.TYPE_COLOR))
			{
				if (matchType(Kernel.TYPE_PALETTE))
				{
					Integer index;
					if ((index = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected index after \"palette\"."));
					if (index < 0 || index > 255)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Palette index is outside of the range 0-255."));
					
					fireTexture.addStep(new Step(index));
				}
				else if (matchType(Kernel.TYPE_COLOR))
				{
					Integer red, green, blue, alpha;
					if ((red = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected red component after \"color\"."));
					if (red < 0 || red > 255)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Red component is outside of the range 0-255."));

					if ((green = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected green component after red component."));
					if (green < 0 || green > 255)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Green component is outside of the range 0-255."));

					if ((blue = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected blue component after green component."));
					if (blue < 0 || blue > 255)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Blue component is outside of the range 0-255."));

					if ((alpha = matchPositiveInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected alpha component after blue component."));
					if (alpha < 0 || alpha > 255)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Alpha component is outside of the range 0-255."));
					
					fireTexture.addStep(new Step(new Color(red, green, blue, alpha)));
				}
			}
			
			// fall back
		}

		private void parseWarpTextureBody(WarpTexture warpTexture)
		{
			boolean allowDecals;
			allowDecals = matchType(Kernel.TYPE_ALLOWDECALS);
			
			if (allowDecals)
				warpTexture.setAllowDecals(allowDecals);
			else if (currentType(Kernel.TYPE_NUMBER))
			{
				Integer speed;
				if ((speed = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected speed after name."));

				warpTexture.setSpeed(speed);
				
				allowDecals = matchType(Kernel.TYPE_ALLOWDECALS);
				warpTexture.setAllowDecals(allowDecals);
			}
			
			// fall back
		}

		private Integer matchPositiveInteger()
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
