package com.almarel.orion.framework.gui;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import com.google.inject.multibindings.Multibinder;
import com.almarel.orion.framework.gui.session.GuiStateManager;
import org.bukkit.event.Listener;

public class GuiModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(GuiStateManager.class).in(Scopes.SINGLETON);
        bind(GuiWindowManager.class).in(Scopes.SINGLETON);
        bind(GuiRegistry.class).asEagerSingleton();

        // Регистрация слушателей модуля GUI
        Multibinder<Listener> listenerBinder =
                Multibinder.newSetBinder(binder(), org.bukkit.event.Listener.class);
        listenerBinder.addBinding().to(GuiWindowManager.class);
        listenerBinder.addBinding().to(GuiStateManager.class);
    }

}
