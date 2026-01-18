package org.gcm.client.ui.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.gcm.common.dto.SearchResultDto;

public class SearchResultCardController {

    @FXML private Label lblTitle;
    @FXML private Label lblSub;

    private SearchResultDto data;

    public void setData(SearchResultDto dto) {
        this.data = dto;
        lblTitle.setText(dto.getTitle());
        lblSub.setText(dto.getMatchText());
    }

    public SearchResultDto getData() {
        return data;
    }
}
