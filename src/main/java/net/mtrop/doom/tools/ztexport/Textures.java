/*******************************************************************************
 * Copyright (c) 2026 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.ztexport;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.mtrop.doom.object.TextObject;
import net.mtrop.doom.struct.Lexer;
import net.mtrop.doom.texture.TextureSet;
import net.mtrop.doom.tools.ztexport.Textures.Component.Translation;

/**
 * A TEXTURES entry from ZDoom and ZDoom family ports.
 * @author Matthew Tropiano
 */
public class Textures implements TextObject 
{
	private Map<EntryType, EntrySet> entrySetMap;
	
	// Deprecated TEXTURES stuff
	private Map<String, String> hiResMap;
	private Map<String, Map.Entry<Integer, Integer>> defineMap;
	
	public Textures()
	{
		this.entrySetMap = new HashMap<>();
		this.hiResMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		this.defineMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	}
	
	/**
	 * Merges a TextureSet into this one.
	 * @param textureSet the TextureSet object to merge.
	 */
	public void mergeFrom(TextureSet textureSet)
	{
		for (TextureSet.Texture t : textureSet)
		{
			Entry e = new Entry();
			e.setName(t.getName());
			e.setWidth(t.getWidth());
			e.setHeight(t.getHeight());
			for (TextureSet.Patch p : t)
			{
				Component c = e.createComponent(p.getName(), ComponentType.PATCH, p.getOriginX(), p.getOriginY());
				c.setStyle(ComponentStyle.OVERLAY);
			}
			addEntry(e);
		}
	}
	
	/**
	 * Merges a Textures object into this one.
	 * @param textures the Textures object to merge.
	 */
	public void mergeFrom(Textures textures)
	{
		for (Map.Entry<EntryType, EntrySet> entry : textures.entrySetMap.entrySet())
			for (Entry e : entry.getValue().orderedList)
				addEntryCopy(e);
		for (Map.Entry<String, String> s : hiResMap.entrySet())
			addHiResEntry(s.getKey(), s.getValue());
		for (Map.Entry<String, Map.Entry<Integer, Integer>> s : defineMap.entrySet())
			addDefine(s.getKey(), s.getValue().getKey(), s.getValue().getValue());
	}
	
	/**
	 * Creates and adds a new entry for the TEXTURES set.
	 * @param name the entry's name.
	 * @param type the entry's type.
	 * @param optional if this is an optional entry.
	 * @param width the width of the graphic in pixels.
	 * @param height the height of the graphic in pixels.
	 * @return the new entry, already added.
	 */
	public Entry createEntry(String name, EntryType type, boolean optional, int width, int height)
	{
		Entry out = new Entry();
		out.name = name;
		out.type = type;
		out.optional = optional;
		out.width = width;
		out.height = height;
		addEntry(out);
		return out;
	}
	
	/**
	 * Adds an entry to this TEXTURES set.
	 * @param entry the entry to add.
	 */
	public void addEntry(Entry entry)
	{
		EntrySet set;
		if ((set = entrySetMap.get(entry.getType())) == null)
			entrySetMap.put(entry.getType(), set = new EntrySet());
		set.addEntry(entry);
	}
	
	/**
	 * Adds a deep copy of an entry to this TEXTURES set.
	 * @param sourceEntry the entry to add.
	 * @see #addEntry(Entry)
	 */
	public void addEntryCopy(Entry sourceEntry)
	{
		addEntry(sourceEntry.copy());
	}
	
	/**
	 * Removes an entry from this set.
	 * @param entry the entry to remove.
	 * @return true if removed, false if not.
	 */
	public boolean removeEntry(Entry entry)
	{
		EntrySet set = entrySetMap.get(entry.getType());
		return set != null ? set.removeEntry(entry) : false;
	}
	
	/**
	 * Gets an entry by name.
	 * @param type the entry type.
	 * @param name the name of the entry.
	 * @return the corresponding entry, or null if no entry by that name.
	 */
	public Entry getEntryByName(EntryType type, String name)
	{
		EntrySet set = entrySetMap.get(type);
		return set != null ? set.getEntryByName(name) : null;
	}
	
	/**
	 * Gets a range of entries by name.
	 * @param type the entry type.
	 * @param startName the start name.
	 * @param endName the end name.
	 * @return the list of entries in the range, or null if the names are not found.
	 */
	public List<Entry> getEntryRange(EntryType type, String startName, String endName)
	{
		EntrySet set = entrySetMap.get(type);
		return set != null ? set.getEntryRange(startName, endName) : null;
	}
	
