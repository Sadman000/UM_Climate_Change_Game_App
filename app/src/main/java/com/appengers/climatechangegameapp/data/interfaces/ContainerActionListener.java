package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;

public interface ContainerActionListener {
    void onContainerClicked(PreparednessContainerModel container);
    void onEditContainerClicked(PreparednessContainerModel container);
}
