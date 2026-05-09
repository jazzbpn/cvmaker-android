package com.mobotechnology.cvmaker.module.settings.settings_fonts.event;

import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;

public interface FontListClickEvent {

    void onFontSelectedAt(FontModel fontModel);

}
