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
package org.exbin.xbup.tool.manager.launcher;

import java.awt.Dimension;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import javax.swing.JPanel;
import org.apache.commons.cli.BasicParser;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.exbin.jaguif.App;
import org.exbin.jaguif.LauncherModule;
import org.exbin.jaguif.license.api.LicenseModuleApi;
import org.exbin.jaguif.addon.manager.api.AddonManagerModuleApi;
import org.exbin.jaguif.addon.update.api.AddonUpdateModuleApi;
import org.exbin.jaguif.frame.api.FrameController;
import org.exbin.jaguif.frame.api.FrameModuleApi;
import org.exbin.jaguif.help.online.api.HelpOnlineModuleApi;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.menu.api.MenuModuleApi;
import org.exbin.jaguif.menu.popup.api.MenuPopupModuleApi;
import org.exbin.jaguif.options.api.OptionsStorage;
import org.exbin.jaguif.options.api.OptionsModuleApi;
import org.exbin.jaguif.options.settings.api.OptionsSettingsModuleApi;
import org.exbin.jaguif.ui.api.UiModuleApi;
import org.exbin.jaguif.update.check.api.UpdateCheckModuleApi;
import org.exbin.jaguif.window.api.WindowModuleApi;
import org.exbin.xbup.jaguif.catalog.XbupCatalogModule;
import org.exbin.xbup.jaguif.service.XbupServiceModule;
import org.exbin.xbup.core.parser.basic.XBHead;

/**
 * XBUP manager launcher module.
 */
@NullMarked
public class ManagerLauncherModule implements LauncherModule {

    public ManagerLauncherModule() {
    }

    @Override
    public void launch(String[] args) {
        OptionsModuleApi optionsModule = App.getModule(OptionsModuleApi.class);
        optionsModule.setupAppOptions();
        OptionsStorage optionsStorage = optionsModule.getAppOptions();
        ResourceBundle bundle = App.getModule(LanguageModuleApi.class).getBundle(ManagerLauncherModule.class);

        try {
            // Parameters processing
            Options opt = new Options();
            opt.addOption("h", "help", false, bundle.getString("cl_option_help"));
            opt.addOption("v", false, bundle.getString("cl_option_verbose"));
            opt.addOption("dev", false, bundle.getString("cl_option_dev"));
            BasicParser parser = new BasicParser();
            CommandLine cl = parser.parse(opt, args);
            if (cl.hasOption('h')) {
                HelpFormatter f = new HelpFormatter();
                f.printHelp(bundle.getString("cl_syntax"), opt);
                return;
            }

            boolean verboseMode = cl.hasOption("v");
            boolean devMode = cl.hasOption("dev");
            Logger logger = Logger.getLogger("");
            try {
                logger.setLevel(Level.ALL);
                logger.addHandler(new XBHead.XBLogHandler(verboseMode));
            } catch (SecurityException ex) {
                // Ignore it in java webstart
            }

            WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
            final UiModuleApi uiModule = App.getModule(UiModuleApi.class);
            FrameModuleApi frameModule = App.getModule(FrameModuleApi.class);
            MenuModuleApi menuModule = App.getModule(MenuModuleApi.class);
            MenuPopupModuleApi menuPopupModule = App.getModule(MenuPopupModuleApi.class);
            LanguageModuleApi languageModule = App.getModule(LanguageModuleApi.class);
            LicenseModuleApi licenseModule = App.getModule(LicenseModuleApi.class);
            HelpOnlineModuleApi helpOnlineModule = App.getModule(HelpOnlineModuleApi.class);
            OptionsSettingsModuleApi optionsSettingsModule = App.getModule(OptionsSettingsModuleApi.class);
            XbupCatalogModule xbupCatalogModule = App.getModule(XbupCatalogModule.class);
            XbupServiceModule xbupServiceModule = App.getModule(XbupServiceModule.class);
            AddonUpdateModuleApi updateModule = App.getModule(AddonUpdateModuleApi.class);
            AddonManagerModuleApi addonManagerModule = App.getModule(AddonManagerModuleApi.class);
            addonManagerModule.registerBasicAddonManager();
            UpdateCheckModuleApi updateCheckModule = App.getModule(UpdateCheckModuleApi.class);

            languageModule.setAppBundle(bundle);
            uiModule.initSwingUi();
            frameModule.init();
            try {
                updateCheckModule.setUpdateUrl(new URI(bundle.getString("update_url")).toURL());
                updateCheckModule.setUpdateDownloadUrl(new URI(bundle.getString("update_download_url")).toURL());
            } catch (MalformedURLException | URISyntaxException ex) {
                Logger.getLogger(ManagerLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
            }
            updateCheckModule.registerDefaultMenuItem();
            licenseModule.registerBasicPages();
            licenseModule.registerDefaultMenuItem();
            try {
                helpOnlineModule.setOnlineHelpUrl(new URI(bundle.getString("online_help_url")).toURL());
            } catch (MalformedURLException | URISyntaxException ex) {
                Logger.getLogger(ManagerLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
            }
            helpOnlineModule.registerOnlineHelpMenu();

            frameModule.registerExitAction();
            frameModule.registerStatusBarVisibilityActions();

            menuPopupModule.registerDefaultClipboardPopupMenuWithIcons();
            menuModule.registerMenuClipboardActions();

            optionsSettingsModule.registerMenuAction();

            addonManagerModule.registerAddonManagerMenuItem();

            uiModule.registerSettings();
            updateCheckModule.registerSettings();

            FrameController frameController = frameModule.getFrameController();

            xbupServiceModule.setPreferences(optionsStorage);
            JPanel servicePanel = xbupServiceModule.getServicePanel();
            frameController.setMainPanel(servicePanel);
            frameController.setDefaultSize(new Dimension(600, 400));
            optionsSettingsModule.initialLoadFromPreferences();
            frameController.loadMainMenu();
            frameController.loadMainToolBar();
            frameController.showFrame();
            updateCheckModule.checkOnStart(frameController.getFrame());

            xbupServiceModule.openConnectionDialog(frameController.getFrame());
        } catch (ParseException ex) {
            Logger.getLogger(ManagerLauncherModule.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
