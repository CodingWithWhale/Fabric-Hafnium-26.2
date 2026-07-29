package net.fabric.titanium.client.particle;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ParticleDescriptions {
    private static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();

    static {
        DESCRIPTIONS.put("minecraft:angry_villager", "Angry Villager");
        DESCRIPTIONS.put("minecraft:ash", "Ash");
        DESCRIPTIONS.put("minecraft:barrier", "Barrier");
        DESCRIPTIONS.put("minecraft:block", "Breaking Block");
        DESCRIPTIONS.put("minecraft:block_marker", "Block Marker");
        DESCRIPTIONS.put("minecraft:bone_meal", "Bone Meal");
        DESCRIPTIONS.put("minecraft:campfire_cosy_smoke", "Campfire Smoke");
        DESCRIPTIONS.put("minecraft:campfire_signal_smoke", "Campfire Signal Smoke");
        DESCRIPTIONS.put("minecraft:cloud", "Cloud");
        DESCRIPTIONS.put("minecraft:composter", "Composter");
        DESCRIPTIONS.put("minecraft:crimson_spore", "Crimson Spore");
        DESCRIPTIONS.put("minecraft:crit", "Critical Hit");
        DESCRIPTIONS.put("minecraft:damage", "Damage");
        DESCRIPTIONS.put("minecraft:dolphinsplash", "Dolphin Splash");
        DESCRIPTIONS.put("minecraft:dragon_breath", "Dragon Breath");
        DESCRIPTIONS.put("minecraft:dripping_lava", "Dripping Lava");
        DESCRIPTIONS.put("minecraft:dripping_water", "Dripping Water");
        DESCRIPTIONS.put("minecraft:dust", "Dust");
        DESCRIPTIONS.put("minecraft:dust_color_transition", "Dust Color Transition");
        DESCRIPTIONS.put("minecraft:effect", "Effect");
        DESCRIPTIONS.put("minecraft:elder_guardian", "Elder Guardian");
        DESCRIPTIONS.put("minecraft:enchant", "Enchant");
        DESCRIPTIONS.put("minecraft:enchant_table", "Enchant Table");
        DESCRIPTIONS.put("minecraft:end_rod", "End Rod");
        DESCRIPTIONS.put("minecraft:entity_effect", "Entity Effect");
        DESCRIPTIONS.put("minecraft:explosion", "Explosion");
        DESCRIPTIONS.put("minecraft:explosion_emitter", "Explosion Emitter");
        DESCRIPTIONS.put("minecraft:falling_lava", "Falling Lava");
        DESCRIPTIONS.put("minecraft:falling_water", "Falling Water");
        DESCRIPTIONS.put("minecraft:fire", "Fire");
        DESCRIPTIONS.put("minecraft:firework", "Firework");
        DESCRIPTIONS.put("minecraft:flame", "Flame");
        DESCRIPTIONS.put("minecraft:flash", "Flash");
        DESCRIPTIONS.put("minecraft:foot", "Footstep");
        DESCRIPTIONS.put("minecraft:gameplay_sneak", "Sneak");
        DESCRIPTIONS.put("minecraft:heart", "Heart");
        DESCRIPTIONS.put("minecraft:hit", "Hit");
        DESCRIPTIONS.put("minecraft:infested", "Infested");
        DESCRIPTIONS.put("minecraft:instant_effect", "Instant Effect");
        DESCRIPTIONS.put("minecraft:item", "Item");
        DESCRIPTIONS.put("minecraft:item_crumble", "Item Crumble");
        DESCRIPTIONS.put("minecraft:item_slime", "Slime Ball");
        DESCRIPTIONS.put("minecraft:item_snowball", "Snowball");
        DESCRIPTIONS.put("minecraft:lava", "Lava");
        DESCRIPTIONS.put("minecraft:light", "Light");
        DESCRIPTIONS.put("minecraft:lightning_bolt", "Lightning Bolt");
        DESCRIPTIONS.put("minecraft:mycelium", "Mycelium Spore");
        DESCRIPTIONS.put("minecraft:nautilus", "Nautilus");
        DESCRIPTIONS.put("minecraft:note", "Note");
        DESCRIPTIONS.put("minecraft:poof", "Poof");
        DESCRIPTIONS.put("minecraft:portal", "Portal");
        DESCRIPTIONS.put("minecraft:rain", "Rain");
        DESCRIPTIONS.put("minecraft:smoke", "Smoke");
        DESCRIPTIONS.put("minecraft:sneeze", "Sneeze");
        DESCRIPTIONS.put("minecraft:soul", "Soul Fire");
        DESCRIPTIONS.put("minecraft:soul_fire_flame", "Soul Fire Flame");
        DESCRIPTIONS.put("minecraft:spit", "Llama Spit");
        DESCRIPTIONS.put("minecraft:splash", "Splash");
        DESCRIPTIONS.put("minecraft:underwater", "Underwater");
        DESCRIPTIONS.put("minecraft:warped_spore", "Warped Spore");
        DESCRIPTIONS.put("minecraft:witch", "Witch");
        DESCRIPTIONS.put("minecraft:totem", "Totem of Undying");
        DESCRIPTIONS.put("minecraft:trail", "Trail");
        DESCRIPTIONS.put("minecraft:ultra_signal", "Ultra Signal");
        DESCRIPTIONS.put("minecraft:scrape", "Scrape");
        DESCRIPTIONS.put("minecraft:sonic_boom", "Sonic Boom");
        DESCRIPTIONS.put("minecraft:cherry_leaves", "Cherry Leaves");
        DESCRIPTIONS.put("minecraft:small_flame", "Small Flame");
        DESCRIPTIONS.put("minecraft:snowflake", "Snowflake");
        DESCRIPTIONS.put("minecraft:glow", "Glow");
        DESCRIPTIONS.put("minecraft:glow_squid", "Glow Squid");
        DESCRIPTIONS.put("minecraft:comet", "Comet");
        DESCRIPTIONS.put("minecraft:reverse_portal", "Reverse Portal");
        DESCRIPTIONS.put("minecraft:sniffer_dig", "Sniffer Dig");
        DESCRIPTIONS.put("minecraft:sniffer_happy", "Sniffer Happy");
        DESCRIPTIONS.put("minecraft:cherry_petal", "Cherry Petal");
        DESCRIPTIONS.put("minecraft:block_crumble", "Block Crumble");
        DESCRIPTIONS.put("minecraft:tinted_leaves", "Tinted Leaves");
        DESCRIPTIONS.put("minecraft:infested_emitter", "Infested Emitter");
        DESCRIPTIONS.put("minecraft:leashed_knot", "Leash Knot");
        DESCRIPTIONS.put("minecraft:falling_honey", "Falling Honey");
        DESCRIPTIONS.put("minecraft:falling_nectar", "Falling Nectar");
        DESCRIPTIONS.put("minecraft:falling_obsidian_tear", "Falling Obsidian Tear");
        DESCRIPTIONS.put("minecraft:landing_obsidian_tear", "Landing Obsidian Tear");
        DESCRIPTIONS.put("minecraft:falling_lava", "Falling Lava");
        DESCRIPTIONS.put("minecraft:falling_water", "Falling Water");
        DESCRIPTIONS.put("minecraft:landing_water", "Landing Water");
        DESCRIPTIONS.put("minecraft:drip_lava_fall", "Lava Drip");
        DESCRIPTIONS.put("minecraft:drip_water_fall", "Water Drip");
        DESCRIPTIONS.put("minecraft:squid_ink_bubble", "Squid Ink");
        DESCRIPTIONS.put("minecraft:underwater_mob", "Underwater Mob");
        DESCRIPTIONS.put("minecraft:bubble_pop", "Bubble Pop");
    }

    public static String getDescription(String particleId) {
        return DESCRIPTIONS.getOrDefault(particleId, formatDefault(particleId));
    }

    private static String formatDefault(String particleId) {
        int colon = particleId.indexOf(':');
        String path = colon >= 0 ? particleId.substring(colon + 1) : particleId;
        String[] parts = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return sb.toString();
    }
}
