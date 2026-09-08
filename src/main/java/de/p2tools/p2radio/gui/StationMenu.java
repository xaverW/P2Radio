/*
 * Copyright (C) 2017 W. Xaver W.Xaver[at]googlemail.com
 * https://www.p2tools.de
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this program. If
 * not, see <http://www.gnu.org/licenses/>.
 */

package de.p2tools.p2radio.gui;

import de.p2tools.p2lib.guitools.P2GuiTools;
import de.p2tools.p2lib.ikonli.P2IconFactory;
import de.p2tools.p2lib.tools.shortcut.P2ShortcutWorker;
import de.p2tools.p2radio.controller.config.PShortCut;
import de.p2tools.p2radio.controller.config.ProgConfig;
import de.p2tools.p2radio.controller.config.ProgData;
import de.p2tools.p2radio.controller.data.AutoStartFactory;
import de.p2tools.p2radio.controller.data.SetData;
import de.p2tools.p2radio.controller.data.bookmark.BookmarkFactory;
import de.p2tools.p2radio.controller.data.favourite.FavouriteFactory;
import de.p2tools.p2radio.controller.data.start.StartFactory;
import de.p2tools.p2radio.controller.filter.storedfilter.InitStoredFilter;
import de.p2tools.p2radio.controller.filter.storedfilter.SelectedFilter;
import de.p2tools.p2radio.controller.filter.storedfilter.SelectedFilterFactory;
import de.p2tools.p2radio.controller.picon.PIconFactory;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;


public class StationMenu {
    final private VBox vBox;
    final private ProgData progData;
    private static final String FILM_FILTER_BOOKMARK_TEXT = "Alle angelegte Bookmarks anzeigen\n" +
            "der zweite Klick stellt den\n" +
            "eingestellten Filter wieder her";
    private static final String FILM_SHOW_BOOKMARK_TEXT = "Alle Bookmarks in einem Dialog anzeigen";
    private SelectedFilter storedActFilterSettings = null;

    public StationMenu(VBox vBox) {
        this.vBox = vBox;
        progData = ProgData.getInstance();
    }

    public void init() {
        vBox.getChildren().clear();
        initStationMenu();
        initButton();
    }