	/**
	 * Gets a range of entries by name.
	 * @param type the entry type.
	 * @param startName the start name.
	 * @param amount the range amount.
	 * @return the list of entries in the range, or null if the names are not found.
	 */
	public List<Entry> getEntryRange(EntryType type, String startName, int amount)
	{
		EntrySet set = entrySetMap.get(type);
		return set != null ? set.getEntryRange(startName, amount) : null;
	}
	
	/**
	 * Gets a range of entries by name.
	 * @param type the entry type.
	 * @param startName the start name.
	 * @param offset the offset from the texture entry.
	 * @return the list of entries in the range, or null if the names are not found.
	 */
	public Entry getEntryOffsetFrom(EntryType type, String startName, int offset)
	{
		EntrySet set = entrySetMap.get(type);
		return set != null ? set.getEntryOffsetFrom(startName, offset) : null;
	}
	
	/**
	 * Explicitly adds a HI-Res texture entry.
	 * @param name the texture name.
	 * @param hiResName the hi-res entry name.
	 */
	public void addHiResEntry(String name, String hiResName)
	{
		hiResMap.put(name, hiResName);
	}
	
	/**
	 * Gets a HI-Res texture entry by name.
	 * @param name the texture name.
	 * @return the corresponding hi-res entry name, or null if no name.
	 */
	public String getHiResEntry(String name)
	{
		return hiResMap.get(name);
	}
	
	/**
	 * Removes a HI-Res texture entry.
	 * @param name the name of the texture to remove.
	 * @return true if removed, false if not.
	 */
	public boolean removeHiResEntry(String name)
	{
		return hiResMap.remove(name) != null;
	}
	
	/**
	 * Adds a HI-Res texture dimension define.
	 * @param name the texture name.
	 * @param scaleWidth the scaled width.
	 * @param scaleHeight the scaled height.
	 */
	public void addDefine(String name, int scaleWidth, int scaleHeight)
	{
		defineMap.put(name, new SimpleEntry<>(scaleWidth, scaleHeight));
	}
	
	/**
	 * Gets a HI-Res texture dimension define.
	 * @param name the texture name.
	 * @return the scaled width (key) and height (value) or null if no texture by that name.
	 */
	public Map.Entry<Integer, Integer> getDefine(String name)
	{
		return defineMap.get(name);
	}
	
	/**
	 * Removes a HI-Res texture dimension define.
	 * @param name the name of the texture to remove.
	 * @return true if removed, false if not.
	 */
	public boolean removeDefine(String name)
	{
		return defineMap.remove(name) != null;
	}
	
	/**
	 * Clears all of the entries in this object.
	 */
	public void clear()
	{
		entrySetMap.clear();
		hiResMap.clear();
		defineMap.clear();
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
	}

	@Override
	public void writeText(Writer writer) throws IOException
	{
		for (Map.Entry<String, String> s : hiResMap.entrySet())
		{
			writer.append("remap").append(" ").append(s.getKey()).append(" ").append(s.getValue()).append('\n');
			writer.flush();
		}

		for (Map.Entry<String, Map.Entry<Integer, Integer>> s : defineMap.entrySet())
		{
			writer.append("define").append(" ").append(s.getKey()).append(" ")
				.append(String.valueOf(s.getValue().getKey())).append(" ")
				.append(String.valueOf(s.getValue().getValue())).append('\n');
			writer.flush();
		}
		
		for (Map.Entry<EntryType, EntrySet> entry : entrySetMap.entrySet())
		{
			entry.getValue().writeTo(writer);
			writer.append("\n");
			writer.flush();
		}
	}
	
	private static void writeFlag(Writer writer, String name, Boolean value) throws IOException
	{
		if (value == Boolean.TRUE)
			writer.append(name).append('\n');
	}

	private static void writeProperty(Writer writer, String name, Object value) throws IOException
	{
		if (value != null)
			writer.append(name).append(" ").append(String.valueOf(value)).append('\n');
	}

	public enum EntryType
	{
		TEXTURE,
		SPRITE,
		GRAPHIC,
		WALLTEXTURE,
		FLAT;
	}
	
	public enum ComponentType
	{
		PATCH,
		GRAPHIC,
		SPRITE;
	}

	public enum ComponentStyle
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

