package nl.gjorgdy.flashcarts.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.server.packs.resources.Resource;
import nl.gjorgdy.flashcarts.Flashcarts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;

@Mixin(ResourceManagerRegistryLoadTask.class)
public abstract class ResourceManagerRegistryLoadTaskMixin {

	@Unique
	private static final String flashcarts$recipePrefix = "recipe/";

	@Unique
	private static final String flashcarts$jsonExtension = ".json";

	@Unique
	private static final String flashcarts$altSuffix = "_alt";

	@ModifyExpressionValue(
		method = "lambda$load$0",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/resources/FileToIdConverter;listMatchingResources(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;"
		)
	)
	private Map<Identifier, Resource> flashcarts$loadAltRecipesWhenMissing(Map<Identifier, Resource> resources) {
		Map<Identifier, Resource> updatedResources = null;
		boolean useAltRecipes = Flashcarts.config.areCheaperRecipesEnabled();

		for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
			Identifier fileId = entry.getKey();
			String path = fileId.getPath();
			if (!path.startsWith(flashcarts$recipePrefix) || !path.endsWith(flashcarts$jsonExtension)) {
				continue;
			}

			String recipePath = path.substring(flashcarts$recipePrefix.length(), path.length() - flashcarts$jsonExtension.length());
			if (recipePath.length() <= flashcarts$altSuffix.length() || !recipePath.endsWith(flashcarts$altSuffix)) {
				continue;
			}

			if (updatedResources == null) {
				updatedResources = new HashMap<>(resources);
			}

			Identifier baseFileId = fileId.withPath(
				flashcarts$recipePrefix
					+ recipePath.substring(0, recipePath.length() - flashcarts$altSuffix.length())
					+ flashcarts$jsonExtension
			);
			if (useAltRecipes) {
				updatedResources.put(baseFileId, entry.getValue());
			}
			updatedResources.remove(fileId);
		}

		return updatedResources == null ? resources : updatedResources;
	}
}