package de.tuefteltyp.soundradar;
import com.terraformersmc.modmenu.api.*;
public final class Menu implements ModMenuApi { public ConfigScreenFactory<?> getModConfigScreenFactory(){return Settings::new;} }