	public enum TranslationType
	{
		INDEX,
		DESATURATE,
		BLUE,
		GOLD,
		GREEN,
		ICE,
		INVERSE,
		RED,
		CUSTOM;
	}
	
	public static class EntrySet
	{
		private Map<String, Entry> nameMap;
		private List<Entry> orderedList;
		
		private EntrySet()
		{
			this.nameMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
			this.orderedList = new ArrayList<>(16);
		}
		
		/**
		 * Adds an entry to this TEXTURES set.
		 * @param entry the entry to add.
		 */
		public void addEntry(Entry entry)
		{
			nameMap.put(entry.getName(), entry);
			orderedList.add(entry);
		}

		/**
		 * Removes an entry from this set.
		 * @param entry the entry to remove.
		 * @return true if removed, false if not.
		 */
		public boolean removeEntry(Entry entry)
		{
			Entry toRemove;
			if ((toRemove = nameMap.remove(entry.name)) != null)
				return orderedList.remove(toRemove);
			return false;
		}

		/**
		 * Gets an entry by name.
		 * @param name the name of the entry.
		 * @return the corresponding entry, or null if no entry by that name.
		 */
		public Entry getEntryByName(String name)
		{
			return nameMap.get(name);
		}

		/**
		 * Gets a range of entries by name.
		 * @param startName the start name.
		 * @param endName the end name.
		 * @return the list of entries in the range, or null if the names are not found.
		 */
		public List<Entry> getEntryRange(String startName, String endName)
		{
			int start = getIndexOfName(startName);
			int end = getIndexOfName(endName);
			
			if (start >= 0 && end >= 0)
			{
				int lo = Math.min(start, end);
				int hi = Math.max(start, end);
				
				List<Entry> out = new ArrayList<>(hi - lo + 1);
				for (int i = lo; i <= hi; i++)
					out.add(orderedList.get(i));
				return out;
			}
			
			return null;
		}

		/**
		 * Gets a range of entries by name.
		 * @param startName the start name.
		 * @param amount the range amount.
		 * @return the list of entries in the range, or null if the names are not found.
		 */
		public List<Entry> getEntryRange(String startName, int amount)
		{
			int start = getIndexOfName(startName);
			if (start >= 0)
			{
				int end = start + amount;
				
				List<Entry> out = new ArrayList<>(amount + 1);
				for (int i = start; i <= end; i++)
					out.add(orderedList.get(i));
				return out;
			}
			
			return null;
		}

		/**
		 * Gets a range of entries by name.
		 * @param startName the start name.
		 * @param offset the offset from the texture entry.
		 * @return the list of entries in the range, or null if the names are not found.
		 */
		public Entry getEntryOffsetFrom(String startName, int offset)
		{
			int start = getIndexOfName(startName);
			if (start >= 0)
			{
				return orderedList.get(start + offset);
			}
			
			return null;
		}

		private int getIndexOfName(String name)
		{
			int i = 0;
			for (i = 0; i < orderedList.size(); i++)
				if (orderedList.get(i).name.equalsIgnoreCase(name))
					return i;
			return -1;
		}

		/**
		 * Clears all of the entries in this object.
		 */
		public void clear()
		{
			nameMap.clear();
			orderedList.clear();
		}

		public void writeTo(Writer writer) throws IOException
		{
			for (Entry entry : orderedList)
			{
				entry.writeTo(writer);
				writer.append("\n");
				writer.flush();
			}
		}
		
	}

	/**
	 * A single graphic entry information.
	 */
	public static class Entry
	{
		private String name;
		private EntryType type;
		private boolean optional;
		private int width;
		private int height;
		private Float scaleX;
		private Float scaleY;
		private Integer offsetX;
		private Integer offsetY;
		private Boolean worldPanning;
		private Boolean nullTexture;
		private Boolean noTrim;
		private Boolean noDecals;
		
		private List<Component> components;

		public Entry()
		{
			this.name = "-";
			this.type = EntryType.TEXTURE;
			this.optional = false;
			this.width = 0;
			this.height = 0;
			
			this.scaleX = null;
			this.scaleY = null;
			this.offsetX = null;
			this.offsetY = null;
			this.worldPanning = null;
			this.nullTexture = null;
			this.noTrim = null;
			this.noDecals = null;
			this.components = new LinkedList<>();
		}

