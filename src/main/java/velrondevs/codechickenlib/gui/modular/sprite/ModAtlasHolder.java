package velrondevs.codechickenlib.gui.modular.sprite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterTextureAtlasesEvent;

/**
 * Created by brandon3055 on 20/08/2023
 */
public class ModAtlasHolder {

    private final Identifier atlasLocation;
    private final Identifier atlasInfoLocation;
    private final String modid;

    /**
     * Defines a mod texture atlas.
     * Must be registered as a resource reload listener via RegisterClientReloadListenersEvent
     * This is all that is needed to create a custom texture atlas.
     *
     * @param modid             The mod id of the mod registering this atlas.
     * @param atlasLocation     The texture atlas location. e.g. "textures/atlas/gui.png" (Will have the modid: prefix added automatically)
     * @param atlasInfoLocation The path to the atlas json file relative to modid:atlases/
     *                          e.g. "gui" will point to modid:atlases/gui.json
     */
    public ModAtlasHolder(String modid, String atlasLocation, String atlasInfoLocation) {
        this.atlasInfoLocation = Identifier.fromNamespaceAndPath(modid, atlasInfoLocation);
        this.atlasLocation = Identifier.fromNamespaceAndPath(modid, atlasLocation);
        this.modid = modid;
    }

    public void register(RegisterTextureAtlasesEvent event) {
        event.register(new AtlasManager.AtlasConfig(atlasLocation, atlasInfoLocation, false));
    }

    public Identifier atlasLocation() {
        return atlasLocation;
    }

    public Identifier atlasInfoLocation() {
        return atlasInfoLocation;
    }

    public String modid() {
        return modid;
    }

    public TextureAtlasSprite getSprite(Identifier resourceLocation) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(atlasInfoLocation).getSprite(resourceLocation);
    }
}
