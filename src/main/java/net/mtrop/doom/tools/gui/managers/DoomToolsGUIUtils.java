/*******************************************************************************
 * Copyright (c) 2020-2024 Matt Tropiano
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.tools.gui.managers;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Image;
import java.awt.Dialog.ModalityType;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Font;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JMenu;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.HyperlinkEvent.EventType;
import javax.swing.filechooser.FileFilter;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import net.mtrop.doom.tools.Environment;
import net.mtrop.doom.tools.common.Common;
import net.mtrop.doom.tools.gui.managers.settings.DoomToolsSettingsManager;
import net.mtrop.doom.tools.gui.managers.settings.EditorSettingsManager;
import net.mtrop.doom.tools.gui.swing.panels.DoomToolsStatusPanel;
import net.mtrop.doom.tools.gui.swing.panels.DoomToolsTextOutputPanel;
import net.mtrop.doom.tools.struct.InstancedFuture;
import net.mtrop.doom.tools.struct.ProcessCallable;
import net.mtrop.doom.tools.struct.SingletonProvider;
import net.mtrop.doom.tools.struct.swing.ClipboardUtils;
import net.mtrop.doom.tools.struct.swing.ComponentFactory.MenuNode;
import net.mtrop.doom.tools.struct.swing.ContainerFactory.ScrollPolicy;
import net.mtrop.doom.tools.struct.swing.FileChooserFactory;
import net.mtrop.doom.tools.struct.swing.FormFactory.JFormField;
import net.mtrop.doom.tools.struct.swing.FormFactory.JFormPanel;
import net.mtrop.doom.tools.struct.swing.ModalFactory.Modal;
import net.mtrop.doom.tools.struct.swing.ModalFactory.ModalChoice;
import net.mtrop.doom.tools.struct.swing.SwingUtils;
import net.mtrop.doom.tools.struct.util.FileUtils;
import net.mtrop.doom.tools.struct.util.IOUtils;
import net.mtrop.doom.tools.struct.util.ObjectUtils;

import static javax.swing.BorderFactory.*;

import static net.mtrop.doom.tools.struct.swing.ComponentFactory.*;
import static net.mtrop.doom.tools.struct.swing.ContainerFactory.*;
import static net.mtrop.doom.tools.struct.swing.FileChooserFactory.fileDirectoryFilter;
import static net.mtrop.doom.tools.struct.swing.FileChooserFactory.fileExtensionFilter;
import static net.mtrop.doom.tools.struct.swing.FileChooserFactory.fileFilter;
import static net.mtrop.doom.tools.struct.swing.LayoutFactory.*;
import static net.mtrop.doom.tools.struct.swing.ModalFactory.*;


/**
 * DoomTools GUI Utilities and component building.
 * This relies on singletons for info.
 * @author Matthew Tropiano
 */
public final class DoomToolsGUIUtils 
{
	/** The instance encapsulator. */
	private static final SingletonProvider<DoomToolsGUIUtils> INSTANCE = new SingletonProvider<>(() -> new DoomToolsGUIUtils());
	
	/**
	 * @return the singleton instance of this object.
	 */
	public static DoomToolsGUIUtils get()
	{
		return INSTANCE.get();
	}

	/* ==================================================================== */
	
	private final DoomToolsLanguageManager language;
	private final DoomToolsImageManager images;
	private final DoomToolsSettingsManager settings;
	
	private List<Image> windowIcons;
	private Icon windowIcon;
	
