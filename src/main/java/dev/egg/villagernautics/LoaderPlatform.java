package dev.egg.villagernautics;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;

public class LoaderPlatform {
    public enum Environment {

        CLIENT,

        SERVER;

        public boolean isClient() {
            return this == CLIENT;
        }

        public boolean isServer() {
            return this == SERVER;
        }
    }

    public static LoaderPlatform INSTANCE = new LoaderPlatform();

    public Environment getEnvironment() {
        if (FMLLoader.getDist().isClient()) {
            return Environment.CLIENT;
        } else {
            return Environment.SERVER;
        }
    }

    public boolean isModLoaded(String modid) {
        return LoadingModList.get().getModFileById(modid) != null;
    }
}
