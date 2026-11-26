/**
 * Workaround to load the neoforge mod earlier than the neoforge mod loader would normally do.
 * Adapted from https://github.com/KostromDan/Crash-Assistant/blob/26.2/neoforge_coremod/src/main/java/dev/kostromdan/mods/crash_assistant/core_mod/services/CrashAssistantDependencyLocator.java
 * Under https://github.com/KostromDan/Crash-Assistant/blob/app-common-config/LICENSE.md
 */
package io.github.thebossmagnus.mods.config_manager.core_mod.services;

import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.moddiscovery.locators.JarInJarDependencyLocator;
import net.neoforged.fml.loading.moddiscovery.readers.JarModsDotTomlModFileReader;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.thebossmagnus.mods.config_manager.common.Constants.MOD_ID;

@SuppressWarnings("UnstableApiUsage")
public class ConfigManagerDependencyLocator extends JarInJarDependencyLocator implements IDependencyLocator {
    private static final Logger LOGGER = LogManager.getLogger(MOD_ID + "_dependency_locator");

    @Override
    public void scanMods(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
        try {
            IModFile modFile;

            JarContents jarContents = JarContents.ofPath(Path.of(ConfigManagerDependencyLocator.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
            modFile = IModFile.create(jarContents, JarModsDotTomlModFileReader::manifestParser);

            // Use reflection to access the private loadModFileFrom method
            Method loadModFileFromMethod = JarInJarDependencyLocator.class.getDeclaredMethod("loadModFileFrom", IModFile.class, String.class, IDiscoveryPipeline.class, Map.class);
            loadModFileFromMethod.setAccessible(true);

            // Create a raw HashMap since we can't access EmbeddedJarKey
            @SuppressWarnings({"rawtypes"}) Map createdModFiles = new HashMap<>();

            @SuppressWarnings("unchecked") Optional<IModFile> neoForgeMod = (Optional<IModFile>) loadModFileFromMethod.invoke(this, modFile, "META-INF/jarjar/config_manager-neoforge.jar", pipeline, createdModFiles);

            if (neoForgeMod.isEmpty()) {
                LOGGER.error("Failed to load config_manager-neoforge.jar from the embedded jar.");
                return;
            }
            pipeline.addModFile(neoForgeMod.get());
        } catch (Exception e) {
            LOGGER.error("Error while adding config_manager-neoforge.jar to pipeline: ", e);
        }
    }
}
