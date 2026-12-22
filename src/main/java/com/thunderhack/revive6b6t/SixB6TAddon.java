package com.thunderhack.revive6b6t;

import thunder.hack.api.IAddon;
import thunder.hack.features.cmd.Command;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.Module;

import java.util.List;

public final class SixB6TAddon implements IAddon {
    private final List<Module> modules = List.of(
            new BaseFinder(),
            new StashLogger(),
            new PortalNetwork(),
            new DeathCache()
    );

    @Override public void onInitialize() {}
    @Override public List<Module> getModules() { return modules; }
    @Override public List<Command> getCommands() { return List.of(); }
    @Override public List<HudElement> getHudElements() { return List.of(); }
    @Override public String getPackage() { return "com.thunderhack.revive6b6t"; }
    @Override public String getName() { return "ThunderHack Revive 6b6t Addon"; }
    @Override public String getAuthor() { return "danyajojo"; }
    @Override public String getRepo() { return "https://github.com/squishycatt/thunderhack-revive-6b6taddon"; }
    @Override public String getVersion() { return "1.0.1"; }
    @Override public String getDescription() { return "Base and stash discovery, portal notes, and death inventory snapshots."; }
}
