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

import de.p2tools.p2lib.ikonli.P2IconFactory;
import de.p2tools.p2lib.tools.shortcut.P2ShortcutWorker;
import de.p2tools.p2radio.controller.config.PShortCut;
import de.p2tools.p2radio.controller.config.ProgConfig;
import de.p2tools.p2radio.controller.config.ProgData;
import de.p2tools.p2radio.controller.data.AutoStartFactory;
import de.p2tools.p2radio.controller.data.SetData;
import de.p2tools.p2radio.controller.data.favourite.FavouriteFactory;
import de.p2tools.p2radio.controller.data.start.StartFactory;
import de.p2tools.p2radio.controller.data.station.StationData;
import de.p2tools.p2radio.controller.picon.PIconFactory;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class FavouriteMenu {
    final private VBox vBox;
    final private ProgData progData;

    public FavouriteMenu(VBox vBox) {
        this.vBox = vBox;
        progData = ProgData.getInstance();
    }

    public void init() {
        vBox.getChildren().clear();
        initMenu();
        initButton();
    }

    private void initButton() {
        VBox vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(0);
        vBoxSpace.setMinHeight(0);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btStart = new ToolBarButton(vBox,
                "Markierten Sender abspielen", "Markierten Sender abspielen",
                P2IconFactory.P2ICON.P2_BTN_PLAY_B.getFontIcon());
        final ToolBarButton btStop = new ToolBarButton(vBox,
                "Alle laufenden Sender stoppen", "Alle laufenden Sender stoppen",
                P2IconFactory.P2ICON.P2_BTN_STOP_B.getFontIcon());
        final ToolBarButton btNew = new ToolBarButton(vBox,
                "Eigenen Sender als Favoriten anlegen", "Eigenen Sender als Favoriten anlegen",
                P2IconFactory.P2ICON.P2_BTN_GRADE_B.getFontIcon());
        final ToolBarButton btDel = new ToolBarButton(vBox,
                "Markierte Favoriten löschen", "Markierte Favoriten löschen",
                P2IconFactory.P2ICON.BTN_CLEAR_B.getFontIcon());
        final ToolBarButton btChange = new ToolBarButton(vBox,
                "Markierte Favoriten ändern", "Markierte Favoriten ändern",
                P2IconFactory.P2ICON.P2_BTN_EDIT_B.getFontIcon());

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

        btStart.setOnAction(a -> progData.favouriteGuiPack.getFavouriteGuiController().playStation());
        btStop.setOnAction(a -> StartFactory.stopStation());
        btChange.setOnAction(a -> FavouriteFactory.changeFavourite(true));
        btNew.setOnAction(a -> FavouriteFactory.addOwnStationAsFavourite());
        btDel.setOnAction(a -> FavouriteFactory.deleteFavourite(true));
        btSelect.setOnAction(a -> progData.favouriteGuiPack.getFavouriteGuiController().selectPlayingStation());
        btInfo.setOnAction(a -> progData.stationInfoDialogController.toggleShowInfo());
    }

    private void initMenu() {
        final MenuButton mb = new MenuButton("");
        mb.setTooltip(new Tooltip("Favoriten-Menü anzeigen"));
        mb.setGraphic(P2IconFactory.P2ICON.P2__TAB_MENU.getFontIcon());
        mb.getStyleClass().addAll("pFuncBtn", "btnProgMenu", "btnProgMenuSmall");

        final boolean moreSets = progData.setDataList.size() > 1;
        if (moreSets) {
            Menu miStartWithSet = new Menu("Sender abspielen, Programm auswählen");
            for (SetData set : progData.setDataList) {
                MenuItem miStart = new MenuItem(set.getVisibleName());
                miStart.setOnAction(a -> {
                    final Optional<StationData> favourite = ProgData.getInstance().favouriteGuiPack.getFavouriteGuiController().getSel();
                    if (favourite.isPresent()) {
                        StartFactory.startStation(favourite.get(), set);
                    }
                });
                miStartWithSet.getItems().add(miStart);
            }
            mb.getItems().addAll(miStartWithSet);

        } else {
            final MenuItem miPlay = new MenuItem("Sender abspielen");
            miPlay.setOnAction(a -> progData.favouriteGuiPack.getFavouriteGuiController().playStation());
            P2ShortcutWorker.addShortCut(miPlay, PShortCut.SHORTCUT_PLAY_STATION);
            mb.getItems().addAll(miPlay);
        }

        final MenuItem miFavouriteStop = new MenuItem("Sender stoppen");
        miFavouriteStop.setOnAction(a -> StartFactory.stopStation());
        P2ShortcutWorker.addShortCut(miFavouriteStop, PShortCut.SHORTCUT_STOP_STATION);

        MenuItem miCopyUrl = new MenuItem("Sender-URL kopieren");
        miCopyUrl.setOnAction(a -> progData.favouriteGuiPack.getFavouriteGuiController().copyUrl());

        final MenuItem miFavouriteOwn = new MenuItem("Eigenen Sender als Favoriten anlegen");
        miFavouriteOwn.setOnAction(a -> FavouriteFactory.addOwnStationAsFavourite());

        final MenuItem miAct = new MenuItem("Laufenden Sender selektieren");
        miAct.setOnAction(e -> progData.favouriteGuiPack.getFavouriteGuiController().selectPlayingStation());

        final Menu meAutostart = new Menu("Autostart");
        final MenuItem miAutoStart = new MenuItem("Sender als AutoStart auswählen");
        miAutoStart.setOnAction(e -> AutoStartFactory.setStationAutoStart());

        final MenuItem miOwnAutoStart = new MenuItem("Sender in die AutoStart-Liste kopieren");
        miOwnAutoStart.setOnAction(e -> AutoStartFactory.setStationAutoStartOwnList());
        meAutostart.getItems().addAll(miAutoStart, miOwnAutoStart);

        mb.getItems().addAll(miFavouriteStop, miCopyUrl, miFavouriteOwn, miAct, meAutostart);

        // Submenü "Favoriten"
        final MenuItem miFavouriteChange = new MenuItem("Favoriten ändern");
        miFavouriteChange.setOnAction(a -> FavouriteFactory.changeFavourite(true));
        P2ShortcutWorker.addShortCut(miFavouriteChange, PShortCut.SHORTCUT_FAVOURITE_CHANGE);

        final MenuItem miFavouriteDel = new MenuItem("Favoriten löschen");
        miFavouriteDel.setOnAction(a -> FavouriteFactory.deleteFavourite(false));

        final MenuItem miFavouriteDelSel = new MenuItem("Ale markierten Sender aus den Favoriten löschen");
        miFavouriteDelSel.setOnAction(a -> FavouriteFactory.deleteFavourite(true));

        mb.getItems().add(new SeparatorMenuItem());
        Menu submenuFavourite = new Menu("Favoriten");
        mb.getItems().addAll(submenuFavourite);
        submenuFavourite.getItems().addAll(miFavouriteChange, miFavouriteDel, miFavouriteDelSel);

        mb.getItems().add(new SeparatorMenuItem());
        final CheckMenuItem miShowFilter = new CheckMenuItem("Filter anzeigen");
        miShowFilter.disableProperty().bind(ProgConfig.FAVOURITE__FILTER_IS_RIP);
        miShowFilter.selectedProperty().bindBidirectional(ProgConfig.FAVOURITE__FILTER_IS_SHOWING);

        final CheckMenuItem miShowInfo = new CheckMenuItem("Infos anzeigen");
        miShowInfo.disableProperty().bind(ProgConfig.FAVOURITE__INFO_PANE_IS_RIP);
        miShowInfo.selectedProperty().bindBidirectional(ProgConfig.FAVOURITE__INFO_IS_SHOWING);
        mb.getItems().addAll(miShowFilter, miShowInfo);

        vBox.getChildren().add(mb);
    }
}
