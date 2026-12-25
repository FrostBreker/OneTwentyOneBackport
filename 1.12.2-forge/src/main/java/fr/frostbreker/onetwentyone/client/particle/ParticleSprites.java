package fr.frostbreker.onetwentyone.client.particle;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.garden.client.FallingLeavesParticle;
import fr.frostbreker.onetwentyone.garden.client.TrailParticle;
import fr.frostbreker.onetwentyone.spring.client.FireflyParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleBreaking;
import net.minecraft.client.particle.ParticleFlame;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sprites and constructors of the particles of the mod. */
@SideOnly(Side.CLIENT)
public final class ParticleSprites {
    private static final TextureAtlasSprite[] NONE = new TextureAtlasSprite[0];
    private static final Map<String, List<ResourceLocation>> NAMES = new HashMap<>();
    private static final Map<String, TextureAtlasSprite[]> SPRITES = new HashMap<>();

    static {
        try (Reader reader = new InputStreamReader(ParticleSprites.class.getResourceAsStream("/data/onetwentyone/particles.json"), StandardCharsets.UTF_8)) {
            for (Map.Entry<String, JsonElement> entry : new JsonParser().parse(reader).getAsJsonObject().entrySet()) {
                List<ResourceLocation> names = new ArrayList<>();
                entry.getValue().getAsJsonArray().forEach(name -> {
                    ResourceLocation id = new ResourceLocation(name.getAsString());
                    names.add(new ResourceLocation(id.getNamespace(), "particle/" + id.getPath()));
                });
                NAMES.put(entry.getKey(), names);
            }
        } catch (IOException e) {
            OneTwentyOneMod.LOGGER.error("Cannot read the particle sprites", e);
        }
    }

    private ParticleSprites() {
    }

    public static void stitch(TextureMap map) {
        NAMES.forEach((name, ids) -> SPRITES.put(name, ids.stream().map(map::registerSprite).toArray(TextureAtlasSprite[]::new)));
    }

    private static Particle leaf(World level, double x, double y, double z, double red, double green, double blue, TextureAtlasSprite[] sprites) {
        Particle leaf = new FallingLeavesParticle(level, x, y, z, sprites);
        leaf.setRBGColorF((float) red, (float) green, (float) blue);
        return leaf;
    }

    public static @Nullable Particle create(ParticleType type, World level, double x, double y, double z, double dx, double dy, double dz) {
        TextureAtlasSprite[] sprites = SPRITES.getOrDefault(type.name, NONE);
        return switch (type.name) {
            case "gust" -> new GustParticle(level, x, y, z, sprites, 1.0F);
            case "small_gust" -> new GustParticle(level, x, y, z, sprites, 0.15F);
            case "gust_emitter_large" -> new GustParticle.Emitter(level, x, y, z, 3.0D, 7, 0);
            case "gust_emitter_small" -> new GustParticle.Emitter(level, x, y, z, 1.0D, 3, 2);
            case "infested", "raid_omen", "trial_omen" -> new SpellParticle(level, x, y, z, dx, dy, dz, sprites);
            case "item_cobweb" -> new ParticleBreaking.Factory().createParticle(-1, level, x, y, z, 0.0D, 0.0D, 0.0D, Item.getIdFromItem(Item.getItemFromBlock(Blocks.WEB)));
            case "white_smoke" -> PlumeParticle.whiteSmoke(level, x, y, z, dx, dy, dz, sprites);
            case "dust_plume" -> PlumeParticle.dust(level, x, y, z, dx, dy, dz, sprites);
            case "trial_spawner_detection", "trial_spawner_detection_ominous" -> new TrialSpawnerDetectionParticle(level, x, y, z, dx, dy, dz, 1.5F, sprites);
            case "vault_connection" -> new TowardsPositionParticle(level, x, y, z, dx, dy, dz, sprites, true);
            case "ominous_spawning" -> new TowardsPositionParticle(level, x, y, z, dx, dy, dz, sprites, false);
            case "dust_pillar" -> BlockDustParticle.create(type, level, x, y, z, level.rand.nextGaussian() / 30.0D, dy + level.rand.nextGaussian() / 2.0D,
                    level.rand.nextGaussian() / 30.0D, level.rand.nextInt(20) + 20);
            case "block_crumble" -> BlockDustParticle.create(type, level, x, y, z, 0.0D, 0.0D, 0.0D, level.rand.nextInt(10) + 1);
            case "firefly" -> new FireflyParticle(level, x, y, z, dy, sprites);
            case "tinted_leaves" -> leaf(level, x, y, z, dx, dy, dz, sprites);
            case "pale_oak_leaves" -> new FallingLeavesParticle(level, x, y, z, sprites);
            case "copper_fire_flame", "soul_fire_flame" -> new FlameParticle(level, x, y, z, dx, dy, dz, sprites);
            case "trail" -> new TrailParticle(level, x, y, z, dx, dy, dz, type, sprites);
            case "small_flame" -> new ParticleFlame.Factory().createParticle(-1, level, x, y, z, dx, dy, dz).multipleParticleScaleBy(0.5F);
            default -> null;
        };
    }
}
