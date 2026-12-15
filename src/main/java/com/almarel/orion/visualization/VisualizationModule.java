package com.almarel.orion.visualization;

import com.almarel.orion.visualization.marker.PointMarkerBackend;
import com.almarel.orion.visualization.marker.PointMarkerLifecycle;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import org.bukkit.event.Listener;

/** Generic visualization wiring, independent of brush features and persistence. */
public class VisualizationModule extends AbstractModule {
    @Override protected void configure() {
        bind(PointMarkerBackend.class).toProvider(PointMarkerBackendProvider.class).in(Singleton.class);
        Multibinder.newSetBinder(binder(), Listener.class).addBinding().to(PointMarkerLifecycle.class);
    }
}