	private DoomToolsGUIUtils()
	{
		this.images = DoomToolsImageManager.get();
		this.language = DoomToolsLanguageManager.get();
		this.settings = DoomToolsSettingsManager.get();
		
		final Image icon16  = images.getImage("doomtools-logo-16.png"); 
		final Image icon32  = images.getImage("doomtools-logo-32.png"); 
		final Image icon48  = images.getImage("doomtools-logo-48.png"); 
		final Image icon64  = images.getImage("doomtools-logo-64.png"); 
		final Image icon96  = images.getImage("doomtools-logo-96.png"); 
		final Image icon128 = images.getImage("doomtools-logo-128.png"); 

		this.windowIcons = Arrays.asList(icon128, icon96, icon64, icon48, icon32, icon16);
		this.windowIcon = new ImageIcon(icon16);
	}
	
	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param validator the validator function for the input. Input parameter is the selected choice; returns true if modal can continue, false if not.
	 * @param modalModifier if not null, this function is called to modify the modal before it is shown.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @param choices the boolean choices on the modal (one must return <code>true</code> for a non-null response).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	@SafeVarargs
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Predicate<C> validator, Consumer<Modal<Boolean>> modalModifier, Function<C, T> settingExtractor, final ModalChoice<Boolean> ... choices)
	{
		return settingsModal(getWindowIcons(), title, contentPane, validator, modalModifier, settingExtractor, choices);
	}

	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param validator the validator function for the input. Input parameter is the selected choice; returns true if modal can continue, false if not.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @param choices the boolean choices on the modal (one must return <code>true</code> for a non-null response).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	@SafeVarargs
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Predicate<C> validator, Function<C, T> settingExtractor, final ModalChoice<Boolean> ... choices)
	{
		return settingsModal(getWindowIcons(), title, contentPane, validator, settingExtractor, choices);
	}

	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param modalModifier if not null, this function is called to modify the modal before it is shown.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @param choices the boolean choices on the modal (one must return <code>true</code> for a non-null response).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	@SafeVarargs
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Consumer<Modal<Boolean>> modalModifier, Function<C, T> settingExtractor, final ModalChoice<Boolean> ... choices)
	{
		return settingsModal(getWindowIcons(), title, contentPane, modalModifier, settingExtractor, choices);
	}

	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * Supplies only one choice: OK.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param validator the validator function for the input. Input parameter is the selected choice; returns true if modal can continue, false if not.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Predicate<C> validator, Function<C, T> settingExtractor)
	{
		return settingsModal(getWindowIcons(), title, contentPane, validator, settingExtractor);
	}

	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @param choices the boolean choices on the modal (one must return <code>true</code> for a non-null response).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	@SafeVarargs
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Function<C, T> settingExtractor, final ModalChoice<Boolean> ... choices)
	{
		return settingsModal(getWindowIcons(), title, contentPane, settingExtractor, choices);
	}

	/**
	 * Creates a modal intended to display a complex pane that contains a set of fields
	 * or values that a user can change, and gathers those values into an object if the user
	 * confirms those values or selections.
	 * Supplies only one choice: OK.
	 * @param <C> the container pane type.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane that also contains a way to extract values from it.
	 * @param settingExtractor the function to use to extract settings from the content pane (called if the modal returned <code>true</code>).
	 * @return the fetched settings object, or null if the modal returned <code>false</code> or <code>null</code> on close.
	 */
	public final <C extends Container, T> T createSettingsModal(String title, C contentPane, Function<C, T> settingExtractor)
	{
		return settingsModal(getWindowIcons(), title, contentPane, settingExtractor);
	}

	/**
	 * Creates a new modal window with the proper icons set.
	 * Modals hold the thread of execution until it is not visible anymore.
	 * You can get the result of the modal via {@link Modal#getValue()}.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param modality the modality type for the modal.
	 * @param contentPane the content pane for the modal.
	 * @param choices the modal choices.
	 * @return a new modal dialog.
	 */
	@SafeVarargs
	public final <T> Modal<T> createModal(String title, ModalityType modality, Container contentPane, final ModalChoice<T> ... choices)
	{
		return modal(getWindowIcons(), title, modality, contentPane, choices);
	}
	
	/**
	 * Creates a new modal window with the proper icons set.
	 * Modals hold the thread of execution until it is not visible anymore.
	 * You can get the result of the modal via {@link Modal#getValue()}.
	 * @param title the modal title.
	 * @param modality the modality type for the modal.
	 * @param contentPane the content pane for the modal.
	 * @return a new modal dialog.
	 */
	public final Modal<Void> createModal(String title, ModalityType modality, Container contentPane)
	{
		return modal(getWindowIcons(), title, modality, contentPane);
	}
	
	/**
	 * Creates a new modal window with the proper icons set.
	 * Modals hold the thread of execution until it is not visible anymore.
	 * You can get the result of the modal via {@link Modal#getValue()}.
	 * @param <T> the return type.
	 * @param title the modal title.
	 * @param contentPane the content pane for the modal.
	 * @param choices the modal choices.
	 * @return a new modal dialog.
	 */
	@SafeVarargs
	public final <T> Modal<T> createModal(String title, Container contentPane, final ModalChoice<T> ... choices)
	{
		return createModal(title, ModalityType.APPLICATION_MODAL, contentPane, choices);
	}

	/**
	 * Creates a new modal window with the proper icons set.
	 * Modals hold the thread of execution until it is not visible anymore.
	 * You can get the result of the modal via {@link Modal#getValue()}.
	 * @param title the modal title.
	 * @param contentPane the content pane for the modal.
	 * @return a new modal dialog.
	 */
	public Modal<Void> createModal(String title, Container contentPane)
	{
		return createModal(title, ModalityType.APPLICATION_MODAL, contentPane);
	}

	/**
	 * Starts a task-executing modal with a cancel switch.
	 * The current thread will hold until the modal closes.
	 * The modal is opened on call to this method, and disposed when the task is complete.
	 * The modal should return {@link Boolean#TRUE} if it was cancelled, which sets the cancel switch to true.
	 * @param <T> the future return type.
	 * @param modal the modal that is supposed to display the progress of the task.
	 * @param future the future task running in the modal.
	 * @return the 
	 */
	public <T> T taskModal(final Modal<Boolean> modal, final InstancedFuture<T> future)
	{
		// tweak modal to set cancel switch on close.
		modal.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		modal.addWindowListener(new WindowAdapter() 
		{
			@Override
			public void windowClosing(WindowEvent e) 
			{
				modal.dispose();
				future.cancel();
			}
		});

		try {
			future.waitForDone();
		} catch (InterruptedException e) {
			future.cancel();
		}
		
		modal.dispose();
		return future.result();
	}

	/**
	 * Creates a menu from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param nodes the additional component nodes.
	 * @return the new menu.
	 */
	public JMenu createMenuFromLanguageKey(String keyPrefix, MenuNode... nodes)
	{
		return menu(
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			nodes
		);
	}

	/**
	 * Creates a menu item from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param nodes the additional component nodes.
	 * @return the new menu item node.
	 */
	public MenuNode createItemFromLanguageKey(String keyPrefix, MenuNode... nodes)
	{
		return menuItem(
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			nodes
		);
	}
	
	/**
	 * Creates a menu item from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public MenuNode createItemFromLanguageKey(String keyPrefix, MenuItemClickHandler handler)
	{
		return menuItem(
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			language.getKeyStroke(keyPrefix + ".keystroke"),
			handler
		);
	}
	
	/**
	 * Creates a menu item from a language key, getting the necessary pieces to assemble it.
	 * Name is taken form the action.
	 * @param keyPrefix the key prefix.
	 * @param action the attached action.
	 * @return the new menu item node.
	 */
	public MenuNode createItemFromLanguageKey(String keyPrefix, Action action)
	{
		return menuItem(
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			language.getKeyStroke(keyPrefix + ".keystroke"),
			action
		);
	}

	/**
	 * Creates a menu item from a language key, getting the necessary pieces to assemble it.
	 * Name is taken form the action.
	 * @param keyPrefix the key prefix.
	 * @param handler the attached action handler. 
	 * @return the new menu item node.
	 */
	public Action createActionFromLanguageKey(String keyPrefix, ActionEventHandler handler)
	{
		return actionItem(language.getText(keyPrefix), handler);
	}

	/**
	 * Creates a menu checkbox item from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param selected the initial selected state.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public MenuNode createCheckItemFromLanguageKey(String keyPrefix, boolean selected, CheckBoxMenuItemClickHandler handler)
	{
		return checkBoxItem(
			language.getText(keyPrefix),
			selected,
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			language.getKeyStroke(keyPrefix + ".keystroke"),
			handler
		);
	}

	/**
	 * Creates a button from a language key, getting the necessary pieces to assemble it.
	 * @param icon the button icon.
	 * @param keyPrefix the key prefix.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JButton createButtonFromLanguageKey(Icon icon, String keyPrefix, ButtonClickHandler handler)
	{
		String tipKey = keyPrefix + ".tip";
		final String tip =  language.hasKey(tipKey) ? language.getText(tipKey) : null;
		return ObjectUtils.apply(button(
			icon,
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			handler
		), (button) -> button.setToolTipText(tip));
	}

	/**
	 * Creates a button from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JButton createButtonFromLanguageKey(String keyPrefix, ButtonClickHandler handler)
	{
		return createButtonFromLanguageKey(null, keyPrefix, handler);
	}

	/**
	 * Creates a button from a language key, getting the necessary pieces to assemble it.
	 * @param icon the button icon.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JRadioButton createRadioButtonFromLanguageKey(Icon icon, String keyPrefix, boolean checked, ToggleHandler handler)
	{
		String tipKey = keyPrefix + ".tip";
		final String tip =  language.hasKey(tipKey) ? language.getText(tipKey) : null;
		return ObjectUtils.apply(radio(
			icon,
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			checked,
			handler
		), (button) -> button.setToolTipText(tip));
	}

	/**
	 * Creates a button from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JRadioButton createRadioButtonFromLanguageKey(String keyPrefix, boolean checked, ToggleHandler handler)
	{
		return createRadioButtonFromLanguageKey(null, keyPrefix, checked, handler);
	}

	/**
	 * Creates a button from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @return the new menu item node.
	 */
	public JRadioButton createRadioButtonFromLanguageKey(String keyPrefix, boolean checked)
	{
		return createRadioButtonFromLanguageKey(null, keyPrefix, checked, null);
	}

	/**
	 * Creates a checkbox from a language key, getting the necessary pieces to assemble it.
	 * @param icon the checkbox icon.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JCheckBox createCheckboxFromLanguageKey(Icon icon, String keyPrefix, boolean checked, ToggleHandler handler)
	{
		String tipKey = keyPrefix + ".tip";
		final String tip =  language.hasKey(tipKey) ? language.getText(tipKey) : null;
		return ObjectUtils.apply(checkBox(
			icon,
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			checked,
			handler
		), (button) -> button.setToolTipText(tip));
	}

	/**
	 * Creates a checkbox from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @param handler the action to take on selection.
	 * @return the new menu item node.
	 */
	public JCheckBox createCheckboxFromLanguageKey(String keyPrefix, boolean checked, ToggleHandler handler)
	{
		return createCheckboxFromLanguageKey(null, keyPrefix, checked, null);
	}

	/**
	 * Creates a checkbox from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param checked initial checked value.
	 * @return the new menu item node.
	 */
	public JCheckBox createCheckboxFromLanguageKey(String keyPrefix, boolean checked)
	{
		return createCheckboxFromLanguageKey(keyPrefix, checked, null);
	}

	/**
	 * Creates a modal choice from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param result the choice result supplier.
	 * @return the new menu item node.
	 */
	public <T> ModalChoice<T> createChoiceFromLanguageKey(String keyPrefix, Supplier<T> result)
	{
		return choice(
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			result
		);
	}

	/**
	 * Creates a modal choice from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @param result the choice result.
	 * @return the new menu item node.
	 */
	public <T> ModalChoice<T> createChoiceFromLanguageKey(String keyPrefix, T result)
	{
		return choice(
			language.getText(keyPrefix),
			language.getMnemonicValue(keyPrefix + ".mnemonic"),
			result
		);
	}

	/**
	 * Creates a modal choice from a language key, getting the necessary pieces to assemble it.
	 * @param keyPrefix the key prefix.
	 * @return the new menu item node.
	 */
	public <T> ModalChoice<T> createChoiceFromLanguageKey(String keyPrefix)
	{
		return createChoiceFromLanguageKey(keyPrefix, (T)null);
	}

	/**
	 * Creates a consistent title panel.
	 * @param title the title.
	 * @param container the enclosed container.
	 * @return a new container wrapped in a titled border.
	 */
	public Container createTitlePanel(String title, Container container)
	{
		Border border = createTitledBorder(
			createLineBorder(Color.GRAY, 1), title, TitledBorder.LEADING, TitledBorder.TOP
		);
		return containerOf(border, 
			node(containerOf(createEmptyBorder(4, 4, 4, 4),
				node(BorderLayout.CENTER, container)
			))
		);
	}

	/**
	 * Adds a form field to a form, attaching a tool tip, if any.
	 * @param formPanel the form panel.
	 * @param formFields the list of fields to add.
	 * @return the form panel passed in.
	 */
	public JFormPanel createForm(JFormPanel formPanel, FormFieldInfo ... formFields)
	{
		for (int i = 0; i < formFields.length; i++) 
		{
			FormFieldInfo formFieldInfo = formFields[i];
			String label = formFieldInfo.languageKey != null ? language.getText(formFieldInfo.languageKey) : "";
			String tipKey = formFieldInfo.languageKey + ".tip";
			String tip =  language.hasKey(tipKey) ? language.getText(tipKey) : null;
			formPanel.addTipField(label, tip, formFieldInfo.field);
		}
		return formPanel;
	}
	
	/**
	 * Brings up the file chooser to select a file, but on successful selection, returns the file
	 * and sets the last file path used in settings. Initial file is also the last file used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @param transformFileFunction if a file is selected, use this function to set the final file name.
	 * @param choosableFilters the choosable filters.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File chooseFile(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver, BiFunction<FileFilter, File, File> transformFileFunction, FileFilter ... choosableFilters)
	{
		File lastPath = lastPathSupplier.get();
		if (lastPath == null)
			lastPath = settings.getFileChooserDefault();
		
		File selected;
		if ((selected = FileChooserFactory.chooseFile(parent, title, lastPath, approveText, transformFileFunction, choosableFilters)) != null)
			lastPathSaver.accept(selected);
		return selected;
	}

	/**
	 * Brings up the file chooser to select a file, but on successful selection, returns the file
	 * and sets the last file path used in settings. Initial file is also the last file used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @param choosableFilters the choosable filters.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File chooseFile(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver, FileFilter ... choosableFilters)
	{
		return chooseFile(parent, title, approveText, lastPathSupplier, lastPathSaver, (x, file) -> file, choosableFilters);
	}

	/**
	 * Brings up the file chooser to select a directory, but on successful selection, returns the directory
	 * and sets the last project path used in settings. Initial file is also the last project directory used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File chooseDirectory(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver)
	{
		File lastPath = lastPathSupplier.get();
		if (lastPath == null)
			lastPath = settings.getFileChooserDefault();
		
		File selected;
		if ((selected = FileChooserFactory.chooseDirectory(parent, title, lastPath, approveText, createDirectoryFilter())) != null)
			lastPathSaver.accept(selected);
		return selected;
	}

	/**
	 * Brings up the file chooser to select a file, but on successful selection, returns the file
	 * and sets the last file path used in settings. Initial file is also the last file used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @param transformFileFunction if a file is selected, use this function to set the final file name.
	 * @param choosableFilters the choosable filters.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File chooseFileOrDirectory(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver, BiFunction<FileFilter, File, File> transformFileFunction, FileFilter ... choosableFilters)
	{
		File lastPath = lastPathSupplier.get();
		if (lastPath == null)
			lastPath = settings.getFileChooserDefault();
		
		File selected;
		if ((selected = FileChooserFactory.chooseFileOrDirectory(parent, title, lastPath, approveText, transformFileFunction, choosableFilters)) != null)
			lastPathSaver.accept(selected);
		return selected;
	}

	/**
	 * Brings up the file chooser to select a file, but on successful selection, returns the file
	 * and sets the last file path used in settings. Initial file is also the last file used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @param choosableFilters the choosable filters.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File chooseFileOrDirectory(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver, FileFilter ... choosableFilters)
	{
		return chooseFileOrDirectory(parent, title, approveText, lastPathSupplier, lastPathSaver, (x, file) -> file, choosableFilters);
	}

	/**
	 * Brings up the file chooser to select multiple files, but on successful selection, returns the file
	 * and sets the last file path used in settings. Initial file is also the last file used.
	 * @param parent the parent component for the chooser modal.
	 * @param title the dialog title.
	 * @param approveText the text to put on the approval button.
	 * @param lastPathSupplier the supplier to call for the last path used.
	 * @param lastPathSaver the consumer to call for saving the chosen path, if valid.
	 * @param choosableFilters the choosable filters.
	 * @return the selected file, or null if no file was selected for whatever reason.
	 */
	public File[] chooseFilesOrDirectories(Component parent, String title, String approveText, Supplier<File> lastPathSupplier, Consumer<File> lastPathSaver, FileFilter ... choosableFilters)
	{
		File lastPath = lastPathSupplier.get();
		if (lastPath == null)
			lastPath = settings.getFileChooserDefault();
		
		File[] selected;
		if ((selected = FileChooserFactory.chooseFilesOrDirectories(parent, title, lastPath, approveText, choosableFilters)) != null)
			lastPathSaver.accept(selected[selected.length - 1]);
		return selected;
	}

	private void closeParentDialog(JButton b)
	{
		Container p = b.getParent();
		while (p != null && !(p instanceof JDialog))
			p = p.getParent();
			
		if (p != null && p instanceof JDialog)
			((JDialog)p).dispose();
	}
	
	/**
	 * Creates a process modal, prepped to start and open.
	 * @param parent the parent owner.
	 * @param title the title of the modal.
	 * @param inFile the input stream file.
	 * @param modalOutFunction function that takes an output stream (STDOUT) and an error output stream (STDERR) and returns an InstancedFuture to start.
	 * @return a modal handle to start with a task manager.
	 */
	public ProcessModal createProcessModal(
		final Container parent, 
		final String title, 
		final File inFile, 
		final TriFunction<PrintStream, PrintStream, InputStream, InstancedFuture<Integer>> modalOutFunction
	){
		return createProcessModal(parent, title, inFile, new DoomToolsTextOutputPanel(), false, modalOutFunction);
	}
	
	/**
	 * Creates a process modal, prepped to start and selectively open.
	 * @param parent the parent owner.
	 * @param title the title of the modal.
	 * @param inFile the input stream file.
	 * @param outputPanel the output panel to send out and err output to.
	 * @param dontOpen if set, the modal is not opened.
	 * @param modalOutFunction function that takes an output stream (STDOUT) and an error output stream (STDERR) and returns an InstancedFuture to start.
	 * @return a modal handle to start with a task manager.
	 */
	public ProcessModal createProcessModal(
		final Container parent, 
		final String title, 
		final File inFile, 
		final DoomToolsTextOutputPanel outputPanel,
		final boolean dontOpen,
		final TriFunction<PrintStream, PrintStream, InputStream, InstancedFuture<Integer>> modalOutFunction
	){
		final DoomToolsStatusPanel status = new DoomToolsStatusPanel();
		
		// Show output.
		status.setActivityMessage(language.getText("doomtools.process.activity"));
		
		final Modal<Void> outputModal;
		final JButton CLIPBOARD_COPY;
		final JButton CLIPBOARD_SAVE;
		final JButton CANCEL_BUTTON;
		final AtomicBoolean running = new AtomicBoolean(false);

		AtomicReference<ProcessModal> processModal = new AtomicReference<>(null);
		
		if (!dontOpen)
		{
			Predicate<Void> CANCEL_ASK = (unused) -> SwingUtils.yesTo(language.getText("doomtools.process.cancel"));
			
			CANCEL_BUTTON = createButtonFromLanguageKey("doomtools.cancel", (b) -> 
			{
				if (running.get() && CANCEL_ASK.test(null))
				{
					processModal.get().cancel();
					closeParentDialog(b);
				}
			});
			
			CLIPBOARD_COPY = createButtonFromLanguageKey("doomtools.clipboard.copy", (b) -> 
			{
				copyToClipboard(outputPanel.getText());
				status.setSuccessMessage(language.getText("doomtools.clipboard.copy.message"));
			});
			
			CLIPBOARD_SAVE = createButtonFromLanguageKey("doomtools.clipboard.save", (b) -> 
			{
				if (saveToFile(outputPanel, outputPanel.getText()))
					status.setSuccessMessage(language.getText("doomtools.clipboard.save.message"));
			});
			
			outputModal = modal(
				parent, 
				title,
				containerOf(borderLayout(0, 4),
					node(BorderLayout.CENTER, scroll(ScrollPolicy.AS_NEEDED, outputPanel)),
					node(BorderLayout.SOUTH, containerOf(
						node(BorderLayout.WEST, status),
						node(BorderLayout.EAST, containerOf(flowLayout(Flow.RIGHT, 4, 0),
							node(CLIPBOARD_COPY),
							node(CLIPBOARD_SAVE),
							node(CANCEL_BUTTON)
						))
					))
				)
			);
			outputModal.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
			outputModal.addWindowListener(new WindowAdapter() // on close 
			{
				@Override
				public void windowClosing(WindowEvent e)
				{
					if (running.get())
					{
						if (CANCEL_ASK.test(null))
						{
							processModal.get().cancel();
							outputModal.dispose();
						}
					}
					else
					{
						outputModal.dispose();
					}
				}
			});
			
			CLIPBOARD_COPY.setEnabled(false);
			CLIPBOARD_SAVE.setEnabled(false);
		}
		else
		{
			outputModal = null;
			CLIPBOARD_COPY = null;
			CLIPBOARD_SAVE = null;
			CANCEL_BUTTON = null;
		}
		
		processModal.set(new ProcessModal() 
		{
			private InstancedFuture<Integer> runInstance = null;
			
			@Override
			public void start(DoomToolsTaskManager tasks, final Runnable onStart, final Consumer<Integer> onEnd) 
			{
				final PrintStream outStream = outputPanel.getPrintStream();
				final PrintStream errorStream = outputPanel.getErrorPrintStream();
				tasks.spawn(() -> 
				{
					running.set(true);
					
					if (onStart != null)
						onStart.run();
					
					Integer result = -1;
					try (InputStream stdin = inFile != null ? new FileInputStream(inFile) : IOUtils.getNullInputStream()) 
					{
						runInstance = modalOutFunction.apply(outStream, errorStream, stdin);

						if (outputModal != null)
							CANCEL_BUTTON.setEnabled(true);

						result = runInstance.result();
						if (result == 0)
							status.setSuccessMessage(language.getText("doomtools.process.success"));
						else
							status.setErrorMessage(language.getText("doomtools.process.error", String.valueOf(result)));
					} 
					catch (FileNotFoundException e) 
					{
						status.setErrorMessage(language.getText("doomtools.process.error", "Standard In file not found: " + inFile.getPath()));
					} 
					catch (IOException e) 
					{
						status.setErrorMessage(language.getText("doomtools.process.error", e.getLocalizedMessage()));
					}
					
					running.set(false);

					if (outputModal != null)
					{
						outputModal.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
						CLIPBOARD_COPY.setEnabled(true);
						CLIPBOARD_SAVE.setEnabled(true);
						CANCEL_BUTTON.setEnabled(false);
					}
					
					if (onEnd != null)
						onEnd.accept(result);
				});
				if (!dontOpen)
					outputModal.openThenDispose();
			}

			@Override
			public void cancel()
			{
				if (runInstance != null)
					runInstance.cancel();
			}
		});
		
		return processModal.get(); 
	}

	/**
	 * Creates a help modal, modeless.
	 * @param sources the help sources to put in the modal.
	 * @return a modal. It starts invisible.
	 */
	public Modal<Void> createHelpModal(HelpSource ... sources)
	{
		return createHelpModal(ModalityType.MODELESS, sources);
	}
	
	/**
	 * Creates a help modal.
	 * @param modalityType the modality type override.
	 * @param sources the help sources to put in the modal.
	 * @return a modal. It starts invisible.
	 */
	public Modal<Void> createHelpModal(ModalityType modalityType, HelpSource ... sources)
	{
		return createHelpModal(language.getText("doomtools.help.title"), modalityType, sources);
	}
	
	/**
	 * Creates a help modal.
	 * @param title the window title.
	 * @param sources the help sources to put in the modal.
	 * @return a modal. It starts invisible.
	 */
	public Modal<Void> createHelpModal(String title, HelpSource ... sources)
	{
		return createHelpModal(title, ModalityType.MODELESS, sources);
	}
	
	/**
	 * Creates a help modal.
	 * @param title the window title.
	 * @param modalityType the modality type override.
	 * @param sources the help sources to put in the modal.
	 * @return a modal. It starts invisible.
	 */
	public Modal<Void> createHelpModal(String title, ModalityType modalityType, HelpSource ... sources)
	{
		Modal<Void> out;
		if (sources.length > 1)
		{
			Tab[] tabs = new Tab[sources.length];
			for (int i = 0; i < sources.length; i++) 
			{
				HelpSource src = sources[i];
				
				int idx = Math.max(src.path.lastIndexOf("/"), src.path.lastIndexOf(File.separator));
				String path;
				if (idx < 0)
					path = src.path;
				else
					path = src.path.substring(idx + 1);
				
				tabs[i] = tab(path, src.path, containerOf(borderLayout(),
					node(BorderLayout.CENTER, scroll(createComponentForHelpModal(src.getText(), path.toLowerCase().endsWith(".md"))))
				));
			}
			
			out = modal(title, 
				modalityType, 
				containerOf(borderLayout(), 
					node(BorderLayout.CENTER, tabs(TabPlacement.TOP, TabLayoutPolicy.SCROLL, tabs))
				)
			);
		}
		else
		{
			HelpSource src = sources[0];
			
			int idx = Math.max(src.path.lastIndexOf("/"), src.path.lastIndexOf(File.separator));
			String path;
			if (idx < 0)
				path = src.path;
			else
				path = src.path.substring(idx + 1);
			
			out = modal(path, 
				modalityType, 
				containerOf(borderLayout(), 
					node(BorderLayout.CENTER, containerOf(borderLayout(), 
						node(BorderLayout.CENTER, scroll(createComponentForHelpModal(src.getText(), path.toLowerCase().endsWith(".md"))))
					))
				)
			);
		}
		out.setResizable(true);
		return out;
	}
	
	private static JComponent createComponentForHelpModal(String data, boolean markdown)
	{
		if (markdown)
		{
			Parser parser = new Parser.Builder().build();
			Node document = parser.parse(data);
			HtmlRenderer renderer = HtmlRenderer.builder().build();
			String htmlData = renderer.render(document);
			JEditorPane htmlPane = createHTMLContentPane();
			htmlPane.setText("<html><body>" + htmlData + "</body></html>");
			htmlPane.setPreferredSize(dimension(640, 480));
			htmlPane.setCaretPosition(0);
			return htmlPane;
		}
		else
		{
			JTextArea area = textArea(data, 25, 80);
			area.setEditable(false);
			area.setFont(EditorSettingsManager.get().getEditorFont());
			return area;
		}
	}
	
	/** 
	 * Creates the content panel. 
	 */
	private static JEditorPane createHTMLContentPane()
	{
		JEditorPane editorPane = new JEditorPane((new HTMLEditorKit()).getContentType(), "");
		editorPane.setBorder(createEmptyBorder(8, 8, 8, 8));
		editorPane.setEditable(false);
		editorPane.setBackground(UIManager.getColor("Panel.background"));
		
		Font font = UIManager.getFont("Label.font");
		String bodyRule = "body { " +
			"font-family: " + font.getFamily() + "; " +
			"font-size: " + font.getSize() + "pt; " +
		"}";
		
		StyleSheet sheet = ((HTMLDocument)editorPane.getDocument()).getStyleSheet();
		sheet.addRule(bodyRule);
		sheet.addRule("h1   { font-size: 150% }");
		sheet.addRule("h2   { font-size: 140% }");
		sheet.addRule("h3   { font-size: 130% }");
		sheet.addRule("h4   { font-size: 125% }");
		sheet.addRule("h5   { font-size: 115% }");
		sheet.addRule("h6   { font-size: 100% }");
		sheet.addRule("code { font-size: 100%; margin-left: 2em; margin-top: 1em; margin-bottom: 1em }");
		sheet.addRule("kbd  { font-size: 100% }");
		sheet.addRule("pre  { font-size: 100%; margin-left: 2em }");
		editorPane.addHyperlinkListener((e) -> 
		{
			if (e.getEventType() == EventType.ACTIVATED)
			{
				URI uri = null;
				try {
					uri = new URI(e.getDescription());
					SwingUtils.browse(uri);
				} catch (URISyntaxException ex) {
					// Do nothing.
				} catch (IOException ex) {
					// Do nothing.
				}
			}
		});
		return editorPane;
	}

	
	/**
	 * Creates a singular text source for help.
	 * @param name the tab name.
	 * @param text the text.
	 * @return the help source.
	 */
	public HelpSource helpText(String name, String text)
	{
		return new HelpSource(name, text);
	}
	
	/**
	 * Creates a source for help using a file path.
	 * @param path the path.
	 * @return the help source.
	 */
	public HelpSource helpFile(File path)
	{
		return new HelpSource(path.getPath(), false);
	}
	
	/**
	 * Creates a source for help using a path relative to DoomTools's root.
	 * @param path the path.
	 * @return the help source.
	 */
	public HelpSource helpResource(String path)
	{
		return new HelpSource(path, true);
	}
	
	/**
	 * Creates a source for help using a path relative to DoomTools's root.
	 * @param mainClass the main class.
	 * @param helpSwitch the help switch to use. 
	 * @return the help source.
	 */
	public HelpSource helpProcess(Class<?> mainClass, String helpSwitch)
	{
		ProcessCallable callable = Common.spawnJava(mainClass).arg(helpSwitch);
		ByteArrayOutputStream bos = new ByteArrayOutputStream(16 * 1024);
		callable.setOut(bos);
		try {
			callable.call();
			bos.flush();
		} catch (Exception e) {
			e.printStackTrace();
			return new HelpSource(mainClass.getSimpleName(), "[PROCESS ERROR]");
		}
		return new HelpSource(mainClass.getSimpleName(), new String(bos.toByteArray()));
	}
	
	/**
	 * @return the common window icons to use.
	 */
	public List<Image> getWindowIcons() 
	{
		return windowIcons;
	}
	
	/**
	 * @return the single window icon to use.
	 */
	public Icon getWindowIcon() 
	{
		return windowIcon;
	}
	
	/**
	 * @return the DEFSWANI file filter.
	 */
	public FileFilter createDEFSWANIFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.defswani.description") + " (*.txt/*.dat)", "txt", "dat");
	}

	/**
	 * @return the DECOHack file filter.
	 */
	public FileFilter createDecoHackFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.decohack.description") + " (*.dh)", "dh");
	}

	/**
	 * @return the WadTex file filter.
	 */
	public FileFilter createWadTexFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.wadtex.description") + " (*.txt)", "txt");
	}

	/**
	 * @return the text file filter.
	 */
	public FileFilter createTextFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.textfile.description") + " (*.txt)", "txt");
	}

	/**
	 * @return the text or JSON file filter.
	 */
	public FileFilter createTextOrJSONFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.textorjson.description") + " (*.txt, *.json)", "txt", "json");
	}

	/**
	 * @return the WadMerge file filter.
	 */
	public FileFilter createWadMergeFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.wadmerge.description") + " (*.wadm/*.wadmerge/*.txt)", "wadm", "wadmerge", "txt");
	}
	
	/**
	 * @return the WadScript file filter.
	 */
	public FileFilter createWadScriptFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.wadscript.description") + " (*.wscript/*.wscr/*.wsx/*.script)", "wscript", "wscr", "wsx", "script");
	}

	/**
	 * @return the WAD file filter.
	 */
	public FileFilter createWADFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.wadfile.description") + " (*.wad)", "wad");
	}
	
	/**
	 * @return the WAD type file filter.
	 */
	public FileFilter createWADTypeFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.wadtype.description") + " (*.wad/*.pk3/*.pke)", "wad", "pk3", "pke");
	}
	
	/**
	 * @return the WAD archive file filter.
	 */
	public FileFilter createWADArchiveFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.archive.description") + " (*.wad/*.zip)", "wad", "zip");
	}
	
	/**
	 * @return the WAD container file filter.
	 */
	public FileFilter createWADContainerFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.container.description") + " (*.wad/*.pk3/*.pke/*.zip)", "wad", "pk3", "pke", "zip");
	}
	
	/**
	 * @return the BMP file filter.
	 */
	public FileFilter createBMPFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.bmp.description") + " (*.bmp)", "bmp");
	}

	/**
	 * @return the GIF file filter.
	 */
	public FileFilter createGIFFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.gif.description") + " (*.gif)", "gif");
	}

	/**
	 * @return the JPG file filter.
	 */
	public FileFilter createJPGFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.jpg.description") + " (*.jpg)", "jpg");
	}

	/**
	 * @return the PNG file filter.
	 */
	public FileFilter createPNGFileFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.png.description") + " (*.png)", "png");
	}

	/**
	 * @return the executable file filter.
	 */
	public FileFilter createExecutableFilter()
	{
		return fileFilter(language.getText("doomtools.filter.executables"), (f) -> f.canExecute());
	}
	
	/**
	 * @return the directory file filter.
	 */
	public FileFilter createDirectoryFilter()
	{
		return fileDirectoryFilter(language.getText("doomtools.filter.directories"));
	}
	
	/**
	 * @return the workspace file filter.
	 */
	public FileFilter createWorkspaceFilter()
	{
		return fileExtensionFilter(language.getText("doomtools.filter.workspaces") + " (*.dtw)", "dtw");
	}
	
	/**
	 * @return the all files file filter.
	 */
	public FileFilter createAllFilesFilter()
	{
		return fileFilter(language.getText("doomtools.filter.allfiles"), (f) -> true);
	}
	
	/**
	 * Creates a {@link FormFieldInfo} object for use with {@link #createForm(JFormPanel, FormFieldInfo...)}.
	 * @param languageKey the language key prefix for the label and tooltip.
	 * @param field the field to add.
	 * @return new info.
	 */
	public FormFieldInfo formField(String languageKey, JFormField<?> field)
	{
		return new FormFieldInfo(languageKey, field);
	}
	
	/**
	 * Creates a {@link FormFieldInfo} object for use with {@link #createForm(JFormPanel, FormFieldInfo...)}.
	 * The label is blank.
	 * @param field the field to add.
	 * @return new info.
	 */
	public FormFieldInfo formField(JFormField<?> field)
	{
		return new FormFieldInfo(null, field);
	}
	
	/* ==================================================================== */

	private void copyToClipboard(String text)
	{
		ClipboardUtils.sendStringToClipboard(text);
	}
	
	private boolean saveToFile(Component parent, String text)
	{
		FileFilter filter = createTextFileFilter();
		File saveFile = chooseFile(parent, 
			language.getText("doomtools.clipboard.save.title"),
			language.getText("doomtools.clipboard.save.choose"),
			settings::getLastFileSave, 
			settings::setLastFileSave,
			(f, input) -> (f == filter ? FileUtils.addMissingExtension(input, "txt") : input),
			filter
		);
		
		if (saveFile == null)
			return false;
		
		try (FileOutputStream fos = new FileOutputStream(saveFile); ByteArrayInputStream bis = new ByteArrayInputStream(text.getBytes()))
		{
			IOUtils.relay(bis, fos);
		} 
		catch (IOException e) 
		{
			SwingUtils.error(parent, language.getText("doomtools.clipboard.save.error", e.getLocalizedMessage()));
		}
		catch (SecurityException e) 
		{
			SwingUtils.error(parent, language.getText("doomtools.clipboard.save.security"));
		}
		
		return true;
	}
	
	
	/* ==================================================================== */
	
	/**
	 * Form field info.
	 */
	public static class FormFieldInfo
	{
		private String languageKey;
		private JFormField<?> field;
		
		private FormFieldInfo(String languageKey, JFormField<?> field)
		{
			this.languageKey = languageKey;
			this.field = field;
		}
	}
	
	/**
	 * Help source.
	 */
	public static class HelpSource
	{
		/** Source Relative to DoomTools Path */
		private String path; // 
		/** Is a resource path? */
		private boolean resource;
		/** Text override. */
		private String text;
		
		private HelpSource(String path, String text)
		{
			this.path = path;
			this.text = text;
		}
		
		private HelpSource(String path, boolean resource)
		{
			this.path = path;
			this.resource = resource;
		}
		
		public String getText()
		{
			if (text != null)
			{
				return text;
			}
			else if (resource)
			{
				InputStream in = null;
				try {
					if ((in = Environment.getResource(path)) == null)
						return "[NOT FOUND: Resource " + path + "]";
					else
						return IOUtils.getTextualContents(in, StandardCharsets.UTF_8);
				} catch (IOException e) {
					return "[ERROR: Resource " + path + ": " + e.getLocalizedMessage() + "]";
				} finally {
					IOUtils.close(in);
				}
			}
			else
			{
				try (FileInputStream fis = new FileInputStream(new File(path)))
				{
					return IOUtils.getTextualContents(fis, StandardCharsets.UTF_8);
				} catch (FileNotFoundException e) {
					return "[NOT FOUND: Path " + path + ": " + e.getLocalizedMessage() + "]";
				} catch (IOException e) {
					return "[ERROR: Path " + path + ": " + e.getLocalizedMessage() + "]";
				}
			}
		}
		
	}
	
	/**
	 * Process modal.
	 */
	public interface ProcessModal
	{
		/**
		 * Starts the task and opens the modal.
		 * @param tasks
		 * @param onStart called on start.
		 * @param onEnd called on end.
		 */
		default void start(DoomToolsTaskManager tasks)
		{
			start(tasks, null, null);
		}

		/**
		 * Starts the task and opens the modal.
		 * @param tasks
		 * @param onStart called on start.
		 * @param onEnd called on end.
		 */
		void start(DoomToolsTaskManager tasks, Runnable onStart, Consumer<Integer> onEnd);
		
		/**
		 * Cancels the encapsulated task.
		 */
		void cancel();
	}
	
	/**
	 * Process creation function.
	 * @param <T1>
	 * @param <T2>
	 * @param <T3>
	 * @param <R>
	 */
	@FunctionalInterface
	public interface TriFunction<T1, T2, T3, R>
	{
		/**
		 * Applies this function.
		 * @param t1
		 * @param t2
		 * @param t3
		 * @return the result.
		 */
		R apply(T1 t1, T2 t2, T3 t3);
	}
	
	
}
