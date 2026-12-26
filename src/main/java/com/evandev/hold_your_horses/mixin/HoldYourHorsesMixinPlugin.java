package com.evandev.hold_your_horses.mixin;

//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
*///?}
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class HoldYourHorsesMixinPlugin implements IMixinConfigPlugin {

    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        if (isPresent("servercore")) mixins.add("compat.servercore.ActivationRangeMixin");
        if (MixinEnvironment.getCurrentEnvironment().getSide() == MixinEnvironment.Side.CLIENT) {
            //? if <26.1 {
            if (isPresent("vanillabackport")) mixins.add("compat.vanillabackport.MountedBowMixin");
            if (isPresent("betterthirdperson")) {
                mixins.add("compat.betterthirdperson.CustomCameraMixin");
                mixins.add("compat.betterthirdperson.PlayerAdapterMixin");
            }
            if (isPresent("notenoughanimations")) {
                mixins.add("compat.notenoughanimations.HorseAnimationMixin");
                mixins.add("compat.notenoughanimations.PlayerTransformerMixin");
            }
            //?}
        }
        return mixins;
    }

    private static boolean isPresent(String modId) {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded(modId);
        //?} else if >=26.1 {
        //return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
        //?} else
        //return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