		public Entry copy()
		{
			Entry out = new Entry();
			out.name = name;
			out.type = type;
			out.optional = optional;
			out.width = width;
			out.height = height;
			
			out.scaleX = scaleX;
			out.scaleY = scaleY;
			out.offsetX = offsetX;
			out.offsetY = offsetY;
			out.worldPanning = worldPanning;
			out.nullTexture = nullTexture;
			out.noTrim = noTrim;
			out.noDecals = noDecals;
			
			for (Component c : components)
				out.components.add(c.copy());
			
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append(type.name().toLowerCase()).append(" ");
			if (optional)
				writer.append("optional").append(" ");
			writer.append(String.valueOf(name)).append(", ");
			writer.append(String.valueOf(width)).append(", ");
			writer.append(String.valueOf(height));
			
			if (writeNoBody())
			{
				writer.append('\n');
				return;
			}
			
			writer.append(" {\n");
			
			writeProperty(writer, "XScale", scaleX);
			writeProperty(writer, "YScale", scaleY);
			if (offsetX != null && offsetY != null)
				writer.append("Offset").append(" ").append(String.valueOf(offsetX)).append(", ").append(String.valueOf(offsetY)).append('\n');
			writeFlag(writer, "WorldPanning", worldPanning);
			writeFlag(writer, "NullTexture", nullTexture);
			writeFlag(writer, "NoTrim", noTrim);
			writeFlag(writer, "NoDecals", noDecals);
			
			for (Component component : components)
				component.writeTo(writer);
			
			writer.append("}\n");
		}
		
		private boolean writeNoBody()
		{
			return scaleX == null
				&& scaleY == null
				&& offsetX == null
				&& offsetY == null
				&& worldPanning == null
				&& nullTexture == null
				&& noTrim == null
				&& noDecals == null
				&& components.isEmpty()
			;
		}
		
		public Component createComponent(String name, ComponentType type, int originX, int originY)
		{
			Component out = new Component();
			out.name = name;
			out.type = type;
			out.originX = originX;
			out.originY = originY;
			components.add(out);
			return out;
		}
		
		public String getName()
		{
			return name;
		}

		public void setName(String name)
		{
			this.name = name;
		}

		public EntryType getType()
		{
			return type;
		}

		public void setType(EntryType type)
		{
			this.type = type;
		}

		public boolean isOptional()
		{
			return optional;
		}

		public void setOptional(boolean optional)
		{
			this.optional = optional;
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

		public Float getScaleX()
		{
			return scaleX;
		}
		
		public void setScaleX(Float scaleX)
		{
			this.scaleX = scaleX;
		}

		public Float getScaleY()
		{
			return scaleY;
		}
		
		public void setScaleY(Float scaleY)
		{
			this.scaleY = scaleY;
		}

		public Integer getOffsetX()
		{
			return offsetX;
		}
		
		public void setOffsetX(Integer offsetX)
		{
			this.offsetX = offsetX;
		}

		public Integer getOffsetY()
		{
			return offsetY;
		}
		
		public void setOffsetY(Integer offsetY)
		{
			this.offsetY = offsetY;
		}

		public boolean isWorldPanning()
		{
			return worldPanning;
		}

		public void setWorldPanning(boolean worldPanning)
		{
			this.worldPanning = worldPanning;
		}

		public boolean isNullTexture()
		{
			return nullTexture;
		}

		public void setNullTexture(boolean nullTexture)
		{
			this.nullTexture = nullTexture;
		}

		public boolean isNoTrim()
		{
			return noTrim;
		}

		public void setNoTrim(boolean noTrim)
		{
			this.noTrim = noTrim;
		}

		public boolean isNoDecals()
		{
			return noDecals;
		}

		public void setNoDecals(boolean noDecals)
		{
			this.noDecals = noDecals;
		}
		
		public List<Component> getComponents()
		{
			return Collections.unmodifiableList(components);
		}
		
	}
	
	public static class Component
	{
		public static class Translation
		{
			private TranslationType type;
			private Integer index;
			private List<String> custom;

			public Translation()
			{
				this.type = null;
				this.index = null;
				this.custom = null;
			}
			
			public TranslationType getType()
			{
				return type;
			}
			
			public Integer getIndex() 
			{
				return index;
			}
			
			public Integer getAmount()
			{
				return index;
			}
			
			public String getCustom() 
			{
				return custom != null ? custom.get(0) : null;
			}

			public List<String> getCustomParameters() 
			{
				return custom;
			}
		}
		
