/*
 * Copyright (C) ExBin Project, https://exbin.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.exbin.xbup.tool.browser.launcher;

import java.awt.Dimension;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import org.apache.commons.cli.BasicParser;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.exbin.jaguif.App;
import org.exbin.jaguif.LauncherModule;
import org.exbin.jaguif.ModuleUtils;
import org.exbin.jaguif.license.api.LicenseModuleApi;
import org.exbin.jaguif.action.api.ActionModuleApi;
import org.exbin.jaguif.action.manager.ActionManagerModule;
import org.exbin.jaguif.addon.update.api.AddonUpdateModuleApi;
import org.exbin.jaguif.addon.manager.api.AddonManagerModuleApi;
import org.exbin.bined.jaguif.component.BinedComponentModule;
import org.exbin.bined.jaguif.inspector.BinedInspectorModule;
import org.exbin.bined.jaguif.viewer.BinedViewerModule;
import org.exbin.bined.jaguif.viewer.settings.BinaryAppearanceOptions;
import org.exbin.jaguif.addon.catalog.api.AddonCatalogModuleApi;
import org.exbin.xbup.jaguif.client.api.ClientModuleApi;
import org.exbin.jaguif.docking.api.DockingModuleApi;
import org.exbin.jaguif.docking.api.DocumentDocking;
import org.exbin.jaguif.docking.multi.api.DockingMultiModuleApi;
import org.exbin.jaguif.document.api.DocumentModuleApi;
import org.exbin.jaguif.document.recent.DocumentRecentModule;
import org.exbin.jaguif.document.text.DocumentTextModule;
import org.exbin.xbup.jaguif.viewer.XbupViewerModule;
import org.exbin.jaguif.file.api.FileModuleApi;
import org.exbin.jaguif.frame.api.FrameModuleApi;
import org.exbin.jaguif.help.api.HelpModuleApi;
import org.exbin.jaguif.help.online.api.HelpOnlineModuleApi;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.menu.api.MenuModuleApi;
import org.exbin.jaguif.menu.popup.api.MenuPopupModuleApi;
import org.exbin.jaguif.operation.undo.api.OperationUndoModuleApi;
import org.exbin.jaguif.options.api.OptionsModuleApi;
import org.exbin.jaguif.options.settings.api.OptionsSettingsModuleApi;
import org.exbin.jaguif.toolbar.api.ToolBarModuleApi;
import org.exbin.jaguif.ui.api.UiModuleApi;
import org.exbin.jaguif.ui.theme.api.UiThemeModuleApi;
import org.exbin.jaguif.window.api.WindowModuleApi;
import org.exbin.xbup.core.catalog.XBACatalog;
import org.exbin.xbup.core.parser.basic.XBHead;
import org.exbin.jaguif.frame.api.FrameController;
import org.exbin.jaguif.options.api.OptionsStorage;
import org.exbin.jaguif.search.api.SearchModuleApi;
import org.exbin.jaguif.update.check.api.UpdateCheckModuleApi;

/**
 * XBUP browser launcher module.
 */
@NullMarked
public class BrowserLauncherModule implements LauncherModule {

    public static final String MODULE_ID = ModuleUtils.getModuleIdByApi(BrowserLauncherModule.class);

    private static final String XBUP_PLUGIN_ID = "xbup";

    private static final String OPTION_HELP = "h";
    private static final String OPTION_VERBOSE = "v";
    private static final String OPTION_DEV = "dev";
    private static final String OPTION_NODEV = "nodev";
    private static final String OPTION_SINGLE_FILE = "single_file";
    private static final String OPTION_MULTI_FILE = "multi_file";
    private static final String OPTION_FULLSCREEN = "fullscreen";

    public BrowserLauncherModule() {
    }