    private void initButton() {
        VBox vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(0);
        vBoxSpace.setMinHeight(0);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btPlay = new ToolBarButton(vBox,
                "Markierten Sender abspielen", "Markierten Sender abspielen",
                P2IconFactory.P2ICON.P2_BTN_PLAY_B.getFontIcon());
        final ToolBarButton btStop = new ToolBarButton(vBox,
                "Alle laufenden Sender stoppen", "Alle laufenden Sender stoppen",
                P2IconFactory.P2ICON.P2_BTN_STOP_B.getFontIcon());
        final ToolBarButton btFavourite = new ToolBarButton(vBox,
                "Markierte Sender als Favoriten speichern", "Markierte Sender als Favoriten speichern",
                P2IconFactory.P2ICON.P2_BTN_GRADE_B.getFontIcon());
        final ToolBarButton btRandom = new ToolBarButton(vBox,
                "Einen Sender per Zufall starten", "Einen Sender per Zufall starten",
                P2IconFactory.P2ICON.BTN_ROTATE_3D_B.getFontIcon());

        vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(10);
        vBoxSpace.setMinHeight(10);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btSelect = new ToolBarButton(vBox,
                "Laufenden Sender auswählen", "Den laufenden Sender in der Tabelle auswählen",
                PIconFactory.PICON.TOOLBAR_BTN_SELECT.getFontIcon());
        final ToolBarButton btInfo = new ToolBarButton(vBox,
                "Senderinfo-Dialog anzeigen", "Senderinfo-Dialog anzeigen",
                P2IconFactory.P2ICON.P2_BTN_INFO_B.getFontIcon());

        btPlay.setOnAction(a -> progData.stationGuiPack.getStationGuiController().playStation());
        btStop.setOnAction(a -> StartFactory.stopStation());
        btFavourite.setOnAction(a -> FavouriteFactory.favouriteStationList());
        btRandom.setOnAction(a -> progData.stationGuiPack.getStationGuiController().playRandomStation());
        btSelect.setOnAction(a -> progData.stationGuiPack.getStationGuiController().selectPlayingStation());
        btInfo.setOnAction(a -> progData.stationInfoDialogController.toggleShowInfo());


        vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(10);
        vBoxSpace.setMinHeight(10);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btBookmark = new ToolBarButton(vBox,
                "Bookmarks anlegen", "Bookmarks für die markierten Filme anlegen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_ADD_B.getFontIcon());
        final ToolBarButton btDelBookmark = new ToolBarButton(vBox,
                "Bookmarks löschen", "Bookmarks für die markierten Filme löschen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_DEL_B.getFontIcon());
        final ToolBarButton btDelAllBookmark = new ToolBarButton(vBox,
                "Alle Bookmarks löschen", "Alle angelegten Bookmarks löschen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_DEL_ALL_B.getFontIcon());
        final ToolBarButton btFilterBookmark = new ToolBarButton(vBox,
                "Bookmarks anzeigen", FILM_FILTER_BOOKMARK_TEXT,
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_SHOW_B.getFontIcon());

        btBookmark.setOnAction(a -> {
            BookmarkFactory.addBookmarkList(progData.stationGuiPack.getStationGuiController().getSelList());
            progData.stationGuiPack.getStationGuiController().refreshTable();
        });
        btDelBookmark.setOnAction(a -> {
            BookmarkFactory.removeBookmarkList(progData.stationGuiPack.getStationGuiController().getSelList());
            progData.stationGuiPack.getStationGuiController().refreshTable();
        });
        btDelAllBookmark.setOnAction(a -> {
            BookmarkFactory.deleteAll(progData.primaryStage);
            progData.stationGuiPack.getStationGuiController().refreshTable();
        });

        btFilterBookmark.setOnAction(a -> {
            SelectedFilter sf = progData.storedFilters.getActFilterSettings();
            SelectedFilter bookmarkFilter = InitStoredFilter.getBookmarkFilter();

            if (SelectedFilterFactory.compareFilterWithoutNameOfFilter(sf, bookmarkFilter)) {
                // dann ist der BlackFilter aktiv, dann zurückschalten
                if (storedActFilterSettings != null) {
                    // dann haben wir einen gespeicherten Filter
                    storedActFilterSettings.setOnlyBookmark(false); // falls der eingeschaltet war
                    progData.storedFilters.setActFilterSettings(storedActFilterSettings);
                    storedActFilterSettings = null;

                } else {
                    // dann gibts keinen gespeicherten, dann einfach löschen
                    progData.storedFilters.getActFilterSettings().clearFilter();
                }

            } else {
                // dann ist es ein anderer Filter, Black einschalten und ActFilter merken
                storedActFilterSettings = SelectedFilterFactory.getFilterCopy(progData.storedFilters.getActFilterSettings());
                progData.storedFilters.setActFilterSettings(bookmarkFilter);
            }
        });

        vBox.getChildren().add(P2GuiTools.getVDistance(10));
    }

    private void initStationMenu() {
        final MenuButton mb = new MenuButton("");
        mb.setTooltip(new Tooltip("Sendermenü anzeigen"));
        mb.setGraphic(P2IconFactory.P2ICON.P2__TAB_MENU.getFontIcon());
        mb.getStyleClass().addAll("pFuncBtn", "btnProgMenu", "btnProgMenuSmall");

        final boolean moreSets = progData.setDataList.size() > 1;
        if (moreSets) {
            Menu miStartWithSet = new Menu("Sender abspielen, Programm auswählen");
            for (SetData set : progData.setDataList) {
                MenuItem miStart = new MenuItem(set.getVisibleName());
                miStart.setOnAction(a -> progData.stationGuiPack.getStationGuiController().playStationWithSet(set));
                miStartWithSet.getItems().add(miStart);
            }
            mb.getItems().addAll(miStartWithSet);

        } else {
            final MenuItem miPlay = new MenuItem("Sender abspielen");
            miPlay.setOnAction(a -> progData.stationGuiPack.getStationGuiController().playStation());
            P2ShortcutWorker.addShortCut(miPlay, PShortCut.SHORTCUT_PLAY_STATION);
            mb.getItems().addAll(miPlay);
        }

        final MenuItem miStop = new MenuItem("Sender stoppen");
        miStop.setOnAction(a -> StartFactory.stopStation());
        P2ShortcutWorker.addShortCut(miStop, PShortCut.SHORTCUT_STOP_STATION);

        final MenuItem miSave = new MenuItem("Sender als Favoriten speichern");
        miSave.setOnAction(e -> FavouriteFactory.favouriteStationList());
        P2ShortcutWorker.addShortCut(miSave, PShortCut.SHORTCUT_SAVE_STATION);

        final MenuItem miAct = new MenuItem("Laufenden Sender selektieren");
        miAct.setOnAction(e -> progData.stationGuiPack.getStationGuiController().selectPlayingStation());

        final Menu meAutostart = new Menu("Autostart");
        final MenuItem miAutoStart = new MenuItem("Sender als AutoStart auswählen");
        miAutoStart.setOnAction(e -> AutoStartFactory.setStationAutoStart());
        final MenuItem miOwnAutoStart = new MenuItem("Sender in die AutoStart-Liste kopieren");
        miOwnAutoStart.setOnAction(e -> AutoStartFactory.setStationAutoStartOwnList());
        meAutostart.getItems().addAll(miAutoStart, miOwnAutoStart);
        mb.getItems().addAll(miStop, miSave, miAct, meAutostart);

        final CheckMenuItem miShowFilter = new CheckMenuItem("Filter anzeigen");
        miShowFilter.disableProperty().bind(ProgConfig.STATION__FILTER_IS_RIP);
        miShowFilter.selectedProperty().bindBidirectional(ProgConfig.STATION__FILTER_IS_SHOWING);

        final CheckMenuItem miShowInfo = new CheckMenuItem("Infos anzeigen");
        miShowInfo.disableProperty().bind(ProgConfig.STATION__INFO_PANE_IS_RIP);
        miShowInfo.selectedProperty().bindBidirectional(ProgConfig.STATION__INFO_IS_SHOWING);

        mb.getItems().add(new SeparatorMenuItem());
        mb.getItems().addAll(miShowFilter, miShowInfo);

        vBox.getChildren().add(mb);
    }
}