		private ComponentType type;
		private String name;
		private int originX;
		private int originY;
		private Boolean flipX;
		private Boolean flipY;
		private Boolean useOffsets;
		private Integer rotate;
		private Translation translation;
		private String blendString;
		private Integer blendRed;
		private Integer blendGreen;
		private Integer blendBlue;
		private Float blendAlpha;
		private Float alpha;
		private ComponentStyle style;
		
		public Component()
		{
			this.type = ComponentType.PATCH;
			this.name = "-";
			this.originX = 0;
			this.originY = 0;
			
			this.flipX = null;
			this.flipY = null;
			this.useOffsets = null;
			this.rotate = null;
			this.translation = null;
			this.blendString = null;
			this.blendRed = null;
			this.blendGreen = null;
			this.blendBlue = null;
			this.blendAlpha = null;
			this.alpha = null;
			this.style = null;
		}
		
		public Component copy()
		{
			Component out = new Component();
			out.type = type;
			out.name = name;
			out.originX = originX;
			out.originY = originY;
			
			out.flipX = flipX;
			out.flipY = flipY;
			out.useOffsets = useOffsets;
			out.rotate = rotate;
			out.translation = translation;
			out.blendString = blendString;
			out.blendRed = blendRed;
			out.blendGreen = blendGreen;
			out.blendBlue = blendBlue;
			out.blendAlpha = blendAlpha;
			out.alpha = alpha;
			out.style = style;
			return out;
		}
		
		public void writeTo(Writer writer) throws IOException
		{
			writer.append(type.name().toLowerCase()).append(" ");
			writer.append(String.valueOf(name)).append(", ");
			writer.append(String.valueOf(originX)).append(", ");
			writer.append(String.valueOf(originY));
			
			if (writeNoBody())
			{
				writer.append('\n');
				return;
			}
			
			writer.append(" {\n");
			
			writeFlag(writer, "FlipX", flipX);
			writeFlag(writer, "FlipY", flipY);
			writeFlag(writer, "UseOffsets", useOffsets);
			writeProperty(writer, "Rotate", rotate);

			if (translation != null)
			{
				writer.append("Translation").append(" ");
				switch (translation.type)
				{
					case BLUE:
						writer.append("Blue").append('\n');
						break;
					case GOLD:
						writer.append("Gold").append('\n');
						break;
					case GREEN:
						writer.append("Green").append('\n');
						break;
					case ICE:
						writer.append("Ice").append('\n');
						break;
					case INVERSE:
						writer.append("Inverse").append('\n');
						break;
					case RED:
						writer.append("Red").append('\n');
						break;
					case DESATURATE:
						writer.append("Desaturate").append(" ").append(String.valueOf(translation.index)).append('\n');
						break;
					case CUSTOM:
					{
						StringBuilder sb = new StringBuilder();
						for (String custom : translation.custom)
						{
							if (sb.length() > 0)
								sb.append(", ");
							sb.append('"').append(custom).append('"');
						}
						writer.append(sb.toString()).append('\n');
						break;
					}
					case INDEX:
						writer.append(String.valueOf(translation.index)).append('\n');
						break;
				}
			}

			if (blendString != null || blendRed != null)
			{
				writer.append("Blend").append(" ");
				if (blendString != null)
					writer.append('"').append(blendString).append('"');
				else
					writer.append(String.valueOf(blendRed)).append(", ").append(String.valueOf(blendGreen)).append(", ").append(String.valueOf(blendBlue));
				if (blendAlpha != null)
					writer.append(", ").append(String.valueOf(blendAlpha));
				writer.append('\n');
			}
			
			writeProperty(writer, "Alpha", alpha);
			writeProperty(writer, "Style", style);
			writer.append("}\n");
		}

		private boolean writeNoBody()
		{
			return flipX == null
				&& flipY == null
				&& useOffsets == null
				&& rotate == null
				&& translation == null
				&& blendString == null
				&& blendRed == null
				&& blendGreen == null
				&& blendBlue == null
				&& blendAlpha == null
				&& alpha == null
				&& style == null
			;
		}
		
		public ComponentType getType()
		{
			return type;
		}
		
		public void setType(ComponentType type)
		{
			this.type = type;
		}
		
		public String getName()
		{
			return name;
		}
		
		public void setName(String name)
		{
			this.name = name;
		}
		
		public Integer getOriginX()
		{
			return originX;
		}
		
		public void setOriginX(int originX)
		{
			this.originX = originX;
		}
		
		public Integer getOriginY()
		{
			return originY;
		}
		