    @Override
    public void launch(String[] args) {
        OptionsModuleApi optionsModule = App.getModule(OptionsModuleApi.class);
        optionsModule.setupAppOptions();
        OptionsStorage optionsStorage = optionsModule.getAppOptions();
        try {
            optionsModule.setupAppOptions(Class.forName("org.exbin.xbup.tool.browser.BrowserApp"));
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(BrowserLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
        }
        ResourceBundle bundle = App.getModule(LanguageModuleApi.class).getBundle(BrowserLauncherModule.class);

        try {
            // Parameters processing
            Options opt = new Options();
            opt.addOption(OPTION_HELP, "help", false, bundle.getString("cl_option_help"));
            opt.addOption(OPTION_VERBOSE, false, bundle.getString("cl_option_verbose"));
            opt.addOption(OPTION_DEV, false, bundle.getString("cl_option_dev"));
            opt.addOption(OPTION_NODEV, false, bundle.getString("cl_option_nodev"));
            opt.addOption(OPTION_FULLSCREEN, false, bundle.getString("cl_option_fullscreen"));
            OptionGroup editorProviderType = new OptionGroup();
            editorProviderType.addOption(new Option(OPTION_SINGLE_FILE, bundle.getString("cl_option_single_file")));
            editorProviderType.addOption(new Option(OPTION_MULTI_FILE, bundle.getString("cl_option_multi_file")));
            opt.addOptionGroup(editorProviderType);
            BasicParser parser = new BasicParser();
            CommandLine cl = parser.parse(opt, args);
            if (cl.hasOption(OPTION_HELP)) {
                HelpFormatter f = new HelpFormatter();
                f.printHelp(bundle.getString("cl_syntax"), opt);
                return;
            }

            Logger logger = Logger.getLogger("");
            boolean verboseMode = cl.hasOption(OPTION_VERBOSE);
            boolean devModeOpt = false;
            boolean fullScreenMode = cl.hasOption(OPTION_FULLSCREEN);
            if (cl.hasOption(OPTION_NODEV)) {
                if (cl.hasOption(OPTION_DEV)) {
                    logger.severe(bundle.getString("cl_error") + bundle.getString("cl_error_dev_conflict"));
                    return;
                }
            } else {
                devModeOpt = cl.hasOption(OPTION_DEV) || "DEV".equals(bundle.getString("Application.mode"));
            }
            final boolean devMode = devModeOpt;
            String editorProvideType = editorProviderType.getSelected();
            try {
                logger.setLevel(Level.ALL);
                logger.addHandler(new XBHead.XBLogHandler(verboseMode));
            } catch (SecurityException ex) {
                // Ignore it in java webstart
            }

//                Thread.currentThread().setContextClassLoader(moduleRepository.getContextClassLoader());
            WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
            final UiModuleApi uiModule = App.getModule(UiModuleApi.class);
            final UiThemeModuleApi themeModule = App.getModule(UiThemeModuleApi.class);
            themeModule.registerThemeInit();

            FrameModuleApi frameModule = App.getModule(FrameModuleApi.class);
            DocumentModuleApi documentModule = App.getModule(DocumentModuleApi.class);
            ActionModuleApi actionModule = App.getModule(ActionModuleApi.class);
            MenuModuleApi menuModule = App.getModule(MenuModuleApi.class);
            MenuPopupModuleApi menuPopupModule = App.getModule(MenuPopupModuleApi.class);
            ToolBarModuleApi toolBarModule = App.getModule(ToolBarModuleApi.class);
            LicenseModuleApi licenseModule = App.getModule(LicenseModuleApi.class);
            LanguageModuleApi languageModule = App.getModule(LanguageModuleApi.class);
            HelpModuleApi helpModule = App.getModule(HelpModuleApi.class);
            HelpOnlineModuleApi helpOnlineModule = App.getModule(HelpOnlineModuleApi.class);
            OperationUndoModuleApi undoModule = App.getModule(OperationUndoModuleApi.class);
            FileModuleApi fileModule = App.getModule(FileModuleApi.class);
            DocumentRecentModule documentRecentModule = App.getModule(DocumentRecentModule.class);
            DockingModuleApi dockingModule = App.getModule(DockingModuleApi.class);
            DockingMultiModuleApi dockingMultiModule = App.getModule(DockingMultiModuleApi.class);
            AddonUpdateModuleApi updateModule = App.getModule(AddonUpdateModuleApi.class);
            AddonManagerModuleApi addonManagerModule = App.getModule(AddonManagerModuleApi.class);
            addonManagerModule.registerBasicCategories();
            addonManagerModule.registerBasicAddonManager();
            AddonCatalogModuleApi addonCatalogModule = App.getModule(AddonCatalogModuleApi.class);
            ActionManagerModule actionManagerModule = App.getModule(ActionManagerModule.class);
            UpdateCheckModuleApi updateCheckModule = App.getModule(UpdateCheckModuleApi.class);

            languageModule.setAppBundle(bundle);
            uiModule.initSwingUi();
            final ClientModuleApi clientModule = App.getModule(ClientModuleApi.class);
            OptionsSettingsModuleApi optionsSettingsModule = App.getModule(OptionsSettingsModuleApi.class);
            BinaryAppearanceOptions binaryAppearanceParameters = new BinaryAppearanceOptions(optionsStorage);
            boolean multiFileMode = binaryAppearanceParameters.isMultiFileMode();
            BasicDockingType dockingType = editorProvideType != null
                    ? (OPTION_SINGLE_FILE.equals(editorProvideType) ? BasicDockingType.SINGLE : BasicDockingType.MULTI)
                    : (multiFileMode ? BasicDockingType.MULTI : BasicDockingType.SINGLE);

            final XbupViewerModule xbupViewerModule = App.getModule(XbupViewerModule.class);
            final DocumentTextModule documentTextModule = App.getModule(DocumentTextModule.class);
            BinedComponentModule binaryModule = App.getModule(BinedComponentModule.class);
            BinedViewerModule binaryViewerModule = App.getModule(BinedViewerModule.class);
            // xbupEditorModule.initEditorProvider(editorProviderVariant);
//            EditorProvider editorProvider = new DefaultMultiEditorProvider() {
//                @Override
//                public EditableFileHandler createFileHandler(int id) {
//                    throw new UnsupportedOperationException("Not supported yet.");
//                }
//            };
//            editorModule.registerEditor(XBUP_PLUGIN_ID, editorProvider);
//                binaryModule.initEditorProvider(EditorProviderVariant.MULTI);
//            binaryModule.registerCodeAreaPopupMenu();

            BinedInspectorModule binedInspectorModule = App.getModule(BinedInspectorModule.class);

            frameModule.init();
            xbupViewerModule.setDevMode(devMode);
            try {
                updateCheckModule.setUpdateUrl(new URI(bundle.getString("update_url")).toURL());
                updateCheckModule.setUpdateDownloadUrl(new URI(bundle.getString("update_download_url")).toURL());
            } catch (MalformedURLException | URISyntaxException ex) {
                Logger.getLogger(BrowserLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
            }
            updateCheckModule.registerDefaultMenuItem();
            licenseModule.registerBasicPages();
            licenseModule.registerDefaultMenuItem();
            // helpModule.registerMainMenu();
            try {
                helpOnlineModule.setOnlineHelpUrl(new URI(bundle.getString("online_help_url")).toURL());
            } catch (MalformedURLException | URISyntaxException ex) {
                Logger.getLogger(BrowserLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
            }
            helpOnlineModule.registerOnlineHelpMenu();

            frameModule.registerExitAction();
            frameModule.registerBarsVisibilityActions();

            // Register clipboard editing actions
            dockingModule.registerMenuFileHandlingActions();
            if (dockingType == BasicDockingType.MULTI) {
                dockingMultiModule.registerMenuFileCloseActions();
            }

            dockingModule.registerToolBarFileHandlingActions();
            documentRecentModule.registerRecentFilesMenuActions();

            undoModule.registerMainMenu();
            undoModule.registerMainToolBar();
//                undoModule.registerUndoManagerInMainMenu();

            // Register clipboard editing actions
            menuPopupModule.registerDefaultClipboardPopupMenuWithIcons();
            menuModule.registerMenuClipboardActions();
            toolBarModule.registerToolBarClipboardActions();

            optionsSettingsModule.registerMenuAction();

            final SearchModuleApi searchModule = App.getModule(SearchModuleApi.class);
            searchModule.registerEditFindMenuActions();
            documentTextModule.registerWordWrapping();
            documentTextModule.registerGoToLine();
            //                textEditorModule.registerPrintMenu();

            xbupViewerModule.setDevMode(devMode);
            xbupViewerModule.registerFileTypes();
            xbupViewerModule.registerCatalogBrowserMenu();
            // TODO xbupViewerModule.registerPropertiesMenuAction();

            uiModule.registerSettings();
            themeModule.registerSettings();
            actionManagerModule.registerSettings();
            fileModule.registerSettings();
            documentTextModule.registerToolsOptionsMenuActions();
            documentTextModule.registerSettings();
            binaryViewerModule.registerSettings();
            binedInspectorModule.registerSettings();
            xbupViewerModule.registerSettings();
            updateCheckModule.registerSettings();

            addonManagerModule.registerAddonManagerMenuItem();

            binaryModule.registerCodeAreaPopupEventDispatcher();

            FrameController frameHandler = frameModule.getFrameController();

            xbupViewerModule.registerStatusBar();

            DocumentDocking documentDocking = dockingType == BasicDockingType.SINGLE ? dockingModule.createDefaultDocking() : dockingMultiModule.createDefaultDocking();
            frameModule.attachFrameContentComponent(documentDocking);
            //                frameHandler.setMainPanel(dockingModule.getDockingPanel());
            frameHandler.setDefaultSize(new Dimension(600, 400));
            optionsSettingsModule.initialLoadFromPreferences();
            if (fullScreenMode) {
                frameModule.switchFrameToFullscreen();
            }
            frameHandler.loadMainMenu();
            frameHandler.loadMainToolBar();
            frameHandler.showFrame();
            if (dockingType == BasicDockingType.SINGLE) {
                // TODO ((XbupFileHandler) editorProvider.getActiveFile().get()).postWindowOpened();
            }
            updateCheckModule.checkOnStart(frameHandler.getFrame());

            clientModule.addClientConnectionListener(xbupViewerModule.getClientConnectionListener());
            clientModule.addPluginRepositoryListener((pluginRepository) -> {
                // TODO xbupViewerModule.setPluginRepository(pluginRepository);
            });
            clientModule.setDevMode(devMode);
            Thread connectionThread = new Thread(() -> {
                if (!clientModule.connectToService()) {
                    if (!clientModule.runLocalCatalog()) {
                        clientModule.useBuildInCatalog();
                    }
                }

                XBACatalog catalog = clientModule.getCatalog();
                xbupViewerModule.setCatalog(catalog);
            });

            connectionThread.start();

            List fileArgs = cl.getArgList();
            if (!fileArgs.isEmpty()) {
                fileModule.openFile((String) fileArgs.get(0));
            }
        } catch (ParseException ex) {
            Logger.getLogger(BrowserLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public enum BasicDockingType {
        SINGLE, MULTI
    }
}
