package org.delcom.ifs25008springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global loading indicator Vaadin dengan delay responsif. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    /** Menjadikan indikator koneksi bawaan Vaadin sebuah landmark "region" bernama (aksesibilitas). */
    private static final String CONNECTION_LANDMARK_JS =
            "let n=0;const f=()=>{const c=document.querySelector('vaadin-connection-indicator');"
                    + "if(c){c.setAttribute('role','region');c.setAttribute('aria-label','Status koneksi');}"
                    + "else if(n++<100){setTimeout(f,100);}};f();";

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var config = uiEvent.getUI().getLoadingIndicatorConfiguration();
            config.setFirstDelay(150);
            config.setSecondDelay(600);
            config.setThirdDelay(1500);
            uiEvent.getUI().getPage().executeJs(CONNECTION_LANDMARK_JS);
        });
    }
}