		public void setOriginY(int originY)
		{
			this.originY = originY;
		}
		
		public Boolean isFlipX()
		{
			return flipX;
		}
		
		public void setFlipX(boolean flipX)
		{
			this.flipX = flipX;
		}
		
		public Boolean isFlipY()
		{
			return flipY;
		}
		
		public void setFlipY(boolean flipY)
		{
			this.flipY = flipY;
		}
		
		public Boolean isUseOffsets()
		{
			return useOffsets;
		}
		
		public void setUseOffsets(boolean useOffsets)
		{
			this.useOffsets = useOffsets;
		}
		
		public Integer getRotate()
		{
			return rotate;
		}
		
		public void setRotate(int rotate)
		{
			this.rotate = rotate;
		}
		
		public Translation getTranslation()
		{
			return translation;
		}
		
		public void setTranslation(Translation translation)
		{
			this.translation = translation;
		}
		
		public String getBlendString()
		{
			return blendString;
		}
		
		public void setBlendString(String blend)
		{
			this.blendString = blend;
		}
		
		public Integer getBlendRed()
		{
			return blendRed;
		}

		public void setBlendRed(Integer blendRed)
		{
			this.blendRed = blendRed;
		}

		public Integer getBlendGreen()
		{
			return blendGreen;
		}

		public void setBlendGreen(Integer blendGreen)
		{
			this.blendGreen = blendGreen;
		}

		public Integer getBlendBlue()
		{
			return blendBlue;
		}

		public void setBlendBlue(Integer blendBlue)
		{
			this.blendBlue = blendBlue;
		}

		public void setBlendAlpha(Float blendAlpha)
		{
			this.blendAlpha = blendAlpha;
		}

		public Float getBlendAlpha()
		{
			return blendAlpha;
		}
		
		public void setBlendAlpha(float blendAlpha)
		{
			this.blendAlpha = blendAlpha;
		}
		
		public Float getAlpha()
		{
			return alpha;
		}
		
		public void setAlpha(float alpha)
		{
			this.alpha = alpha;
		}
		
		public ComponentStyle getStyle()
		{
			return style;
		}
		
		public void setStyle(ComponentStyle style)
		{
			this.style = style;
		}
		
	}

	// Lexer kernel for TEXTURES entry.
	private static class Kernel extends Lexer.Kernel
	{
		private static final int TYPE_COMMA = 0;
		private static final int TYPE_LBRACE = 1;
		private static final int TYPE_RBRACE = 2;
		private static final int TYPE_DASH = 3;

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

		private static final int TYPE_REMAP = 60;
		private static final int TYPE_DEFINE = 61;

		private Kernel()
		{
			setDecimalSeparator('.');
			
			addDelimiter(",", TYPE_COMMA);
			addDelimiter("{", TYPE_LBRACE);
			addDelimiter("}", TYPE_RBRACE);
			addDelimiter("-", TYPE_DASH);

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

			addCaseInsensitiveKeyword("define", TYPE_DEFINE);
			addCaseInsensitiveKeyword("remap", TYPE_REMAP);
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
			if (matchType(Kernel.TYPE_TEXTURE))
				parseEntryType(matchType(Kernel.TYPE_OPTIONAL), EntryType.TEXTURE);
			else if (matchType(Kernel.TYPE_SPRITE))
				parseEntryType(matchType(Kernel.TYPE_OPTIONAL), EntryType.SPRITE);
			else if (matchType(Kernel.TYPE_GRAPHIC))
				parseEntryType(matchType(Kernel.TYPE_OPTIONAL), EntryType.GRAPHIC);
			else if (matchType(Kernel.TYPE_WALLTEXTURE))
				parseEntryType(matchType(Kernel.TYPE_OPTIONAL), EntryType.WALLTEXTURE);
			else if (matchType(Kernel.TYPE_FLAT))
				parseEntryType(matchType(Kernel.TYPE_OPTIONAL), EntryType.FLAT);
			else if (matchType(Kernel.TYPE_REMAP))
				parseReMap();
			else if (matchType(Kernel.TYPE_DEFINE))
				parseDefine();
			else
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected entry type (texture, sprite, graphic, walltexture, flat, remap, define)."));
		}
		
		private void parseReMap()
		{
			String key, value;
			if ((key = matchName()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected name after \"remap\"."));
			if ((value = matchName()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected name after \"" + key + "\"."));

			textures.addHiResEntry(key, value);
		}

