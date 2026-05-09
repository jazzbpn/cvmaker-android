package com.mobotechnology.cvmaker.module.resume_home.section.event_bus;

import android.view.View;

public interface ViewCreatedEvent {

    void onTemplateSelectionViewCreated(View view);

    void onCoverLetterViewCreated(View view);

    void onPersonalInfoViewCreated(View view);

    void onAddSignatureViewCreated(View view);

//    void onStylesMarginViewCreated(View view);

}