		private void parseDefine()
		{
			String name;
			Integer width, height;
			if ((name = matchName()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected name after \"define\"."));
			if ((width = matchPositiveInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected scale width after \"define\"."));
			if ((height = matchPositiveInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected scale height after scale width."));
			
			textures.addDefine(name, width, height);
		}

		private void parseEntryType(boolean optional, EntryType type)
		{
			String name;
			Integer width;
			Integer height;
			
			if ((name = matchName()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected name after \"flat\"."));
			
			if (!matchType(Kernel.TYPE_COMMA))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after name."));
			
			if ((width = matchPositiveInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected width."));
			
			if (!matchType(Kernel.TYPE_COMMA))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after width."));

			if ((height = matchPositiveInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected height."));

			Entry entry = textures.createEntry(name, type, optional, width, height);
			parseEntryBody(entry);
		}
		
		private void parseEntryBody(Entry entry)
		{
			if (!matchType(Kernel.TYPE_LBRACE))
				return;
			
			boolean continueOn = true;
			while (continueOn)
			{
				if (matchType(Kernel.TYPE_XSCALE))
					entry.scaleX = matchFloat();
				else if (matchType(Kernel.TYPE_YSCALE))
					entry.scaleY = matchFloat();
				else if (matchType(Kernel.TYPE_OFFSET))
				{
					if ((entry.offsetX = matchInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected x-offset."));
					if (!matchType(Kernel.TYPE_COMMA))
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after x-offset."));
					if ((entry.offsetY = matchInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected y-offset."));
				}
				else if (matchType(Kernel.TYPE_WORLDPANNING))
					entry.worldPanning = true;
				else if (matchType(Kernel.TYPE_NODECALS))
					entry.noDecals = true;
				else if (matchType(Kernel.TYPE_NOTRIM))
					entry.noTrim = true;
				else if (matchType(Kernel.TYPE_NULLTEXTURE))
					entry.nullTexture = true;
				else if (matchType(Kernel.TYPE_PATCH))
					parseComponent(entry, ComponentType.PATCH);
				else if (matchType(Kernel.TYPE_GRAPHIC))
					parseComponent(entry, ComponentType.GRAPHIC);
				else if (matchType(Kernel.TYPE_SPRITE))
					parseComponent(entry, ComponentType.SPRITE);
				else
					continueOn = false;
			}
			
			if (!matchType(Kernel.TYPE_RBRACE))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"}\" to end " + entry.type.name().toLowerCase() + " body, or an entry parameter."));
		}

		private void parseComponent(Entry entry, ComponentType type)
		{
			String name;
			Integer originX;
			Integer originY;
			
			if ((name = matchName()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected name after \"" + type.name().toLowerCase() + "\"."));
			
			if (!matchType(Kernel.TYPE_COMMA))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after name."));
			
			if ((originX = matchInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected x-origin."));
			
			if (!matchType(Kernel.TYPE_COMMA))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after x-origin."));

			if ((originY = matchInteger()) == null)
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected y-origin."));

			Component component = entry.createComponent(name, type, originX, originY);
			parseComponentBody(component);
		}

		private void parseComponentBody(Component component)
		{
			if (!matchType(Kernel.TYPE_LBRACE))
				return;
			
			boolean continueOn = true;
			while (continueOn)
			{
				if (matchType(Kernel.TYPE_FLIPX))
					component.flipX = true;
				else if (matchType(Kernel.TYPE_FLIPY))
					component.flipY = true;
				else if (matchType(Kernel.TYPE_USEOFFSETS))
					component.useOffsets = true;
				else if (matchType(Kernel.TYPE_ROTATE))
				{
					if ((component.rotate = matchInteger()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected rotation value."));
				}
				else if (matchType(Kernel.TYPE_TRANSLATION))
				{
					if ((component.translation = matchTranslation()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected translation value."));
				}
				else if (matchType(Kernel.TYPE_BLEND))
				{
					matchBlend(component);
					
					if (matchType(Kernel.TYPE_COMMA))
						if ((component.blendAlpha = matchPositiveFloat()) == null)
							throw new Lexer.Parser.Exception(getTokenInfoLine("Expected blend alpha after \",\"."));
				}
				else if (matchType(Kernel.TYPE_ALPHA))
				{
					if ((component.alpha = matchPositiveFloat()) == null)
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected alpha value."));
				}
				else if (matchType(Kernel.TYPE_STYLE))
				{
					if (matchType(Kernel.TYPE_ADD))
						component.style = ComponentStyle.ADD;
					else if (matchType(Kernel.TYPE_COPY))
						component.style = ComponentStyle.COPY;
					else if (matchType(Kernel.TYPE_COPYALPHA))
						component.style = ComponentStyle.COPYALPHA;
					else if (matchType(Kernel.TYPE_COPYNEWALPHA))
						component.style = ComponentStyle.COPYNEWALPHA;
					else if (matchType(Kernel.TYPE_MODULATE))
						component.style = ComponentStyle.MODULATE;
					else if (matchType(Kernel.TYPE_OVERLAY))
						component.style = ComponentStyle.OVERLAY;
					else if (matchType(Kernel.TYPE_REVERSESUBSTRACT))
						component.style = ComponentStyle.REVERSESUBSTRACT;
					else if (matchType(Kernel.TYPE_SUBTRACT))
						component.style = ComponentStyle.SUBTRACT;
					else if (matchType(Kernel.TYPE_TRANSLUCENT))
						component.style = ComponentStyle.TRANSLUCENT;
					else
						throw new Lexer.Parser.Exception(getTokenInfoLine("Expected valid style type."));
				}
				else
					continueOn = false;
			}
			
			if (!matchType(Kernel.TYPE_RBRACE))
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \"}\" to end " + component.type.name().toLowerCase() + " body, or an entry parameter."));
		}

		private Translation matchTranslation()
		{
			Translation out = new Translation(); 
			
			if (matchType(Kernel.TYPE_BLUE))
				out.type = TranslationType.BLUE;
			else if (matchType(Kernel.TYPE_GOLD))
				out.type = TranslationType.GOLD;
			else if (matchType(Kernel.TYPE_RED))
				out.type = TranslationType.RED;
			else if (matchType(Kernel.TYPE_GREEN))
				out.type = TranslationType.GREEN;
			else if (matchType(Kernel.TYPE_ICE))
				out.type = TranslationType.ICE;
			else if (matchType(Kernel.TYPE_INVERSE))
				out.type = TranslationType.INVERSE;
			else if (matchType(Kernel.TYPE_DESATURATE))
			{
				out.type = TranslationType.DESATURATE;
				if ((out.index = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected amount after \"desaturate\"."));
				else if (out.index < 1 || out.index > 31)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected amount between 1 and 31 (inclusive)."));
			}
			else if (currentType(Kernel.TYPE_NUMBER))
			{
				out.type = TranslationType.INDEX;
				if ((out.index = matchPositiveInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected index after \"translation\"."));
			}
			else if (currentType(Kernel.TYPE_STRING, Kernel.TYPE_IDENTIFIER))
			{
				out.type = TranslationType.CUSTOM;
				out.custom = new LinkedList<>();
				do {
					String str;
					if ((str = matchName()) == null)
						out.custom.add(str);
				} while (matchType(Kernel.TYPE_COMMA));
			}
			else
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected translation type after \"translation\"."));
			
			return out;
		}

		private void matchBlend(Component component)
		{
			if (currentType(Kernel.TYPE_STRING, Kernel.TYPE_IDENTIFIER))
			{
				if ((component.blendString = matchName()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected blend string."));
			}
			else if (currentType(Kernel.TYPE_NUMBER))
			{
				if ((component.blendRed = matchInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected red blend component."));
				
				if (!matchType(Kernel.TYPE_COMMA))
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after red component value."));

				if ((component.blendGreen = matchInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected green blend component."));

				if (!matchType(Kernel.TYPE_COMMA))
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected \",\" after green component value."));

				if ((component.blendBlue = matchInteger()) == null)
					throw new Lexer.Parser.Exception(getTokenInfoLine("Expected blue blend component."));
			}
			else
				throw new Lexer.Parser.Exception(getTokenInfoLine("Expected valid blend value."));
		}

		private Float matchFloat()
		{
			if (matchType(Kernel.TYPE_DASH))
			{
				Float num = matchPositiveFloat();
				if (num == null)
					return null;
				return -num;
			}
			else
				return matchPositiveFloat();
		}
	
		private Float matchPositiveFloat()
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
			if (matchType(Kernel.TYPE_DASH))
			{
				Integer num = matchPositiveInteger();
				if (num == null)
					return null;
				return -num;
			}
			else
				return matchPositiveInteger();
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
